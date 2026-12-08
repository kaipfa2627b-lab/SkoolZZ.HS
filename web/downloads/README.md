# $koolZZ HS Download-Paketverzeichnis (v2.0 Update-APKs)

**Stand:** 08.12.2026  
**Version:** `2.0` (`versionCode = 2`) — **nahtloses In-Place-Update:** Beim Antippen einer neuen `.apk` aktualisiert Android die bestehende App direkt ohne Datenverlust (identische Paket-IDs und Signatur). Alternativ lassen sich `.apk`-Dateien auch direkt in der App unter **Einstellungen & Datenschutz → „App-Update (.apk) direkt installieren“** auswählen.

Nach Ausführung von `./gradlew exportWebsiteApks` (bzw. `gradle exportWebsiteApks`) liegen hier alle vier kompakten Update-APKs inklusive eigener adaptiver App-Icons:
- `skoolzz-hs-haupt-app-tablet.apk` — Haupt-App (Tablet-Version, `com.aistudio.applet.geullk`, bündelt die Uhr-APK zur Direktinstallation auf der Smartwatch)
- `skoolzz-hs-haupt-app-smartphone.apk` — Haupt-App (Smartphone-Version, `com.aistudio.applet.geullk`)
- `skoolzz-hs-scanner-app.apk` — Eigenständige Scanner-App (`com.aistudio.skoolzzhs.scanner.mpqvxz`)
- `skoolzz-hs-smartwatch-app.apk` — Eigenständige Wear OS Smartwatch-App (`com.aistudio.skoolzzhs.watch.mpqvxz`)

Hinweis: Die Tablet-Haupt-App kann `skoolzz-hs-smartwatch-app.apk` unter **Geräteübersicht & Sync** ohne Datei-Explorer auf der Uhr direkt über WLAN-ADB (Port 5555) oder lokalen WLAN-Download-Link installieren.
