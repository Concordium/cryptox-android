package com.concordium.wallet.ui.cis2

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Typeface
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.view.Gravity
import android.view.View
import android.widget.Toast
import androidx.core.view.isVisible
import com.concordium.wallet.R
import com.concordium.wallet.uicore.dialog.BaseDialogFragment

class RawMetadataDialog : BaseDialogFragment() {

    private val metaDataString: String by lazy {
        requireNotNull(arguments?.getString(RAW_METADATA)) {
            "Metadata is empty"
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.titleTextView.isVisible = false

        setViews(
            title = "",
            description = metaDataString,
            okButtonText = getString(R.string.cis_hide_token_cancel),
            cancelButtonText = getString(R.string.cis_copy_raw_metadata),
        )

        binding.cancelButton.setOnClickListener {
            copyRawMetadata()
        }

        with(binding.detailsTextView) {
            gravity = Gravity.START
            typeface = Typeface.MONOSPACE
            textSize = 13f

            maxHeight = (
                resources.displayMetrics.heightPixels * 0.65f
            ).toInt()

            isVerticalScrollBarEnabled = true
            isHorizontalScrollBarEnabled = false

            movementMethod =
                ScrollingMovementMethod.getInstance()
        }
    }

    private fun copyRawMetadata() {
        val clipboard = requireContext()
            .getSystemService(Context.CLIPBOARD_SERVICE)
            as ClipboardManager

        clipboard.setPrimaryClip(
            ClipData.newPlainText(
                getString(R.string.cis_copy_raw_metadata),
                metaDataString,
            )
        )

        Toast.makeText(
            requireContext(),
            R.string.cis_raw_metadata_copied,
            Toast.LENGTH_SHORT,
        ).show()
    }

    companion object {
        const val TAG = "RawMetadataDialog"
        private const val RAW_METADATA = "RAW_METADATA"

        fun newInstance(bundle: Bundle) = RawMetadataDialog().apply {
            arguments = bundle
        }

        fun setBundle(rawMetadata: String) = Bundle().apply {
            putString(RAW_METADATA, rawMetadata)
        }
    }
}
