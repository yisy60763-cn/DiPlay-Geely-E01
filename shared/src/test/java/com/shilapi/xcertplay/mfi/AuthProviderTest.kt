package com.shilapi.xcertplay.mfi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthProviderTest {

    @Test
    fun noOpProviderIsUnavailable() {
        assertFalse(NoOpAuthProvider.available)
        assertNull(NoOpAuthProvider.authenticator())
    }

    @Test
    fun mfiProviderDelegatesToAuthenticator() {
        val fake = object : MfiAuthenticator {
            override fun protocolMajor(): Int = 2
            override fun readCertificate(maximumOutputLength: Int): ByteArray = byteArrayOf(1, 2, 3)
            override fun signChallenge(challenge: ByteArray): ByteArray = challenge.reversedArray()
        }
        val provider = MfiAuthProvider(fake)
        assertTrue(provider.available)
        assertSame(fake, provider.authenticator())
        assertEquals(2, provider.authenticator()?.protocolMajor())
    }
}
