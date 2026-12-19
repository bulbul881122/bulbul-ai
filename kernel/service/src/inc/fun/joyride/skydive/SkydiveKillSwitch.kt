package inc.`fun`.joyride.skydive

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.WindowManager
import android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
import android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
import android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
import android.view.WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
import android.widget.TextView
import inc.`fun`.joyride.R
import kotlin.math.roundToInt

/**
 * The one touchable piece of the overlay: a small Stop pill that ends the session at once,
 * which closes the call and stops screen and microphone capture. It is its own window, so
 * the rest of the overlay can stay untouchable.
 */
internal class SkydiveKillSwitch(
    private val context: Context, private val wm: WindowManager, topInset: Int, onStop: () -> Unit,
) : AutoCloseable {
    private fun dp(v: Int) = (v * context.resources.displayMetrics.density).roundToInt()

    private val pill = TextView(context).apply {
        text = context.getString(R.string.kill_switch)
        contentDescription = context.getString(R.string.kill_switch_description)
        textSize = 13f
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        setTextColor(Color.WHITE)
        includeFontPadding = false
        gravity = Gravity.CENTER
        background = GradientDrawable().apply {
            setColor(0xf20c0a14.toInt())
            cornerRadius = dp(22).toFloat()
            setStroke(maxOf(1, dp(1)), 0x99a78bfa.toInt())
        }
        val square = GradientDrawable().apply {
            setColor(0xffef4444.toInt())
            cornerRadius = dp(2).toFloat()
        }
        square.setBounds(0, 0, dp(10), dp(10))
        setCompoundDrawables(square, null, null, null)
        compoundDrawablePadding = dp(7)
        setPadding(dp(14), dp(6), dp(16), dp(6))
        minHeight = dp(36)
        setOnClickListener { onStop() }
    }

    init {
        val params = WindowManager.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT, TYPE_ACCESSIBILITY_OVERLAY,
            FLAG_NOT_FOCUSABLE or FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.END
            x = dp(12)
            y = topInset + dp(6)
            setFitInsetsTypes(0)
            layoutInDisplayCutoutMode = LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            title = "Bulbul stop"
        }
        wm.addView(pill, params)
    }

    override fun close() {
        if (pill.parent != null) wm.removeViewImmediate(pill)
    }
}
