# \$koolZZ HS -- Master-README

**Dokumenttyp:** Zentrale Projekt- und Produktdokumentation\
**Stand:** 07.12.2026\
**Projektstatus:** Implementiert (Multi-Modul Android / Kotlin / Jetpack Compose; Supabase statt Firebase); Audit & Kioskmodus ergänzt\
**Geltungsbereich:** Haupt-App (`com.aistudio.applet.sedvzb`), Scanner-App (`com.aistudio.skoolzzhs.scanner.mpqvxz`), Smartwatch-App (`com.aistudio.skoolzzhs.watch.mpqvxz`), geräteübergreifende Synchronisierung & Tablet-Kioskmodus

------------------------------------------------------------------------

## 1. Zweck und Vision

\$koolZZ HS ist eine zusammenhängende digitale Schul- und Lernplattform.
Sie soll Unterricht, Lernmaterialien, Dokumente, Hausaufgaben,
Präsentationen, KI-Unterstützung und mehrere Geräte in einem System
verbinden.

Die Plattform besteht aus vier eng zusammengehörenden Dokumentations-
und Funktionsbereichen:

1.  **Haupt-App:** Tablet und Smartphone; das Tablet ist das primäre
    Arbeitsgerät.
2.  **Scanner-App:** eigenständige Android-App für das Smartphone.
3.  **Smartwatch-App:** eigenständige Wear-OS-App.
4.  **Geräte-Synchronisierung:** gemeinsame Identität, Kopplung,
    Datenübertragung, Konfliktbehandlung und Wiederherstellung.

Es sind höchstens vier verbundene App-Endpunkte vorgesehen: Haupt-App
auf dem Tablet, Haupt-App auf dem Smartphone, Scanner-App auf dem
Smartphone und Smartwatch-App.

## 2. Statuskennzeichnungen

Alle Anforderungen müssen in der weiteren Planung und Entwicklung
eindeutig gekennzeichnet werden:

-   **Bestätigt:** Entscheidung ist dokumentiert.
-   **Teilweise rekonstruierbar:** Thema und wesentliche Entscheidung
    sind bekannt, die ursprüngliche Frage oder einzelne Details fehlen.
-   **Offen:** Nutzerentscheidung fehlt.
-   **Technisch zu prüfen:** Wunsch ist dokumentiert, aber Android-,
    Wear-OS-, Supabase- oder API-Grenzen müssen geprüft werden.
-   **Vorgeschlagen:** mögliche Lösung, noch keine Nutzerentscheidung.

Eine Rekonstruktion früherer Gespräche ist kein wortgetreues Protokoll.
Fehlende Fragen und Antworten dürfen nicht erfunden werden.

## 3. Verbindlicher Planungs- und Entscheidungsprozess

-   Bereits getroffene Entscheidungen nicht erneut abfragen.
-   Zusammengehörige offene Punkte sinnvoll bündeln.
-   Grundfunktionen, sinnvolle Erweiterungen und mögliche
    Premium-Ausbaustufen unterscheiden.
-   KI, Automatisierung, Datenschutz, Sicherheit, Synchronisierung,
    technische Machbarkeit, Kosten, Leistung und Zukunftssicherheit
    mitprüfen.
-   Nutzerantworten dokumentieren; Vorschläge bleiben als Vorschläge
    gekennzeichnet.
-   Widersprüche nicht stillschweigend überschreiben, sondern sichtbar
    dokumentieren und gezielt klären.
-   Funktionen niemals als implementiert oder getestet bezeichnen,
    solange dies nicht tatsächlich geschehen ist.
-   Die Master-README ist die zentrale Produktquelle. Jede spätere
    Version erhält zusätzlich eine Dokumentation unter `docs/updates/`.
-   Bei Programmierarbeiten vollständigen Code für jede betroffene Datei
    liefern, keine isolierten Codefragmente. Anleitungen auf Deutsch,
    einfach und Schritt für Schritt.
-   Als Ziel möglichst vollständiges Projekt-ZIP je Aktualisierung
    bereitstellen. Dafür ist eine dauerhafte Projektablage und
    Versionsverwaltung einzurichten.

## 4. Produkt- und Funktionsumfang

### 4.1 Die drei Apps

  -----------------------------------------------------------------------
  App                     Zielgerät               Hauptaufgabe
  ----------------------- ----------------------- -----------------------
  \$koolZZ HS Haupt-App   Tablet und Smartphone   Schulorganisation,
                                                  Lernmaterialien, CE,
                                                  Fachbuch, Docs,
                                                  Aufgaben, KI

  \$koolZZ HS Scanner     Android-Smartphone      Scannen, OCR,
                                                  Dokumentqualität,
                                                  Sortierung und lokale
                                                  Ablage

  \$koolZZ HS Smartwatch  Wear OS                 Stundenplan, Timer,
                                                  Erinnerungen,
                                                  Uhr-Spicker und
                                                  Aufgabenübersicht
  -----------------------------------------------------------------------

Alle Apps nutzen eine gemeinsame visuelle Identität, aber eine an das
jeweilige Gerät angepasste Navigation.

### 4.2 Schulische Struktur

Die aktive Klasse ist **PFA 26.27b**. Es ist nur eine aktive Schulklasse
gleichzeitig vorgesehen.

**Wichtig:** CE bedeutet *curriculare Einheit* und ist nicht mit einem
gewöhnlichen Schulfach gleichzusetzen.

Die Bereiche sind getrennt zu behandeln:

-   Fachbuch Pflegefachassistent
-   CE-Lernordner
-   PDF-Dokumente
-   Digitaler Collegeblock
-   Arbeitsblätter
-   Docs-/Bearbeitungsbereich
-   Präsentationen und Lernpakete

## 5. Technische Grundlage

**Bestätigte Technologieauswahl:**

-   Kotlin
-   Android Studio
-   Jetpack Compose
-   Material 3
-   Room für lokale Datenhaltung
-   Supabase für Authentifizierung, Datenbank, Cloud-Speicher und
    Synchronisierung
-   CameraX für Kamera- und Scan-Funktionen
-   Google ML Kit für Texterkennung
-   Wear OS für die Smartwatch-App

Firebase wurde vollständig entfernt (weder aktiv noch als KI-Backend eingebunden).

**Umgesetzte Supabase- & Modul-Architektur:**

-   `shared/design`, `shared/data`, `shared/security`, `shared/sync` als gemeinsame Bibliotheken sowie getrennte App-Module (`app`, `apps/scanner-app`, `apps/smartwatch-app`).
-   **Supabase Auth (`SupabaseAuthClient`):** E-Mail/Passwort-Registrierung (`/auth/v1/signup`), Anmeldung (`/auth/v1/token`), Passwortänderung (`/auth/v1/user`).
-   **Supabase Sync (`SupabaseSyncClient` & `SkoolzzSyncWorker`):** Push/Pull über `/rest/v1/skoolzz_sync_records` (inkl. RLS, `payload`-Feld mit Fallback und Konfliktbehandlung via `SyncConflictEntity`).
-   **Supabase Edge AI (`SupabaseEdgeAiRepository`):** Ruft `<SUPABASE_URL>/functions/v1/skoolzz-ai` nach PII-Bereinigung auf; ohne konfigurierte Supabase-URL erzeugt `PlaceholderAiRepository` klar markierte `[Beispielantwort • Platzhalter]`-Texte.
-   Keine geheimen Service-Schlüssel in den Android-Apps; Laufzeit-Konfiguration erfolgt im Onboarding bzw. unter Geräte-Sync.

## 6. Designsystem

-   Dunkle anthrazitfarbene und schwarze Grundgestaltung.
-   Türkis als Hauptakzent, zurückhaltendes Violett und Pink als
    Nebenakzente.
-   Neon-türkise Konturen und dezente Leuchteffekte.
-   Abgerundete, teilweise transparente Oberflächen.
-   Buntes Rauchwolken-Hintergrundbild; automatische Abdunklung, wenn
    die Lesbarkeit es erfordert.
-   Einheitliche Typografie und Symbolsprache.
-   Mehrere auswählbare Designs einschließlich Türkis-Neon.
-   Manuell wählbarer Hell- und Dunkelmodus.
-   Feste Schriftart; automatische Anpassung von Schriftgröße und
    Zeilenabstand.
-   Manuell einstellbare Farben und Kontraste.
-   Vollständige TalkBack-Unterstützung.
-   Bedienung per Touch sowie Unterstützung für Tastatur und Maus.
-   Dezente Animationen; kein globaler Schalter zum vollständigen
    Abschalten aller Animationen.

Nicht vorgesehen: allgemeine Vorlesefunktion für die gesamte App und
eine separate Einstellung für besonders große Bedienelemente.

## 7. Haupt-App -- Funktionsübersicht

### 7.1 Dashboard

-   Dashboard ohne Scrollen vollständig nutzbar; Kachelanordnung passt
    sich der Bildschirmgröße an.
-   Große digitale Uhr ohne Sekunden.
-   Datum mit Wochentag, Tag und Monat, ohne Jahreszahl.
-   Stundenplan-Kachel: aktuelles Fach, Raum, Beginn, Ende, Fortschritt,
    nächstes Fach und Lehrkraft.
-   Hausaufgaben-Kachel mit allen offenen Aufgaben, nach Frist sortiert;
    überfällige Aufgaben rot.
-   Erledigte Aufgaben verschwinden aus der Dashboard-Kachel, bleiben im
    jeweiligen Bereich gespeichert.
-   KI darf Aufgaben nur bei eindeutigem Abschluss automatisch als
    erledigt markieren; bei Unsicherheit bleibt die Aufgabe offen.
-   Letzte drei geöffneten Lernmaterialien.
-   Genau sechs feste Schnellzugriffe mit Symbol und Text; keine
    Nutzeranpassung und keine KI-Vorschläge.
-   Keine große Akku-Kachel.
-   Google-Kalender-Termine werden nicht auf dem Dashboard angezeigt.
-   Hintergrundbild mit automatischer Abdunklung bei Bedarf.

### 7.2 Dashboard-Bearbeitung

-   Eigener Modus „Dashboard bearbeiten".
-   Kacheln verschieben und innerhalb sinnvoller Grenzen
    vergrößern/verkleinern.
-   Änderungen automatisch speichern.
-   „Fertig" beendet den Modus.
-   „Standardlayout wiederherstellen" mit Bestätigung; nur
    Dashboard-Anordnung wird zurückgesetzt.
-   Keine mehreren Dashboard-Profile.
-   Keine automatische Umordnung nach Stundenplan.

**Rekonstruktionshinweis:** In einer frühen Fragerunde wurde das Ein-
und Ausschalten einzelner Widgets gewählt. Später wurde der
Bearbeitungsmodus mit Verschieben und Größenänderung festgelegt. Ob
beide Funktionen gemeinsam gelten sollen, ist noch gezielt zu klären;
sie dürfen nicht als identisch behandelt werden.

### 7.3 Navigation und Menü

-   Menüöffnung über Menü-Symbol.
-   Linker Drawer, ungefähr ein Drittel der Bildschirmbreite, fährt von
    links herein.
-   Keine feste linke Navigationsleiste und kein Öffnen per Randwisch.
-   Dunkler Hintergrund, farbige Symbole, aktive Auswahl türkis.
-   Kopfbereich mit Logo und Datum.
-   Unterer Bereich mit Einstellungen, Synchronisierungsstatus und
    Geräteübersicht.
-   Kein Suchfeld, kein Profilbild und kein Benutzername im Menü.
-   Schließen über X, Tippen außerhalb oder Auswahl eines Bereichs.
-   Zuletzt geöffneter Bereich bleibt markiert.
-   Bereichswechsel mit horizontaler Übergangsanimation.

### 7.4 Statusleiste

-   Auf Dashboard sichtbar; in anderen Bereichen zunächst verborgen.
-   In anderen Bereichen durch kurzes Wischen von oben ausklappbar und
    nach einigen Sekunden ohne Berührung automatisch einklappbar.
-   Android-Systemgesten und Benachrichtigungsleiste respektieren.
-   Anzeige: Uhrzeit/Datum, WLAN, Supabase-Synchronisierung,
    Offline-Status, laufende Synchronisierung, Akku-Prozent und
    Ladezustand.
-   Ausgeklappt zusätzlich Synchronisierungswarteschlange und
    Verbindungsdetails.
-   Keine zusätzliche Benachrichtigungsübersicht.

### 7.5 Fachbuch Pflegefachassistent (Zero-CE Ausgangszustand)

Eigenständiger digitaler 2D-POV-Buchbereich (`FachbuchPovBookModal`, S. 0 Cover bis S. 688 oder importierte PDF) mit Seitenübersicht, Lesezeichen, direktem Seitenaufruf, Buchsuche, gespeicherter Leseposition und Offline-Verfügbarkeit. **Wichtig:** Im Ausgangszustand enthält das Buch **keine vorbefüllten CE-Kapitel (`CE 01`, `CE 02`…)**, keine Arbeitsblätter und keine vorgefertigten Ordner — ausschließlich das leere Fachbuch befindet sich auf dem Tablet.

### 7.6 CE-Lernordner & automatische Fachbuch-Zuteilung

-   CE-Struktur getrennt von gewöhnlichen Fächern.
-   Nutzer erstellt selbst über **„Fach / Mappe erstellen“** eine Mappe (`CeFolderEntity`) mit Fachname, CE-Bezeichnung, optionalem Kapitelnamen, Buchbereich (`Buchseite ab/bis`) und Mappen-Notizen. Nach Klick auf **„Erstellen“** wird genau dieses einzelne Kapitel automatisch im Inhaltsverzeichnis und auf den gewählten Buchseiten des Fachbuchs zugeteilt.
-   Vor der ersten eigenen Mappen-Erstellung sind auch im Scanner, Collegeblock und Ordner-Bereich keine CE-Filter vorab belegt.
-   Sortierung nach Datum und Unterrichtsstunde; manuelle Favoriten & Lernpakete inkl. KI-Zusammenfassung.
-   Mehrere Dokumente zu Lernpaketen zusammenfassen.
-   Gemeinsame KI-Zusammenfassungen erstellen.
-   Favoriten und automatische Metadaten.
-   Interaktives Schritt-für-Schritt-Tutorial: genau eine Funktion pro
    Schritt; „Erledigt" führt zum nächsten Schritt; Fortschritt
    speichern und fortsetzen.
-   Glossar mit einfachen Erklärungen und Beispielen aus der
    Pflegepraxis.
-   Detaillierte fachliche Erklärung per Doppelklick.
-   Keine alphabetische Standardsortierung als festgelegte Glossarlogik.
-   Scanner-App besitzt kein eigenes Glossar.

### 7.7 PDFs, Docs, Collegeblock und Arbeitsblätter

-   PDF-Dokumente bleiben eigener Bereich.
-   PDFs einfügen/importieren; genaue Importquellen noch offen.
-   Jede PDF-Seite soll einzeln gespeichert werden können.
-   Gescannte Inhalte können mit Docs bearbeitet werden.
-   Originale bleiben erhalten.
-   Arbeitsblätter können gescannt oder manuell erstellt werden.
-   Original-Arbeitsblatt und digitale Lösung nebeneinander.
-   Dokumente und Schulbuchseiten können als verschiebbare, transparente
    Mini-Fenster erscheinen.
-   Automatisches Speichern einschließlich unvollständiger Texte und
    Eingaben mitten im Satz.
-   Wiederherstellung nach Absturz.

### 7.8 Zentrale Suche

-   Suchleiste ausschließlich auf dem Dashboard; beim Scrollen dort oben
    fixiert.
-   Antippen öffnet ein Vollbild-Suchfenster.
-   Keine Suche auf Unterseiten, kein zusätzliches Lupensymbol und keine
    Spracheingabe.
-   Durchsucht PDFs, Fachbuch, CE-Lernordner, Arbeitsblätter,
    Collegeblock, Bilder, Diagramme, Tabellen, Handschrift und
    archivierte/versteckte Lernmaterialien.
-   Durchsucht keine Uhr-Spicker und keine gespeicherten
    PowerPoint-Präsentationen.
-   KI findet passende Inhalte, verfasst aber keine neue Antwort auf die
    Suchfrage.
-   Ergebnisse zeigen Vorschau, Seite/Kapitel, Fundtext und Sprung zur
    Fundstelle.
-   Fundstelle zehn Sekunden markieren, Markierung nicht dauerhaft
    speichern.
-   Rechtschreibfehler im Hintergrund korrigieren, Originaleingabe
    sichtbar lassen.
-   Keine automatische Synonymerweiterung.
-   Letzte drei Suchanfragen, neueste zuerst; ältere werden verdrängt.
-   Offline-Suche für lokal vorhandene und indexierte Inhalte.
-   Neue/geänderte Inhalte im Hintergrund indexieren, ohne Unterricht,
    Kamera oder Präsentation zu stören.

### 7.9 Stundenplan und Unterricht

Rekonstruierte Antworten 71--80:

  Nr.   Entscheidung
  ----- --------------------------------------------------------------
  71    Stundenplan manuell einrichten und per Foto/Scan importieren
  72    KI erkennt den Stundenplan und trägt ihn ein
  73    Keine separaten Stundenplanmodelle je Wochentag
  74    Keine gesonderte Ferien-/schulfreie-Tage-Verwaltung
  75    KI passt ausgefallene Stunden automatisch an
  76    Keine Google-Kalender-Synchronisierung des Stundenplans
  77    Raumänderungen manuell und automatisch
  78    Stundenplan auf Tablet vollständig offline verfügbar
  79    Stundenplan auf Smartwatch offline verfügbar
  80    Kein separater Stundenplan-Bearbeitungsmodus

Weitere Regeln: Vertretungsstunden manuell eintragen; normale
Stundenwechsel aktualisieren nur die Stundenplan-Kachel; „Unterricht
beginnt jetzt" passt den restlichen Tagesplan an, am Folgetag gilt
wieder der reguläre Plan.

### 7.10 Schulmodus, Tablet-Dauerbetrieb & Kioskmodus (komplett integriert aus `docs/kiosk-mode/README.md`)

-   **Steuerung & Betriebsmodi (`TabletOperatingMode`):** „Schulanfang“ setzt nach konfigurierter App-PIN den Zustand `SCHULMODUS_AKTIV`; „Schulende“ (2 Schritte + PIN oder Biometrie) sowie „Notausgang (direkt per PIN)“ wechseln zu `SCHULENDE_AUTORISIERT`.
-   **Automatischer App-Start & Absturz-Wiederherstellung:** `BootReceiver` (`BOOT_COMPLETED`, `LOCKED_BOOT_COMPLETED`) startet die App nach Einschalten/Neustart neu, falls `SCHULMODUS_AKTIV` aktiv war; `AppRecoveryManager` fängt Abstürze kontrolliert ab. Ein Loop-Schutz in `TabletStateManager` (max. 2 automatische Neustarts in 60s) verhindert Endlosschleifen.
-   **Device Owner, Lock Task Mode & Vollbild (`DeviceOwnerManager`, `SkoolzzDeviceAdminReceiver`, `FullscreenManager`):** `MainActivity` (`android:lockTaskMode="if_whitelisted"`) nutzt Querformat, blendet Status-/Navigationsleisten über `WindowInsetsControllerCompat` aus und ruft bei gesetztem Device-Owner-Status `startLockTask()` + `setStatusBarDisabled(true)` auf. Systemkritische Notfallfunktionen & Geräteabschaltung bleiben erhalten.
-   **Sicherheit & PIN-Schutz (`PinAuthenticationManager`, `SecureExitManager`):** 4-stellige PIN wird ausschließlich als salted SHA-256-Hash (`appPinHash`) gespeichert; Fehlversuche lösen 60s Cooldown und nach 5 Fehlversuchen die 6-stellige Super-PUK-Wiederherstellung (10 Min gültig) aus. Sperre bei Bildschirm-Aus und 10 Min Inaktivität (außerhalb laufender Pause).
-   **Systemgrenze ohne MDM/ADB:** Private Tablets ohne einmalige Device-Owner-Provisionierung (`adb shell dpm set-device-owner com.aistudio.applet.sedvzb/com.example.kiosk.SkoolzzDeviceAdminReceiver`) nutzen immersives Vollbild + App-interne Back-Sperre; `DeviceConfigurationManager` zeigt diesen Status transparent in der Schulmodus-Ansicht.

## 8. Scanner-App

Die Scanner-App ist eine eigenständige Smartphone-App. Sie scannt
offline, speichert lokal und bleibt nach dem Speichern geöffnet.

Kernumfang:

-   Kamera-Scan, Dokumenterkennung, Kantenerkennung und
    Perspektivkorrektur.
-   Mehrseitiges Scannen, Seiten sortieren, löschen und einzeln erneut
    scannen.
-   PDF- oder Bildexport.
-   OCR und Handschrifterkennung, soweit zuverlässig.
-   Erkennung von Dokumenttyp, Fach, Thema, Überschrift und passender
    CE.
-   Bei unsicherer Zuordnung nachfragen.
-   Qualitätsprüfung auf Unschärfe, Licht, Schatten, abgeschnittene oder
    fehlende Bereiche.
-   Schlechte/unvollständige Seiten nicht stillschweigend als gut
    speichern; nur betroffene Seiten erneut scannen.
-   Originalscan bleibt unverändert; OCR-Korrekturen separat speichern.
-   Unsichere Wörter markieren; Fachbegriffe nicht eigenmächtig
    verändern.
-   Tabellen, Diagramme, anatomische Abbildungen, Beschriftungen und
    Legenden erhalten.
-   Bildanalyse per Doppeltippen; Erklärung neben Original; Verbesserung
    nur nach „KI-Verbesserung übernehmen".
-   Seitenreihenfolge anhand Seitenzahlen, Überschriften, Kapitel und
    Kontext vorschlagen; Originalreihenfolge wiederherstellbar.
-   Vorschau und Miniaturen; automatische Dokumentnamen; Datum/Uhrzeit
    in Details.
-   Klickbares Inhaltsverzeichnis, sofern Erkennung zuverlässig möglich.
-   QR-Code erkennen und Inhalt anzeigen; Links können geöffnet werden;
    QR-Inhalt nicht im Dokument speichern.
-   Aktuellen Scan auf doppelte Seiten prüfen und vor dem Speichern
    warnen.
-   Nach dem Speichern Android-Benachrichtigung mit Vorschau, Name,
    Fach, Status und Aktion „In \$koolZZ HS öffnen".
-   Keine automatische Rückkehr in die Haupt-App.
-   Lokale Scan-Kopie bleibt nach Synchronisierung erhalten.

Ausgeschlossen: manuelle Dokumentmodus-Auswahl, automatisches Aufteilen
in mehrere Dokumente, automatische Verknüpfung mit bestehenden
Dokumenten, Scanner-Glossar, Zusammenführen bereits gespeicherter Scans
zu PDFs in der Scanner-App, Papierkorb.

## 9. Smartwatch-App

Eigenständige Wear-OS-App mit reduzierter Bedienung und gemeinsamer
Designidentität.

Startansicht:

-   Uhrzeit und Datum.
-   Aktuelles/nächstes Fach, Raum und Unterrichtszeit.
-   Verbleibende Zeit und Fortschritt.
-   Hausaufgaben/Fristen.
-   Direkter Button zum Uhr-Spicker.

Unterricht und Pausen:

-   Vibration zehn Minuten vor Unterrichtsende und kürzere zweite
    Vibration fünf Minuten vorher.
-   Bei Stundenende nächstes Fach, Raum und Zeitpunkt anzeigen.
-   Stundenplan und Pausen lokal zwischenspeichern und offline verfügbar
    halten.
-   Großer Pausen-Countdown.
-   „Pause jetzt beginnen" und „Unterricht beginnt jetzt" passen nur den
    restlichen Tagesplan an.
-   Uhr-Spicker manuell öffnen, offline verfügbar; keine automatische
    fachabhängige Öffnung.
-   Seitliche Wischseite für Hausaufgaben; keine separate Kalender- oder
    Spicker-Wischseite.
-   Überfällige Aufgaben deutlich markieren und bis zur Erledigung
    sichtbar halten.
-   Erledigungen mit Haupt-App synchronisieren.

**Noch offen:** genaue maximale Anzahl der Aufgaben auf der Wischseite
und weitere Detailentscheidungen zur Watch-Navigation.

## 10. KI-System

-   Zentrale KI-Steuerung mit spezialisierten Modulen für Suche,
    Scanner, Lernen, Dokumente, Bilder/Diagramme und Präsentationen.
-   Externe KI nur, wenn lokal verfügbare Verarbeitung nicht ausreicht;
    endgültige Prioritätsregel muss mit den offenen Datenschutzfragen
    abgeglichen werden.
-   Keine API-Schlüssel in App-Code.
-   Sensible persönliche Daten vor externer Übertragung möglichst
    entfernen.
-   Beim ersten Einsatz eines externen Dienstes Dienstname und Zweck
    erklären.
-   Datenschutzmodus blockiert externe KI-Dienste vollständig.
-   KI-Ergebnisse prüfen; Fakten und Annahmen unterscheiden; schulische
    Quellen anzeigen, wenn verfügbar.
-   Widersprüche zwischen Dokumenten sichtbar gegenüberstellen.
-   Fehler vor einer Korrektur anzeigen und Bestätigung einholen.
-   Nutzerkorrekturen nachvollziehbar berücksichtigen, nicht ungeprüft
    als Modelltraining behandeln.
-   Aufgaben priorisieren; große Aufgaben nur bei Bedarf aufteilen;
    Zwischenergebnisse nach jedem Schritt speichern.
-   KI-Aufgaben laufen beim Bereichswechsel weiter.
-   Keine KI-Hintergrundaufgaben über Nacht.
-   Bei Absturz erneut versuchen; nach wiederholtem Fehlschlag melden.
-   Nur laufende Aufgaben in der aktuellen Aufgabenübersicht;
    abgeschlossene KI-Aufgaben nach sieben Tagen aus dem Aufgabenverlauf
    entfernen.
-   Leistung an Gerätelast anpassen; bei wenig RAM warnen; keine
    automatische Drosselung allein wegen hoher Auslastung.

## 11. KI-PowerPoint und Gruppenpräsentationen

-   Präsentationen aus Fachbuch, PDFs, CE-Materialien, Arbeitsblättern,
    Notizen und anderen gespeicherten Lernmaterialien erstellen.
-   Vor Erstellung Teilnehmerzahl, Gesamtdauer und Design erfragen;
    thematisch passendes Design vorschlagen.
-   Folienzahl passend wählen.
-   Inhalte und Sprechzeiten möglichst gleichmäßig aufteilen.
-   Pro Person Name, Farbe, persönliche Präsentationsversion und
    Sprechertext.
-   Gemeinsames Original bleibt unverändert; persönliche Versionen sind
    nicht unabhängig editierbar.
-   Sprechertexte: kurze ausformulierte Texte, geschätzte Sprechzeit,
    Stichpunkte, Übergänge und Folienwechselhinweise.
-   Rechtschreibung, Grammatik, Fachrichtigkeit, Dopplungen,
    Verständlichkeit und Logik prüfen.
-   Bilder/Grafiken/Tabellen aus Schulmaterialien verwenden; Quellen mit
    Dokument- und Seitenangabe direkt auf Folien; keine zusätzliche
    Schlussquellenfolie.
-   Titelblatt mit Thema, Gruppennamen, Klasse und Datum.
-   Natürliche, nicht überladene Animationen.
-   Automatisch im passenden CE-Ordner speichern; Gruppenübersicht und
    Sprechertexte mit speichern.
-   Vorschau vor Export; PDF nur auf ausdrücklichen Wunsch.
-   Einzelne Folien bearbeiten, ohne unbeteiligte Folien und
    Sprechertexte zu verändern.
-   Autosave und Wiederherstellung nach Absturz.
-   Gruppenübersicht mit Person, Folien, Sprechzeit, Reihenfolge und
    Gesamtdauer; PDF-Export und Teilen über Gmail/WhatsApp.
-   WhatsApp nur über tatsächlich unterstützte
    Freigabe-/Teilen-Funktionen; keine unbeschränkte Gruppen- oder
    Kontakt-API voraussetzen.
-   TTS für vorab als abwesend ausgewählte Mitglieder: nur deren
    Abschnitte, unterschiedliche natürliche deutsche Stimmen ohne
    Nachahmung realer Personen, Pause/Fortsetzen, beim Fortsetzen drei
    Sekunden zurück; keine automatische Foliensteuerung, kein
    automatisches Übernehmen bei spontanem Ausfall.

## 12. Benachrichtigungen

-   Alle Benachrichtigungen werden gleich eingestuft; keine getrennten
    Wichtigkeitsstufen.
-   Während des Unterrichts alle Meldungen lautlos anzeigen.
-   Wichtige Meldungen als kleine obere Einblendung.
-   Nur wichtige Meldungen geräteübergreifend synchronisieren.
-   Auf einem Gerät gelesen bedeutet auf allen Geräten gelesen.
-   Wichtige ungelesene Meldungen genau einmal erneut anzeigen.
-   Android-Benachrichtigungszentrum ist für normale Verwaltung
    zuständig.
-   Meldungen bleiben dort bis zum Entfernen.
-   Smartwatch zeigt Symbol und kurze Nachricht, keine vollständige
    Kopie.
-   Sperrbildschirm zeigt kurze Vorschau; sensible Inhalte bleiben bis
    zum Entsperren verborgen.
-   Interner Benachrichtigungsverlauf sieben Tage.
-   Einzelne oder alle Meldungen löschbar; Löschungen synchronisieren,
    soweit sie synchronisierte Meldungen betreffen.

## 13. Datenschutz, Konto und Sicherheit

Datenschutzentscheidungen:

-   Keine Nutzungsanalyse oder unnötige Telemetrie.
-   Nur sensible persönliche Daten vor externer KI-Übertragung
    entfernen, soweit möglich.
-   Vor dem ersten Einsatz eines externen Dienstes Dienstname und Zweck
    erklären.
-   KI-Anfragen bleiben bis zur manuellen Löschung gespeichert.
-   Persönliche Daten vor dem Teilen erkennen und warnen; Teilen nicht
    automatisch blockieren.
-   Persönliche Datenerkennung nur vor externer Weitergabe, keine
    dauerhafte Prüfung aller Dokumente.
-   Datenschutzübersicht über die wichtigsten gespeicherten persönlichen
    Daten.
-   Datenschutzmodus blockiert externe KI.
-   Einzelne Cloud-Dateien dauerhaft löschen wurde abgelehnt; das muss
    mit rechtlichen Löschpflichten und Kontoschließung
    technisch/rechtlich abgeglichen werden.
-   Datenexport wurde in einer späteren Rekonstruktion als ohne
    zusätzliche Sicherheitsbestätigung beschrieben; genaue Exportgrenzen
    sind zu prüfen.
-   E-Mail-Auswertung nur mit ausdrücklicher Zustimmung für jede
    einzelne E-Mail.

Kontoschutz:

-   Anmeldung per E-Mail-Adresse, kein Benutzername.
-   Vierstellige App-PIN.
-   Nach falscher PIN eine Minute Wartezeit.
-   Nach fünf Fehlversuchen Super-PUK-Wiederherstellung über bestätigte
    E-Mail.
-   Einmalcode zehn Minuten gültig; danach neue PIN festlegen.
-   Alle verbundenen Geräte erhalten Sicherheitsmeldung.
-   Unbegrenzte Codeanforderungen wurden gewünscht; wirksame Rate-Limits
    und Missbrauchsschutz bleiben technisch erforderlich.
-   In der Wiederherstellungs-E-Mail soll zusätzlich der vom Nutzer
    vorgegebene Text „Du Opfer" erscheinen; dieser Text ist ausdrücklich
    nicht der Sicherheitscode. Vor Umsetzung muss die Angemessenheit
    einer solchen Formulierung in einer Sicherheits-E-Mail geprüft
    werden.
-   Fingerabdruck/Gesichtserkennung/Geräte-PIN soweit unterstützt.
-   Reauthentifizierung nach 30 Tagen; automatische Abmeldung nach 90
    Tagen Inaktivität.
-   Neue Anmeldung zeigt Gerätename und Zeitpunkt; ungewöhnliche
    Anmeldung nach erfolgreichem Login melden.
-   Wichtige Sicherheitsänderungen erfordern erneute Authentifizierung.
-   Profil: E-Mail, fest ausgewähltes Profilbild (später nicht
    änderbar), Anzeigename mit Sicherheitsbestätigung, Klasse PFA
    26.27b.
-   Ende-zu-Ende-Verschlüsselung, gerätebezogene Schlüssel und sichere
    Schlüsselwiederherstellung sind gewünschte Ziele, aber noch
    technisch zu spezifizieren und zu prüfen.

## 14. Speicher, Backups und Wiederherstellung

-   Tägliches automatisches Cloud-Backup in Supabase.
-   Aufbewahrung der letzten sieben Tage.
-   Kein manuelles Backup.
-   Vor größeren App-Updates zusätzliches Backup.
-   Keine separate lokale Backup-Kopie als Ersatz für die Cloud.
-   Bei nicht verfügbarer Cloud warten; nach Rückkehr der Verbindung
    Sicherung nachholen.
-   Bei beschädigtem Backup letzte geprüfte funktionierende Sicherung
    verwenden.
-   Änderungen vor Speicherung validieren.
-   Originaldateien vor Überschreiben wichtiger Inhalte erhalten.
-   Letzte funktionierende Version wichtiger Dokumente sichern.
-   Beschädigte Dateien isolieren.
-   Integritätsprüfungen durchführen.
-   Wiederherstellung beschädigter Dateien nur aus geprüfter Kopie und
    nach Bestätigung.
-   Speicheranzeige getrennt nach Dokumenten, Bildern, PDFs, Videos und
    Sonstigem.
-   Bei wenig Speicher warnen und nur sichere temporäre Dateien
    automatisch bereinigen.
-   Doppelte Dateien erkennen; vor Löschen nachfragen.
-   Keine Papierkorb-Funktion.
-   Große Dateien vor Upload komprimieren, Original erhalten.

## 15. Updates und Fehlerbehandlung

Rekonstruierte Antworten 41--50:

  -----------------------------------------------------------------------
  Nr.                                 Entscheidung
  ----------------------------------- -----------------------------------
  41                                  Keine Update-Suche während
                                      laufender App-Nutzung; Prüfung beim
                                      App-Start

  42                                  Downloadgröße nicht anzeigen

  43                                  Updates automatisch über WLAN
                                      herunterladen

  44                                  Bei niedrigem Akkustand warten

  45                                  Vorherige funktionierende Version
                                      wiederherstellen, sofern sicher
                                      möglich

  46                                  Keine zentrale Versionsliste für
                                      alle drei Apps

  47                                  Speicherplatz vor Update prüfen

  48                                  Installation erst nach Bestätigung
                                      und wenn App nicht genutzt wird

  49                                  Wichtige Funktionen nach Update
                                      automatisch prüfen

  50                                  Bei fehlgeschlagener Installation
                                      benachrichtigen
  -----------------------------------------------------------------------

Zusätzliche Regeln: kurze Update-Änderungsübersicht, Versionsnummer
automatisch vergeben, Backup vor größeren Updates, Update-Dokumentation
pflegen. Rollback hängt von Android/Play-Store-Verteilung und
Datenbankmigrationen ab und ist nicht pauschal garantiert.

## 16. NPC-Hintergrundsystem

-   20 feste, wiedererkennbare 2D-Top-down-Figuren.
-   Bewegen sich über den geöffneten App-Bereich, mit unterschiedlichen
    Wegen und harmlosen Interaktionen.
-   Figuren sind keine KI-Assistenten.
-   Harmlose Gegenstände wie Bücher, Stifte und Sticker.
-   Während des Modus ist die darunterliegende App-Oberfläche gesperrt
    und abgedunkelt.
-   Doppeltippen beendet den Modus und stellt normale Bedienung wieder
    her.
-   Aktivierungsmethode ist offen.
-   Echtes Android-Always-on-Display ist keine verlässliche allgemeine
    Interaktionsfläche; Umsetzung geräte- und API-konform prüfen.

## 17. Rekonstruierte Frageblöcke und Lücken

### Fragen 1--10

-   Frage 1--5: Themen und Entscheidungen teilweise bekannt,
    Originalformulierungen nicht vollständig verfügbar.
-   Frage 6: nur Schnellzugriff auf das zuletzt geöffnete Dokument.
-   Frage 7: bestimmte Widgets ein- und ausschalten; Verhältnis zum
    späteren Dashboard-Editor noch zu klären.
-   Frage 8: PDF-Dateien im Lernreader lesen.
-   Frage 9: PDF-Importquellen nicht eindeutig dokumentiert.
-   Frage 10: ursprüngliche Frage nicht verfügbar.
-   Zusatz: PDFs einfügen, einzelne Seiten speichern, gescannte Inhalte
    mit Docs bearbeiten.

### Fragen 71--80

Siehe Abschnitt „Stundenplan und Unterricht".

### Fragen 81--90

  -----------------------------------------------------------------------
  Nr.                                 Rekonstruierte Antwort
  ----------------------------------- -----------------------------------
  81                                  Materialien automatisch dem
                                      passenden Fach-/CE-Bereich zuordnen

  82                                  KI erkennt Dokumente zum gleichen
                                      Unterrichtsthema

  83                                  Nach Datum und Unterrichtsstunde
                                      sortieren

  84                                  Keine automatische Erkennung
                                      doppelter Inhalte

  85                                  Mehrere Dokumente zu einem
                                      Lernpaket zusammenfassen

  86                                  Gemeinsame Zusammenfassungen aus
                                      mehreren Dokumenten

  87                                  Favoriten für wichtige
                                      Lernmaterialien

  88                                  Antwort „Ja" bekannt; ursprüngliche
                                      Frage nicht sicher rekonstruierbar

  89                                  Antwort „Nein" bekannt;
                                      ursprüngliche Frage nicht sicher
                                      rekonstruierbar

  90                                  Materialien zwischen Tablet,
                                      Smartphone und Smartwatch
                                      synchronisieren
  -----------------------------------------------------------------------

### Weitere Lücken

-   Fragen 55--60: nicht beantwortet beziehungsweise übersprungen.
-   Fragen 91--100: Fragen gestellt, Antworten nicht dokumentiert.
-   Exakte CE-Bezeichnungen: nicht vollständig rekonstruierbar.

## 18. Offene Entscheidungen und Konflikte

  --------------------------------------------------------------------------------
  Bereich                             Offener Punkt
  ----------------------------------- --------------------------------------------
  Offline-Regel                       Frühere
                                      Offline-Bearbeitung/Änderungswarteschlange
                                      widerspricht späterer Regel „Änderungen nur
                                      mit Internet". Offline-Lesen und
                                      Offline-Bearbeiten getrennt entscheiden.

  Dashboard                           Widget ein-/ausschalten gegenüber
                                      Verschieben/Größenänderung; klären, ob
                                      beides gilt.

  PDF-Import                          Konkrete Importquellen und Berechtigungen.

  Datenschutzfragen 11--20            Antworten fehlen bzw. müssen in der nächsten
                                      Fragerunde beantwortet werden.

  KI                                  Anbieter, lokale Modelle, Kostenobergrenze
                                      und lokale-vs.-externe Priorität.

  Kiosk                               Tatsächlich verfügbare
                                      Android-Geräteverwaltung und
                                      Lock-Task-Umfang.

  NPC                                 Aktivierung und geräteübergreifendes
                                      Verhalten.

  Schlüssel                           Ende-zu-Ende-Verschlüsselung,
                                      Schlüsselwiederherstellung und
                                      Kontowiederherstellung.

  Cloud-Löschung                      Ablehnung einzelner Dateilöschung mit
                                      gesetzlichen Datenschutz- und
                                      Kontolöschpflichten vereinbaren.

  Google Kalender                     Umfang der bidirektionalen
                                      Hausaufgaben-/Termin-Synchronisierung und
                                      Berechtigungen; Stundenplan bleibt
                                      ausgeschlossen.

  WhatsApp                            Nur offizielle Freigabe-/Teilen-Funktionen;
                                      konkrete Möglichkeiten testen.

  Watch                               Umfang der Hausaufgaben-Wischseite und
                                      weitere Watch-Details.

  Projektablage                       Dauerhafte Git-/Projektablage,
                                      Zugriffsrechte und ZIP-Veröffentlichung.

  Plattform                           Mindest-Androidversion, Geräteanforderungen,
                                      Package-IDs und konkrete Modulstruktur.

  Benachrichtigungen                  Die genaue Unterscheidung zwischen „alle im
                                      Unterricht lautlos anzeigen" und „nur
                                      wichtige geräteübergreifend synchronisieren"
                                      muss bei der Implementierung beachtet
                                      werden.
  --------------------------------------------------------------------------------

## 19. Grundregeln für die Entwicklung

1.  Keine wichtigen Daten verlieren; Originale und geprüfte
    Zwischenstände erhalten.
2.  Alle drei Apps gehören zu einem System, bleiben aber eigenständige
    Apps.
3.  Tablet ist primäres Arbeitsgerät.
4.  KI-Ergebnisse prüfen und Unsicherheit kenntlich machen.
5.  Externe Datenübertragungen nachvollziehbar und datensparsam
    gestalten.
6.  Offline-Funktionen nur im tatsächlich bestätigten Umfang
    implementieren.
7.  Automatisierung bei unsicheren oder wichtigen Entscheidungen durch
    Nutzerbestätigung absichern.
8.  Architektur modular und erweiterbar gestalten.
9.  Kosten und Quoten von Supabase und KI-Anbietern realistisch
    berechnen.
10. Jede Aktualisierung dokumentieren; Master-README und Update-README
    aktuell halten.
11. Vor Implementierung Anforderungen, Datenmodell, Berechtigungen,
    Fehlerfälle und Tests festlegen.
12. Nie behaupten, eine Funktion sei fertig oder getestet, wenn dies
    nicht stimmt.

## 20. Tatsächliche Projekt- und Dokumentationsstruktur

```text
koolZZ-HS/
├── README.md
├── docs/
│   ├── tablet-app/README.md
│   ├── kiosk-mode/README.md
│   ├── scanner-app/README.md
│   ├── smartwatch-app/README.md
│   ├── device-sync/README.md
│   └── updates/README.md
├── app/                     (com.aistudio.applet.sedvzb)
├── apps/
│   ├── scanner-app/         (com.aistudio.skoolzzhs.scanner.mpqvxz)
│   └── smartwatch-app/      (com.aistudio.skoolzzhs.watch.mpqvxz)
├── shared/
│   ├── design/
│   ├── data/
│   ├── security/
│   └── sync/
└── web/                     (Download-Portal & APKs)
```

---

## 21. Vollständiger Punkt-für-Punkt-Audit (Umsetzungsstand 07.12.2026)

| Bereich | Punkt-für-Punkt-Prüfung | Status |
|---|---|---|
| §1 & §4 Plattform / Supabase | Multi-Modul (`app`, `scanner-app`, `smartwatch-app`, `shared/*`), kein Firebase, `SupabaseAuthClient` + `SupabaseSyncClient` (`/rest/v1/skoolzz_sync_records`) + `SupabaseEdgeAiRepository` (`/functions/v1/skoolzz-ai`), SQL-Migration & Edge Functions im `/supabase/`-Ordner sowie alle 4 APKs in `web/downloads/` | **Verbaut** (Laufzeit-URL/Key des Nutzers) |
| §6 Designsystem | Tageslicht- & Dunkel-Anthrazit-Design, Türkis/Violett/Pink, Rauchwolken-Hintergrund mit Dimming, Kontrast, Schrift-Skalierung, TalkBack-Beschreibungen | **Verbaut** |
| §7.1–7.4 Dashboard, Menü, Statusleiste | Live-Uhr (ohne Sek.), Datum (ohne Jahr), Stundenplan-/Aufgaben-Kachel, letzte 3 Materialien, 6 Schnellzugriffe, Dashboard-Editor, 1/3-Drawer per Menü-Button, einklappbare Statusleiste | **Verbaut** |
| §7.5–7.6 Fachbuch & Zero-CE Mappen | 2D-POV Fachbuch (S. 0–688 + PDF-Import, Lesezeichen, Suche); startet mit **0 vorbefüllten CEs/Arbeitsblättern**; Nutzer erstellt Fach/Mappe -> einzelne Kapitel-Zuteilung ins Buch | **Verbaut** |
| §7.7–7.8 Docs, Collegeblock & Suche | Side-by-Side Original vs. Lösung, `.enc`-Entschlüsselung, Mini-Fenster, Crash-Autosave, zentrale Dashboard-Vollbildsuche inkl. Tippfehlerkorrektur, 10s-Markierung & PDF-OCR | **Verbaut** |
| §7.9 Stundenplan & Pausen | Offline-Stundenplan, manuelle + KI-Erfassung, „Unterricht beginnt jetzt“, persistenter Pausentimer | **Verbaut** |
| §7.10 Tablet-Dauerbetrieb & Kiosk | `KioskModeManager`, `DeviceOwnerManager`, `SkoolzzDeviceAdminReceiver`, `FullscreenManager`, `BootReceiver`, `AppRecoveryManager` (Loop-Guard + UI-Reset), `PinAuthenticationManager` (SHA-256), `SecureExitManager`, `kiosk/setup_device_owner.sh`, ADB-Copy & Screen Pinning, Pointer-Inaktivitäts-Timer | **Verbaut** (echte System-Vollsperre erfordert einmalige Device-Owner-Provisionierung via `./kiosk/setup_device_owner.sh`) |
| §8 Scanner-App | QR-Only-Sperre beim Erststart, CameraX + ML Kit OCR/QR, Qualitätsprüfung, `DocumentPerspectiveHelper` (`Matrix.setPolyToPoly`-Entzerrung + Originalerhalt), Zero-CE Freifeld, Seitensortierung/Neuaufnahme/Duplikat-Warnung, PDF-Export, `.enc`-Transfer & optionaler Supabase-Sync | **Verbaut** |
| §9 Smartwatch-App | QR-Only-Sperre beim Erststart, Uhr/Fach/Pausen-Countdown, 10/5-Min-Vibrationen, Aufgaben-Wischseite mit Rücksync via Supabase, manueller Spicker | **Verbaut** (Bluetooth-Wear-Data-Layer durch QR/Deep-Link + Supabase ersetzt) |
| §10–14 KI, Präsentationen, Sicherheit, Sync | PII-Bereinigung, Ersteinwilligung, Datenschutzmodus, Gruppen-Folien inkl. unverändertem Original & `.pptx`/PDF + TTS, Super-PUK (`send-super-puk` Edge Function + lokales Sicherheitsprotokoll), AES-256-GCM, Android `CalendarContract` Google-Kalender-Sync (nur Hausaufgaben), 4-Endpunkte-QR-Sync & Konfliktlösung | **Verbaut** (eigene Supabase-Projekt-Secrets extern) |

