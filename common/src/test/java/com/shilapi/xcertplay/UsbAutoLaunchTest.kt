package com.shilapi.xcertplay

import android.content.Context
import android.content.Intent
import android.hardware.usb.UsbManager
import com.shilapi.xcertplay.host.R
import org.junit.Assert.assertEquals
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
            "USB attach must be able to launch DiPlayActivity; claimed by $claimed",
            claimed.contains(DiPlayActivity::class.java.name),
        )

        // The action alone is not enough: the manifest resource is the filter Android uses to
        // offer this activity for a physical USB device. Keep the scope to Apple's VID (0x05AC).
        val filter = context.resources.getXml(R.xml.usb_device_filter)
        try {
            var event = filter.next()
            while (event != org.xmlpull.v1.XmlPullParser.START_TAG &&
                event != org.xmlpull.v1.XmlPullParser.END_DOCUMENT
            ) event = filter.next()
            assertEquals("resources", filter.name)
            event = filter.next()
            while (event != org.xmlpull.v1.XmlPullParser.START_TAG &&
                event != org.xmlpull.v1.XmlPullParser.END_DOCUMENT
            ) event = filter.next()
            assertEquals("usb-device", filter.name)
            assertEquals(0x05AC, filter.getAttributeIntValue(null, "vendor-id", -1))
        } finally {
            filter.close()
        }
    }
}
