package com.example.lilpokedex.ui.design

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.util.TypedValue
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import com.example.lilpokedex.R
import com.google.android.material.shape.CornerFamily
import com.google.android.material.shape.MaterialShapeDrawable
import com.google.android.material.shape.ShapeAppearanceModel

/** Цвет стихии по имени типа из API (normal, fire, water ...). */
object TypeColors {
    private val map = mapOf(
        "normal" to R.color.type_normal, "fire" to R.color.type_fire,
        "water" to R.color.type_water, "electric" to R.color.type_electric,
        "grass" to R.color.type_grass, "ice" to R.color.type_ice,
        "fighting" to R.color.type_fighting, "poison" to R.color.type_poison,
        "ground" to R.color.type_ground, "flying" to R.color.type_flying,
        "psychic" to R.color.type_psychic, "bug" to R.color.type_bug,
        "rock" to R.color.type_rock, "ghost" to R.color.type_ghost,
        "dragon" to R.color.type_dragon, "dark" to R.color.type_dark,
        "steel" to R.color.type_steel, "fairy" to R.color.type_fairy,
    )

    fun color(context: Context, type: String?): Int =
        ContextCompat.getColor(context, map[type?.lowercase()] ?: R.color.type_unknown)
}

private fun Context.dp(value: Float): Float =
    TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)

/**
 * Круглая рамка артворка в цвете стихии: кольцо 3dp + внешнее свечение 4dp (alpha 15%).
 * Размер ImageView задаёт диаметр. Картинка лежит внутри с отступом 16dp.
 */
fun ImageView.applyArtworkRing(color: Int) {
    fun oval(strokeDp: Float, c: Int) = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(Color.TRANSPARENT)
        setStroke(context.dp(strokeDp).toInt(), c)
    }
    val glow = oval(4f, ColorUtils.setAlphaComponent(color, 38))
    val ring = oval(3f, color)
    val inset = context.dp(4f).toInt()
    background = LayerDrawable(arrayOf(glow, ring)).apply { setLayerInset(1, inset, inset, inset, inset) }
    val pad = context.dp(16f).toInt()
    setPadding(pad, pad, pad, pad)
}

/** Бейдж стихии: прозрачный фон, рамка 1dp и текст в цвете стихии, срезанные углы 6dp. */
fun TextView.applyTypeChip(type: String) {
    val color = TypeColors.color(context, type)
    val cut = context.dp(6f)
    val shape = ShapeAppearanceModel.builder()
        .setTopRightCorner(CornerFamily.CUT, cut)
        .setBottomLeftCorner(CornerFamily.CUT, cut)
        .build()
    background = MaterialShapeDrawable(shape).apply {
        fillColor = ColorStateList.valueOf(Color.TRANSPARENT)
        strokeColor = ColorStateList.valueOf(color)
        strokeWidth = context.dp(1f)
    }
    setTextColor(color)
    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
    isAllCaps = false
    val h = context.dp(12f).toInt()
    val v = context.dp(4f).toInt()
    setPadding(h, v, h, v)
    text = type.replaceFirstChar { it.uppercase() }
}
