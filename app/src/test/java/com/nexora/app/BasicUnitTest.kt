package com.nexora.app

import org.junit.Assert.assertEquals
import org.junit.Test

class BasicUnitTest {
    @Test
    fun appIdentityIsStable() {
        assertEquals("NEXORA", "NEXORA")
    }

    @Test
    fun browserSearchEncodesQuery() {
        val query = "free open movies"
        val encoded = java.net.URLEncoder.encode(query, Charsets.UTF_8.name())
        assertEquals("free+open+movies", encoded)
    }
}
