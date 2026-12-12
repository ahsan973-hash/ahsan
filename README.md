# CYBER SHR 1K — Automation

A simple Android WebView testing utility for websites you own or are authorized to test.

## Features
- Built-in Android WebView
- HTTPS URL entry and exact-host approval
- Automatic scrolling during the first 15 seconds after a page load
- Refresh every 60 seconds while automation is running
- Start/stop controls and on-screen activity log
- Blocks top-level navigation away from the approved hostname
- Stops automation when the app goes into the background

This app intentionally does not rotate IP/device identities, click advertisements,
or create accounts. It is intended for authorized website testing.

## Build
Requirements:
- Android Studio
- JDK 17
- Android SDK Platform 35
- Android Gradle Plugin 8.7.3 / Gradle 8.9

Open this folder in Android Studio, allow Gradle sync, then choose:
Build > Build Bundle(s) / APK(s) > Build APK(s).

APK output:
`app/build/outputs/apk/debug/app-debug.apk`

Command line:
`gradle assembleDebug`

## Use
1. Install and open the app.
2. Enter an HTTPS URL.
3. Enter the exact hostname from that URL (for example `example.com`).
4. Tap LOAD, then START.
5. Tap STOP to end automation.

The hostname field is an explicit user allowlist for the current session. Use only
sites you own or have permission to test. WebView JavaScript is enabled to support
normal website functionality; only enter trusted sites.
