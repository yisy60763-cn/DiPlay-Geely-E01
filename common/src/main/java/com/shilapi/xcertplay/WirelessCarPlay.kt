package com.shilapi.xcertplay

/**
 * Wired-only build for the Geely E01: wireless CarPlay is not offered.
 *
 * Plugging an iPhone into a data USB port opens [DiPlayActivity] through the
 * `USB_DEVICE_ATTACHED` filter (Apple vendor id 1452) and starts the wired
 * session automatically. Wireless entry points are gated in
 * [DiPlayActivity.connect] and the wireless radio sync is a no-op, so no
 * hotspot/Bluetooth hop is touched on this head unit.
 */
object WirelessCarPlay {
    val uiOffered: Boolean
        get() = false
}
