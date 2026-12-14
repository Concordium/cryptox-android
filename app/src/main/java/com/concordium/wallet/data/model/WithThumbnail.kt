package com.concordium.wallet.data.model

interface WithThumbnail {

    val thumbnailUrl: String?

    val imageUrls: List<String>
        get() = listOfNotNull(
            thumbnailUrl?.takeIf(String::isNotBlank),
        )
}
