# $koolZZ HS -- Master-README

**Dokumenttyp:** Zentrale Projekt- und Produktdokumentation  
**Stand:** 08.12.2026 (Version 2.0 / `versionCode = 2`)  
**Projektstatus:** Implementiert (Multi-Modul Android / Kotlin / Jetpack Compose); lokale JVM-Tests bestanden; Cloud-Datenbank, Auth & Sync laufen über Supabase, direkte Gemini-KI über Supabase Edge Function oder Firebase AI Logic  
**Geltungsbereich:** Haupt-App (Tablet & Smartphone), Scanner-App, Smartwatch-App, Sync-Bibliothek, Tablet-Kioskmodus (inkl. OS-Systemrechte), Tablet-zu-Uhr-Direktinstallation & Web-Download-Portal

---

## 1. Null-Start-Prinzip, Zero-CE Fachbuch-Basis & QR-Sperre (PFA 26.27b)

Seit dem aktuellen Build gilt strikt: **Alle Apps beginnen bei 0**, starten in einem **hellen, freundlichen Tageslicht-Glassmorphismus-Design** (`#F4F8FF` Sky-Verlauf / Kobaltblau `#0058BE` / Teal `#006A61` / Bernstein `#8D4B00`, optional in den Einstellungen umschaltbar) und trennen klar zwischen Haupt-Apps und Begleit-Apps:
- **Registrieren & Anmelden nur in der Haupt-App (Tablet & Smartphone):** Nur Tablet- und Smartphone-Haupt-App ermöglichen Konto-Registrierung und Anmeldung (`OnboardingSetupOverlay` inkl. E-Mail, Anzeigename, SHA-256-Kontopasswort, optionalem Profilbild, optionaler App-PIN, optional erstem Stundenplan und optionalem Supabase-Sync).
- **Strikte QR-Only-Sperre auf Smartwatch-App & Scanner-App:** Nach Installation und Öffnen zeigen Smartwatch-App und Scanner-App **ausschließlich einen scanbaren QR-Code** — keinerlei Menüs, Scans, Stundenpläne oder Funktionen sind sichtbar, bis die Haupt-App diesen QR-Code gescannt und die Kopplung bestätigt hat.
- **Zero-CE-Startzustand (nur das Fachbuch auf dem Tablet):** Vor der Erstellung eigener Fächer/Mappen befinden sich **keine vorbefüllten CE-Kapitel (`CE 01`, `CE 02`…), keine Arbeitsblätter, keine Ordner, kein Stundenplan, keine Aufgaben und keine CE-Filterchips** auf dem Tablet — ausschließlich das leere **Fachbuch Pflegefachassistent** (Cover S. 0 bis S. 688, erweiterbar per PDF-Import).
- **Nutzererstellte Mappe → automatische Kapitel-Zuteilung im Fachbuch:** Legt der Nutzer unter *CE-Lernordner → „Fach / Mappe erstellen“* ein eigenes Fach samt CE, optionalem Kapitelnamen und Seitenbereich (`Buchseite ab/bis`) an und drückt **„Erstellen“**, wird genau dieses eine Kapitel (`CeFolderEntity`) dynamisch dem Fachbuch-Inhaltsverzeichnis und den jeweiligen Buchseiten zugeordnet.
- Über **Einstellungen & Datenschutz → „Alles auf 0 zurücksetzen“** lässt sich die gesamte Datenbank inkl. Mappen jederzeit wieder auf Werkseinstellungen (nur leeres Fachbuch erhalten) zurücksetzen.

## 2. Modulstruktur & Apps

| Modul | Zielgerät | Paket-ID | Funktion |
|---|---|---|---|
| `app` | Tablet & Smartphone (responsiv) | `com.aistudio.applet.geullk` | Eigenständige OS-App-Icons (`SkoolzzOsAppIcon` + 6 Launcher-Aliases & „Alle Apps“-Raster), Registrierung/Anmeldung, Live-QR-Kamera-Kopplung, animierter linierter Stift-/Tastatur-Collegeblock + KI-Handschrifterkennung, universelle KI Foto-/Datei-Auslese, 2D-POV Fachbuch, Stundenplan, Kiosk-/Schulmodus, Geräte-Sync |
| `apps/scanner-app` | Android-Smartphone | `com.aistudio.skoolzzhs.scanner.mpqvxz` | Eigenes adaptives App-Icon; vor Kopplung: **nur QR-Code-Sperre** (`ScannerQrOnlyLockScreen`); danach CameraX-Scan, ML Kit OCR & QR, Seitensortierung/-Löschung/-Neuaufnahme, Entzerrung, Doppeltipp-Vorschau, PDF-Export, `.enc`-Transfer & Fern-Sperrprüfung |
| `apps/smartwatch-app` | Wear OS 4+ (API 30+) | `com.aistudio.skoolzzhs.watch.mpqvxz` | Eigenes adaptives App-Icon; vor Kopplung: **nur QR-Code-Sperre** (`WatchQrOnlyLockScreen`); danach aktuelles Fach (startet bei 0), Pausen-Timer, Hausaufgaben-Wischseite mit Abhaken, 10-/5-Min-Vibrationen, manueller Uhr-Spicker, `BackHandler` & Fern-Sperrprüfung |
| `shared/data` | Gemeinsam | – | Verträge, `QrMatrixHelper` (ISO-18004 v3), Kopplungs-Payload & 6-stelliger Bestätigungscode, `WatchSyncedSnapshot` & `WatchStateUpdate` JSON-Transport |
| `shared/design` | Gemeinsam | – | Helle Tageslicht-Glassmorphismus-Palette (`LightBackground`, `PrimaryCobalt`, `TealFriendly`, `AmberFriendly`) & dunkles Anthrazit-Theme |
| `shared/security` | Gemeinsam | – | AES-256-GCM Keystore- & Passwort-Verschlüsselung, SHA-256 |
| `shared/sync` | Gemeinsam | – | `SupabaseAuthClient` (`/auth/v1/*`) & `SupabaseSyncClient` (`/rest/v1/skoolzz_sync_records`) über HTTPS/REST |
| `web/` | Browser | – | Helles Download-Portal (`web/index.html`) für alle 4 Gerätetypen inkl. QR-Kopplungshinweisen & Installationsanleitungen |

## 3. Cloud-Architektur über Supabase & direkte Gemini-KI (Firebase AI Logic)

Cloud-Datenbank, Authentifizierung, Synchronisierung und Super-PUK-E-Mail-Versand laufen vollständig über **Supabase** (kein Firestore, kein Firebase Auth):
1. **Authentifizierung (`SupabaseAuthClient` / `SupabaseSyncClient`):** E-Mail/Passwort-Registrierung (`POST /auth/v1/signup`), Anmeldung (`POST /auth/v1/token?grant_type=password`), Abmeldung (`POST /auth/v1/logout`) und Passwortänderung (`PUT /auth/v1/user`).
2. **Synchronisierung (`SupabaseSyncClient` & `SkoolzzSyncWorker`):** Idempotenter PostgREST-Upsert (`?on_conflict=...` + `Prefer: resolution=merge-duplicates`) und Pull auf `/rest/v1/skoolzz_sync_records` sowie `/rest/v1/skoolzz_devices` (für Fern-Gerätesperren bis in Uhr & Scanner), benutzerisolierte RLS-Richtlinien (`owner_id = auth.uid()` inkl. `DELETE`), privater Storage-Bucket `skoolzz-scans` sowie Konfliktauflösung (`SyncConflictEntity`) und Cloud-Bereinigung beim Null-Reset.
   Schema-Auszug (vollständig unter `supabase/migrations/20261207000000_skoolzz_schema.sql`):
   ```sql
   create table if not exists public.skoolzz_sync_records (
     record_id text primary key,
     owner_id uuid references auth.users(id) on delete cascade default auth.uid(),
     entity_type text not null,
     summary text not null default '',
     payload text,
     updated_at_millis bigint not null,
     device_owner text not null default '',
     created_at timestamptz not null default now()
   );
   alter table public.skoolzz_sync_records enable row level security;
   ```
3. **KI-Engine & Super-PUK (`SkoolzzAiRepository`, `SkoolzzViewModel`):**
   - `SkoolzzAiRepository` ruft bei konfigurierter Supabase-URL vorrangig `POST <SUPABASE_URL>/functions/v1/skoolzz-ai` nach PII-Bereinigung (entfernt E-Mail-Adressen/Telefonnummern) und erster Nutzer-Einwilligung auf.
   - Ist keine Supabase Edge Function aktiv, nutzt die App direkt **Firebase AI Logic (`Firebase.ai` + App Check)** mit `gemini-4-hydrogen` (`ThinkingLevel.LOW`) und automatischem Failover auf `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`) ohne manuelle API-Keys. Alle KI-Aufrufe blockieren strikt im **Datenschutzmodus**.
   - `requestSuperPukRecovery()` ruft bei hinterlegter Supabase-Konfiguration zusätzlich `POST <SUPABASE_URL>/functions/v1/send-super-puk` auf und protokolliert den Einmalcode lokal als Sicherheitsmeldung.
   - Die einsatzbereiten Supabase-Backend-Skripte (`supabase/migrations/20261207000000_skoolzz_schema.sql`, `supabase/functions/skoolzz-ai/index.ts`, `supabase/functions/send-super-puk/index.ts`, `supabase/.env.example`, `supabase/deploy.sh` und `supabase/README.md`) liegen direkt im Repository.

## 4. Download-Website & Update-APKs v2.0 für alle Endgeräte (`/web/`)

Die Website liegt unter `web/index.html` und stellt über `./gradlew exportWebsiteApks` alle 4 Update-APKs (`versionCode = 2`, `versionName = "2.0"`, mit identischen `applicationId`s und Signaturschlüsseln für nahtloses Drüberinstallieren ohne Datenverlust) in `web/downloads/` bereit:
- `skoolzz-hs-haupt-app-tablet.apk` (Haupt-App Tablet-Version — mit Registrieren & Anmelden, inkl. gebündelter Uhr-APK)
- `skoolzz-hs-haupt-app-smartphone.apk` (Haupt-App Smartphone-Version — mit Registrieren & Anmelden)
- `skoolzz-hs-scanner-app.apk` (Scanner-App — startet mit reiner QR-Sperre bis zur Haupt-App-Kopplung)
- `skoolzz-hs-smartwatch-app.apk` (Wear OS Smartwatch-App — startet mit reiner QR-Sperre; wird vom Tablet automatisch über `WatchApkInstaller` ohne Uhr-Datei-Explorer installiert)

Über **Einstellungen & Datenschutz → „App-Update (.apk) direkt installieren“** lassen sich heruntergeladene `.apk`-Update-Dateien außerdem direkt aus der App heraus aktualisieren.

## 5. Tablet-Dauerbetrieb, OS-Systemrechte & Kioskmodus

Umgesetzt im Paket `com.example.kiosk` (`KioskModeManager`, `DeviceOwnerManager`, `SkoolzzDeviceAdminReceiver`, `HomeLauncherAlias`, `SkoolzzKioskAccessibilityService`, `KioskSystemRightsHelper`, `FullscreenManager`, `BootReceiver`, `TabletStateManager`, `PinAuthenticationManager` mit salted SHA-256, `SecureExitManager`, `AppRecoveryManager` mit Endlos-Schleifenschutz max. 2 Neustarts/60s, `DeviceConfigurationManager`). Damit sperrt `$koolZZ HS` im aktiven Schulmodus Home-Launcher, App-Wechsel und obere Statusleiste wie ein geschlossenes Tablet-Betriebssystem. Details siehe [Tablet-Kioskmodus & Dauerbetrieb](docs/kiosk-mode/README.md).

## 6. Bekannte Architekturabweichungen & offene externe Abhängigkeiten (ehrlicher Audit-Stand)

Gemäß Abschnitt 19 Punkt 12 werden externe Infrastruktur-Voraussetzungen transparent ausgewiesen:
1. **Live-Deployment der Supabase-Projekt-Instanz:** Schema (`supabase/migrations/20261207000000_skoolzz_schema.sql`), `supabase/deploy.sh`, Edge Functions (`skoolzz-ai`, `send-super-puk`) und Android-Clients (`SupabaseAuthClient`, `SupabaseSyncClient`, `SupabaseEdgeAiRepository`) inkl. **„Verbindung prüfen“**-Diagnose sind vollständig vorhanden; zur Laufzeit müssen lediglich die eigene Supabase-URL + Anon-Key (in den Einstellungen oder AI Studio Secrets) sowie `GEMINI_API_KEY` / `RESEND_API_KEY` im eigenen Supabase-Projekt hinterlegt werden.
2. **Google Kalender Hausaufgaben-Sync:** Hausaufgaben (und ausschließlich Hausaufgaben, niemals der Stundenplan) lassen sich entweder einzeln per Intent oder gesammelt direkt per Laufzeitberechtigung (`READ_CALENDAR`/`WRITE_CALENDAR`) über Android `CalendarContract` duplikatfrei mit dem auf dem Gerät verknüpften Google Kalender synchronisieren (`HomeworkCalendarSyncHelper`).
3. **Tablet ↔ Smartwatch/Scanner Offline-Freischaltung ohne Bluetooth-Wear-SDK:** Ohne `play-services-wearable` (nicht im Offline-Maven-Cache) nutzt das System QR-Code + 6-stelligen Bestätigungscode, `skoolzz-scanner://unlock` / `skoolzz-watch://unlock` Deep-Links inkl. `snapshot` und Supabase-Cloud-Sync (`WatchStateUpdate` via `skoolzz_sync_records`).
4. **Systemweiter Kiosk-Lock (`startLockTask`):** Für die Einrichtung stehen `kiosk/setup_device_owner.sh`, `kiosk/README.md` (inkl. Enterprise-QR-Payload) sowie in `SchoolModeScreen` ein **„ADB-Befehl kopieren“**-Button und eine **Screen-Pinning-Aktivierung** bereit. Ohne einmalige Device-Owner-Provisionierung am Tablet erlaubt Android systembedingt nur angeheftetes Screen Pinning bzw. immersives Vollbild ohne Home-Button-Entzug.
5. **Scanner Perspektiv-Entzerrung:** CameraX-Aufnahme, Qualitätsprüfung (Helligkeit/Auflösung), reine Android-4-Punkt-Kantenerkennung & `Matrix.setPolyToPoly`-Perspektiv-Entzerrung (`DocumentPerspectiveHelper` mit schaltbarem Originalerhalt in Haupt-App & Standalone-Scanner), ML Kit OCR/QR, Sortierung, Neuaufnahme, Duplikatwarnung und mehrseitiger PDF-Export sind vollständig implementiert; für extreme optische Perspektivfälle ohne OpenCV wird weiterhin ein ruhiger Scan auf kontrastreichem Untergrund empfohlen.
6. **Lokale JVM- & Robolectric-Tests:** Alle lokalen Tests (`SkoolzzCoreLogicTest`, `ExampleUnitTest`, `ExampleRobolectricTest`) laufen und bestehen im Gradle-Build (`gradle :app:testDebugUnitTest`); echte Geräte-/Emulator-UI-Tests (`androidTest`) bleiben ohne Emulator außen vor.

## 7. Weitere Dokumentationsdateien
- [Haupt-App (Tablet & Smartphone)](docs/tablet-app/README.md)
- [Tablet-Dauerbetrieb & Kioskmodus](docs/kiosk-mode/README.md)
- [Scanner-App](docs/scanner-app/README.md)
- [Smartwatch-App](docs/smartwatch-app/README.md)
- [Geräteverwaltung & Synchronisierung](docs/device-sync/README.md)
- [Update-Protokoll](docs/updates/README.md)
