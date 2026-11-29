package com.shilapi.xcertplay

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SupabaseLogUploadTest {
    @Test fun uploadRequiresHttpsProjectUrlAndBothPublicKeys() {
        assertFalse(SupabaseLogUpload.enabled("", "sb_publishable_test", "eyJhbGci.eyJzdWIi.signature"))
        assertFalse(SupabaseLogUpload.enabled("http://demo.supabase.co", "sb_publishable_test", "eyJhbGci.eyJzdWIi.signature"))
        assertFalse(SupabaseLogUpload.enabled("https://demo.supabase.co", "", "eyJhbGci.eyJzdWIi.signature"))
        assertFalse(SupabaseLogUpload.enabled("https://demo.supabase.co", "sb_publishable_test", "sb_publishable_test"))
        assertTrue(SupabaseLogUpload.enabled(
            "https://demo.supabase.co",
            "sb_publishable_test",
            "eyJhbGci.eyJzdWIi.signature",
        ))
    }

    @Test fun endpointDoesNotAcceptAnArbitraryHost() {
        assertFalse(SupabaseLogUpload.enabled("https://example.com", "key", "a.b.c"))
        assertFalse(SupabaseLogUpload.enabled("https://demo.supabase.co.evil.example", "key", "a.b.c"))
    }
}
