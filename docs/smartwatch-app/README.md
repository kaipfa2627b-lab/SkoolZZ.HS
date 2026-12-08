# $koolZZ HS Smartwatch -- Wear-OS-App

**Stand:** 08.12.2026  
**Zielplattform:** Wear OS (`apps/smartwatch-app`, Paket `com.aistudio.skoolzzhs.watch.mpqvxz`, Version `2.0` / `versionCode = 2`)

## Implementierte Funktionen

- **Automatische Installation vom Tablet (ohne Datei-Explorer auf der Uhr):**
  - Die Tablet-Haupt-App (`com.example.sync.WatchApkInstaller`) bündelt `skoolzz-hs-smartwatch-app.apk` direkt in ihren Assets und erkennt im WLAN Smartwatches mit aktivem WLAN-Debugging (`_adb._tcp.` / Port 5555). Mit einem Tipp unter **Geräteübersicht & Sync → „Automatisch auf Uhr installieren“** überträgt das Tablet die APK per RSA-2048 ADB-Handshake, installiert per `pm install -r -d` und startet die Smartwatch-App automatisch. Alternativ steht ein lokaler WLAN-HTTP-Link inkl. QR-Code bereit.
- **Strikte QR-Only-Sperre beim Erststart (`WatchQrOnlyLockScreen`):**
  - Nach Installation auf der Smartwatch und erstem Öffnen zeigt die App **ausschließlich den runden QR-Code** (mit „Code eingeben“-Tastenfeld oder `skoolzz-watch://unlock` Deep-Link). Vor der Kopplung mit der Haupt-App ist kein Stundenplan, kein Pausen-Timer, keine Hausaufgabe und kein Spicker sichtbar.
- **Helles, freundliches Tageslicht-Design & eigenes App-Icon:** Klar lesbare helle Tageslicht-Oberfläche (`#F4F8FF` / `#EEF5FF` / `#F2FBF9` mit Kobaltblau `#0058BE` / Teal `#006A61`), eigenes adaptives Launcher-Icon (`mipmap-anydpi-v26` + `mdpi`–`xxxhdpi`), `BackHandler`-Unterstützung in Uhr-Spicker und Code-Pad sowie Entkopplung über „Verbindung trennen“ oder automatische Fern-Sperrung (`skoolzz_devices`).
- **Null-Start ohne Fake-Daten (nach Kopplung):** Startet komplett leer (`Nicht verbunden • 0 Stunden geladen • 0 Aufgaben`), bis ein echter `WatchSyncedSnapshot` übernommen wird.
- **Persistenz über Neustarts:** Speichert Kopplungsstatus (`is_paired`), Gerätecode (`SKZ-W-XXXX`), synchronisierten Snapshot (`WatchSyncedSnapshot` JSON), laufenden `breakStartMillis` sowie Supabase-Zugangsdaten lokal in `SharedPreferences`.
- **Startansicht, Pausen-Timer & Rücksynchronisierung:** Zeigt aktuelles/nächstes Fach, Raum und Pausen-Countdown anhand des echten Startzeitpunkts („Pause jetzt“ / „Unterricht jetzt“) und sendet Statusänderungen (`WATCH_STATE_V1`) per PostgREST-Upsert (`?on_conflict=record_id`) über `SupabaseSyncClient` zurück an die Haupt-App, sobald Supabase konfiguriert ist.
- **Automatische Unterrichts-Vibrationen:** Vibriert 10 Min (kurz) und 5 Min (lang) vor Ende einer synchronisierten Unterrichtsstunde.
- **Hausaufgaben-Wischseite:** Zweite `HorizontalPager`-Seite listet Hausaufgaben (überfällig rot) und erlaubt direktes Abhaken am Handgelenk inkl. Rücksync an die Haupt-App.
- **Uhr-Spicker (manuell):** Nur über den eigenen Button „Uhr-Spicker“ erreichbar (keine eigene Wischseite, keine automatische Fachöffnung).

## Offen / Technische Grenzen
- Direkte Bluetooth-Wear-Data-Layer-API (`play-services-wearable`) ist im Offline-Build-Cache nicht vorhanden; die Freischaltung erfolgt über QR-Scan in der Haupt-App + 6-stelligen Bestätigungscode (oder `skoolzz-watch://unlock` Deep-Link), App-Deployment auf der Uhr erfolgt kabellos vom Tablet über `WatchApkInstaller` (WLAN-ADB / HTTP-Link) und Datensynchronisierung über `shared/sync` (Supabase `skoolzz_sync_records`).
