package com.concordium.wallet.uicore.view

import android.content.Context
import android.graphics.drawable.Drawable
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.concordium.wallet.R
import com.concordium.wallet.databinding.ViewMw24InputFieldBinding
import com.concordium.wallet.util.KeyboardUtil.showKeyboard

class InputFieldView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : FrameLayout(context, attrs, defStyleAttr) {

    private val binding: ViewMw24InputFieldBinding =
        ViewMw24InputFieldBinding.inflate(LayoutInflater.from(context), this, true)

    private var iconTextEmpty: Drawable? = null
    private var iconTextFilled: Drawable? = null
    private var afterTextChanged: ((Editable?) -> Unit)? = null
    private var onFocusChange: ((Boolean) -> Unit)? = null

    init {
        context.theme.obtainStyledAttributes(attrs, R.styleable.InputFieldView, 0, 0).apply {
            try {
                binding.label.text = getString(R.styleable.InputFieldView_labelText) ?: "Label"

                iconTextEmpty = getDrawable(R.styleable.InputFieldView_iconTextEmpty)
                iconTextFilled = getDrawable(R.styleable.InputFieldView_iconTextFilled)

                binding.searchIcon.setImageDrawable(iconTextEmpty)
                binding.clearIcon.setImageDrawable(
                    iconTextFilled ?: ContextCompat.getDrawable(
                        context,
                        R.drawable.mw24_ic_dialog_close
                    )
                )

            } finally {
                recycle()
            }
        }

        binding.edittext.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateIconFromText(s)
            }

            override fun afterTextChanged(s: Editable?) {
                afterTextChanged?.invoke(s)
            }
        })

        // Initial icon state
        updateIconFromText(binding.edittext.text)

        binding.edittext.setOnFocusChangeListener { _, hasFocus ->
            binding.root.isActivated = hasFocus
            onFocusChange?.invoke(hasFocus)
        }

        binding.root.setOnClickListener {
            showKeyboard(context, binding.edittext)
        }

        binding.clearIcon.setOnClickListener { clearSearchText() }
    }

    private fun updateIconFromText(text: CharSequence?) {
        binding.clearIcon.isVisible = isEnabled && !text.isNullOrEmpty()
    }

    private fun clearSearchText() {
        binding.edittext.setText("")
    }

    fun updateSearchIconFromText(text: CharSequence?) {
        binding.searchIcon.isVisible = isEnabled && text.isNullOrEmpty()
    }

    fun setLabelText(text: String) {
        binding.label.text = text
    }

    fun setIconTextEmpty(drawable: Drawable) {
        iconTextEmpty = drawable
        updateIconFromText(binding.edittext.text)
    }

    fun setIconTextFilled(drawable: Drawable) {
        iconTextFilled = drawable
        updateIconFromText(binding.edittext.text)
    }

    fun getText(): String = binding.edittext.text.toString()

    fun setText(text: String) = with(binding.edittext) {
        if (selectionEnd == (this.text?.length ?: 0)) {
            setText(text)
            setSelection(text.length)
        } else {
            setTextKeepState(text)
        }
    }

    fun setSearchListener(listener: OnClickListener) {
        binding.searchIcon.setOnClickListener(listener)
    }

    fun setClearListener(listener: OnClickListener) {
        binding.clearIcon.setOnClickListener(listener)
    }

    fun setTextChangeListener(textListener: TextWatcher) {
        binding.edittext.addTextChangedListener(textListener)
    }

    fun setTextChangeListener(afterTextChanged: (Editable?) -> Unit) {
        this.afterTextChanged = afterTextChanged
    }

    fun setInputType(inputType: Int) {
        binding.edittext.inputType = inputType
    }

    fun setOnSearchDoneListener(listener: () -> Unit) {
        binding.edittext.setOnEditorActionListener { _, actionId, event ->
            val isImeDone = event == null &&
                actionId == android.view.inputmethod.EditorInfo.IME_ACTION_DONE

            val isEnterKey = event != null &&
                (event.keyCode == android.view.KeyEvent.KEYCODE_ENTER ||
                    event.keyCode == android.view.KeyEvent.KEYCODE_NUMPAD_ENTER)

            when {
                isImeDone -> {
                    listener.invoke()
                    true
                }

                isEnterKey -> {
                    if (event.action == android.view.KeyEvent.ACTION_DOWN &&
                        event.repeatCount == 0
                    ) {
                        listener.invoke()
                    }
                    true
                }

                else -> false
            }
        }
    }

    fun setOnFocusChangeListener(listener: (Boolean) -> Unit) {
        this.onFocusChange = listener
    }

    override fun setEnabled(enabled: Boolean) {
        super.setEnabled(enabled)
        binding.root.isEnabled = enabled
        binding.label.isEnabled = enabled
        binding.edittext.isEnabled = enabled
    }
}
