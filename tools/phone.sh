#!/usr/bin/env bash
# Build Labyrinth PD for Android, install it on the connected phone and start it.
# Usage (from the repo root):  bash tools/phone.sh          build + install + launch
#                              bash tools/phone.sh mirror   same, then show the phone on the PC (scrcpy)
# Phone setup once: Settings > About phone > tap "Build number" 7 times, then Developer options > USB debugging on.
# Plug in by USB and accept the "Allow USB debugging?" prompt on the phone.
# Wi-Fi instead of a cable: Developer options > Wireless debugging > Pair device with pairing code, then
#   adb pair <ip>:<port> <code>   once. After that this script finds and connects to the phone by itself.
# A VPN on the PC blocks this (error 10013): turn it off or allow LAN connections in the VPN app.
set -e
cd "$(dirname "$0")/.."

PKG="com.shatteredpixel.shatteredpixeldungeon.indev"   # debug build: installs beside the real Shattered

# scrcpy ships its own adb; a server started by a different adb version breaks pairing and connections.
# Make scrcpy use the Android SDK's adb, the same one this script and Gradle use.
if [ -n "$ANDROID_HOME" ] && [ -x "$ANDROID_HOME/platform-tools/adb.exe" ]; then
	export ADB="$ANDROID_HOME/platform-tools/adb.exe"
fi

# No phone attached? Try Wi-Fi: find the paired phone's current address (it changes) and connect.
# Needs Wireless debugging on, the phone paired once, and no PC VPN blocking the local network.
# A Wi-Fi link also goes "offline" when the phone sleeps; its port changes, so drop it and look it up again.
if [ "$(adb get-state 2>/dev/null | tr -d '\r')" != "device" ]; then
	adb disconnect >/dev/null 2>&1 || true
	ADDR=$(adb mdns services 2>/dev/null | grep "_adb-tls-connect" | grep -oE "[0-9.]+:[0-9]+" | head -1)
	if [ -n "$ADDR" ]; then
		echo "Connecting over Wi-Fi to $ADDR ..."
		adb connect "$ADDR" >/dev/null 2>&1 || true
	fi
fi

if adb devices | grep -q "unauthorized"; then
	echo "The phone is connected but has not allowed this computer yet."
	echo "Unlock it and tap Allow on \"Allow USB debugging?\" (tick \"Always allow\")."
	echo "No prompt? Replug the cable with the phone unlocked, set USB mode to file transfer, or revoke USB debugging authorisations in Developer options."
	exit 1
fi

if ! adb get-state >/dev/null 2>&1; then
	echo "No phone found. Plug it in with USB debugging on, accept the prompt on the phone, then run this again."
	adb devices
	exit 1
fi

./gradlew android:installDebug
adb shell monkey -p "$PKG" -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1
echo "Started $PKG on $(adb shell getprop ro.product.model | tr -d '\r')."

if [ "$1" = "mirror" ]; then
	#detached, so this script returns once the game has started instead of waiting for the mirror window to close
	scrcpy --window-title "Labyrinth PD (phone)" >/dev/null 2>&1 &
	disown
	echo "Mirror window opening (close it any time; the game keeps running on the phone)."
fi
