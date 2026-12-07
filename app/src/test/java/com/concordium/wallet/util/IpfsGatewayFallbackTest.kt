package com.concordium.wallet.util

import org.junit.Assert.assertEquals
import org.junit.Test

class IpfsGatewayFallbackTest {

    private val cid = "QmYwAPJzv5CZsnAzt8auVTL"

    private val gateways = listOf(
        "https://ipfs.filebase.io",
        "https://gateway.pinata.cloud",
        "https://ipfs.orbitor.dev",
    )

    private fun expectedUrls(
        original: String,
        suffix: String = "",
    ): List<String> =
        listOf(original) +
            gateways.map { "$it/ipfs/$cid$suffix" }

    @Test
    fun `path based IPFS URL generates fallbacks in order`() {
        val original = "https://ipfs.io/ipfs/$cid"

        assertEquals(
            expectedUrls(original),
            IpfsGatewayFallback.getUrls(original),
        )
    }

    @Test
    fun `subdomain based IPFS URL generates fallbacks`() {
        val original = "https://$cid.ipfs.nftstorage.link/"

        assertEquals(
            expectedUrls(original, "/"),
            IpfsGatewayFallback.getUrls(original),
        )
    }

    @Test
    fun `path based IPFS URL preserves nested path`() {
        val original = "https://ipfs.io/ipfs/$cid/images/icon.png"

        assertEquals(
            expectedUrls(original, "/images/icon.png"),
            IpfsGatewayFallback.getUrls(original),
        )
    }

    @Test
    fun `subdomain based IPFS URL preserves nested path`() {
        val original =
            "https://$cid.ipfs.nftstorage.link/metadata/token.json"

        assertEquals(
            expectedUrls(original, "/metadata/token.json"),
            IpfsGatewayFallback.getUrls(original),
        )
    }

    @Test
    fun `ordinary HTTPS URLs remain unchanged`() {
        val urls = listOf(
            "https://example.com/metadata.json",
            "https://api.bankofmemories.org/bridge/metadata-token",
            "https://euroeccdmetadataprod.blob.core.windows.net/metadata.json",
        )

        urls.forEach { url ->
            assertEquals(
                listOf(url),
                IpfsGatewayFallback.getUrls(url),
            )
        }
    }

    @Test
    fun `unsupported URLs remain unchanged`() {
        val urls = listOf(
            "http://ipfs.io/ipfs/$cid",
            "https://ipfs.io:8443/ipfs/$cid",
            "https://user@ipfs.io/ipfs/$cid",
            "https://ipfs.io/ipfs/$cid?download=1",
            "https://ipfs.io/ipfs/$cid#fragment",
            "https://ipfs.io/not-ipfs/$cid",
            "https://ipfs.io/ipfs/",
            "not a valid URL",
        )

        urls.forEach { url ->
            assertEquals(
                listOf(url),
                IpfsGatewayFallback.getUrls(url),
            )
        }
    }

    @Test
    fun `lookalike domains are not rewritten`() {
        val urls = listOf(
            "https://ipfs.io.evil.com/ipfs/$cid",
            "https://fakeipfs.io/ipfs/$cid",
            "https://$cid.ipfs.nftstorage.link.evil.com/",
            "https://evil-nftstorage.link/ipfs/$cid",
        )

        urls.forEach { url ->
            assertEquals(
                listOf(url),
                IpfsGatewayFallback.getUrls(url),
            )
        }
    }

    @Test
    fun `uppercase gateway hostname is recognized`() {
        val original = "https://IPFS.IO/ipfs/$cid"

        assertEquals(
            expectedUrls(original),
            IpfsGatewayFallback.getUrls(original),
        )
    }

    @Test
    fun `different IPFS CIDs are preserved`() {
        val cidV1 =
            "bafkreidpmermpznx6abilejdvbnpai6gcpamszarrg3thdlgpuxk5gn3nq"

        val original = "https://ipfs.io/ipfs/$cidV1"

        assertEquals(
            listOf(original) +
                gateways.map { "$it/ipfs/$cidV1" },
            IpfsGatewayFallback.getUrls(original),
        )
    }

    @Test
    fun `Pinata URL generates fallbacks without duplicates`() {
        val original = "https://gateway.pinata.cloud/ipfs/$cid"

        assertEquals(
            listOf(
                original,
                "https://ipfs.filebase.io/ipfs/$cid",
                "https://ipfs.orbitor.dev/ipfs/$cid",
            ),
            IpfsGatewayFallback.getUrls(original),
        )
    }

    @Test
    fun `Filebase URL generates fallbacks without duplicates`() {
        val original = "https://ipfs.filebase.io/ipfs/$cid"

        assertEquals(
            listOf(
                original,
                "https://gateway.pinata.cloud/ipfs/$cid",
                "https://ipfs.orbitor.dev/ipfs/$cid",
            ),
            IpfsGatewayFallback.getUrls(original),
        )
    }

    @Test
    fun `Orbitor URL generates fallbacks without duplicates`() {
        val original = "https://ipfs.orbitor.dev/ipfs/$cid"

        assertEquals(
            listOf(
                original,
                "https://ipfs.filebase.io/ipfs/$cid",
                "https://gateway.pinata.cloud/ipfs/$cid",
            ),
            IpfsGatewayFallback.getUrls(original),
        )
    }

    @Test
    fun `supported gateway URL preserves nested path`() {
        val suffix = "/images/token%20icon.png"
        val original =
            "https://gateway.pinata.cloud/ipfs/$cid$suffix"

        assertEquals(
            listOf(
                original,
                "https://ipfs.filebase.io/ipfs/$cid$suffix",
                "https://ipfs.orbitor.dev/ipfs/$cid$suffix",
            ),
            IpfsGatewayFallback.getUrls(original),
        )
    }

    @Test
    fun `uppercase supported gateway hostname is not duplicated`() {
        val original = "https://GATEWAY.PINATA.CLOUD/ipfs/$cid"

        assertEquals(
            listOf(
                original,
                "https://ipfs.filebase.io/ipfs/$cid",
                "https://ipfs.orbitor.dev/ipfs/$cid",
            ),
            IpfsGatewayFallback.getUrls(original),
        )
    }

    @Test
    fun `unsupported variants of supported gateways remain unchanged`() {
        val urls = listOf(
            "http://gateway.pinata.cloud/ipfs/$cid",
            "https://gateway.pinata.cloud:8443/ipfs/$cid",
            "https://user@gateway.pinata.cloud/ipfs/$cid",
            "https://gateway.pinata.cloud/ipfs/$cid?download=1",
            "https://gateway.pinata.cloud/ipfs/$cid#fragment",
            "https://gateway.pinata.cloud/not-ipfs/$cid",
            "https://gateway.pinata.cloud/ipfs/",
        )

        urls.forEach { url ->
            assertEquals(
                listOf(url),
                IpfsGatewayFallback.getUrls(url),
            )
        }
    }

    @Test
    fun `lookalike supported gateway domains are not rewritten`() {
        val urls = listOf(
            "https://gateway.pinata.cloud.evil.com/ipfs/$cid",
            "https://fakegateway.pinata.cloud/ipfs/$cid",
            "https://ipfs.filebase.io.evil.com/ipfs/$cid",
            "https://ipfs.orbitor.dev.evil.com/ipfs/$cid",
            "https://example.com/ipfs/$cid",
        )

        urls.forEach { url ->
            assertEquals(
                listOf(url),
                IpfsGatewayFallback.getUrls(url),
            )
        }
    }
}
