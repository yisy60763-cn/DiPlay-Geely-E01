package com.shilapi.xcertplay

import android.content.Context
import android.content.Intent
import android.hardware.usb.UsbManager
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * The manifest USB filter is limited to Apple's vendor ID. Claiming the attach action lets Android
 * launch DiPlay when an iPhone is connected; DiPlay then starts the wired route after its first draw.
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
    fun diPlayClaimsUsbAttachForAppleDevices() {
        val attach = Intent(UsbManager.ACTION_USB_DEVICE_ATTACHED).setPackage(context.packageName)
        val claimed = context.packageManager.queryIntentActivities(attach, 0)
            .map { it.activityInfo.name }

        assertTrue(
            "Apple USB attach must be able to launch DiPlayActivity; claimed by $claimed",
            claimed.contains(DiPlayActivity::class.java.name),
        )
    }
}
