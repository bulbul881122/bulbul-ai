package inc.`fun`.joyride.skydive

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.view.animation.PathInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import inc.`fun`.joyride.R
import kotlin.math.roundToInt

/**
 * A matte black card with an emerald label and a gold hairline. It rises from the bottom
 * edge, then reveals its words one by one. The text is laid out in full from the start, so
 * the card never changes size while it animates. It never intercepts touches.
 */
internal class SkydiveGreetingCard(context: Context) : LinearLayout(context) {
    private fun dp(v: Int) = (v * resources.displayMetrics.density).roundToInt()
    private val rise = PathInterpolator(.2f, 0f, 0f, 1f)
    private val label = TextView(context).apply {
        setText(R.string.bulbul_card_label)
        textSize = 11f
        letterSpacing = .24f
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        setTextColor(EMERALD)
        includeFontPadding = false
    }
    private val words = TextView(context).apply {
        textSize = 19f
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        setTextColor(Color.WHITE)
        setLineSpacing(dp(3).toFloat(), 1f)
        maxWidth = dp(320)
    }
    private val unrevealed = mutableListOf<ForegroundColorSpan>()
    private var message: SpannableString? = null
    private var revealed = 0
    private val reveal = object : Runnable {
        override fun run() {
            val text = message ?: return
            if (revealed < unrevealed.size) {
                text.removeSpan(unrevealed[revealed++])
                words.text = text
            }
            if (revealed < unrevealed.size) postDelayed(this, WORD_MS)
        }
    }
    private val dismissal = Runnable { dismiss() }

    init {
        orientation = VERTICAL
        visibility = INVISIBLE
        val header = LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(View(context).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(EMERALD)
                }
            }, dp(6), dp(6))
            addView(label, LayoutParams(WRAP_CONTENT, WRAP_CONTENT).apply { marginStart = dp(8) })
        }
        addView(header, LayoutParams(WRAP_CONTENT, WRAP_CONTENT))
        addView(words, LayoutParams(WRAP_CONTENT, WRAP_CONTENT).apply { topMargin = dp(8) })
        background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(0xf01d1633.toInt(), 0xf20c0a14.toInt())).apply {
            cornerRadius = dp(22).toFloat()
            setStroke(maxOf(1, dp(1)), 0x99a78bfa.toInt())
        }
        setPadding(dp(20), dp(16), dp(20), dp(18))
        elevation = dp(10).toFloat()
    }

    fun show(value: String) {
        if (!isAttachedToWindow || value.isBlank()) return
        removeCallbacks(reveal)
        removeCallbacks(dismissal)
        animate().cancel()
        val motion = ValueAnimator.areAnimatorsEnabled()
        val text = SpannableString(value.trim())
        unrevealed.clear()
        if (motion) {
            var start = -1
            for (i in 0..text.length) {
                val boundary = i == text.length || text[i] == ' '
                if (!boundary && start < 0) start = i
                if (boundary && start >= 0) {
                    val hidden = ForegroundColorSpan(Color.TRANSPARENT)
                    text.setSpan(hidden, start, i, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                    unrevealed.add(hidden)
                    start = -1
                }
            }
        }
        message = text
        revealed = 0
        words.text = text
        visibility = VISIBLE
        if (motion) {
            alpha = 0f
            translationY = dp(56).toFloat()
            animate().alpha(1f).translationY(0f).setDuration(420).setInterpolator(rise).start()
            postDelayed(reveal, 360)
        } else {
            alpha = 1f
            translationY = 0f
        }
        postDelayed(dismissal, HOLD_MS)
    }

    fun dismiss() {
        removeCallbacks(reveal)
        removeCallbacks(dismissal)
        if (visibility != VISIBLE) return
        if (!ValueAnimator.areAnimatorsEnabled()) {
            visibility = INVISIBLE
            return
        }
        animate().alpha(0f).translationY(dp(32).toFloat()).setDuration(260)
            .withEndAction { visibility = INVISIBLE }.start()
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(reveal)
        removeCallbacks(dismissal)
        animate().cancel()
        super.onDetachedFromWindow()
    }

    private companion object {
        const val WORD_MS = 130L
        const val HOLD_MS = 7_000L
        val EMERALD = 0xff34d399.toInt()
    }
}
