package com.concordium.wallet.util

object HtmlEntityDecoder {

    private val entityPattern =
        Regex("&(#(?:[xX][0-9a-fA-F]+|[0-9]+)|[a-zA-Z][a-zA-Z0-9]*);")

    private val namedEntities = mapOf(
        "amp" to "&",
        "lt" to "<",
        "gt" to ">",
        "quot" to "\"",
        "apos" to "'",
        "nbsp" to "\u00A0",
        "copy" to "\u00A9",
        "reg" to "\u00AE",
        "trade" to "\u2122",
        "ndash" to "\u2013",
        "mdash" to "\u2014",
        "hellip" to "\u2026",
        "lsquo" to "\u2018",
        "rsquo" to "\u2019",
        "ldquo" to "\u201C",
        "rdquo" to "\u201D",
        "euro" to "\u20AC",
        "pound" to "\u00A3",
    )

    fun decode(value: String): String {
        if ('&' !in value) return value

        return entityPattern.replace(value) { match ->
            val entity = match.groupValues[1]

            val decoded = when {
                entity.startsWith("#x", ignoreCase = true) ->
                    decodeCodePoint(entity.substring(2), 16)

                entity.startsWith("#") ->
                    decodeCodePoint(entity.substring(1), 10)

                else -> namedEntities[entity]
            }

            decoded ?: match.value
        }
    }

    private fun decodeCodePoint(
        value: String,
        radix: Int,
    ): String? {
        val codePoint = value.toIntOrNull(radix) ?: return null

        if (!Character.isValidCodePoint(codePoint)) return null
        if (codePoint in 0xD800..0xDFFF) return null
        if (Character.isISOControl(codePoint)) return null

        return String(Character.toChars(codePoint))
    }
}
