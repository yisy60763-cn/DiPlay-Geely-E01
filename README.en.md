# DiPlay — Geely Xingrui E01

[中文（主）](README.md) · **English**

**Wired CarPlay** for the **2021 Geely Xingrui (星瑞)** head unit: ECARX E01, MediaTek MT6735, GKUI 19, **Android 5.1 (API 22)**. Installed on the car. No jailbreak, no dongle.

**This build is wired-only**: plug the iPhone into the head unit's data USB port and the app detects it and opens CarPlay automatically (auto-connect still to be verified on the car). Wireless CarPlay, car hotspot and same-Wi-Fi entry points have been removed.

Current version: **`0.5.1-geely`**. App id: `com.shihab.diplay`. Install `DiPlay-Legacy-Geely-V051.apk`.

Not Apple-certified, and not affiliated with Geely or ECARX. CarPlay is a trademark of Apple Inc.

## Screens

The cockpit is laid out for the **1920×720** panel with large text and buttons: minimum 20sp text, 36sp titles, a 76dp main button and touch targets of at least 56dp, easy to read and tap while driving. Slim Dock on the left, connection stage in the middle, audio quick cards on the right. Settings live in a half-screen drawer; four driving-time controls live in the three-finger bar. The home screen has one main button: **Connect CarPlay**.

| Day · Dawn white | Night |
|---|---|
| ![Cockpit, day](docs/screenshots/ui-cockpit-day.png) | ![Cockpit, night](docs/screenshots/ui-cockpit-night.png) |

| Settings drawer | Cluster map and diagnostics |
|---|---|
| ![Settings drawer](docs/screenshots/ui-settings-drawer.png) | ![Cluster map and diagnostics](docs/screenshots/ui-drawer-display-cluster.png) |

**Exit confirmation**

![Exit confirmation](docs/screenshots/ui-exit-sheet.png)

> Screenshots come from the AVD development build, which carries no accessory identity, so the stage shows “CarPlay authentication could not be loaded”; the release package includes the identity and normally does not show that line. Screenshots predate the large-text redesign; the app uses Dawn white / Sky blue / Night.

## What it does

- **Wired CarPlay (the only connection)**: USB data cable into a data port; it has shown a picture on the reference car. Plug-in auto-detect and auto-open are wired up in code, pending on-car verification.
- **Large-text cockpit**: 1920×720 layout, minimum 20sp, 76dp main button, simple operation.
- **Touch responsiveness**: dedicated `TouchDispatchQueue` merges high-frequency `MOVE` events with hardware timestamps, eliminating scroll lag and frame drops.
- **Steering wheel** previous/next works. There is no play/pause key — that position is the head unit's screen-mirroring button.
- **Three-finger quick bar** over the CarPlay picture: disconnect, navigation audio stream, day/night, exit.
- **Instrument music card**: the current song's title and artist are mirrored to the Xingrui cluster (the cluster does not show cover art).

Wireless CarPlay, car hotspot and same-Wi-Fi modes are removed in this build: there is no wireless entry point in the UI.

## Read this before installing

This build is wired-only. **USB does not touch Bluetooth**: it does not replace the head unit's Bluetooth process and does not need the car hotspot.

- Does not write `/system`.
- Unofficial change: outside warranty, may interfere with a later official OTA.
- Plug-in auto-detect/auto-open is implemented but **not yet verified on the car** (foreground/background/screen-off plug-in, unplug/replug, USB permission prompt).

Full risk note and disclaimer: [v0.4.3 release notes](docs/release-notes/v0.4.3-geely.md).

## Install

The head unit must allow APK installation.

Moving from upstream DiPlay, the signing key is different, so uninstall first. Uninstalling clears resolution, audio buffer and steering-wheel keys.

A later build of this fork installs over the previous one and keeps its settings.

```sh
adb uninstall com.shihab.diplay
adb install -r DiPlay-Legacy-Geely-V051.apk
```

Without ADB, copy the APK to a USB stick and install it from the head unit's file manager.

### Which package

Use `DiPlay-Legacy-Geely-V051.apk` for normal installation. The source-only CI build carries no accessory identity and is not a package to install in the car; a usable package is built locally with the identity files and signing key, see [build notes](docs/BUILD.md).

## After it opens

**Wired (the only way).** Plug the iPhone into a data USB port with a data cable. The app detects the iPhone and opens CarPlay automatically (pending on-car verification); if it does not connect on its own, tap the large **Connect CarPlay** button. Allow the USB permission prompt the first time. On the reference car an iPhone 17 Pro Max draws more current than the port supplies and reconnects; a powered hub avoids that.

**Three-finger swipe** on the CarPlay picture drops the quick bar. Audio stream changes take effect on the next connection. Exit asks twice (3 s window). The bar hides after 6 s (20 s while the channel strip is open), and a tap outside closes it.

**Settings.** The gear opens the half-screen drawer: connection & USB (wired settings only, no wireless), display and audio (music buffer: 300 / 500 / 1000 ms, **500 ms strongly recommended on Geely E01**), and system. Resolution, frame rate, icon size and music buffer need **Apply and reconnect** during a session.

**Appearance.** Dawn white (default), Sky blue, night. Day/night follows the car, the clock (18:00–06:00), or a manual choice.

## What has actually been tried

| Item | State |
|---|---|
| Steering wheel previous/next | ✅ Verified on the reference car |
| Wired USB picture | ✅ Shown on the reference car; power-related reconnects |
| Plug-in auto-detect / auto-open | ⏳ Implemented, pending on-car verification |
| Wireless / car hotspot / same Wi-Fi | ❌ Removed in this build |
| Touch responsiveness & dispatch | ✅ Dedicated TouchDispatchQueue merges events, verified smooth on car |
| Cockpit UI / drawer / quick bar | ✅ Verified on reference car at 1920×720; large-text redesign pending on-car check |
| Instrument music card | ✅ Car logs confirm title and artist reach the cluster (no cover art) |
| Incoming calls, Siri, long trips, future iOS | ❌ Needs wider testing |

Reference car: software **5068** (factory batch 5066), build `SWFS11G0706H5181.00600`. Check **Settings → About the smart platform → Version**. A different version can still be installed, but the risk may differ.

**Memory is the binding constraint:** free memory is often only **26–33 MB**. The cockpit is kept light and updated in place rather than rebuilt every second. The build also runs on **Android 4.4** head units; the car used is 5.1.

## Origin

A Geely fork of [programmerguohuajing/DiPlay-Legacy-Android](https://github.com/programmerguohuajing/DiPlay-Legacy-Android), which forks [shihabal3amri/DiPlay](https://github.com/shihabal3amri/DiPlay). Base: upstream **v0.2.7**. BYD cluster, HUD and battery code has been removed.

The receiver is based on [xcertplay](https://github.com/shilapi/xcertplay), GPL-3.0. The home and settings UI adapt [DiAuto](https://github.com/shihabal3amri/DiAuto), AGPL-3.0. Licences are in `docs/licenses`; keep the notices when redistributing a modified build.

The repository does not contain the signing key. The release APK carries an experimental accessory identity taken from public Carlinkit firmware; it is not an MFi identity issued for DiPlay, and future iOS acceptance is not guaranteed. Details: [build notes](docs/BUILD.md), [credits](docs/THIRD_PARTY_NOTICES.md).

## More

- [v0.5.1 release notes](docs/release-notes/v0.5.1-geely.md)
- [v0.5.0 release notes](docs/release-notes/v0.5.0-geely.md)
- [Full changelog](CHANGELOG.md)
- [v0.4.9 release notes](docs/release-notes/v0.4.9-geely.md)
- [v0.4.6 release notes](docs/release-notes/v0.4.6-geely.md)
- [v0.4.5 release notes](docs/release-notes/v0.4.5-geely.md)
- [v0.4.4 release notes](docs/release-notes/v0.4.4-geely.md)
- [v0.4.3 release notes](docs/release-notes/v0.4.3-geely.md)
- [Build from source (developers)](docs/BUILD.md)
- [Install and connect](docs/INSTALL.md)
- [Compatibility](docs/COMPATIBILITY.md)
- [Privacy and diagnostic reports](docs/PRIVACY.md)
- [Credits and licences](docs/THIRD_PARTY_NOTICES.md)
