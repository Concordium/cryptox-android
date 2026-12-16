package com.concordium.wallet.util

import org.junit.Assert.assertEquals
import org.junit.Test

class HtmlEntityDecoderTest {

    @Test
    fun `decodes decimal apostrophe`() {
        assertEquals(
            "Lars' Christmas",
            HtmlEntityDecoder.decode("Lars&#39; Christmas"),
        )
    }

    @Test
    fun `decodes decimal quotation mark`() {
        assertEquals(
            "Conco\"Cola",
            HtmlEntityDecoder.decode("Conco&#34;Cola"),
        )
    }

    @Test
    fun `decodes hexadecimal entities`() {
        assertEquals(
            "Lars' mood",
            HtmlEntityDecoder.decode("Lars&#x27; mood"),
        )
    }

    @Test
    fun `decodes named entities`() {
        assertEquals(
            "Rock & Roll",
            HtmlEntityDecoder.decode("Rock &amp; Roll"),
        )
    }

    @Test
    fun `decodes multiple entities`() {
        assertEquals(
            "\"Rock & Roll\"",
            HtmlEntityDecoder.decode(
                "&quot;Rock &amp; Roll&quot;",
            ),
        )
    }

    @Test
    fun `preserves plain text`() {
        assertEquals(
            "Head Quarter",
            HtmlEntityDecoder.decode("Head Quarter"),
        )
    }

    @Test
    fun `preserves literal ampersand`() {
        assertEquals(
            "A & B",
            HtmlEntityDecoder.decode("A & B"),
        )
    }

    @Test
    fun `preserves unknown entities`() {
        assertEquals(
            "Token &unknown;",
            HtmlEntityDecoder.decode("Token &unknown;"),
        )
    }

    @Test
    fun `preserves invalid code points`() {
        listOf(
            "&#999999999999;",
            "&#x110000;",
            "&#xD800;",
            "&#0;",
        ).forEach { value ->
            assertEquals(
                value,
                HtmlEntityDecoder.decode(value),
            )
        }
    }

    @Test
    fun `does not interpret HTML tags`() {
        assertEquals(
            "<b>Token</b>",
            HtmlEntityDecoder.decode("<b>Token</b>"),
        )
    }

    @Test
    fun `decodes entities only once`() {
        assertEquals(
            "&#39;",
            HtmlEntityDecoder.decode("&amp;#39;"),
        )
    }

    @Test
    fun `supports supplementary Unicode characters`() {
        assertEquals(
            String(Character.toChars(0x1F680)),
            HtmlEntityDecoder.decode("&#x1F680;"),
        )
    }

    @Test
    fun `handles empty text`() {
        assertEquals("", HtmlEntityDecoder.decode(""))
    }
}
