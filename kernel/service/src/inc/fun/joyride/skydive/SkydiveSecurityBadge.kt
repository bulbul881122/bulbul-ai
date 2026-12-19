package inc.`fun`.joyride.skydive

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.TextView
import inc.`fun`.joyride.R
import kotlin.math.roundToInt

/** A small "Bulbul Paused" pill. It never intercepts touches. */
internal class SkydiveSecurityBadge(context: Context) : TextView(context) {
    private fun dp(v: Int) = (v * resources.displayMetrics.density).roundToInt()

    init {
        visibility = GONE
        setText(R.string.paused_badge)
        textSize = 13f
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        setTextColor(Color.WHITE)
        includeFontPadding = false
        gravity = Gravity.CENTER
        background = GradientDrawable().apply {
            setColor(0xf20c0a14.toInt())
            cornerRadius = dp(20).toFloat()
            setStroke(maxOf(1, dp(1)), 0x99a78bfa.toInt())
        }
        val lock = requireNotNull(context.getDrawable(R.drawable.paused_lock))
        lock.setBounds(0, 0, dp(14), dp(14))
        setCompoundDrawables(lock, null, null, null)
        compoundDrawablePadding = dp(7)
        setPadding(dp(14), dp(7), dp(16), dp(7))
        minimumHeight = dp(32)
    }

    fun paused(on: Boolean) {
        visibility = if (on) VISIBLE else GONE
    }
}
