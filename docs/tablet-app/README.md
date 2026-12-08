# $koolZZ HS -- Haupt-App (Tablet & Smartphone)

**Stand:** 07.12.2026  
**Paket-ID:** `com.aistudio.applet.geullk`  
**Zielgeräte:** Android-Tablet (primär, 2-Spalten-Layout & Kioskmodus) und Android-Smartphone (responsives 1-Spalten-Layout)

## Umgesetzte Kernfunktionen

1. **Exklusive Registrierung/Anmeldung & Null-Start (`OnboardingSetupOverlay`):**
   - Nur die Tablet- und Smartphone-Haupt-App dienen zum **Registrieren** und **Anmelden** — wahlweise rein lokal (SHA-256-Kontopasswort) oder direkt über **Supabase Auth** (`SupabaseAuthClient` ohne Firebase).
   - Startet komplett ohne vorbefüllten Stundenplan, ohne Dummy-Aufgaben, ohne Arbeitsblätter, ohne CEs und ohne Cloud-Verbindung.
   - Einzige sofort verfügbare Basis auf dem Tablet: das **Fachbuch Pflegefachassistent (S. 0 Cover bis S. 688)**.
2. **Zero-CE Anfangszustand & dynamische Zuteilung beim Erstellen von Fach/Mappe:**
   - Solange noch keine eigene Mappe erstellt wurde, enthält das Fachbuch **keine vorab zugeteilten CEs (`CE 01`, `CE 02`…)** und es sind keine CE-Filterchips vorhanden.
   - Über **CE-Lernordner → „Fach / Mappe erstellen“** legt der Nutzer Fachname, CE, optionalen Kapitelnamen, Seitenbereich (`Buchseite ab/bis`) und Mappen-Notizen fest; nach Klick auf **„Erstellen“** teilt sich dieses einzelne Kapitel automatisch im Fachbuch zu (`CeFolderEntity` in Room DB v6).
3. **Freundliches Tageslicht-Glassmorphismus-Design (`Theme.kt` / `Color.kt` / `Type.kt`):**
   - Standardmäßig helles Tageslicht-„Lernwerkbank“-Layout (`#F4F8FF` / `#EEF5FF` / `#F2FBF9` Sky-Verlauf, halbtransparente weiße Glassmorphismus-Karten, Kobaltblau `#0058BE`, Teal `#006A61`, Bernstein `#8D4B00`) mit lokal gebündelten Fonts (`Alata`, `Instrument Sans`, `Source Code Pro`), Split-Pane-Dashboard-Widgets, permanenter Seitenleiste auf breiten Tablet-Unterseiten (`SkoolzzPermanentSidebar`) und schwebendem Glas-Dock (`SkoolzzGlassBottomDock`); dunkel-anthrazit Design per Einstellung umschaltbar.
4. **Live-QR-Kamera zum Koppeln von Uhr & Scanner (`DeviceSyncScreen`):**
   - CameraX + ML Kit QR-Scanner im Tab „QR scannen“, erkennt `skoolzz-pair://` QR-Codes, registriert Geräte und erzeugt den 6-stelligen Bestätigungscode sowie Direkt-Entsperr-Links (`skoolzz-scanner://unlock`, `skoolzz-watch://unlock`) inkl. Supabase-Config und `WatchSyncedSnapshot`.
5. **2D-POV Fachbuch-Lesemodus (`FachbuchPovBookModal`):**
   - Startet immer am **Cover (Seite 0)** und blättert flüssig bis **Seite 688** (oder bis zur Seitenzahl einer importierten `.pdf`), mit Inhaltsverzeichnis (zeigt nur eigene zugeteilte Kapitel), Lesezeichen und „Zur letzten Seite“.
6. **PDFs, Docs, Collegeblock & Arbeitsblätter:**
   - PDF-Import (`OpenDocument`), `PdfRenderer`-Seitenansicht, Hintergrund-OCR (`ML Kit`) für die Zentrale Suche, `.enc`-Entschlüsselung in „Original vs. digitale Lösung“ und Collegeblock-Autosave inkl. Absturzwiederherstellung.
7. **Stundenplan, Pausen & KI-Präsentationen:**
   - Manueller Editor, Foto-/Text-KI-Erkennung über **Supabase Edge Function (`skoolzz-ai`)** oder direkt über **Firebase AI Logic (Gemini + App Check)**, Vorziehen bei Stundenausfall, persistenter Pausentimer, unveränderliches Gruppenoriginal, `.pptx` + PDF-Export und TTS (`UtteranceProgressListener`).
8. **Tablet-Dauerbetrieb, Kioskmodus & Sicherheit (`com.example.kiosk`):**
   - Siehe eigene Spezifikation unter [docs/kiosk-mode/README.md](../kiosk-mode/README.md): Device-Owner-Vorbereitung (`SkoolzzDeviceAdminReceiver`, `startLockTask`), `BootReceiver` nach Neustart, `AppRecoveryManager` mit Endlos-Schleifenschutz, `PinAuthenticationManager` (salted SHA-256), `SecureExitManager` (60s Wartezeit + Super-PUK nach 5 Fehlversuchen), Biometrie, 20-NPC-Hintergrundsystem, Ausschluss lokaler `.enc`-Tresordateien aus Android-Cloud-Backups (`data_extraction_rules.xml` / `backup_rules.xml`), Supabase-Passwortsync (`PUT /auth/v1/user`), Geräte-Sperrsync (`skoolzz_devices`) und „Alles auf 0 zurücksetzen“ inkl. Cloud-Bereinigung.

## Offen / Externe Voraussetzungen
- Vollständige System-Kiosk-Sperre (`startLockTask`, Statusleisten-Entzug) erfordert auf Produktiv-Tablets einmalige Device-Owner-/MDM-Provisionierung (`./kiosk/setup_device_owner.sh` oder Enterprise-QR laut `kiosk/README.md`); ohne Device Owner steht in der App direkt Screen Pinning bereit.
- Hausaufgaben-Synchronisierung mit dem Google Kalender läuft direkt über Android `CalendarContract` (Laufzeitberechtigung `READ_CALENDAR` / `WRITE_CALENDAR`, explizit ohne Stundenplan) bzw. per Intent.
- Supabase-Schema (`supabase/migrations/20261207000000_skoolzz_schema.sql`), `supabase/deploy.sh`, `supabase/.env.example` und Edge Functions (`skoolzz-ai`, `send-super-puk`) sind fertig hinterlegt und müssen für Cloud-KI/Sync lediglich im eigenen Supabase-Projekt deployed und per URL + Anon-Key verknüpft werden.
