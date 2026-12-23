package com.example.lilpokedex.ui.design

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import kotlin.math.tan

/** Полоса «шансов на победу»: две наклонные части разных цветов. share — доля левой части (0..1). */
class SkewSplitBarView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val left = Paint(Paint.ANTI_ALIAS_FLAG)
    private val right = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private var share = 0.5f
    private val d = resources.displayMetrics.density

    fun setShares(leftShare: Float, leftColor: Int, rightColor: Int) {
        share = leftShare.coerceIn(0f, 1f)
        left.color = leftColor
        right.color = rightColor
        invalidate()
    }

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        setMeasuredDimension(
            getDefaultSize(suggestedMinimumWidth, widthSpec),
            resolveSize((14 * d).toInt(), heightSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        val h = height.toFloat()
        val skew = h / 2f * tan(Math.toRadians(20.0)).toFloat()
        val gap = 3 * d
        val usable = width - 2 * skew - gap
        val leftW = usable * share
        fun part(x: Float, w: Float, p: Paint) {
            if (w <= 0f) return
            path.reset()
            path.moveTo(x + skew, 0f); path.lineTo(x + w + skew, 0f)
            path.lineTo(x + w - skew, h); path.lineTo(x - skew, h); path.close()
            canvas.drawPath(path, p)
        }
        part(skew, leftW, left)
        part(skew + leftW + gap, usable - leftW, right)
    }
}
