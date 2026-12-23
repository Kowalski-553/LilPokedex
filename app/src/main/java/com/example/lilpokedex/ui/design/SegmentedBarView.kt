package com.example.lilpokedex.ui.design

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.lilpokedex.R
import kotlin.math.roundToInt
import kotlin.math.tan

/** Шкала характеристики: 12 сегментов-параллелограммов (наклон 20°), 1 сегмент = 10 единиц. */
class SegmentedBarView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val on = Paint(Paint.ANTI_ALIAS_FLAG)
    private val off = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.app_segment_off)
    }
    private val path = Path()
    private var filled = 0
    private val d = resources.displayMetrics.density

    fun setStat(value: Int, color: Int) {
        on.color = color
        filled = (value / 10f).roundToInt().coerceIn(0, SEGMENTS)
        invalidate()
    }

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        setMeasuredDimension(
            getDefaultSize(suggestedMinimumWidth, widthSpec),
            resolveSize((8 * d).toInt(), heightSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        val h = height.toFloat()
        val skew = h / 2f * tan(Math.toRadians(20.0)).toFloat()
        val gap = 3 * d
        val segW = (width - 2 * skew - gap * (SEGMENTS - 1)) / SEGMENTS
        for (i in 0 until SEGMENTS) {
            val x = skew + i * (segW + gap)
            path.reset()
            path.moveTo(x + skew, 0f)
            path.lineTo(x + segW + skew, 0f)
            path.lineTo(x + segW - skew, h)
            path.lineTo(x - skew, h)
            path.close()
            canvas.drawPath(path, if (i < filled) on else off)
        }
    }

    private companion object { const val SEGMENTS = 12 }
}
