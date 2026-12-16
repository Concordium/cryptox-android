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

    private fun createNamedToken(
        name: String? = null,
        symbol: String? = null,
        unique: Boolean? = false,
        tokenId: String = "ABCD",
    ): ContractToken =
        ContractToken(
            contractIndex = "9373",
            subIndex = "0",
            token = tokenId,
            metadata = ContractTokenMetadata(
                decimals = 0,
                name = name,
                symbol = symbol,
                unique = unique,
            ),
        )

    @Test
    fun `unique token prefers name over symbol`() {
        val token = createNamedToken(
            name = "NFT Name",
            symbol = "NFT",
            unique = true,
        )

        assertEquals("NFT Name", token.displayName)
    }

    @Test
    fun `unique token falls back to symbol without name`() {
        val token = createNamedToken(
            symbol = "NFT",
            unique = true,
        )

        assertEquals("NFT", token.displayName)
    }

    @Test
    fun `unique token ignores empty and blank names`() {
        listOf("", "   ").forEach { name ->
            val token = createNamedToken(
                name = name,
                symbol = "NFT",
                unique = true,
            )

            assertEquals("NFT", token.displayName)
        }
    }

    @Test
    fun `non unique token prefers symbol over name`() {
        val token = createNamedToken(
            name = "Gate Token",
            symbol = "GATE",
        )

        assertEquals("GATE", token.displayName)
    }

    @Test
    fun `non unique token falls back to name without symbol`() {
        val token = createNamedToken(
            name = "Head Quarter",
        )

        assertEquals("Head Quarter", token.displayName)
    }

    @Test
    fun `non unique token ignores empty and blank symbols`() {
        listOf("", "   ").forEach { symbol ->
            val token = createNamedToken(
                name = "Traditional Club",
                symbol = symbol,
            )

            assertEquals("Traditional Club", token.displayName)
        }
    }

    @Test
    fun `unspecified uniqueness prefers symbol`() {
        val token = createNamedToken(
            name = "Token Name",
            symbol = "TEST",
            unique = null,
        )

        assertEquals("TEST", token.displayName)
    }

    @Test
    fun `unspecified uniqueness falls back to name`() {
        val token = createNamedToken(
            name = "Token Name",
            unique = null,
        )

        assertEquals("Token Name", token.displayName)
    }

    @Test
    fun `missing name and symbol fall back to token ID`() {
        listOf(true, false, null).forEach { unique ->
            val token = createNamedToken(unique = unique)

            assertEquals("ABCD", token.displayName)
        }
    }

    @Test
    fun `blank name and symbol fall back to token ID`() {
        val token = createNamedToken(
            name = "   ",
            symbol = "   ",
        )

        assertEquals("ABCD", token.displayName)
    }

    @Test
    fun `missing metadata falls back to token ID`() {
        val token = ContractToken(
            token = "ABCD",
        )

        assertEquals("ABCD", token.displayName)
    }

    @Test
    fun `missing metadata and token ID fall back to contract address`() {
        val token = ContractToken(
            contractIndex = "9373",
            subIndex = "0",
        )

        assertEquals("<9373, 0>", token.displayName)
    }

    @Test
    fun `blank token ID falls back to contract address`() {
        val token = createNamedToken(
            tokenId = "   ",
        )

        assertEquals("<9373, 0>", token.displayName)
    }

    @Test
    fun `display name fallback does not change original symbol`() {
        val token = createNamedToken(
            name = "Head Quarter",
        )

        assertEquals("Head Quarter", token.displayName)
        assertEquals("", token.symbol)
    }

    @Test
    fun `display name decodes HTML entities in metadata name`() {
        val token = createNamedToken(
            name = "Lars&#39; Christmas",
        )

        assertEquals("Lars' Christmas", token.displayName)
        assertEquals("Lars&#39; Christmas", token.metadata?.name)
    }

    @Test
    fun `display name decodes HTML entities in symbol`() {
        val token = createNamedToken(
            symbol = "A&amp;B",
        )

        assertEquals("A&B", token.displayName)
        assertEquals("A&amp;B", token.symbol)
    }

    @Test
    fun `display name ignores decoded blank symbol`() {
        val token = createNamedToken(
            name = "Token Name",
            symbol = "&nbsp;",
        )

        assertEquals("Token Name", token.displayName)
    }

    @Test
    fun `display name preserves original token ID`() {
        val token = createNamedToken(
            tokenId = "ABCD",
        )

        assertEquals("ABCD", token.displayName)
    }

    @Test
    fun `full name prefers name for non unique token`() {
        val token = createNamedToken(
            name = "Gate Token",
            symbol = "GATE",
        )

        assertEquals("Gate Token", token.displayFullName)
        assertEquals("GATE", token.displayName)
    }

    @Test
    fun `full name prefers name for unique token`() {
        val token = createNamedToken(
            name = "NFT Name",
            symbol = "NFT",
            unique = true,
        )

        assertEquals("NFT Name", token.displayFullName)
    }

    @Test
    fun `full name falls back to symbol`() {
        val token = createNamedToken(symbol = "GATE")

        assertEquals("GATE", token.displayFullName)
    }

    @Test
    fun `full name ignores blank and decoded blank names`() {
        listOf("", "   ", "&nbsp;").forEach { name ->
            val token = createNamedToken(
                name = name,
                symbol = "TEST",
            )

            assertEquals("TEST", token.displayFullName)
        }
    }

    @Test
    fun `full name falls back to token ID`() {
        assertEquals("ABCD", createNamedToken().displayFullName)
    }

    @Test
    fun `full name falls back to contract address`() {
        val token = createNamedToken(tokenId = "")

        assertEquals("<9373, 0>", token.displayFullName)
    }

    @Test
    fun `full name decodes HTML entities without modifying metadata`() {
        val token = createNamedToken(
            name = "Lars&#39; Christmas",
        )

        assertEquals("Lars' Christmas", token.displayFullName)
        assertEquals("Lars&#39; Christmas", token.metadata?.name)
    }

    @Test
    fun `display symbol decodes HTML entities`() {
        val token = createNamedToken(symbol = "A&amp;B")

        assertEquals("A&B", token.displaySymbol)
        assertEquals("A&amp;B", token.symbol)
    }

    @Test
    fun `display symbol does not fall back to name`() {
        val token = createNamedToken(name = "Head Quarter")

        assertEquals("", token.displaySymbol)
        assertEquals("Head Quarter", token.displayName)
    }

    @Test
    fun `display symbol ignores blank values`() {
        listOf(null, "", "   ", "&nbsp;").forEach { symbol ->
            val token = createNamedToken(symbol = symbol)

            assertEquals("", token.displaySymbol)
        }
    }
}
