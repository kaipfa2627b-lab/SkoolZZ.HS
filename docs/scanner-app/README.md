# $koolZZ HS Scanner -- Smartphone-App

**Stand:** 08.12.2026 (`versionCode = 2` / `v2.0`)  
**Zielgerät:** Android-Smartphone (`apps/scanner-app`, Paket `com.aistudio.skoolzzhs.scanner.mpqvxz`)

## Implementierte Funktionen

- **Strikte QR-Only-Sperre beim Erststart (`ScannerQrOnlyLockScreen`):**
  - Nach Download und Öffnen der App erscheint **ausschließlich ein scanbarer QR-Code** im hellen Tageslicht-Layout. Keine Scan-Ansicht, kein Kamera-Zugriff und kein Menü ist vor der Verbindung sichtbar oder nutzbar.
  - Entsperrung erfolgt durch Scannen in der Haupt-App (Tablet oder Smartphone) und Bestätigung über den 6-stelligen Kopplungscode oder den `skoolzz-scanner://unlock` Deep-Link (inkl. optionaler Übernahme von Supabase-URL/Key/JWT).
- **Freundliches Tageslicht-Design & eigenes App-Icon:** Helles `#F4F8FF` / `#EEF5FF` / `#F2FBF9`-Glassmorphismus-Design (Kobaltblau `#0058BE` / Teal `#006A61`) passend zur Haupt-App, eigenes adaptives Launcher-Icon (`mipmap-anydpi-v26` + `mdpi`–`xxxhdpi`), „Trennen“-Button und automatische Fern-Sperrprüfung (`skoolzz_devices`) zum Zurücksetzen in die QR-Sperre.
- **Live-CameraX-Scan & Foto-Picker (nach Kopplung):** Offline-Erfassung ohne Cloud-Zwang; startet leer bei 0; Scanner bleibt nach Speichern geöffnet.
- **Qualitätsprüfung:** Automatische Prüfung auf geringe Auflösung (< 240px) und zu dunkle/schattige Seiten mit direkter Warnung an der betroffenen Miniatur.
- **Mehrseitige Verwaltung:** Seitenreihenfolge ändern (`<` / `>`), einzelne Seiten löschen (`×`), einzelne Seiten per „Neu“ direkt ersetzen (`retakeIndex`), Vollbild-Vorschau per Doppeltipp, Erkennung doppelter Seiten vor dem Speichern.
- **ML Kit Offline OCR & QR:** Lokale Texterkennung + anklickbare erkannte Überschriften zur Titelübernahme; QR-Link-Erkennung als separater Hinweis (wird nicht ins Dokument gespeichert).
- **4-Punkt-Dokumententzerrung (`DocumentPerspectiveHelper`):** Reine Android-Implementierung über Kontrast-/Kantenerkennung und `Matrix.setPolyToPoly` direkt auf jeder gescannten Seite („Entzerren“ / „Original“) — das Originalbild bleibt gemäß Grundregel immer erhalten.
- **CE-/Mappen-Zuordnung & Export (Zero-CE konform):** Zeigt in der Haupt-App nur vom Nutzer erstellte Mappen/CEs (oder *Ohne CE* solange noch keine Mappe angelegt wurde), bietet in der Standalone-Scanner-App ein optionales Freitextfeld `CE / Mappe (optional)` mit *Ohne CE*-Fallback sowie mehrseitigen `PdfDocument`-Export inkl. OCR-Übersichtsseite.
- **Verschlüsselter Transfer & Supabase-Upload:** Lokale Ablage als AES-256-GCM `.enc` + `FileProvider`-Handoff über Deep-Link `skoolzz://open?handoffUri=...` sowie idempotenter `SupabaseSyncClient`-Upsert (`SCANNER_DOC_V1`), falls Supabase bei Kopplung übergeben wurde.

## Offen / Technische Grenzen
- Die integrierte `Matrix.setPolyToPoly`-Kantenerkennung erzielt auf kontrastreichem Untergrund (z. B. weißes Blatt auf dunklem Schreibtisch) beste Ergebnisse; ein natives OpenCV-C++-SDK ist nicht erforderlich und nicht eingebunden.
- Handschrift-OCR hängt von der offline installierten ML Kit Latin-Textmodellqualität ab.
