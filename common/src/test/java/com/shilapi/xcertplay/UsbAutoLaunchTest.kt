package com.shilapi.xcertplay

import android.content.Context
import android.content.Intent
import android.hardware.usb.UsbManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Wired-only E01 behaviour: plugging an iPhone in opens DiPlay and starts wired CarPlay,
 * and wireless CarPlay is not offered. The manifest filter is restricted to Apple vendor
 * id 1452 (see usb_device_filter.xml); DiPlayActivity re-checks the vendor id and
 * de-duplicates by device id before connecting.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class UsbAutoLaunchTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
    }

    @Test
    fun diPlayActivityClaimsUsbAttach() {
        val attach = Intent(UsbManager.ACTION_USB_DEVICE_ATTACHED)
        val claimed = context.packageManager.queryIntentActivities(attach, 0).map { it.activityInfo.name }
        assertTrue(
            "plugging an iPhone in must open DiPlay; claimed by $claimed",
            claimed.any { it.endsWith("DiPlayActivity") },
        )
    }

    @Test
    fun wirelessIsNotOffered() {
        assertFalse(WirelessCarPlay.uiOffered)
    }
}
