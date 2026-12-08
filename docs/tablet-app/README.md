# $koolZZ HS -- Haupt-App (Tablet & Smartphone)

**Stand:** 08.12.2026 (`versionCode = 2` / `v2.0`)  
**Paket-ID:** `com.aistudio.applet.geullk`  
**Zielgeräte:** Android-Tablet (primär, 2-Spalten-Layout & Kioskmodus) und Android-Smartphone (responsives 1-Spalten-Layout)

## Umgesetzte Kernfunktionen

1. **Exklusive Registrierung/Anmeldung & Null-Start (`OnboardingSetupOverlay`):**
   - Nur die Tablet- und Smartphone-Haupt-App dienen zum **Registrieren** und **Anmelden** — wahlweise rein lokal (SHA-256-Kontopasswort) oder direkt über **Supabase Auth** (`SupabaseAuthClient` ohne Firebase).
   - Startet komplett ohne vorbefüllten Stundenplan, ohne Dummy-Aufgaben, ohne Arbeitsblätter, ohne CEs und ohne Cloud-Verbindung.
   - Einzige sofort verfügbare Basis auf dem Tablet: das **Fachbuch Pflegefachassistent (S. 0 Cover bis S. 688)**.
2. **Zero-CE Anfangszustand & dynamische Zuteilung beim Erstellen von Fach/Mappe:**
   - Solange noch keine eigene Mappe erstellt wurde, enthält das Fachbuch **keine vorab zugeteilten CEs (`CE 01`, `CE 02`…)** und es sind keine CE-Filterchips vorhanden.
   - Über **CE-Lernordner → „+ Fach / Mappe erstellen“** legt der Nutzer Fachname, CE, optionalen Kapitelnamen, Seitenbereich (`Buchseite ab/bis`) und Mappen-Notizen fest; nach Klick auf **„Erstellen“** teilt sich dieses einzelne Kapitel automatisch im Fachbuch zu (`CeFolderEntity` in Room DB v6).
3. **Freundliches Tageslicht-Glassmorphismus-Design & Eigenständige OS-App-Icons (`Theme.kt` / `Color.kt` / `ShellComponents.kt`):**
   - Helles Tageslicht-„Lernwerkbank“-Layout mit schlanker Statusleiste (`SkoolzzStatusBar`), Suchfeld direkt in Karte 1 des 2×2-Dashboards, kobaltblauen Pill-Buttons, **eigenständigen farbigen 3D-OS-App-Icons (`SkoolzzOsAppIcon`)** direkt unter dem Widget-Raster (inkl. schwebendem Glas-Dock + **„Alle Apps“-Starter-Raster** `AllAppsLauncherOverlay`) sowie **6 separaten Android-Startbildschirm-App-Icons (`<activity-alias>`)** für *Fachbuch*, *CE-Ordner*, *Collegeblock*, *Stundenplan*, *Lernkarten* und *Schulmodus*.
4. **Live-QR-Kamera & Tablet→Uhr Auto-Installer (`DeviceSyncScreen` & `WatchApkInstaller`):**
   - CameraX + ML Kit QR-Scanner im Tab „QR scannen“ (erkennt `skoolzz-pair://` QR-Codes, erzeugt 6-stelligen Bestätigungscode & Deep-Links).
   - Integrierter **Tablet-zu-Uhr APK-Installer** überträgt die eingebettete Smartwatch-APK per WLAN-ADB (Port 5555 + NSD-Suche) oder lokalem HTTP-Link/QR ohne Datei-Explorer direkt auf die Smartwatch und startet sie automatisch.
5. **2D-POV Fachbuch-Lesemodus (`FachbuchPovBookModal`):**
   - Startet immer am **Cover (Seite 0)** und blättert flüssig bis **Seite 688** (oder bis zur Seitenzahl einer importierten `.pdf`), mit Inhaltsverzeichnis (zeigt nur eigene zugeteilte Kapitel), Lesezeichen und „Zur letzten Seite“.
6. **PDFs, Docs & Animierter Linierter Collegeblock (`AnimatedLinedCollegeblock`):**
   - Animierter, linierter 3D-Collegeblock mit Spiralbindung, rotem Rand, mehrseitiger **Blätter-Animation** (`+ Neues Blatt`, Vor/Zurück), **Dual-Eingabe (Tastatur oder Stift/Finger mit 4 Tintenfarben, Linienstärke & „Handschrift → Text (KI)“-Erkennung)**, Crash-Recovery-Autosave sowie PDF-Import (`PdfRenderer`), OCR-Suche und **KI Foto-/Datei-Auslese (`AiAttachmentBar` + `AiAttachmentHelper`)**.
7. **Stundenplan, Pausen, Hausaufgaben & KI-Präsentationen:**
   - Manueller Editor, **KI Foto-, Kamera-, PDF- & Datei-Auslese (`AiAttachmentBar`)** für Stundenplan, Hausaufgaben-Import, CE-Lernpaket und Gruppenpräsentationen über **Supabase Edge Function (`skoolzz-ai`)** oder direkt über **Firebase AI Logic (Gemini + App Check)**, Vorziehen bei Stundenausfall, persistenter Pausentimer, unveränderliches Gruppenoriginal, `.pptx` + PDF-Export und TTS (`UtteranceProgressListener`).
8. **Tablet-OS-Kioskmodus & In-Place-App-Updater (`com.example.kiosk`):**
   - `HomeLauncherAlias` (`ROLE_HOME`), `SkoolzzKioskAccessibilityService`, `KioskSystemRightsHelper` (inkl. Statusleisten-Schutzschild `SYSTEM_ALERT_WINDOW` und `WRITE_SETTINGS`), Device-Owner-Vorbereitung (`SkoolzzDeviceAdminReceiver`, `startLockTask`), `BootReceiver`, `AppRecoveryManager`, salted SHA-256 `PinAuthenticationManager`, `SecureExitManager`, Biometrie sowie **„App-Update (.apk) direkt installieren“** (`REQUEST_INSTALL_PACKAGES` + `FileProvider`) in `SettingsPrivacyScreen`.

## Offen / Externe Voraussetzungen
- Die vier OS-Rechte in `SchoolModeScreen` (Home-Launcher, Bedienungshilfe, Statusleisten-Overlay, Systemeinstellungen) werden einmalig am Tablet bestätigt; optionale Hardware-Policy-Vollsperre erfordert einmalige Device-Owner-Provisionierung (`./kiosk/setup_device_owner.sh`).
- Hausaufgaben-Synchronisierung mit dem Google Kalender läuft direkt über Android `CalendarContract` (Laufzeitberechtigung `READ_CALENDAR` / `WRITE_CALENDAR`, explizit ohne Stundenplan) bzw. per Intent.
- Supabase-Schema (`supabase/migrations/20261207000000_skoolzz_schema.sql`), `supabase/deploy.sh`, `supabase/.env.example` und Edge Functions (`skoolzz-ai`, `send-super-puk`) sind fertig hinterlegt und müssen für Cloud-KI/Sync lediglich im eigenen Supabase-Projekt deployed und per URL + Anon-Key verknüpft werden.
