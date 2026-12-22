package com.example.lilpokedex.ui

import android.graphics.Color
import androidx.core.content.ContextCompat
import com.example.lilpokedex.R
import com.google.android.material.card.MaterialCardView

object FavoriteCardStyle {

    fun apply(card: MaterialCardView, isFavorite: Boolean) {
        val density = card.resources.displayMetrics.density
        if (isFavorite) {
            val gold = ContextCompat.getColor(card.context, R.color.favorite_gold)
            card.strokeColor = gold
            card.strokeWidth = (STROKE_WIDTH_DP * density).toInt()
            card.cardElevation = ELEVATION_FAVORITE_DP * density
            card.outlineSpotShadowColor = gold
            card.outlineAmbientShadowColor = gold
        } else {
            card.strokeWidth = 0
            card.strokeColor = Color.TRANSPARENT
            card.cardElevation = ELEVATION_DEFAULT_DP * density
            card.outlineSpotShadowColor = Color.BLACK
            card.outlineAmbientShadowColor = Color.BLACK
        }
    }

    private const val STROKE_WIDTH_DP = 2
    private const val ELEVATION_FAVORITE_DP = 8
    private const val ELEVATION_DEFAULT_DP = 1
}
