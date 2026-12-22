package com.example.lilpokedex.ui

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.fragment.app.FragmentActivity
import com.example.lilpokedex.R
import kotlin.math.PI
import kotlin.math.sin

object FavoriteCoinAnimator {

    fun play(activity: FragmentActivity, anchor: View, adding: Boolean) {
        val content = activity.findViewById<ViewGroup>(android.R.id.content) ?: return
        content.findViewWithTag<View>(TAG)?.let { previous -> content.removeView(previous) }

        val density = activity.resources.displayMetrics.density
        val size = (COIN_SIZE_DP * density).toInt()
        val icon = ImageView(activity).apply {
            tag = TAG
            contentDescription = null
            scaleType = ImageView.ScaleType.FIT_CENTER
            cameraDistance = CAMERA_DISTANCE_DP * density
            setImageResource(if (adding) R.drawable.ic_favorite_off else R.drawable.ic_favorite_on)
        }

        val anchorLocation = IntArray(2)
        anchor.getLocationInWindow(anchorLocation)
        val contentLocation = IntArray(2)
        content.getLocationInWindow(contentLocation)
        val params = FrameLayout.LayoutParams(size, size).apply {
            leftMargin = anchorLocation[0] - contentLocation[0] + (anchor.width - size) / 2
            topMargin = anchorLocation[1] - contentLocation[1] + (anchor.height - size) / 2
        }
        content.addView(icon, params)

        val endIcon = if (adding) R.drawable.ic_favorite_on else R.drawable.ic_favorite_off
        var swapped = false
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = COIN_DURATION_MS
            interpolator = LinearInterpolator()
            addUpdateListener { animation ->
                val progress = animation.animatedValue as Float
                val scale = 1f + COIN_SCALE_AMPLITUDE * sin(PI * progress).toFloat()
                icon.scaleX = scale
                icon.scaleY = scale
                icon.rotationX = COIN_ROTATION_DEGREES * progress
                if (!swapped && progress >= COIN_FACE_SWAP_PROGRESS) {
                    swapped = true
                    icon.setImageResource(endIcon)
                }
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    content.removeView(icon)
                }

                override fun onAnimationCancel(animation: Animator) {
                    content.removeView(icon)
                }
            })
            start()
        }
    }

    private const val TAG = "favorite_coin_overlay"
    private const val COIN_SIZE_DP = 44
    private const val COIN_DURATION_MS = 650L
    private const val COIN_SCALE_AMPLITUDE = 0.9f
    private const val COIN_ROTATION_DEGREES = 720f
    private const val COIN_FACE_SWAP_PROGRESS = 0.5f
    private const val CAMERA_DISTANCE_DP = 1200
}
