<div align="center">

<img src="docs/screenshots/feature-graphic.png" alt="Screen Brew: keep your screen awake from a Quick Settings tile" width="100%">

<br>

# â˜• Screen Brew

**Keep your screen awake from a Quick Settings tile. Tap, brew, done.**

[![Release](https://img.shields.io/github/v/release/barigalasunil/screen-brew?color=6B4226&label=release)](https://github.com/barigalasunil/screen-brew/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/barigalasunil/screen-brew/total?color=F5B83D)](https://github.com/barigalasunil/screen-brew/releases)
![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![License](https://img.shields.io/badge/license-MIT-blue)
![No internet](https://img.shields.io/badge/internet%20permission-none-success)

<br>

[<img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="80">](obtainium://add/https://github.com/barigalasunil/screen-brew)
[<img src="https://f-droid.org/badge/get-it-on.png" alt="Get it on F-Droid" height="80">](https://f-droid.org/packages/com.sunilbarigala.screenbrew)

[â¬‡ï¸ **Download the latest APK**](https://github.com/barigalasunil/screen-brew/releases/latest)

</div>

---

## ðŸšŒ Why this exists

You open a school bus or cab tracking link. You glance away for ten seconds. The screen locks. You unlock, find the link again, repeat. ðŸ˜¤

Screen Brew fixes exactly that moment: switch it on from the notification drawer, track your ride, and it switches itself off when your timer ends. No digging through settings, no changing your system screen timeout.

It's a one-night, vibe-coded build made to scratch a personal itch. ðŸ«–

## ðŸ“¸ Screenshots

<p align="center">
  <img src="docs/screenshots/01-add-tile.png" alt="Add the tile" width="19%">
  <img src="docs/screenshots/02-set-time.png" alt="Tap to pick how long" width="19%">
  <img src="docs/screenshots/03-countdown.png" alt="Live countdown in the notification" width="19%">
  <img src="docs/screenshots/04-bus-tracking.png" alt="Track the bus hands-free" width="19%">
  <img src="docs/screenshots/05-private.png" alt="Private by design" width="19%">
</p>

<sub>Illustrated mockups of the real flow. Real-device screenshots are welcome via pull request.</sub>

## ðŸ“² On a real phone

<p align="center">
  <img src="docs/screenshots/real-device.png" alt="Screen Brew on a vivo V50: tile countdown in Control Centre and notification on the lock screen" width="85%">
</p>

<sub>Captured on a vivo V50 (Android 16): the tile counting down in Control Centre, and the countdown notification on the lock screen.</sub>

## âœ¨ Features

- ðŸŽ›ï¸ **Runs from a Quick Settings tile.** No app to open once it's set up.
- â±ï¸ **Tap to cycle** 5 min â†’ 15 â†’ 30 â†’ 1 hr â†’ Until off â†’ Off.
- ðŸ”” **Live countdown** in the notification, only while it's active (nothing in your drawer the rest of the time).
- ðŸ§® **Tile shows time left** while the Quick Settings panel is open.
- ðŸ›‘ **"Turn off" button** right in the notification.
- ðŸ”’ **No internet permission, no ads, no tracking, no accounts.**
- ðŸª¶ Tiny, with no third-party libraries.

## ðŸ“± Great for

- ðŸš School bus and travel bus live tracking
- ðŸš• Cab arrival and booking screens
- ðŸ“¤ Sending files with Quick Share, Nearby Share or similar
- ðŸ§² Watching a torrent or large download finish
- ðŸ³ Recipes, maps, QR codes, anything you don't want to keep unlocking

## ðŸš€ Install

| Method | How |
| --- | --- |
| **GitHub Releases** | Download the APK from the [latest release](https://github.com/barigalasunil/screen-brew/releases/latest) and install it. Allow "install unknown apps" when asked. |
| **Obtainium** (auto-updates) | Tap the Obtainium badge above, or add `https://github.com/barigalasunil/screen-brew` in [Obtainium](https://github.com/ImranR98/Obtainium) â†’ *Add App*. |
| **F-Droid** | Search for **Screen Brew** in F-Droid, or use the badge above. *(Listing is pending review. See the status in [Issues](https://github.com/barigalasunil/screen-brew/issues).)* |

## ðŸ§­ How to use

1. **Open the app once** and allow notifications.
2. **Add the tile:** tap *Add tile to Quick Settings* (Android 13+), or swipe down twice â†’ tap the âœï¸ edit icon â†’ drag **Screen Brew** into your tiles.
3. **Tap the tile** to start. Each tap picks the next duration; the last tap turns it off.
4. **Watch the countdown** in the notification. Use **Turn off** to stop early.

## ðŸ” Permissions, explained

| Permission | Why |
| --- | --- |
| `WAKE_LOCK` | Keeps the screen on for the time you pick |
| `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_SPECIAL_USE` | Lets Android keep the timer alive while the screen is on |
| `POST_NOTIFICATIONS` | Shows the countdown notification (Android 13+) |

There is **no `INTERNET` permission**. The app can't send your data anywhere.

## âœ… Tested on

Only these two phones so far:

- ðŸ“± **vivo V50** (Android 16)
- ðŸ“± **Motorola Edge 20 Fusion** (Android 13)

It may behave differently on other phones, especially ones with aggressive battery managers (Xiaomi, Oppo, Realme, Samsung, etc.). **If you try it, please [open an issue](https://github.com/barigalasunil/screen-brew/issues) with your phone model and Android version, whether it works or not.** ðŸ™

## ðŸ› ï¸ Troubleshooting

- **Screen still locks / stops early:** set Screen Brew's battery usage to **Unrestricted** (Settings â†’ Apps â†’ Screen Brew â†’ Battery) and allow autostart/background activity if your phone has that option.
- **No notification:** allow notifications for Screen Brew, including its "Screen Brew" channel.
- **Tile does nothing while another app is open:** allow **"Display pop-up windows while running in the background"** (also called *Background pop-ups*) for Screen Brew in your phone's app permissions. If that is blocked too, Screen Brew posts a **"Tap to keep your screen awake"** notification instead.
- **Tile missing:** swipe down twice â†’ edit icon â†’ drag the tile in.
- **Something's off?** Open the app and scroll to **Diagnostics**. Tap **Copy** and paste it into an issue.

## Verify the APK

The v1.4 release APK is signed with a release key (not the debug key). Before installing, you can verify it:

- **Signing certificate SHA-256:** `B4AB7B5C21A833059F80E8C344612E2DFAF05082A688C457AFDAF20FAD0869DF`
- **Verify the download checksum** (PowerShell):
  ```powershell
  Get-FileHash -Algorithm SHA256 .\ScreenBrew-v1.4.apk
  ```
  Compare the hash to the value in `ScreenBrew-v1.4.apk.sha256` from the release.

## ðŸ§± Build from source

Needs JDK 17+ and the Android SDK command-line tools (no Android Studio required).

```bash
git clone https://github.com/barigalasunil/screen-brew.git
cd screen-brew
echo "sdk.dir=$ANDROID_HOME" > local.properties   # path to your Android SDK
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/ScreenBrew-debug.apk
```

You'll need the `platforms;android-34` and `build-tools;34.0.0` SDK packages.

## ðŸ—ºï¸ Ideas / roadmap

- [ ] Custom durations
- [ ] Keep-awake only while a chosen app is open
- [ ] Optional "screen on" overlay fallback for phones that ignore wake locks
- [ ] More languages

Ideas and pull requests are welcome. â˜•

## ðŸ¤ Feedback

Built by a vibecoder in a night, so rough edges are guaranteed. ðŸ˜„ Tell me what breaks, what's missing, or what you'd love to see: [open an issue](https://github.com/barigalasunil/screen-brew/issues).

## ðŸ“„ License

[MIT](LICENSE)

