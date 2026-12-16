package com.concordium.wallet.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TokenDescriptionUrlValidatorTest {

    @Test
    fun acceptsValidHttpsUrls() {
        val urls = listOf(
            "https://concordium.com",
            "HTTPS://concordium.com",
            "https://example.com/path",
            "https://example.com/path?q=test#section",
            "https://example.com:443/path",
            "https://example.com/path%20with%20spaces",
            "https://example.com:8443"
        )

        urls.forEach { url ->
            assertTrue(url, TokenDescriptionUrlValidator.isAllowed(url))
        }
    }

    @Test
    fun rejectsUnsafeSchemes() {
        val urls = listOf(
            "http://example.com",
            "javascript:alert(1)",
            "file:///data/test",
            "intent://example.com",
            "content://example.com",
            "ftp://example.com",
            "data:text/html,test"
        )

        urls.forEach { url ->
            assertFalse(url, TokenDescriptionUrlValidator.isAllowed(url))
        }
    }

    @Test
    fun rejectsMalformedUrls() {
        val urls = listOf(
            "",
            "https://",
            "https:///path",
            "https://example.com/path with spaces",
            "https://user@example.com",
            "https://example.com:65536",
            "https://example.com:0",
            "//example.com"
        )

        urls.forEach { url ->
            assertFalse(url, TokenDescriptionUrlValidator.isAllowed(url))
        }
    }
}
