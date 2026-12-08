# $koolZZ HS – Tablet-Dauerbetrieb, Kioskmodus und Geräteverwaltung

**Stand:** 07.12.2026  
**Geltungsbereich:** Haupt-App auf Android-Tablets (`com.aistudio.applet.geullk`), `com.example.kiosk.*`, `AndroidManifest.xml`, `device_admin_policies.xml`

---

## 1. Ziel und Grundkonzept

`$koolZZ HS` kann auf einem Android-Tablet als dauerhaft vorgesehene Schuloberfläche betrieben werden. Während des aktiven Schulmodus übernimmt die App die zentrale Bedienoberfläche im Querformat und schützt den Unterrichtsfluss durch Lock Task Mode / Device-Owner-Verwaltung (sofern provisioniert), Vollbilddarstellung, Boot-Wiederherstellung und PIN-geschützten Ausstieg.

---

## 2. Automatischer App-Start & Boot-Wiederherstellung

Implementierte Funktionen in `BootReceiver` (`BOOT_COMPLETED`, `LOCKED_BOOT_COMPLETED`) und `TabletStateManager`:
- Automatischer Start von `$koolZZ HS` nach dem Einschalten oder regulären Geräteneustart, **sofern** der zuletzt gespeicherte Zustand `SCHULMODUS_AKTIV` war.
- Speicherung des letzten Betriebszustands synchron in `SharedPreferences` (`TabletOperatingMode`: `SCHULMODUS_AKTIV`, `SCHULENDE_AUTORISIERT`, `NORMALER_TABLETMODUS`) sowie des letzten Bereichs (`AppSection`) und der Fachbuchseite.
- Automatische Wiederherstellung der App-Oberfläche nach einem unerwarteten Absturz über `AppRecoveryManager` (`UncaughtExceptionHandler`).
- **Schutz vor Endlos-Neustartschleifen:** Maximal 2 automatische Neustartversuche innerhalb von 60 Sekunden (`isRecoveryLoopBlocked`); beim Erreichen der Schwelle wird kein weiterer Auto-Restart ausgeführt und der Benutzer sieht einen Hinweis in der Schulmodus-Ansicht.

---

## 3. Vollständiger Android-Kioskmodus & Betriebssystem-Rechte

Über die neue Einrichtungs-Kachel **„Betriebssystem-Rechte & App-Wechsel-Sperre“** in `SchoolModeScreen` (`KioskSystemRightsHelper`) richtet der Nutzer mit einem Tipp echte Systemrechte direkt am Tablet ein:

| Systembereich | Implementiertes Verhalten (OS-Rechte + Kiosk-Sperre) | Verhalten ohne OS-Rechte / Device Owner |
|---|---|---|
| Android-Startbildschirm (`HomeLauncherAlias` / `RoleManager.ROLE_HOME`) | `$koolZZ HS` fungiert als Standard-Startbildschirm des Tablets | Standard-Launcher öffnet beim Home-Button |
| Fremd-Apps, Browser & App-Übersicht (`SkoolzzKioskAccessibilityService`) | Überwacht `TYPE_WINDOW_STATE_CHANGED` ausschließlich während `SCHULMODUS_AKTIV` und holt `$koolZZ HS` sofort zurück (Notruf/Telefonie bleiben ausgenommen) | Android-App-Wechsel bleibt außerhalb Screen Pinning möglich |
| Statusleisten-Wischgeste (`SYSTEM_ALERT_WINDOW`) | Unsichtbare Touch-Schutzleiste am oberen Bildschirmrand (`syncStatusBarShield`) blockiert das Herunterziehen der Schnelleinstellungen im Schulmodus | Durch immersiven Vollbildmodus erschwert |
| Helligkeit & Systemregeln (`WRITE_SETTINGS` & `DeviceOwnerManager`) | Device Owner (`startLockTask`, `setStatusBarDisabled`) bzw. Schreibrecht für System-Einstellungen aktiv | Screen-Pinning-Dialog als manueller Fallback |
| Notfallfunktionen & Geräteabschaltung | Werden niemals blockiert (`com.android.phone`, `telecom`, `emergency` freigegeben) | Systemkritische Funktionen bleiben jederzeit erhalten |

---

## 4. Device Owner und Lock Task Mode

- **Device Admin Receiver:** `SkoolzzDeviceAdminReceiver` mit `res/xml/device_admin_policies.xml` im `AndroidManifest.xml` registriert.
- **OS-Launcher-Alias & Bedienungshilfe:** `.HomeLauncherAlias` (`CATEGORY_HOME`) und `SkoolzzKioskAccessibilityService` (`res/xml/kiosk_accessibility_config.xml`) im `AndroidManifest.xml` registriert; Echtzeit-Statusprüfung bei jedem `ON_RESUME` über `KioskSystemRightsHelper.readStatus()`.
- **Android Lock Task Mode:** `MainActivity` besitzt `android:lockTaskMode="if_whitelisted"`. Beim Aktivieren des Schulmodus ruft `KioskModeManager.enterSchoolMode(activity)` bei gesetztem Device-Owner-Status `startLockTask()` auf und aktiviert zusätzlich `KioskSystemRightsHelper.syncStatusBarShield(activity, true)`.
- **Bereitstellung auf Produktiv-Tablets (einmalig bei Ersteinrichtung ohne Konten):**
  ```bash
  adb shell dpm set-device-owner com.aistudio.applet.geullk/com.example.kiosk.SkoolzzDeviceAdminReceiver
  ```
  Alternativ steht `./kiosk/setup_device_owner.sh` sowie in `SchoolModeScreen` ein **„ADB-Befehl kopieren“**-Button, eine **„App auf Bildschirm fixieren“**-Funktion (Screen Pinning) und die 4 OS-Rechte-Buttons bereit.

---

## 5. Vollbildoberfläche

- `FullscreenManager` blendet Statusleiste und Navigationsleiste mittels `WindowCompat.setDecorFitsSystemWindows(window, false)` und `WindowInsetsControllerCompat.hide(WindowInsetsCompat.Type.systemBars())` aus, fixiert das Querformat (`SCREEN_ORIENTATION_LANDSCAPE`) und gibt beim autorisierten Schulende alles wieder frei (inkl. Entfernen der Statusleisten-Schutzleiste).
- Responsive Layouts (`BoxWithConstraints`, `WindowInsets.safeDrawing`) passen sich unterschiedlichen Tablet-Auflösungen an.

---

## 6. Dauerbetrieb und Fehlerwiederherstellung

1. Betriebszustand und Entwürfe werden sofort synchron in `SharedPreferences` / DataStore / Room gesichert (Collegeblock speichert unvollständige Sätze beim Tippen).
2. Nach Neustart oder Absturz stellt `MainActivity` den letzten `SCHULMODUS_AKTIV`-Zustand wieder her, sofern kein reguläres „Schulende“ erfolgt ist.
3. Endlos-Neustartschleifen werden durch den 60s-/2-Versuche-Zähler in `TabletStateManager` zuverlässig verhindert.
4. Bei fehlender Internetverbindung arbeiten Fachbuch, CE-Lernordner, Collegeblock, Scanner-Ablage und Stundenplan weiterhin vollständig offline.

---

## 7. Schulmodus-Steuerung und sicheres Beenden

- **Schulanfang:** Prüft vor Aktivierung, ob eine 4-stellige App-PIN konfiguriert wurde (`isSchoolModeActive` kann ohne eingerichtete PIN nicht ungesichert gestartet werden), setzt `TabletOperatingMode.SCHULMODUS_AKTIV` und sperrt die Oberfläche im Querformat.
- **Schulende (2 Schritte) & Notausgang (direkt per PIN):**
  - Verlangt Bestätigung per **4-stelliger App-PIN** (SHA-256-Hash mit Salt über `PinAuthenticationManager`, niemals Klartext) oder systemischer Biometrie (`BiometricPrompt`).
  - Nach **1 Fehlversuch**: 60 Sekunden Wartezeit (`SecureExitManager.ExitAuthorizationResult.CooldownActive`).
  - Nach **5 Fehlversuchen**: Sperre bis zur Wiederherstellung über einen kryptographisch erzeugten 6-stelligen **Super-PUK** (10 Min gültig).

---

## 8. Modulare Architektur & Cloud-Anbindung (Supabase für DB/Auth/Sync)

| Klasse / Paket | Verantwortung |
|---|---|
| `TabletOperatingMode` | Zustände `SCHULMODUS_AKTIV`, `SCHULENDE_AUTORISIERT`, `NORMALER_TABLETMODUS` |
| `KioskModeManager` | Koordiniert `DeviceOwnerManager`, `FullscreenManager` und `TabletStateManager` |
| `SkoolzzKioskAccessibilityService` | Blockiert App-Wechsel zu fremden Apps während `SCHULMODUS_AKTIV` |
| `KioskSystemRightsHelper` | Prüft/öffnet Home-Launcher (`RoleManager`), Bedienungshilfe, Overlay-Schutz, `WRITE_SETTINGS` & APK-Updater |
| `DeviceOwnerManager` | Prüft/konfiguriert Android `DevicePolicyManager`, Lock Task & Statusleisten-Policy |
| `FullscreenManager` | Immersiver System-Bars-Hide/Show & Querformat-Steuerung |
| `BootReceiver` | Reagiert auf `BOOT_COMPLETED` / `LOCKED_BOOT_COMPLETED` bei aktivem Schulmodus |
| `TabletStateManager` | Persistiert Modus, Neustart-Zähler und Zeitstempel synchron |
| `PinAuthenticationManager` | Salted SHA-256 PIN-Hashing & Verifikation (`appPinHash` in DataStore) |
| `SecureExitManager` | Cooldown- & 5-Fehlversuche-Prüfung für Kiosk-Ausstieg & Notausgang |
| `AppRecoveryManager` | Kontrollierte Absturzwiederherstellung mit Restart-Loop-Schutz |
| `DeviceConfigurationManager` | Echtzeit-Checkliste (Device Owner, Lock Task, PIN-Hash, Boot-Schutz, Loop-Guard) |

Cloud-Sync, Authentifizierung und optionale Edge Functions laufen über **Supabase** (`skoolzz_sync_records`, `skoolzz_devices`, privater Storage-Bucket `skoolzz-scans`, benutzerisolierte `owner_id = auth.uid()` RLS-Policies sowie Edge Functions `skoolzz-ai` / `send-super-puk`); für direkte Gemini-KI-Abfragen ohne Supabase Edge Function nutzt die App **Firebase AI Logic (`Firebase.ai` + App Check)**.

---

## 9. Ehrlicher Prüf- und Audit-Status

- **Vollständig implementiert & getestet:** `HomeLauncherAlias`, `SkoolzzKioskAccessibilityService`, `KioskSystemRightsHelper`, SHA-256-PIN-Hashing (`PinAuthenticationManager`), `SecureExitManager`-Cooldown/Super-PUK-Logik, `TabletStateManager`-Loop-Guard, `BootReceiver`-Manifestregistrierung, `SkoolzzDeviceAdminReceiver`, `FullscreenManager`, `DeviceConfigurationManager`.
- **Android-Systemfreigaben:** Die vier OS-Rechte in `SchoolModeScreen` (Home-Launcher, Bedienungshilfe, Overlay-Schutz, `WRITE_SETTINGS`) werden vom Nutzer einmalig in Android bestätigt; für vollständiges Hardware-Power-Button-Management auf Schulgeräten bleibt optional Device-Owner per ADB/MDM verfügbar.
