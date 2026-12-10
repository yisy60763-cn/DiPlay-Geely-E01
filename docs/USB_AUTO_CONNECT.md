# USB auto-launch and wired auto-connect

## What was added

1. `common/src/main/res/xml/usb_device_filter.xml` — matches Apple USB vendor ID `0x05AC`.
2. `AndroidManifest.xml` — `DiPlayActivity` listens for `USB_DEVICE_ATTACHED`.
3. `DiPlayActivity.maybeAutoConnectUsb()` — when launched by that intent (or `EXTRA_AUTO_USB_CONNECT`), starts **wired** CarPlay after the home page is ready.

Wireless is left available in the UI; only the plug-in path is forced to USB.

## Apply the DiPlayActivity change

The Kotlin edit is in `docs/patches/DiPlayActivity_auto_usb.patch`. From the repo root:

```sh
patch -p0 < docs/patches/DiPlayActivity_auto_usb.patch
```

(If you already pulled the manifest + filter commits, only the activity patch may still be needed.)

## Identity (required)

Official packages must include:

```text
assets/offline-mfi/identity.pk8
assets/offline-mfi/certificate.p7b
```

Extract them from `DiPlay-Legacy-Geely-V051.apk` and point the package script at them:

```sh
mkdir -p ~/.diplay-auth-assets/offline-mfi
# copy the two files into that directory, then:
scripts/package-geely.sh official
```

## On the car (Android 5.1 E01)

1. Install the package that includes identity (V051 or a rebuild with the assets above).
2. Optional: enable **USB auto-confirm** accessibility service so the system USB permission dialog is answered automatically.
3. Plug the iPhone into a **data** USB port.
4. The system should open DiPlay; DiPlay should start the wired session without an extra tap.

If identity is missing, the existing "无法加载 CarPlay 认证" path still applies — auto-connect will not start a session.
