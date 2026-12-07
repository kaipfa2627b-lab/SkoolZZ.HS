# \$koolZZ HS Scanner -- Smartphone-App

**Stand:** 07.12.2026\
**Status:** Implementiert (`apps/scanner-app`, Paket `com.aistudio.skoolzzhs.scanner.mpqvxz`; Supabase-Upload & `.enc`-Handoff aktiv)\
**Zielgerät:** Android-Smartphone

> **Aktueller Umsetzungsstand:** Strikte QR-Only-Sperre beim Erststart (`ScannerQrOnlyLockScreen`), CameraX-Live-Scan & Foto-Picker, Qualitätsprüfung (<240px / zu dunkel), Seitenverwaltung, ML Kit OCR/QR, Zero-CE-konforme Mappen-Zuordnung (keine erfundenen CEs vor Mappen-Erstellung), PDF-Export, `.enc`-Transfer an die Haupt-App sowie optionaler Supabase-Sync (`SCANNER_DOC_V1`). Offen: OpenCV 4-Punkt-Perspektiventzerrung.

## 1. Zweck

Die Scanner-App ist eine eigenständige Smartphone-App zum Erfassen,
Prüfen, Erkennen und lokalen Speichern von Unterrichtsmaterialien. Sie
ist mit der \$koolZZ-HS-Haupt-App verbunden, bleibt aber nach einem Scan
geöffnet und springt nicht automatisch zurück.

## 2. Technik und Design

-   Kotlin, Android Studio, Jetpack Compose, Material 3.
-   CameraX für Kamera und Aufnahme.
-   Google ML Kit für OCR; Handschrifterkennung nur soweit zuverlässig.
-   Room für lokale Daten und Scan-Warteschlange.
-   Supabase für spätere Synchronisierung.
-   Gemeinsames Designsystem: Anthrazit/Schwarz, Türkis, dezente
    Violett-/Pinkakzente, abgerundete transparente Flächen.
-   Offline-Scannen und lokale Speicherung sind vorgesehen.

## 3. Scan-Ablauf

1.  Kamera öffnen und Dokument automatisch erkennen.
2.  Seitenränder und Perspektive erkennen und korrigieren.
3.  Seite aufnehmen und Qualität prüfen.
4.  Bei Mehrseitendokumenten weitere Seiten aufnehmen.
5.  Vorschau mit Miniaturen anzeigen.
6.  Seiten neu sortieren, löschen oder einzeln erneut scannen.
7.  OCR und Dokumentanalyse durchführen.
8.  Zuordnung prüfen beziehungsweise bei Unsicherheit nachfragen.
9.  Lokal speichern und später synchronisieren, soweit die endgültige
    Offline-Regelung dies erlaubt.

## 4. Dokumenterkennung und Zuordnung

Die KI soll erkennen: - Dokumenttyp, zum Beispiel Fachbuchseite,
Arbeitsblatt oder Tafelbild. - Fach und Thema. - Überschrift. - Passende
curriculare Einheit (CE) anhand der in der Haupt-App eingerichteten
Struktur.

CE bedeutet curriculare Einheit und ist kein gewöhnliches Schulfach.

Bei sicherer Zuordnung kann automatisch sortiert werden. Bei
Unsicherheit muss die App nachfragen. Die App darf keine
CE-Bezeichnungen erfinden.

## 5. Bildqualität

Prüfen: - Unschärfe. - Beleuchtung und Schatten. - Fehlende oder
abgeschnittene Seitenbereiche. - Abgeschnittene Textzeilen. -
Unvollständige Dokumente. - Lesbarkeit des gesamten Inhalts.

Schlechte oder unvollständige Seiten dürfen nicht stillschweigend als
vollständiger Scan behandelt werden. Gute Seiten bleiben erhalten; nur
fehlerhafte Seiten müssen erneut aufgenommen werden.

## 6. OCR, Handschrift und Textkorrektur

-   OCR-Texterkennung.
-   Handschrifterkennung, soweit zuverlässig.
-   Rechtschreibung und Grammatik prüfen.
-   Originalscan unverändert aufbewahren.
-   Korrigierten OCR-Text getrennt speichern.
-   Unsichere Wörter markieren.
-   Fachbegriffe nicht eigenmächtig verändern.
-   Unklare Fachbegriffe zur Prüfung markieren.

## 7. Tabellen, Bilder und Diagramme

-   Tabellen, Diagramme, anatomische Abbildungen, Beschriftungen und
    Legenden erkennen.
-   Darstellung und Zusammenhang möglichst erhalten.
-   Doppeltippen auf ein Bild startet KI-Analyse.
-   Erklärung erscheint neben dem Originalbild.
-   Bildverbesserung wird nur nach „KI-Verbesserung übernehmen"
    angewendet.
-   Original bleibt erhalten.

## 8. Seitenreihenfolge und Duplikate

-   Reihenfolge anhand Seitenzahlen, Überschriften, Kapiteln,
    Textzusammenhang, Tabellen und Bildern vorschlagen.
-   Ursprüngliche Scan-Reihenfolge als Wiederherstellungsoption
    behalten.
-   Doppelte Seiten innerhalb des aktuellen Scanvorgangs erkennen und
    vor Speichern warnen.
-   Keine automatische Erkennung doppelter Inhalte über bereits
    vorhandene Dokumente hinweg.

## 9. Dokumentdetails und Zusatzfunktionen

-   Automatische Dokumentnamen anhand erkannter Inhalte.
-   Datum und Uhrzeit in Dokumentdetails.
-   Klickbares Inhaltsverzeichnis mit Kapiteln, Unterkapiteln und
    Seitenangaben, sofern zuverlässig erkennbar.
-   QR-Codes erkennen und Inhalt anzeigen.
-   QR-Links können nach Nutzeraktion geöffnet werden.
-   QR-Code-Inhalt nicht im Dokument speichern.
-   PDF- oder Bildexport.
-   Mehrseitige Dokumente zusammenführen.

## 10. Speichern und Verbindung zur Haupt-App

-   Nach dem Speichern lokale Kopie behalten.
-   Offline-Scannen und lokale Speicherung.
-   Synchronisierung mit der Haupt-App, sobald nach der endgültigen
    Online-/Offline-Regel zulässig.
-   Android-Benachrichtigung mit Vorschau, Dokumentname, erkanntem Fach
    und Scanstatus.
-   Aktion „In \$koolZZ HS öffnen" soll das gespeicherte Dokument in der
    Haupt-App öffnen.
-   Die Scanner-App selbst bleibt geöffnet.
-   Benachrichtigung bleibt im Android-Benachrichtigungszentrum, bis sie
    entfernt wird.

## 11. Ausdrücklich ausgeschlossen

-   Kein manuell auszuwählender Dokumentmodus.
-   Kein automatisches Aufteilen eines Scans in mehrere Dokumente.
-   Keine automatische Verknüpfung neuer Scans mit bestehenden
    Dokumenten.
-   Kein eigenes Scanner-Glossar; Glossar liegt im CE-Bereich der
    Haupt-App.
-   Kein Zusammenführen bereits gespeicherter Scans zu PDFs innerhalb
    der Scanner-App; diese Aufgabe gehört in den Docs-Bereich der
    Haupt-App.
-   Kein Papierkorb.
-   Scanner startet nicht automatisch mit dem Schulmodus des Tablets.

## 12. Sicherheit und Datenschutz

-   Kamera- und Dateiberechtigungen nur bei Bedarf und transparent
    anfordern.
-   Lokale Scan-Dateien geschützt speichern.
-   Originale unverändert erhalten.
-   Vor externen KI-Übertragungen sensible persönliche Daten möglichst
    entfernen und den Dienst gemäß Datenschutzregeln behandeln.
-   Datenschutzmodus der Haupt-App muss externe KI-Verarbeitung
    blockieren.
-   Keine unnötigen Nutzungsanalysen.

## 13. Offene und technisch zu prüfende Punkte

-   Zuverlässigkeit von Handschrifterkennung für unterschiedliche
    Handschriften.
-   Geräteanforderungen und Kamera-Kompatibilität.
-   Umfang der QR-Code-Verarbeitung.
-   Genauigkeit der automatischen CE-Zuordnung.
-   Verhalten bei sehr großen oder beschädigten Scans.
-   Online-only-Änderungsregel gegenüber gewünschtem Offline-Speichern.
-   Sicherer Android-App-Link zur Haupt-App und Berechtigungsmodell.
-   Supabase-Uploadkosten und Größenlimits.
