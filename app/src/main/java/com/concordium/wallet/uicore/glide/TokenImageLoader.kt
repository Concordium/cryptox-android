package com.concordium.wallet.uicore.glide

import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import com.bumptech.glide.RequestBuilder
import com.bumptech.glide.RequestManager
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.EncodeStrategy
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.concordium.wallet.data.model.WithThumbnail
import com.concordium.wallet.util.IpfsGatewayFallback

object TokenImageLoader {

    // Cache original remote data and transformed resources
    // without requiring a resource encoder for SVG images.
    private val TOKEN_DISK_CACHE_STRATEGY = object : DiskCacheStrategy() {

        override fun isDataCacheable(
            dataSource: DataSource,
        ): Boolean =
            DiskCacheStrategy.AUTOMATIC.isDataCacheable(dataSource)

        override fun isResourceCacheable(
            isFromAlternateCacheKey: Boolean,
            dataSource: DataSource,
            encodeStrategy: EncodeStrategy,
        ): Boolean =
            encodeStrategy == EncodeStrategy.TRANSFORMED &&
                dataSource != DataSource.RESOURCE_DISK_CACHE &&
                dataSource != DataSource.MEMORY_CACHE

        override fun decodeCachedResource(): Boolean = true

        override fun decodeCachedData(): Boolean = true
    }

    fun getImageUrls(token: WithThumbnail): List<String> =
        token.imageUrls
            .flatMap { IpfsGatewayFallback.getUrls(it) }
            .distinct()

    fun buildImageRequest(
        requestManager: RequestManager,
        urls: List<String>,
        imageSize: Int,
        @DrawableRes errorResId: Int? = null,
    ): RequestBuilder<Drawable> {
        require(urls.isNotEmpty())

        var networkRequest: RequestBuilder<Drawable>? = null

        for (url in urls.asReversed()) {
            val nextRequest = createRequest(
                requestManager,
                url,
                imageSize,
            )

            val previousRequest = networkRequest

            if (previousRequest != null) {
                nextRequest.error(previousRequest)
            } else if (errorResId != null) {
                nextRequest.error(errorResId)
            }

            networkRequest = nextRequest
        }

        // Try all cached candidates before making network requests.
        var request = requireNotNull(networkRequest)

        for (url in urls.asReversed()) {
            request = createRequest(
                requestManager,
                url,
                imageSize,
            )
                .onlyRetrieveFromCache(true)
                .error(request)
        }

        return request
    }

    private fun createRequest(
        requestManager: RequestManager,
        url: String,
        imageSize: Int,
    ): RequestBuilder<Drawable> =
        requestManager
            .asDrawable()
            .load(url)
            .override(imageSize, imageSize)
            .fitCenter()
            .diskCacheStrategy(TOKEN_DISK_CACHE_STRATEGY)
}
