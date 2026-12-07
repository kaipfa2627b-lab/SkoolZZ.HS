# \$koolZZ HS Smartwatch -- Wear-OS-App

**Stand:** 07.12.2026\
**Status:** Implementiert (`apps/smartwatch-app`, Paket `com.aistudio.skoolzzhs.watch.mpqvxz`; Supabase-Rücksync aktiv)\
**Zielplattform:** Wear OS

> **Aktueller Umsetzungsstand:** Strikte QR-Only-Sperre beim Erststart (`WatchQrOnlyLockScreen`), Null-Start ohne Dummy-Daten, persistenter Pausen-Countdown, 10-/5-Min-Vibrationen, Hausaufgaben-Wischseite mit Abhaken, manueller Spicker sowie Rücksynchronisierung von Pausenstart & Aufgabenstatus (`WATCH_STATE_V1`) an die Haupt-App über `SupabaseSyncClient` (kein Bluetooth-Wear-Data-Layer-SDK im Offline-Cache).

## 1. Zweck

Die Smartwatch-App stellt die wichtigsten schulischen Informationen
kompakt am Handgelenk bereit. Sie ist eine eigenständige App, gehört
aber zum \$koolZZ-HS-System und synchronisiert relevante Daten mit
Haupt-App und Scanner-System.

## 2. Grundprinzipien

-   Eigenständige Wear-OS-App.
-   Gemeinsame Designidentität mit Haupt- und Scanner-App.
-   Watch-spezifische, kurze und gut lesbare Bedienung.
-   Lokaler Cache für Stundenplan, Pausenzustand und Uhr-Spicker.
-   Offline-Nutzung für ausdrücklich vorgesehene Watch-Funktionen.
-   Geringer Akku- und Datenverbrauch.

## 3. Startansicht

Anzeigen: - Uhrzeit und Datum. - Aktuelles Fach und Raum. - Nächstes
Fach. - Verbleibende Unterrichtszeit. - Fortschritt der aktuellen
Stunde. - Hausaufgaben und Fristen. - Direkter Button zum Uhr-Spicker.

## 4. Stundenplan und Erinnerungen

-   Stundenplan lokal speichern, damit er offline verfügbar ist.
-   Automatisch zum nächsten Fach wechseln.
-   Fach, Raum, Beginn und Dauer aktualisieren.
-   Zehn Minuten vor Unterrichtsende vibrieren.
-   Fünf Minuten vor Unterrichtsende eine kürzere zweite Vibration.
-   Beim Unterrichtsende nächstes Fach, Raum und Zeitpunkt anzeigen.
-   Raumänderungen und manuelle Planänderungen von verbundenen Geräten
    übernehmen, sobald Verbindung besteht.

## 5. Pausentimer

-   Große Countdown-Anzeige.
-   Verbleibende Zeit und Fortschritt.
-   „Pause jetzt beginnen" kann die verbleibende
    Unterrichts-/Pausenplanung des aktuellen Tages anpassen.
-   „Unterricht beginnt jetzt" startet die aktuelle Unterrichtsstunde
    sofort und passt nur den restlichen Tag an.
-   Am nächsten Schultag gilt wieder der reguläre Plan.
-   Timer läuft offline weiter.
-   Timer basiert auf tatsächlichem Startzeitpunkt, nicht auf einer
    bloßen Zählerschleife.
-   Tablet-Neustart darf den Timer nicht zurücksetzen; der aktuelle
    Zustand wird mit der Smartwatch abgeglichen.
-   Bei Ablauf dezente Vibration und Anzeige.

Die Smartwatch ist in der bisherigen Planung die maßgebliche Zeitquelle
zur Wiederherstellung des laufenden Pausentimers nach einem
Tablet-Neustart. Die technische Rolle und Konfliktregeln müssen vor
Implementierung präzise spezifiziert werden.

## 6. Uhr-Spicker

-   Gespeicherte Spicker auf der Uhr anzeigen.
-   Vollständiger Offline-Zugriff auf lokal gespeicherte Inhalte.
-   Lokaler Cache.
-   Synchronisierung bei wiederhergestellter Verbindung.
-   Spicker nur manuell über eigenen Button öffnen.
-   Keine automatische Öffnung abhängig vom aktuellen Fach.
-   Keine eigene seitliche Wischseite nur für Spicker.

## 7. Hausaufgaben und Termine

-   Hausaufgaben und Fristen auf der Startansicht anzeigen.
-   Seitliche Wischseite öffnet Hausaufgaben.
-   Überfällige Aufgaben deutlich markieren.
-   Aufgaben bleiben sichtbar, bis sie erledigt sind.
-   Erledigungen in der Haupt-App übernehmen und geräteübergreifend
    synchronisieren.
-   Keine zusätzliche Google-Kalender-Wischseite.

**Offen:** maximale Anzahl und Sortierung der Aufgaben auf der
Wischseite sind nicht eindeutig festgelegt.

## 8. Benachrichtigungen

-   Nur Symbol und kurze Nachricht anzeigen, keine vollständige Kopie
    der Smartphone-Benachrichtigung.
-   Unterrichtserinnerungen über Vibration.
-   Sensible Inhalte auf gesperrter Uhr nicht offen anzeigen.
-   Gelesen-Status wichtiger synchronisierter Meldungen
    geräteübergreifend berücksichtigen.

## 9. Synchronisierung und Geräteverhalten

-   Maximal vier App-Endpunkte im Gesamtsystem.
-   Smartwatch ist einer davon.
-   Neue Geräte nur nach ausdrücklicher Bestätigung über QR-Code und
    zusätzliche PIN.
-   Lokale Daten bleiben für Offline-Funktionen verfügbar.
-   Synchronisierungsfehler dürfen Timer und lokal verfügbare
    Stundenplaninformationen nicht zurücksetzen.
-   Konflikte müssen nachvollziehbar behandelt werden.

## 10. Nicht vorgesehene Funktionen

-   Keine eigene Kalender-Wischseite.
-   Keine eigene Spicker-Wischseite.
-   Keine automatische fachabhängige Öffnung des Spickers.
-   Keine Raumänderungsfunktion direkt auf der Uhr, sofern nicht später
    ausdrücklich beschlossen.
-   Keine überladene Darstellung der Smartphone-App auf dem kleinen
    Display.

## 11. Offene und technisch zu prüfende Punkte

-   Unterstützte Wear-OS-Versionen und Uhrenmodelle.
-   Akkuverbrauch und Hintergrundausführung.
-   Exakte Anzahl der angezeigten Hausaufgaben.
-   Timer-Autorität, Konfliktauflösung und Wiederherstellung.
-   Benachrichtigungs- und Vibrationsgrenzen je Gerät.
-   Offline-Änderungsregeln.
-   Verschlüsselter lokaler Cache und Schlüsselbereitstellung.
