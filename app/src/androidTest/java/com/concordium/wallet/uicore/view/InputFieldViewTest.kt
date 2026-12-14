package com.concordium.wallet.uicore.view

import android.view.ContextThemeWrapper
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.concordium.wallet.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InputFieldViewTest {

    private fun verifySearchCalls(
        expected: Int,
        action: (EditText) -> Unit,
    ) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        var searchCalls = 0

        instrumentation.runOnMainSync {
            val context = ContextThemeWrapper(
                instrumentation.targetContext,
                R.style.MW24_Screen,
            )

            val inputField = InputFieldView(context)
            val editText = inputField.findViewById<EditText>(R.id.edittext)

            inputField.setOnSearchDoneListener {
                searchCalls++
            }

            action(editText)

        }

        assertEquals(expected, searchCalls)
    }

    @Test
    fun imeDoneTriggersSearchOnce() {
        verifySearchCalls(1) {
            it.onEditorAction(EditorInfo.IME_ACTION_DONE)
        }
    }

    @Test
    fun hardwareEnterTriggersSearch() {
        verifySearchCalls(1) {
            it.onKeyDown(
                KeyEvent.KEYCODE_ENTER,
                KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER),
            )
        }
    }

    @Test
    fun hardwareEnterDownAndUpTriggersSearchOnce() {
        verifySearchCalls(1) {
            it.onKeyDown(
                KeyEvent.KEYCODE_ENTER,
                KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER),
            )
            it.onKeyUp(
                KeyEvent.KEYCODE_ENTER,
                KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER),
            )
        }
    }

    @Test
    fun repeatedHardwareEnterDoesNotTriggerAdditionalSearch() {
        verifySearchCalls(1) {
            it.onKeyDown(
                KeyEvent.KEYCODE_ENTER,
                KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER),
            )
            it.onKeyDown(
                KeyEvent.KEYCODE_ENTER,
                KeyEvent(
                    0L,
                    0L,
                    KeyEvent.ACTION_DOWN,
                    KeyEvent.KEYCODE_ENTER,
                    1,
                ),
            )
            it.onKeyUp(
                KeyEvent.KEYCODE_ENTER,
                KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER),
            )
        }
    }

    @Test
    fun hardwareEnterUpDoesNotTriggerSearch() {
        verifySearchCalls(0) {
            it.onKeyUp(
                KeyEvent.KEYCODE_ENTER,
                KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER),
            )
        }
    }

    @Test
    fun unrelatedImeActionDoesNotTriggerSearch() {
        verifySearchCalls(0) {
            it.onEditorAction(EditorInfo.IME_ACTION_NEXT)
        }
    }

    @Test
    fun twoSeparateEnterPressesTriggerTwoSearches() {
        verifySearchCalls(2) {
            repeat(2) { _ ->
                it.onKeyDown(
                    KeyEvent.KEYCODE_ENTER,
                    KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER),
                )
                it.onKeyUp(
                    KeyEvent.KEYCODE_ENTER,
                    KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER),
                )
            }
        }
    }
}
