package com.concordium.wallet.ui.cis2

import android.graphics.Color
import android.graphics.Matrix
import android.graphics.drawable.Animatable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.PictureDrawable
import android.view.View
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.concordium.wallet.R
import com.concordium.wallet.data.model.Token
import com.concordium.wallet.data.model.WithThumbnail
import com.concordium.wallet.uicore.glide.TokenImageLoader

class TokenBackgroundView(
    private val imageView: ImageView,
    private val overlayView: View,
    private val cards: List<View>,
) {
    private companion object {
        const val IMAGE_SIZE = 768
        const val IMAGE_ALPHA = 1f
        const val OVERLAY_ALPHA = 0.55f
        const val FADE_DURATION_MS = 300L
        const val CARD_ALPHA = 199
    }

    private val requestManager = Glide.with(imageView)
    private var target: CustomTarget<Drawable>? = null

    fun showTokenBackground(token: Token) {
        clear()

        val urls = (token as? WithThumbnail)
            ?.let(TokenImageLoader::getImageUrls)
            .orEmpty()

        if (urls.isEmpty()) return

        val backgroundColor = ContextCompat.getColor(
            imageView.context,
            R.color.mw24_main_background,
        )
        val darkOverlay = Color.argb(
            (255 * OVERLAY_ALPHA).toInt(),
            Color.red(backgroundColor),
            Color.green(backgroundColor),
            Color.blue(backgroundColor),
        )

        overlayView.background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                darkOverlay,
                Color.argb(
                    190,
                    Color.red(backgroundColor),
                    Color.green(backgroundColor),
                    Color.blue(backgroundColor),
                ),
                backgroundColor,
            ),
        )
        overlayView.alpha = 1f

        target = object : CustomTarget<Drawable>(
            IMAGE_SIZE,
            IMAGE_SIZE,
        ) {
            override fun onResourceReady(
                resource: Drawable,
                transition: Transition<in Drawable>?,
            ) {
                imageView.setLayerType(
                    if (resource is PictureDrawable) {
                        View.LAYER_TYPE_SOFTWARE
                    } else {
                        View.LAYER_TYPE_NONE
                    },
                    null,
                )

                imageView.setImageDrawable(resource)
                imageView.alpha = 0f
                imageView.visibility = View.VISIBLE
                overlayView.visibility = View.VISIBLE
                setCardsTransparent(true)

                (resource as? Animatable)?.start()

                imageView.post {
                    if (imageView.visibility == View.VISIBLE) {
                        positionBackgroundImage()
                    }
                }

                imageView.animate()
                    .alpha(IMAGE_ALPHA)
                    .setDuration(FADE_DURATION_MS)
                    .start()
            }

            override fun onStart() {
                (imageView.drawable as? Animatable)?.start()
            }

            override fun onStop() {
                (imageView.drawable as? Animatable)?.stop()
            }

            override fun onLoadFailed(errorDrawable: Drawable?) {
                hideBackground()
            }

            override fun onLoadCleared(placeholder: Drawable?) {
                hideBackground()
            }
        }

        TokenImageLoader.buildImageRequest(
            requestManager = requestManager,
            urls = urls,
            imageSize = IMAGE_SIZE,
        ).into(requireNotNull(target))
    }

    private fun positionBackgroundImage() {
        val drawable = imageView.drawable ?: return

        val viewWidth = imageView.width.toFloat()
        val viewHeight = imageView.height.toFloat()

        if (viewWidth <= 0f || viewHeight <= 0f) return

        val sourceWidth = drawable.intrinsicWidth.toFloat()
        val sourceHeight = drawable.intrinsicHeight.toFloat()

        if (sourceWidth <= 0f || sourceHeight <= 0f) return

        val targetSize = viewWidth * 0.95f

        val scale = targetSize / maxOf(
            sourceWidth,
            sourceHeight,
        )

        val scaledWidth = sourceWidth * scale
        val scaledHeight = sourceHeight * scale

        val offsetX = viewWidth - scaledWidth * 0.82f
        val offsetY = -scaledHeight * 0.12f

        imageView.imageMatrix = Matrix().apply {
            setScale(scale, scale)
            postTranslate(offsetX, offsetY)
        }
    }

    private fun setCardsTransparent(transparent: Boolean) {
        cards.forEach { card ->
            card.background?.mutate()?.alpha =
                if (transparent) CARD_ALPHA else 255
        }
    }

    private fun hideBackground() {
        setCardsTransparent(false)
        imageView.animate().cancel()
        (imageView.drawable as? Animatable)?.stop()
        imageView.setImageDrawable(null)
        imageView.setLayerType(View.LAYER_TYPE_NONE, null)
        imageView.visibility = View.GONE
        overlayView.visibility = View.GONE
    }

    fun clear() {
        target?.let { requestManager.clear(it) }
        target = null
        hideBackground()
    }
}
