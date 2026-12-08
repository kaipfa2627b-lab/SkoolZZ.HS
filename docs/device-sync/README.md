# $koolZZ HS -- Geräteverwaltung und Synchronisierung

**Stand:** 08.12.2026 (`versionCode = 2`)  
**Systeme:** Haupt-App (`com.aistudio.applet.geullk`), Scanner-App (`com.aistudio.skoolzzhs.scanner.mpqvxz`), Smartwatch-App (`com.aistudio.skoolzzhs.watch.mpqvxz`), gemeinsame Bibliotheken (`shared/data`, `shared/security`, `shared/sync`)

## Implementierte Architektur (Supabase für Cloud-DB/Auth/Sync)

- **Max. 4 verbundene Endpunkte:** Tablet-Haupt-App, Smartphone-Haupt-App, Smartphone-Scanner, Smartwatch.
- **Automatischer Tablet-zu-Uhr-APK-Installer (`com.example.sync.WatchApkInstaller`):**
  - Da viele Smartwatches keinen integrierten Datei-Explorer besitzen, bündelt die Tablet-App `skoolzz-hs-smartwatch-app.apk` in ihren Assets, sucht im WLAN per NSD (`_adb._tcp.`, `_adb-tls-connect._tcp.`) sowie Port-5555-Scan nach der Smartwatch, authentifiziert sich per RSA-2048 ADB-Handshake, überträgt die APK nach `/data/local/tmp/skoolzz-watch.apk`, führt `pm install -r -d` aus und startet `WatchMainActivity` automatisch. Alternativ stellt ein eingebauter LAN-HTTP-Server (`:8765`) die APK per Browser-Link & QR-Code bereit.
- **Strikter QR-Kopplungsfluss (Haupt-App scannt Uhr & Scanner):**
  - Smartwatch-App und Smartphone-Scanner-App zeigen vor erfolgreicher Kopplung **nur einen eigenen QR-Code** (`skoolzz-pair://SKZ-W-...` bzw. `skoolzz-pair://SKZ-S-...` über den Offline-Encoder `QrMatrixHelper`, ISO-18004 Version 3, 29×29).
  - Die Haupt-App (Tablet & Smartphone) enthält im Dialog unter **Geräte-Sync** zwei Tabs:
    1. **QR scannen:** Live CameraX + ML Kit `BarcodeScanning`-Kamera (plus manuelle Geräte-ID), liest den QR-Code der Uhr oder Scanner-App, registriert das Gerät sofort in Room und zeigt den passenden **6-stelligen Bestätigungscode** (`SkoolzzContracts.computePairingAckCode`) sowie optionale Direkt-Entsperr-Links (`skoolzz-scanner://unlock`, `skoolzz-watch://unlock`) inkl. Supabase-Config und `WatchSyncedSnapshot`.
    2. **Mein QR:** Dynamischer 2D-QR-Code der Haupt-App inkl. 5-Minuten-Ablauf-Countdown.
- **Geräteübersicht ohne manuelle Sync-/Trennknöpfe:** Zeigt gekoppelte Geräte (initial 0), Umbenennen-Dialog und „Verlorenes Gerät sofort sperren“ (`isLockedOrRevoked`).
- **Supabase Auth & WLAN-Only WorkManager-Sync (`SkoolzzSyncWorker`):**
  - E-Mail-Login/Registrierung, Abmeldung und Passwortänderung über `SupabaseSyncClient` (`/auth/v1/signup`, `/auth/v1/token`, `/auth/v1/logout`, `PUT /auth/v1/user`).
  - Idempotenter PostgREST-Upsert (`?on_conflict=record_id` + `Prefer: resolution=merge-duplicates`) & Pull auf `/rest/v1/skoolzz_sync_records` sowie `/rest/v1/skoolzz_devices` (Fern-Gerätesperr-Abgleich bis auf Uhr & Scanner) mit benutzerisolierten RLS-Policies (`owner_id = auth.uid()`), privatem Storage-Bucket `skoolzz-scans`, Watch-Rückwärtssync (`WATCH_STATE_V1`), Scanner-Import (`SCAN`) und Cloud-Bereinigung beim Null-Reset (`deleteOwnRecords`).
  - Bei Konflikten automatische Erstellung von `SyncConflictEntity`-Einträgen (*Lokal behalten*, *Remote übernehmen*, *Beide verlustfrei zusammenführen*).
  - Warnung & WLAN-Pflicht für Übertragungen > 100 MB.

## Offene Punkte & Konfigurationsbedarf
- Ohne vom Nutzer hinterlegte Supabase-URL + Anon-Key arbeitet die App rein lokal in Room (Geräteentsperrung erfolgt dann über den angezeigten 6-stelligen Bestätigungscode bzw. Deep-Link).
- Die fertigen SQL-Migrationen (`supabase/migrations/20261207000000_skoolzz_schema.sql`), `supabase/.env.example`, `supabase/deploy.sh` und Edge Functions (`skoolzz-ai`, `send-super-puk`) müssen einmalig im eigenen Supabase-Projekt eingespielt bzw. mit `GEMINI_API_KEY` / `RESEND_API_KEY` konfiguriert werden (Anleitung unter `supabase/README.md`).
- Serverseitige E2EE-Schlüsselrotation und ein Schlüssel-Backup-Verfahren sind vor produktiver Multi-User-Cloud-Nutzung abzustimmen.
