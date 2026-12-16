package com.concordium.wallet.ui.cis2

import android.content.Context
import android.graphics.drawable.Drawable
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.RequestBuilder
import com.bumptech.glide.request.Request
import com.bumptech.glide.request.target.Target
import com.concordium.wallet.R
import com.concordium.wallet.data.model.CCDToken
import com.concordium.wallet.data.model.Token
import com.concordium.wallet.data.model.WithThumbnail
import com.concordium.wallet.uicore.glide.TokenImageLoader
import com.concordium.wallet.uicore.view.ThemedCircularProgressDrawable

class TokenIconView(
    private val iconImageView: ImageView,
) {
    private val context: Context
        get() = iconImageView.context

    private val iconSize: Int =
        context.resources.getDimensionPixelSize(
            R.dimen.cis_token_icon_size
        )

    private val loadingPlaceholder by lazy {
        ThemedCircularProgressDrawable(context)
    }

    private var lastImageUrls: List<String> = emptyList()
    private var thumbnailTarget: Target<Drawable>? = null
    private var thumbnailRequest: Request? = null

    private fun resetThumbnailState() {
        lastImageUrls = emptyList()
        thumbnailTarget = null
        thumbnailRequest = null
    }

    fun showTokenIcon(token: Token) {
        when (token) {
            is CCDToken -> {
                resetThumbnailState()

                Glide.with(context)
                    .load(R.drawable.mw24_ic_ccd)
                    .into(iconImageView)
            }

            is WithThumbnail -> {
                val urls = TokenImageLoader.getImageUrls(token)
                val previousRequest = thumbnailRequest

                // Keep successful or running requests for the same URL list.
                // Failed or cleared requests can be retried.
                if (
                    urls == lastImageUrls &&
                    previousRequest != null &&
                    thumbnailTarget?.request === previousRequest &&
                    (previousRequest.isComplete || previousRequest.isRunning)
                ) {
                    return
                }

                resetThumbnailState()
                lastImageUrls = urls

                val target = buildImageRequest(urls)
                    .placeholder(loadingPlaceholder)
                    .error(R.drawable.mw24_ic_token_placeholder)
                    .into(iconImageView)

                thumbnailTarget = target
                thumbnailRequest = target.request
            }

            else -> {
                resetThumbnailState()

                Glide.with(context)
                    .load(R.drawable.mw24_ic_token_placeholder)
                    .into(iconImageView)
            }
        }
    }

    private fun buildImageRequest(
        urls: List<String>,
    ): RequestBuilder<Drawable> {
        val requestManager = Glide.with(context)

        if (urls.isEmpty()) {
            return requestManager
                .load(R.drawable.mw24_ic_token_placeholder)
        }

        return TokenImageLoader.buildImageRequest(
            requestManager = requestManager,
            urls = urls,
            imageSize = iconSize,
            errorResId = R.drawable.mw24_ic_token_placeholder,
        )
    }
}
