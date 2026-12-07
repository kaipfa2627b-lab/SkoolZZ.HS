# \$koolZZ HS -- Geräteverwaltung und Synchronisierung

**Stand:** 07.12.2026\
**Status:** Implementiert (`app`, `apps/scanner-app`, `apps/smartwatch-app`, `shared/sync` via Supabase)\
**Systeme:** Haupt-App (`com.aistudio.applet.sedvzb`), Scanner-App (`com.aistudio.skoolzzhs.scanner.mpqvxz`) und Smartwatch-App (`com.aistudio.skoolzzhs.watch.mpqvxz`)

> **Aktueller Umsetzungs- & Supabase-Stand:** QR-Only-Sperren auf Uhr & Scanner, Live-QR-Kamera in der Haupt-App, 6-stellige Bestätigungscodes, `skoolzz-watch://unlock` & `skoolzz-scanner://unlock` Deep-Links sowie `SupabaseAuthClient` + `SupabaseSyncClient` (`/rest/v1/skoolzz_sync_records` inkl. `WATCH_STATE_V1` und `SCANNER_DOC_V1`) sind vollständig implementiert (kein Firebase). Offene externe Punkte: eigene Supabase-Tabellen/RLS im Projekt anlegen und fehlende Wear-Bluetooth-API über Deep-Link/Supabase abwickeln.

## 1. Zweck

Dieses Dokument beschreibt, wie die drei \$koolZZ-HS-Apps als ein
zusammenhängendes System Daten austauschen, Geräte koppeln,
Offline-Zustände behandeln, Konflikte lösen und verlorene Geräte
sperren.

## 2. Verbundene App-Endpunkte

Maximal vier verbundene App-Endpunkte:

1.  Haupt-App auf dem Tablet.
2.  Haupt-App auf dem Smartphone.
3.  Scanner-App auf dem Smartphone.
4.  Smartwatch-App.

Das Tablet ist das primäre Arbeitsgerät. Die Apps bleiben eigenständige
Anwendungen mit gemeinsamem Konto und gemeinsamer
Synchronisierungsarchitektur.

## 3. Technische Grundlage

-   Supabase für Authentifizierung, Datenbank, Dateispeicher und
    Synchronisierungsdienste.
-   Room für lokale Datenhaltung.
-   Gemeinsame Datenmodelle und Synchronisierungsbibliothek.
-   Sichere Backend-API für privilegierte Vorgänge.
-   Gerätebezogene Identität und Schlüssel.
-   Keine API-Geheimnisse in den App-Paketen.

Supabase-Quoten, Speicher, Egress, Datenbanklast, Backupmöglichkeiten
und Kosten müssen vor der technischen Festlegung anhand des konkreten
Tarifs geprüft werden. Keine unbegrenzte oder dauerhaft kostenlose
Nutzung voraussetzen.

## 4. Geräte koppeln

-   Neue Geräte werden nur nach ausdrücklicher Nutzerbestätigung
    verbunden.
-   Kopplung über QR-Code plus zusätzliche PIN-Bestätigung.
-   Jedes Gerät erhält automatisch einen Namen; dieser kann geändert
    werden.
-   Geräteübersicht zeigt Gerätenamen und Verbindungsstatus.
-   Die Übersicht bietet keine manuellen Sync- oder Trennschaltflächen.
-   Maximal vier verbundene App-Endpunkte.
-   Verlorenes Gerät kann von einem anderen berechtigten Gerät sofort
    abgemeldet und für Synchronisierung gesperrt werden.

**Technisch zu prüfen:** QR-Token-Lebensdauer, Einmalverwendung,
PIN-Protokoll, Gerätebindung, Widerruf, Rotation und Wiederherstellung.

## 5. Synchronisierte Inhalte

Grundsätzlich relevante Änderungen sollen zwischen verbundenen Geräten
übertragen werden, soweit die jeweilige App die Inhalte darstellen oder
bearbeiten kann.

Beispiele: - Stundenplan und Änderungen des aktuellen Schultags. -
Hausaufgaben, Fristen und Erledigungsstatus. - Lernmaterialien und
Dokumentmetadaten. - Scanner-Ergebnisse. - Uhr-Spicker. - Einstellungen,
die geräteübergreifend gelten sollen. - Benachrichtigungs-Lesestatus für
wichtige Meldungen.

Nicht jedes große Original muss zwingend auf jedem Gerät in voller
Auflösung liegen; die konkrete Offline-Verfügbarkeit und
Speicherstrategie ist noch zu spezifizieren.

## 6. Synchronisierungszeitpunkte

-   Beim Öffnen der App.
-   Nach relevanten Änderungen.
-   Hintergrundsynchronisierung bei geschlossener App, soweit
    Android/Wear OS dies erlauben.
-   Keine dauerhafte unnötige Polling-Schleife.
-   Letzten erfolgreichen Synchronisierungszeitpunkt anzeigen.
-   Status „Synchronisierung läuft" und Offline-Status anzeigen.
-   Bei anhaltenden Fehlern warnen.
-   Fehlgeschlagene Übertragungen automatisch erneut versuchen.

## 7. Offline-Verhalten -- ungelöster Entscheidungskonflikt

Frühere Anforderungen sehen vor: - Offline-Lesen lokal gespeicherter
Materialien. - Offline-Scannen und lokale Speicherung. -
Offline-Stundenplan und Pausentimer. - Lokale Änderungen mit späterer
Synchronisierung.

Eine spätere Entscheidung lautet jedoch, dass Änderungen nur mit
Internetverbindung vorgenommen werden dürfen.

Diese Regeln widersprechen sich teilweise. Daher vor Implementierung
getrennt entscheiden:

1.  Dürfen bereits heruntergeladene Inhalte offline gelesen werden?
2.  Dürfen offline neue lokale Inhalte erstellt werden, etwa ein Scan?
3.  Dürfen bestehende Inhalte offline bearbeitet werden?
4.  Dürfen Änderungen offline in einer Warteschlange gespeichert und
    später übertragen werden?
5.  Welche Funktionen müssen offline zwingend weiterlaufen (z. B.
    Timer)?

Bis zur Klärung gilt: Keine neue Offline-Bearbeitungsfunktion als
endgültig beschlossen darstellen. Bereits ausdrücklich geplante
Offline-Lese-, Scan- und Timerfunktionen bleiben als Anforderungen
sichtbar, sind aber von der Konfliktentscheidung betroffen.

## 8. Konfliktbehandlung

-   Simultane Änderungen intelligent zusammenführen, wenn dies sicher
    möglich ist.
-   Wenn automatische Zusammenführung nicht sicher ist, beide Fassungen
    erhalten.
-   Nutzer entscheidet bei nicht eindeutig lösbaren Konflikten.
-   Keine Änderung darf stillschweigend Daten überschreiben oder
    verlieren.
-   Konfliktinformationen müssen Quelle, Gerät und Änderungszeit
    nachvollziehbar anzeigen.
-   Geräteidentität und Zeitstempel allein reichen nicht immer als
    Konfliktlösung; serverseitige Versionierung/ETags oder vergleichbare
    Mechanismen prüfen.

## 9. Dateiübertragung

-   Große Dateien möglichst nur über WLAN übertragen.
-   Keine mobilen Daten verwenden.
-   Downloads über 100 MB lösen eine Warnung aus.
-   Große Dateien vor Upload komprimieren, ohne Originale zu verändern.
-   Geänderte Dateiteile übertragen, wenn Dateiformat und Infrastruktur
    dies zuverlässig unterstützen.
-   Unterbrochene Transfers fortsetzen oder abhängig von Dateityp/-größe
    neu starten.
-   Lokale Scanner-Kopie bleibt nach Upload erhalten.
-   Fortschritt für längere Übertragungen anzeigen.
-   Supabase-Egress- und Speichergebühren berücksichtigen.

## 10. Synchronisierungsstatus

Anzeigen: - „Synchronisierung läuft". - Offline-Status. - Zeitpunkt der
letzten erfolgreichen Synchronisierung.

Keine Anzeige der Dateianzahl oder übertragenen Datenmenge im einfachen
Status. Eine interne Warteschlange kann für Fehlerbehebung und
Wiederaufnahme erforderlich sein, auch wenn sie in der allgemeinen
Geräteübersicht nicht detailliert angezeigt wird.

## 11. Sicherheit und Datenschutz

-   Transportverschlüsselung.
-   Verschlüsselte lokale Daten.
-   Gewünschte Ende-zu-Ende-Verschlüsselung mit gerätebezogenen
    Schlüsseln.
-   Sichere Schlüsselwiederherstellung und Gerätewiderruf.
-   Supabase-Service-Schlüssel nur serverseitig.
-   Row-Level Security und minimale Berechtigungen.
-   QR-Kopplung mit kurzlebigen, einmaligen Tokens.
-   Widerruf eines verlorenen Geräts muss dessen zukünftigen Zugriff
    verhindern.
-   Schlüsselrotation und Umgang mit bereits lokal gespeicherten Daten
    nach Geräteverlust spezifizieren.
-   Backups in Supabase täglich, sieben Tage Aufbewahrung; vor größeren
    App-Updates zusätzliches Backup.
-   Wiederherstellung nur aus geprüften, funktionierenden Backups.

**Wichtiger technischer Hinweis:** Ende-zu-Ende-Verschlüsselung und
Cloud-Backups müssen gemeinsam entworfen werden. Wenn der Server nur
Chiffrate sieht, kann er Inhalte nicht ohne Schlüssel wiederherstellen.
Schlüsselwiederherstellung darf deshalb nicht als gelöst gelten, bevor
Bedrohungsmodell, Wiederherstellungsweg und Verlustszenarien getestet
wurden.

## 12. Timer- und Unterrichtssynchronisierung

-   Stundenplan auf Uhr und Tablet lokal verfügbar.
-   Pausentimer anhand tatsächlicher Startzeit berechnen.
-   Timer läuft auf der Smartwatch offline weiter.
-   Nach Tablet-Neustart Timerzustand von der Smartwatch abgleichen.
-   Manuelle Änderungen des aktuellen Tagesplans synchronisieren.
-   Folgetage bleiben vom einmaligen Tageswechsel unberührt.
-   Konfliktregel und autoritative Zeitquelle vor Implementierung exakt
    festlegen.

## 13. Benachrichtigungen und Lesestatus

-   Alle Meldungen werden im Unterricht lautlos angezeigt.
-   Nur wichtige Meldungen werden geräteübergreifend synchronisiert.
-   Wird eine wichtige Meldung auf einem Gerät gelesen, auf allen
    Geräten als gelesen markieren.
-   Wichtige ungelesene Meldung genau einmal erneut anzeigen.
-   Löschungen synchronisierter Meldungen auf allen Geräten übernehmen.
-   Smartwatch erhält nur Symbol und kurze Nachricht.

## 14. Backups und Datenintegrität

-   Tägliches Cloud-Backup, letzte sieben Tage.
-   Vor größeren Updates zusätzlich sichern.
-   Keine manuelle Backup-Funktion.
-   Keine lokale Backup-Kopie als Ersatz für Cloud-Backup.
-   Bei Cloud-Ausfall warten und nach Wiederkehr sichern.
-   Integritätsprüfung und Validierung vor Speicherung.
-   Originale erhalten.
-   Beschädigte Dateien isolieren.
-   Wiederherstellung aus geprüfter Kopie nur nach Bestätigung.

## 15. Offene technische Entscheidungen

-   Offline-Lese-/Bearbeitungs-/Erstellungsregeln.
-   Konkretes Supabase-Datenmodell und RLS-Policies.
-   E2E-Verschlüsselung und Schlüsselwiederherstellung.
-   Geräteidentität, QR- und PIN-Kopplungsprotokoll.
-   Widerruf und Schlüsselrotation bei Geräteverlust.
-   Sync-Engine, Versionierung und Konfliktauflösung.
-   WLAN-only-Regel und Android-Hintergrundlimits.
-   Supabase-Speicher-, Transfer- und Backupkosten.
-   Smartwatch-Timer-Autorität.
-   Datenexport und Kontolöschung im Verhältnis zur Ablehnung einzelner
    Cloud-Dateilöschung.
