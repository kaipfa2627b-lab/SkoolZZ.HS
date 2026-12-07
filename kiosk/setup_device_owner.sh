#!/usr/bin/env bash
set -euo pipefail

# $koolZZ HS – Einmalige Tablet Device-Owner-Provisionierung via ADB
# Voraussetzung: Frisch zurückgesetztes oder konto-freies Android-Tablet mit USB-Debugging

PKG="com.aistudio.applet.geullk"
ADMIN="com.example.kiosk.SkoolzzDeviceAdminReceiver"

echo "1/3 Prüfe angeschlossenes Android-Tablet über ADB..."
adb get-state 1>/dev/null

echo "2/3 Prüfe, ob $PKG installiert ist..."
if ! adb shell pm list packages | grep -q "$PKG"; then
  if [[ -f "web/downloads/skoolzz-hs-haupt-app-tablet.apk" ]]; then
    echo "Installiere Tablet-APK aus web/downloads/..."
    adb install -r "web/downloads/skoolzz-hs-haupt-app-tablet.apk"
  else
    echo "Fehler: $PKG ist nicht installiert. Bitte zuerst gradle exportWebsiteApks ausführen."
    exit 1
  fi
fi

echo "3/3 Setze $PKG/$ADMIN als Device Owner..."
adb shell dpm set-device-owner "$PKG/$ADMIN"
echo "Erfolg! Device Owner ist aktiv. In \$koolZZ HS -> Schulmodus & Kiosk steht jetzt die volle Hardware-Sperre bereit."
