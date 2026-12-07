# $koolZZ HS – Tablet Device Owner Provisionierung

Für den **vollständigen Kioskmodus** (`startLockTask`, Statusleisten-Deaktivierung, Home-/Overview-Sperre) benötigt Android einmalig Device-Owner-Rechte für `com.aistudio.applet.geullk/com.example.kiosk.SkoolzzDeviceAdminReceiver`.

## Option A: Über USB mit `./kiosk/setup_device_owner.sh` (empfohlen)
1. Alle Google-/Nutzerkonten auf dem Tablet entfernen (Android erlaubt `dpm set-device-owner` nur auf kontofreien Geräten).
2. USB-Debugging aktivieren und Tablet per USB verbinden.
3. Im Projektverzeichnis ausführen:
   ```bash
   chmod +x kiosk/setup_device_owner.sh
   ./kiosk/setup_device_owner.sh
   ```

## Option B: Direktbefehl
```bash
adb shell dpm set-device-owner com.aistudio.applet.geullk/com.example.kiosk.SkoolzzDeviceAdminReceiver
```

## Option C: Werksreset-QR (Android Enterprise Provisioning Payload)
Beim Einrichtungsbildschirm eines frisch zurückgesetzten Tablets (6× auf den Startbildschirm tippen) folgenden JSON-QR-Code verwenden (APK-URL anpassen):
```json
{
  "android.app.extra.PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME": "com.aistudio.applet.geullk/com.example.kiosk.SkoolzzDeviceAdminReceiver",
  "android.app.extra.PROVISIONING_DEVICE_ADMIN_PACKAGE_DOWNLOAD_LOCATION": "https://<DEIN-SERVER>/downloads/skoolzz-hs-haupt-app-tablet.apk",
  "android.app.extra.PROVISIONING_SKIP_ENCRYPTION": false,
  "android.app.extra.PROVISIONING_LEAVE_ALL_SYSTEM_APPS_ENABLED": true
}
```
