<div align="center">

<img src="docs/screenshots/feature-graphic.png" alt="Screen Brew: keep your screen awake from a Quick Settings tile" width="100%">

<br>

# ☕ Screen Brew

**Keep your screen awake from a Quick Settings tile. Tap, brew, done.**

[![Release](https://img.shields.io/github/v/release/barigalasunil/screen-brew?color=6B4226&label=release)](https://github.com/barigalasunil/screen-brew/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/barigalasunil/screen-brew/total?color=F5B83D)](https://github.com/barigalasunil/screen-brew/releases)
![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![License](https://img.shields.io/badge/license-MIT-blue)
![No internet](https://img.shields.io/badge/internet%20permission-none-success)

<br>

[<img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="80">](obtainium://add/https://github.com/barigalasunil/screen-brew)

[⬇️ **Download the latest APK**](https://github.com/barigalasunil/screen-brew/releases/latest)

</div>

---

## 🚌 Why this exists

You open a school bus or cab tracking link. You glance away for ten seconds. The screen locks. You unlock, find the link again, repeat. 😤

Screen Brew fixes exactly that moment: switch it on from your Quick Settings, track your ride, and it switches itself off when your timer ends. No digging through settings, no changing your system screen timeout.

It's a one-night, vibe-coded build made to scratch a personal itch. 🫖

## 📸 Screenshots

<p align="center">
  <img src="docs/screenshots/01-add-tile.png" alt="Add the tile" width="19%">
  <img src="docs/screenshots/02-set-time.png" alt="Tap to pick how long" width="19%">
  <img src="docs/screenshots/03-countdown.png" alt="Live countdown in the notification" width="19%">
  <img src="docs/screenshots/04-bus-tracking.png" alt="Track the bus hands-free" width="19%">
  <img src="docs/screenshots/05-private.png" alt="Private by design" width="19%">
</p>

<sub>Illustrated mockups of the real flow. Real-device screenshots are welcome via pull request.</sub>

## 📲 On a real phone

<p align="center">
  <img src="docs/screenshots/real-device.png" alt="Screen Brew on a vivo V50: tile countdown in Control Centre and notification on the lock screen" width="85%">
</p>

<sub>Captured on a vivo V50 (Android 16): the tile counting down in Control Centre, and the countdown notification on the lock screen.</sub>

## ✨ Features

- 🎛️ **Runs from a Quick Settings tile.** No app to open once it's set up.
- ⏱️ **Tap to cycle** through your durations (default 5 min → 15 → 30 → 1 hr → Until off). One more tap turns it off.
- 🎚️ **Custom durations.** Long-press the tile, or open the app and tap *Customize durations*, to set your own times (1 minute to 12 hours, up to 8).
- 🔔 **Live countdown** in the notification and in the tile title, only while it's active (nothing in your drawer the rest of the time).
- 🔒 **Shows on the lock screen** too, so you can check the time left without unlocking.
- 📱 **Works while another app is open.** If your phone blocks a direct start, Screen Brew falls back to a quick invisible screen, and then to a "Tap to keep your screen awake" notification.
- 🛑 **"Turn off" button** right in the notification.
- 🛡️ **No internet permission, no ads, no tracking, no accounts.**
- 🪶 **Tiny, with no third-party libraries.**

## 📱 Great for

- 🚍 School bus and travel bus live tracking
- 📖 Long articles and blog posts you read without touching the screen
- 🚕 Cab arrival and booking screens
- 📤 Sending files with Quick Share, Nearby Share or similar
- 🧲 Watching a torrent or large download finish
- 🍳 Recipes, maps, QR codes, anything you don't want to keep unlocking

## 🚀 Install

| Method | How |
| --- | --- |
| **GitHub Releases** | Download the APK from the [latest release](https://github.com/barigalasunil/screen-brew/releases/latest) and install it. Allow "install unknown apps" when asked. |
| **Obtainium** (auto-updates) | Tap the Obtainium badge above, or open [Obtainium](https://github.com/ImranR98/Obtainium) → *Add App* and paste `https://github.com/barigalasunil/screen-brew`. |
| **F-Droid** | Planned. Not listed yet. Follow the [issues](https://github.com/barigalasunil/screen-brew/issues) for updates. |

> **Upgrading from a v1.3 debug build?** Uninstall it first. From v1.4 on, releases are signed with a release key, so they can't install over the older debug-signed build.

## 🧭 How to use

1. **Open the app once** and allow notifications.
2. **Add the tile:** tap *Add tile to Quick Settings* (Android 13+), or swipe down twice → tap the ✏️ edit icon → drag **Screen Brew** into your tiles.
3. **Tap the tile** to start. Each tap picks the next duration (default 5 → 15 → 30 → 60 min → until off). One more tap after the last one turns it off.
   Want different times? **Long-press the tile**, or open the app and tap **Customize durations**.
4. **Watch the countdown** in the notification or the tile title. Use **Turn off** to stop early.

## 🔐 Permissions, explained

| Permission | Why |
| --- | --- |
| `WAKE_LOCK` | Keeps the screen on for the time you pick |
| `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_SPECIAL_USE` | Lets Android keep the timer alive while the screen is on |
| `POST_NOTIFICATIONS` | Shows the countdown notification (Android 13+) |

There is **no `INTERNET` permission**. The app can't send your data anywhere.

## 🔏 Verify the APK

Releases are signed with the Screen Brew release key. The signing certificate fingerprint stays the same for every release. If it doesn't match, don't install the APK.

**Signing certificate (SHA-256):**

```
B4:AB:7B:5C:21:A8:33:05:9F:80:E8:C3:44:61:2E:2D:FA:F0:50:82:A6:88:C4:57:AF:DA:F2:0F:AD:08:69:DF
```

Check the certificate (needs Android build-tools):

```bash
apksigner verify --print-certs ScreenBrew-v1.4.apk
```

Check that the download wasn't corrupted. Compare with the `.sha256` file attached to the release:

```powershell
# Windows PowerShell
Get-FileHash .\ScreenBrew-v1.4.apk -Algorithm SHA256
```

```bash
# macOS / Linux
sha256sum ScreenBrew-v1.4.apk
```

## ✅ Tested on

Only these two phones so far:

- 📱 **vivo V50** (Android 16)
- 📱 **Motorola Edge 20 Fusion** (Android 13)

It may behave differently on other phones, especially ones with aggressive battery managers (Xiaomi, Oppo, Realme, Samsung, etc.). **If you try it, please [open an issue](https://github.com/barigalasunil/screen-brew/issues/new/choose) with your phone model and Android version, whether it works or not. If it doesn't, paste the in-app Diagnostics too.** 🙏

## 🛠️ Troubleshooting

- **Screen still locks / stops early:** set Screen Brew's battery usage to **Unrestricted** (Settings → Apps → Screen Brew → Battery) and allow autostart/background activity if your phone has that option.
- **No notification:** allow notifications for Screen Brew, including its "Screen Brew timer" channel.
- **Not visible on the lock screen:** check your phone's per-app notification settings and set the lock screen option to show notifications.
- **Tile does nothing while another app is open:** allow **"Display pop-up windows while running in the background"** (also called *Background pop-ups*) for Screen Brew in your phone's app permissions. If that is blocked too, Screen Brew posts a **"Tap to keep your screen awake"** notification instead.
- **Tile missing:** swipe down twice → edit icon → drag the tile in.
- **Something's off?** See *Report a problem* below.

## 🐞 Report a problem

Found a bug or a phone where it doesn't work? The app has a built-in **Diagnostics** card to help us find the cause fast:

1. Open **Screen Brew** and scroll to the bottom to the **Diagnostics** card.
2. Reproduce the problem first if you can (for example, tap the tile with another app in front), then reopen the app.
3. Tap **Copy**.
4. [**Open an issue**](https://github.com/barigalasunil/screen-brew/issues/new/choose) on GitHub and paste the text, or send it to me wherever you found this project (LinkedIn or X messages are fine).

The Diagnostics text contains only: app version, phone make and model, Android version, whether notifications and battery settings allow it, when the tile and service last ran, your duration list, and the last error if there was one. It has **no name, location, contacts, account or list of your apps**, and nothing is sent anywhere unless you paste it yourself. Tap **Clear** to wipe it.

## 🧱 Build from source

Needs JDK 17+ and the Android SDK command-line tools (no Android Studio required).

```bash
git clone https://github.com/barigalasunil/screen-brew.git
cd screen-brew
echo "sdk.dir=$ANDROID_HOME" > local.properties   # path to your Android SDK
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/ScreenBrew-debug.apk
```

You'll need the `platforms;android-34` and `build-tools;34.0.0` SDK packages. Debug builds don't need a signing key. A release build reads `keystore.properties` if you create one (it is git-ignored).

## 🗺️ Ideas / roadmap

- [x] Custom durations (v1.5)
- [ ] Keep-awake only while a chosen app is open
- [ ] Optional "screen on" overlay fallback for phones that ignore wake locks
- [ ] F-Droid listing
- [ ] More languages

Ideas and pull requests are welcome. ☕

## 🤝 Feedback

Built by a vibecoder in a night, so rough edges are guaranteed. 😄 Tell me what breaks, what's missing, or what you'd love to see: [open an issue](https://github.com/barigalasunil/screen-brew/issues/new/choose). If something is broken, please include the **Diagnostics** text from the app (see *Report a problem* above).

## 📄 License

[MIT](LICENSE)
