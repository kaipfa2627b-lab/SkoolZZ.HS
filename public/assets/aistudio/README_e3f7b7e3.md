# \$koolZZ HS -- Haupt-App (Tablet und Smartphone)

**Stand:** 07.12.2026\
**Status:** Implementiert (`app`, Paket `com.aistudio.applet.sedvzb`; Supabase statt Firebase; Tablet-Kioskmodus integriert)\
**Primärgerät:** Tablet\
**Zielgeräte:** Android-Tablet und Android-Smartphone

> **Aktueller Umsetzungsstand:** Alle Module über **Supabase** (`SupabaseAuthClient`, `SupabaseSyncClient`, Edge AI `skoolzz-ai` inkl. PII-Bereinigung & Beispielmodus-Fallback) verbunden — Firebase ist vollständig entfernt. Startet mit **0 CEs / 0 Arbeitsblättern** (nur leeres Fachbuch S. 0–688); erst beim Anlegen eigener Mappen teilt sich das jeweilige Kapitel im Buch zu.

## 1. Zweck

Die Haupt-App ist die zentrale Arbeits- und Lernumgebung. Sie verwaltet
Unterricht, Fachbuch, curriculare Einheiten (CE), PDFs, Arbeitsblätter,
Notizen, Hausaufgaben, Präsentationen und KI-Funktionen.

Die Haupt-App ist auf Tablet und Smartphone verfügbar. Das Tablet ist
das primäre Gerät; das Smartphone erhält eine kompaktere, responsive
Oberfläche.

## 2. Technik

-   Kotlin
-   Android Studio
-   Jetpack Compose
-   Material 3
-   Room für lokale Daten
-   Supabase für Authentifizierung, Datenbank, Cloud-Dateien und
    Synchronisierung
-   Gemeinsame Bibliotheken für Design, Daten, Sicherheit und
    Synchronisierung
-   KI-Zugriffe über abgesicherten Backend-Dienst; keine API-Schlüssel
    im App-Code

Firebase ist als bevorzugte Grundlage verworfen.

## 3. Design und Bedienung

-   Anthrazit/Schwarz, Türkis als Hauptakzent, Violett/Pink dezent.
-   Transparente, stark abgerundete Kacheln mit türkisfarbenen Konturen.
-   Hintergrundgrafik mit bunten Rauchwolken; bei Bedarf abdunkeln.
-   Mehrere Designs und manuell wählbarer Hell-/Dunkelmodus.
-   Feste Schriftart, automatische Schriftgrößen- und
    Zeilenabstandsanpassung.
-   Manuelle Farb-/Kontrasteinstellungen und TalkBack-Unterstützung.
-   Touch, Tastatur, Maus, Android-Zurück-Geste.
-   Dezente Animationen.

## 4. Dashboard

Das Dashboard soll vollständig auf eine Bildschirmseite passen und sich
an die Bildschirmgröße anpassen.

### Uhr und Datum

-   Große digitale Uhr, keine Sekunden.
-   Wochentag, Tag und Monat, kein Jahr.

### Stundenplan-Kachel

-   Aktuelles Fach und Raum.
-   Unterrichtsbeginn und -ende.
-   Fortschrittsanzeige.
-   Nächstes Fach und Lehrkraft.
-   Bei normalem Stundenwechsel nur Kachel aktualisieren, kein Popup.

### Hausaufgaben-Kachel

-   Alle offenen Aufgaben, nach Abgabefrist sortiert.
-   Überfällige Aufgaben rot.
-   Status, Frist und direkter Zugriff.
-   Erledigte Aufgaben aus der Kachel entfernen, aber im Fach/CE-Bereich
    speichern.
-   KI darf nur bei eindeutigem Abschluss automatisch erledigen; bei
    Unsicherheit offen lassen.
-   Überfällige Erinnerung einmal täglich.
-   Kein manueller „Erledigt"-Button in der Kachel.

### Weitere Inhalte

-   Letzte drei geöffneten Lernmaterialien.
-   Sechs feste Schnellzugriffe mit Symbol und Text.
-   Keine große Akku-Kachel.
-   Keine Google-Kalender-Termine auf dem Dashboard.

### Bearbeitungsmodus

-   „Dashboard bearbeiten" aktiviert Verschieben und Größenänderung.
-   Sinnvolle Mindest- und Höchstgrößen.
-   Automatisches Speichern.
-   „Fertig" beendet Bearbeitung.
-   „Standardlayout wiederherstellen" mit Bestätigung; nur Layout
    zurücksetzen.
-   Keine mehreren Dashboard-Profile und keine automatische Umordnung
    nach Stundenplan.

**Offener Rekonstruktionspunkt:** Frühere Entscheidung zum
Ein-/Ausschalten einzelner Widgets ist dokumentiert. Ob diese zusätzlich
zum späteren Bearbeitungsmodus gilt, muss geklärt werden.

## 5. Navigation und Statusleiste

### Menü

-   Öffnen über Menü-Symbol; Drawer von links, ungefähr ein Drittel der
    Breite.
-   Keine feste Navigationsleiste und kein Randwisch.
-   Dunkles Design, farbige Symbole, aktive Auswahl türkis.
-   Kopf: Logo und Datum.
-   Fuß: Einstellungen, Sync-Status, Geräteübersicht.
-   Kein Benutzername, Profilbild oder Suchfeld.
-   Schließen über X, außerhalb tippen oder Bereich auswählen.
-   Zuletzt geöffneter Bereich bleibt hervorgehoben.

### Statusleiste

-   Dashboard: sichtbar.
-   Andere Bereiche: zunächst verborgen; durch kurzes Wischen von oben
    ausklappbar, nach einigen Sekunden automatisch einklappen.
-   Android-Systemgesten respektieren.
-   Uhrzeit/Datum, WLAN, Sync-Status, Offline-Status, laufende
    Synchronisierung, Akku-Prozent und Ladezustand.
-   Ausgeklappt zusätzlich Sync-Warteschlange und Verbindungsdetails.
-   Keine Benachrichtigungsübersicht.

## 6. Fachbuch Pflegefachassistent

Eigenständiger Buchbereich (`FachbuchPovBookModal`, S. 0–688 + PDF-Import, Lesezeichen, Suche, Leseposition, Offline-Verfügbarkeit). **Zero-CE-Prinzip:** Startet komplett ohne vorab zugeteilte CE-Kapitel (`CE 01`, `CE 02`…); Kapitel erscheinen erst nach Erstellung eigener Mappen im CE-Lernordner.

## 7. CE-Lernordner & automatische Fachbuch-Zuteilung

CE sind curriculare Einheiten und keine gewöhnlichen Fächer.

-   Eine aktive Klasse gleichzeitig: PFA 26.27b.
-   Eigene Fächer/Mappen über **„Fach / Mappe erstellen“** anlegen (Fach, CE, optional Kapitel, Buchseite ab/bis, Notiz) — Klick auf **„Erstellen“** teilt das Kapitel direkt im Fachbuch zu (`CeFolderEntity`).
-   Zunächst 0 vorbefüllte CEs oder Arbeitsblätter auf dem Tablet.
-   Erkennung von Dokumenten zum gleichen Unterrichtsthema.
-   Sortierung nach Datum und Unterrichtsstunde.
-   Lernpakete aus mehreren Dokumenten.
-   Gemeinsame KI-Zusammenfassungen.
-   Favoriten und automatische Metadaten.
-   Interaktives Schritt-für-Schritt-Tutorial; ein Schritt pro Funktion,
    „Erledigt" führt weiter, Fortschritt wird gespeichert.
-   Glossar mit einfachen Erklärungen und Pflegepraxisbeispielen.
-   Detaillierte Erklärung per Doppelklick.
-   Keine alphabetische Standardsortierung als festgelegte Glossarlogik.

## 8. PDF, Docs, Collegeblock und Arbeitsblätter

-   PDFs bleiben eigener Bereich.
-   PDFs einfügen und einzelne Seiten speichern.
-   Gescannte Inhalte mit Docs bearbeiten.
-   Originale bleiben erhalten.
-   Arbeitsblätter scannen oder manuell erstellen.
-   Original und digitale Lösung nebeneinander.
-   Transparente, verschiebbare Mini-Fenster für Dokumente und
    Buchseiten.
-   Automatisches Speichern auch unvollständiger Texte.
-   Absturz-Wiederherstellung.

## 9. Zentrale Suche

-   Nur auf dem Dashboard; beim Scrollen dort fixiert.
-   Öffnet Vollbild-Suchfenster.
-   Durchsucht PDF, Fachbuch, CE, Arbeitsblätter, Collegeblock, Bilder,
    Diagramme, Tabellen, Handschrift und archivierte/versteckte
    Materialien.
-   Keine Suche in Uhr-Spickern oder gespeicherten
    PowerPoint-Präsentationen.
-   Keine Spracheingabe, keine Synonymerweiterung und keine Suchfelder
    auf Unterseiten.
-   KI findet relevante Inhalte, schreibt aber keine neue Antwort.
-   Ergebnisse mit Vorschau, Seite/Kapitel, Fundtext und Sprung zur
    Fundstelle.
-   Fundtext zehn Sekunden markieren.
-   Rechtschreibkorrektur im Hintergrund, Originaleingabe bleibt
    sichtbar.
-   Letzte drei Suchanfragen, neueste zuerst.
-   Offline-Suche für lokal indexierte Materialien.

## 10. Stundenplan und Schulmodus

### Stundenplan

-   Manuell einrichten oder per Foto/Scan importieren.
-   KI erkennt Stundenplan und trägt ihn ein.
-   Keine separaten Stundenplanmodelle je Wochentag.
-   Keine Ferienverwaltung.
-   KI passt ausgefallene Stunden automatisch an.
-   Keine Google-Kalender-Synchronisierung des Stundenplans.
-   Raumänderungen manuell und automatisch.
-   Offline-Verfügbarkeit.
-   Kein separater Stundenplan-Bearbeitungsmodus.
-   Vertretungen manuell eintragen.

### Schulmodus & Tablet-Kiosk (`com.example.kiosk`, siehe `docs/kiosk-mode/README.md`)

-   „Schulanfang" (erfordert konfigurierte 4-stellige App-PIN) setzt `TabletOperatingMode.SCHULMODUS_AKTIV`; „Schulende" (2 Schritte + PIN oder Biometrie) bzw. „Notausgang (direkt per PIN)“ beenden ihn kontrolliert.
-   Querformat & `FullscreenManager` (`WindowInsetsControllerCompat` blendet Systemleisten aus).
-   Freigegebene Apps/Bereiche (Fachbuch, CE-Ordner, Collegeblock).
-   `BootReceiver` (`BOOT_COMPLETED`, `LOCKED_BOOT_COMPLETED`) + `AppRecoveryManager` mit 60s-/2-Versuche-Loop-Schutz in `TabletStateManager`.
-   `PinAuthenticationManager` speichert die 4-stellige PIN ausschließlich als salted SHA-256-Hash; 60s Wartezeit + Super-PUK nach 5 Fehlversuchen; Biometrie optional; Sperre bei Bildschirm-Aus und 10 Min Inaktivität (während Pause ausgesetzt).
-   `DeviceOwnerManager` + `SkoolzzDeviceAdminReceiver`: Bei Device-Owner-Provisionierung via ADB/MDM ist echter `startLockTask()` aktiv; auf unprovisionierten Privatgeräten greift immersives Vollbild ohne Entzug von Notfall-/Abschaltfunktionen.


## 11. Unterricht und Pausen

-   Zehn Minuten vor geplanter Pause wird „Pause starten" sichtbar;
    startet nicht automatisch.
-   Fünf Minuten vor Unterrichtsende bleibt die Entscheidungsabfrage
    stehen: „Pause jetzt beginnen" oder „Nein, weiter Unterricht".
-   Timer mit Minuten/Sekunden, Fortschritt und harmloser
    Comic-Kaugummi-Zigaretten-Animation mit bunten Rauchwolken.
-   „Pause beenden" startet nächste Stunde und passt restlichen
    Tagesplan an.
-   Dezenter Ton und visuelle Anzeige bei Ablauf; Smartwatch vibriert.
-   Timer läuft bei Bereichswechsel, App-Wechsel und ausgeschaltetem
    Bildschirm anhand tatsächlichem Startzeitpunkt weiter.
-   Smartwatch kann offline weiterzählen; nach Tablet-Neustart
    Timerzustand mit Uhr abgleichen.
-   „Unterricht beginnt jetzt" passt nur den restlichen Tag an; Folgetag
    bleibt regulär.

## 12. Hausaufgaben und Google Kalender

-   Google Kalender für Hausaufgaben und Termine; bidirektionale
    Synchronisierung ist in der Rekonstruktion dokumentiert.
-   Stundenplan ausdrücklich nicht mit Google Kalender synchronisieren.
-   Aufgaben und Fristen an Smartphone/Smartwatch übertragen.
-   Erledigung in der Haupt-App synchronisieren.
-   Überfällige Aufgaben bleiben sichtbar bis erledigt.

## 13. KI und Präsentationen

-   Zentrale KI mit Modulen für Lernen, Suche, Dokumente, Scanner und
    Präsentationen.
-   KI prüft Ergebnisse, kennzeichnet Unsicherheit und zeigt Quellen,
    wenn verfügbar.
-   Widersprüche sichtbar machen.
-   Keine nächtlichen KI-Hintergrundaufgaben.
-   PowerPoint aus vorhandenen Schulmaterialien, editierbare Folien,
    Quellen direkt auf Folien.
-   Gruppenpräsentationen mit möglichst gleichmäßiger Verteilung,
    individuellen Farben/Namen, persönlichen Sprechertexten und
    unverändertem gemeinsamen Original.
-   PDF-Export nur auf Wunsch.
-   WhatsApp- und Gmail-Funktionen nur über unterstützte Freigabewege.

## 14. Konto, Datenschutz und Sicherheit

-   Anmeldung per E-Mail.
-   Vierstellige App-PIN; nach Fehlversuch eine Minute Wartezeit; nach
    fünf Fehlversuchen Super-PUK per bestätigter E-Mail.
-   Einmalcode zehn Minuten gültig; neue PIN danach.
-   Reauthentifizierung nach 30 Tagen; Abmeldung nach 90 Tagen
    Inaktivität.
-   Datenschutzmodus blockiert externe KI.
-   Sensible persönliche Daten vor externer KI-Übertragung möglichst
    entfernen.
-   Erster Einsatz eines externen Dienstes: Dienstname und Zweck
    anzeigen.
-   KI-Anfragen bis zur manuellen Löschung speichern.
-   Keine Nutzungsanalyse.
-   Ende-zu-Ende-Verschlüsselung und gerätebezogene Schlüssel sind
    Ziele, konkrete Umsetzung noch zu prüfen.

## 15. Offene Punkte

-   Widget-Schalter zusätzlich zum Dashboard-Editor?
-   PDF-Importquellen.
-   Offline-Lesen vs. Offline-Bearbeiten nach
    Online-only-Änderungsentscheidung.
-   Mindest-Androidversion und Geräteanforderungen.
-   Kiosk-Modus und Geräteverwaltung.
-   KI-Anbieter, lokale Modelle und Kostenlimit.
-   Google-Kalender-Berechtigungen und Konfliktregeln.
-   Verschlüsselungs- und Schlüsselwiederherstellungsarchitektur.
-   Projektablage und Versionsverwaltung.
