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
