package io.shiftai.travelsmart.util

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatButton

/**
 * Button with a busy state, used on the sign-in and sign-up screens.
 * Replaces br.com.simplepass:loading-button-android, which was only published on JCenter
 * and can no longer be downloaded. Keeps the same two methods, so the calling code is unchanged.
 */
class LoadingButton @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = android.R.attr.buttonStyle,
) : AppCompatButton(context, attrs, defStyleAttr) {

    private var idleText: CharSequence? = null

    /** Shows the busy state and blocks further taps. */
    fun startAnimation() {
        if (idleText == null) idleText = text
        isEnabled = false
        text = "Please wait…"
    }

    /** Returns to the normal state. */
    fun revertAnimation() {
        idleText?.let { text = it }
        idleText = null
        isEnabled = true
    }
}
