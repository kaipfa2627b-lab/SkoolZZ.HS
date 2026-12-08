# $koolZZ HS -- Update- & Audit-Protokoll

**Stand:** 07.12.2026  

## Changelog dieser Version

1. **Supabase Cloud-Backend & direkte Gemini-KI (Firebase AI Logic):**
   - `SupabaseAuthClient` (`/auth/v1/*`), `SupabaseSyncClient` (`/rest/v1/skoolzz_sync_records`) und `SkoolzzAiRepository` (vorrangig Supabase Edge Function `skoolzz-ai`, ansonsten live über **Firebase AI Logic (`gemini-4-hydrogen` / `gemini-3.5-flash-lite` + App Check)**) im Einsatz.
   - Bidirektionaler Watch-/Scanner-Sync: Watch übermittelt Pausenstart und erledigte Hausaufgaben (`WATCH_STATE_V1`), Scanner lädt erkannte Dokumente (`SCAN`) nach Supabase hoch und `SkoolzzSyncWorker` importiert neue Scanner-Einträge automatisch in die Haupt-App.
2. **Tablet-Dauerbetrieb, Kioskmodus & Geräteverwaltung (`com.example.kiosk`):**
   - Modular umgesetzt: `TabletOperatingMode`, `KioskModeManager`, `DeviceOwnerManager`, `SkoolzzDeviceAdminReceiver`, `FullscreenManager`, `BootReceiver` (`BOOT_COMPLETED` / `LOCKED_BOOT_COMPLETED`), `TabletStateManager`, `PinAuthenticationManager` (salted SHA-256 statt Klartext-PIN), `SecureExitManager`, `AppRecoveryManager` (max. 2 Neustarts/60s) und `DeviceConfigurationManager`.
   - Eigene Dokumentation unter `docs/kiosk-mode/README.md` ergänzt.
3. **Zero-CE Startzustand & dynamische Kapitel-Zuteilung im Fachbuch:**
   - Beim Start befinden sich **keine vorbefüllten CE-Kapitel (`CE 01`–`CE 11`), keine Arbeitsblätter, keine Ordner und keine CE-Filterchips** auf dem Tablet — nur das leere **Fachbuch Pflegefachassistent** (S. 0–688).
   - Erst wenn der Nutzer unter **CE-Lernordner → „Fach / Mappe erstellen“** ein eigenes Fach/CE samt Seitenbereich (`ab/bis`) anlegt und auf **„Erstellen“** tippt, wird genau dieses einzelne Kapitel (`CeFolderEntity`, Room DB v6) dem Fachbuch-Inhaltsverzeichnis und den passenden Buchseiten zugeteilt.
4. **Abschluss-Fix („Fix den rest“) – Scanner-Entzerrung, Inaktivitäts-Sperre, Supabase-Backend & Website-APKs:**
   - Reine Android-4-Punkt-Perspektiv-Entzerrung (`DocumentPerspectiveHelper` mit `Matrix.setPolyToPoly` & umschaltbarem Originalerhalt) in Haupt-App und Standalone-Scanner-App.
   - Zero-CE-Bereinigung bis in den Offline-Scanner-Fallback (`PlaceholderAiRepository` erfindet kein `CE 01` mehr) und in den Standalone-Scanner (`CE / Mappe (optional)` mit `Ohne CE`-Fallback).
   - Durchgängiger Pointer-Heartbeat (`touchActivityTimer`) in `MainActivity` für zuverlässige 10-Minuten-Inaktivitätssperre im Schulmodus (pausiert während aktiver Pause).
   - Einsatzbereites `/supabase/`-Verzeichnis (SQL-Migration inkl. RLS, Edge Functions `skoolzz-ai` & `send-super-puk` an `requestSuperPukRecovery()` angebunden) sowie alle 4 APK-Artefakte frisch in `web/downloads/` gebaut.
5. **Basis aus vorherigem Milestone (weiterhin aktiv):**
   - Strikte QR-Only-Sperre auf Smartwatch (`com.aistudio.skoolzzhs.watch.mpqvxz`) & Scanner-App (`com.aistudio.skoolzzhs.scanner.mpqvxz`), exklusive Registrierung/Anmeldung in der Haupt-App (`com.aistudio.applet.geullk`), helles Tageslicht-Design, 2D-POV Fachbuch, PDF-Import + OCR, `.enc` Scans, `FileProvider`-Handoff, Gruppenpräsentation inkl. TTS, Download-Portal (`/web/`).
6. **Abschluss-Feinschliff (Icons, Backup-Regeln, Watch-Zurücksteuerung & Supabase-Backend):**
   - Eigene adaptive Launcher-Icons (`mipmap-anydpi-v26` + `mdpi` bis `xxxhdpi` inkl. runder Maske) und Manifest-Verknüpfung für die eigenständige Scanner-App und Smartwatch-App erzeugt und in die Website-APKs eingebaut.
   - `BackHandler` in der Smartwatch-App für Uhr-Spicker und Code-Pad ergänzt sowie lokale `.enc`-/`handoff`-Verzeichnisse in `data_extraction_rules.xml` und `backup_rules.xml` sauber vom Klartext-/Cloud-Backup ausgeschlossen.
   - Supabase-Schema & Clients finalisiert: benutzerisolierte `owner_id = auth.uid()`-RLS-Richtlinien (`skoolzz_sync_records` + `skoolzz_devices`), privater Storage-Bucket `skoolzz-scans`, gehärtete Edge Functions (`skoolzz-ai` inkl. JSON-Bereinigung, `send-super-puk` inkl. Eingabevalidierung), `supabase/.env.example` + automatischer Secrets-Upload in `deploy.sh`, echter PostgREST-Upsert (`?on_conflict=...` + `Prefer: resolution=merge-duplicates`), Supabase-Passwortänderung (`PUT /auth/v1/user`), Cloud-Bereinigung beim Null-Reset und Fern-Gerätesperr-Sync.
7. **Helles Tageslicht-Glassmorphismus „Lernwerkbank“-Design & Website-APKs:**
   - Überarbeitete Tageslicht-Farbpalette (`#F4F8FF` / `#EEF5FF` / `#F2FBF9` Sky-Verlauf, Kobaltblau `#0058BE`, Teal `#006A61`, Bernstein `#8D4B00`) in `shared/design`, Haupt-App (`Theme.kt`/`Color.kt`), Scanner-App, Smartwatch-App und Download-Portal (`web/style.css`).
   - Lokal gebündelte Google Fonts (`Alata`, `Instrument Sans`, `Source Code Pro` in `res/font/`).
   - Split-Pane-Glassmorphismus-Widgets auf dem Dashboard (inkl. Fachbuch-Cover S. 0/688 & 6 Desktop-App-Kacheln), permanente Tablet-Seitenleiste auf Unterseiten (`SkoolzzPermanentSidebar`), schwebendes Glas-Dock (`SkoolzzGlassBottomDock`) sowie frisch exportierte APKs aller 4 Apps in `web/downloads/`.
8. **Version 2.0 (`versionCode = 2`) — 1:1 HTML-Design mit durchgängiger 3D-Tiefe, OS-Kiosk-Sperre, Tablet→Uhr Auto-Installer & In-Place-Update-APKs (08.12.2026):**
   - **Visuelle 1:1-Angleichung & echte 3D-Tiefe auf allen Elementen:** Alle Karten (`Skoolzz3DUnderglowCard` mit farbigem Radial-Underglow, 1.8dp-Rahmen & Top-Gloss), kobaltblaue Primär-Buttons (`Skoolzz3DPrimaryButton` mit Glanzkante, 3D-Bevel-Unterrand & Kobalt-Schatten), weiße Sekundär-Buttons (`Skoolzz3DSecondaryButton`), 3D-Icon-Kacheln (`Skoolzz3DIconBadgeTile`), 3D-Eingabefelder (`Skoolzz3DTextField`), `Skoolzz3DBadgePill`, schwebende Desktop-Icons, 12dp-Segment-Tabs (`PillSegmentedTabs`) sowie alle Unterseiten (CE-Lernordner, Fachbuch-Reader, Collegeblock/Docs, Scanner, Schulmodus, Geräte-Sync, Stundenplan, Präsentationen, Einstellungen, Onboarding/PIN) wurden komplett auf das tiefe 3D-Daylight-Glassmorphismus-Design umgestellt.
   - **OS-Systemrechte & Tablet-Betriebssystem-Sperre:** `HomeLauncherAlias` (`ROLE_HOME`), `SkoolzzKioskAccessibilityService` (blockiert App-Wechsel während `SCHULMODUS_AKTIV`), `SYSTEM_ALERT_WINDOW` Statusleisten-Schutzschild (`syncStatusBarShield`) sowie `WRITE_SETTINGS` inkl. Live-Status-Checkliste in `SchoolModeScreen`.
   - **Automatische Smartwatch-Installation ohne Uhr-Datei-Explorer:** `WatchApkInstaller` entdeckt Wear-OS-Uhren per NSD/WLAN (Port 5555), bündelt `skoolzz-hs-smartwatch-app.apk` in den Tablet-Assets (`copyWatchApkToAppAssets`), überträgt per RSA-2048 ADB-TCP-Handshake, installiert per `pm install -r -d` und startet die Uhr-App automatisch (plus lokalem WLAN-HTTP-/QR-Link als Alternative).
   - **Nahtlose Update-APKs (`versionCode = 2`):** Alle 4 APKs in `web/downloads/` behalten identische Paket-IDs und Signaturschlüssel für direktes Drüberinstallieren ohne Datenverlust; zusätzlich direkter `.apk`-Updater unter **Einstellungen & Datenschutz → „App-Update (.apk) direkt installieren“**.

9. **Durchgängige KI Foto-, Kamera- & Datei-Auslese (`AiAttachmentBar` + `AiAttachmentHelper`):**
   - Überall dort, wo Inhalte per KI erkannt, zusammengefasst oder generiert werden — **Stundenplan & Pausen**, **Hausaufgaben**, **CE-Lernordner (KI-Lernhilfe)**, **Collegeblock & PDFs** sowie **KI-Präsentationen** — lassen sich ab sofort **Fotos (Photo Picker), Kamera-Schnappschüsse, PDFs, DOCX- oder Textdateien** anhängen (`AiAttachmentBar`).
   - `AiAttachmentHelper` extrahiert Text sowie gerenderte Seiten/Bilder (`PdfRenderer` + ML Kit OCR) und übergibt sie multimodal an Gemini (`Firebase.ai` bzw. `supabase/functions/skoolzz-ai`).
   - Alle 4 Update-APKs in `web/downloads/` wurden mit dem erweiterten Stand frisch neu exportiert.

10. **Animierter linierter Collegeblock (Stift & Tastatur), Smartphone-Drawer-Fix & eigenständige OS-App-Icons:**
   - **Animierter Collegeblock (`AnimatedLinedCollegeblock`):** Echte blaue Lineatur, roter Rand, 3D-Metall-Spiralbindung, mehrseitige **Blätter-Animation** (`+ Neues Blatt`), **Tastatur- & Stift-/Finger-Modus** (ohne Scroll-Konflikt in `LazyColumn`), 4 Tintenfarben, Fein/Marker-Stiftbreite, Rückgängig, Löschen sowie **„Handschrift → Text (KI)“**.
   - **Eigenständige OS-App-Icons & „Alle Apps“-Starter (`SkoolzzOsAppIcon`, `AllAppsLauncherOverlay`, `AndroidManifest.xml` `<activity-alias>`):** Farbige 3D-App-Icons mit zentrierten Titeln im Dashboard & schwebenden Glas-Dock inkl. „Alle Apps“-Übersicht sowie 6 direkte Startbildschirm-Icons (*Fachbuch*, *CE-Ordner*, *Collegeblock*, *Stundenplan*, *Lernkarten*, *Schulmodus*).
   - **Smartphone-Layout-Feinschliff:** `SkoolzzLeftDrawer`-Breite (`fillMaxWidth(0.76f)`) und Collegeblock-Header-Zeile korrigiert, damit Menüeinträge und Status-Pills auch auf schmalen Smartphones sauber ohne Abschneiden lesbar bleiben.
   - **Alle 4 Update-APKs neu gebaut:** `skoolzz-hs-haupt-app-tablet.apk`, `skoolzz-hs-haupt-app-smartphone.apk`, `skoolzz-hs-scanner-app.apk` und `skoolzz-hs-smartwatch-app.apk` frisch in `web/downloads/` exportiert.
