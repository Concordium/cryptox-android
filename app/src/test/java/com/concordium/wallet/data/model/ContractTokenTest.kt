package com.concordium.wallet.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ContractTokenTest {

    private val thumbnailUrl = "https://example.com/thumbnail.png"
    private val displayUrl = "https://example.com/display.png"

    private fun createToken(
        thumbnail: UrlHolder? = null,
        display: UrlHolder? = null,
    ): ContractToken =
        ContractToken(
            metadata = ContractTokenMetadata(
                decimals = 0,
                thumbnail = thumbnail,
                display = display,
            ),
        )

    @Test
    fun `missing metadata returns null`() {
        assertNull(ContractToken().thumbnailUrl)
    }

    @Test
    fun `thumbnail only returns thumbnail URL`() {
        val token = createToken(
            thumbnail = UrlHolder(thumbnailUrl),
        )

        assertEquals(thumbnailUrl, token.thumbnailUrl)
    }

    @Test
    fun `display only returns display URL`() {
        val token = createToken(
            display = UrlHolder(displayUrl),
        )

        assertEquals(displayUrl, token.thumbnailUrl)
    }

    @Test
    fun `thumbnail takes precedence over display`() {
        val token = createToken(
            thumbnail = UrlHolder(thumbnailUrl),
            display = UrlHolder(displayUrl),
        )

        assertEquals(thumbnailUrl, token.thumbnailUrl)
    }

    @Test
    fun `empty thumbnail URL falls back to display`() {
        val token = createToken(
            thumbnail = UrlHolder(""),
            display = UrlHolder(displayUrl),
        )

        assertEquals(displayUrl, token.thumbnailUrl)
    }

    @Test
    fun `blank thumbnail URL falls back to display`() {
        val token = createToken(
            thumbnail = UrlHolder("   "),
            display = UrlHolder(displayUrl),
        )

        assertEquals(displayUrl, token.thumbnailUrl)
    }

    @Test
    fun `null thumbnail URL falls back to display`() {
        val token = createToken(
            thumbnail = UrlHolder(null),
            display = UrlHolder(displayUrl),
        )

        assertEquals(displayUrl, token.thumbnailUrl)
    }

    @Test
    fun `missing thumbnail and display return null`() {
        assertNull(createToken().thumbnailUrl)
    }

    @Test
    fun `empty thumbnail and display URLs return null`() {
        val token = createToken(
            thumbnail = UrlHolder(""),
            display = UrlHolder(""),
        )

        assertNull(token.thumbnailUrl)
    }

    @Test
    fun `blank display URL returns null`() {
        val token = createToken(
            display = UrlHolder("   "),
        )

        assertNull(token.thumbnailUrl)
    }

    @Test
    fun `valid thumbnail with empty display returns thumbnail`() {
        val token = createToken(
            thumbnail = UrlHolder(thumbnailUrl),
            display = UrlHolder(""),
        )

        assertEquals(thumbnailUrl, token.thumbnailUrl)
    }

    @Test
    fun `null display URL returns null`() {
        val token = createToken(
            display = UrlHolder(null),
        )

        assertNull(token.thumbnailUrl)
    }

    @Test
    fun `null thumbnail and display URLs return null`() {
        val token = createToken(
            thumbnail = UrlHolder(null),
            display = UrlHolder(null),
        )

        assertNull(token.thumbnailUrl)
    }

    @Test
    fun `image URLs preserve thumbnail and display order`() {
        val token = createToken(
            thumbnail = UrlHolder(thumbnailUrl),
            display = UrlHolder(displayUrl),
        )

        assertEquals(
            listOf(thumbnailUrl, displayUrl),
            token.imageUrls,
        )
    }

    @Test
    fun `image URLs contain thumbnail only`() {
        val token = createToken(
            thumbnail = UrlHolder(thumbnailUrl),
        )

        assertEquals(listOf(thumbnailUrl), token.imageUrls)
    }

    @Test
    fun `image URLs contain display only`() {
        val token = createToken(
            display = UrlHolder(displayUrl),
        )

        assertEquals(listOf(displayUrl), token.imageUrls)
    }

    @Test
    fun `image URLs exclude duplicates`() {
        val token = createToken(
            thumbnail = UrlHolder(thumbnailUrl),
            display = UrlHolder(thumbnailUrl),
        )

        assertEquals(listOf(thumbnailUrl), token.imageUrls)
    }

    @Test
    fun `image URLs exclude empty thumbnail`() {
        val token = createToken(
            thumbnail = UrlHolder(""),
            display = UrlHolder(displayUrl),
        )

        assertEquals(listOf(displayUrl), token.imageUrls)
    }

    @Test
    fun `image URLs exclude blank thumbnail`() {
        val token = createToken(
            thumbnail = UrlHolder("   "),
            display = UrlHolder(displayUrl),
        )

        assertEquals(listOf(displayUrl), token.imageUrls)
    }

    @Test
    fun `image URLs exclude null thumbnail URL`() {
        val token = createToken(
            thumbnail = UrlHolder(null),
            display = UrlHolder(displayUrl),
        )

        assertEquals(listOf(displayUrl), token.imageUrls)
    }

    @Test
    fun `image URLs exclude invalid display values`() {
        listOf(null, "", "   ").forEach { url ->
            val token = createToken(
                thumbnail = UrlHolder(thumbnailUrl),
                display = UrlHolder(url),
            )

            assertEquals(listOf(thumbnailUrl), token.imageUrls)
        }
    }

    @Test
    fun `image URLs are empty without metadata`() {
        assertEquals(
            emptyList<String>(),
            ContractToken().imageUrls,
        )
    }

    @Test
    fun `image URLs are empty without usable images`() {
        assertEquals(
            emptyList<String>(),
            createToken().imageUrls,
        )

        assertEquals(
            emptyList<String>(),
            createToken(
                thumbnail = UrlHolder(""),
                display = UrlHolder("   "),
            ).imageUrls,
        )
    }

    private fun createPlt(
        metadata: ProtocolLevelTokenMetadata?,
    ): ProtocolLevelToken =
        ProtocolLevelToken(
            decimals = 6,
            accountAddress = "",
            isNewlyReceived = false,
            addedAt = 0L,
            tokenId = "TEST",
            name = "Test token",
            isHidden = false,
            isInAllowList = null,
            isInDenyList = null,
            isPaused = false,
            metadata = metadata,
        )

    @Test
    fun `PLT image URLs contain thumbnail only`() {
        val token = createPlt(
            ProtocolLevelTokenMetadata(
                thumbnail = UrlHolder(thumbnailUrl),
            ),
        )

        assertEquals(listOf(thumbnailUrl), token.imageUrls)
    }

    @Test
    fun `PLT image URLs are empty without metadata`() {
        assertEquals(
            emptyList<String>(),
            createPlt(null).imageUrls,
        )
    }

    @Test
    fun `PLT image URLs exclude invalid thumbnail values`() {
        listOf(null, "", "   ").forEach { url ->
            val token = createPlt(
                ProtocolLevelTokenMetadata(
                    thumbnail = UrlHolder(url),
                ),
            )

            assertEquals(emptyList<String>(), token.imageUrls)
        }
    }
}
