package com.example.mindmatch

import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.PixelFormat
import android.graphics.drawable.Animatable
import android.graphics.drawable.Drawable
import com.airbnb.lottie.LottieAnimationView
import com.airbnb.lottie.LottieDrawable

class LottiePlaceholder(context: Context, rawResId: Int) : Drawable(), Animatable {

    private val lottieDrawable = LottieDrawable().apply {
        val lottieAnimationView = LottieAnimationView(context)
        lottieAnimationView.setAnimation(rawResId)
        lottieAnimationView.buildDrawingCache()
        composition = lottieAnimationView.composition
        repeatCount = LottieDrawable.INFINITE
    }

    init {
        lottieDrawable.callback = object : Callback {
            override fun invalidateDrawable(who: Drawable) {
                invalidateSelf()
            }
            override fun scheduleDrawable(who: Drawable, what: Runnable, `when`: Long) {
                scheduleSelf(what, `when`)
            }
            override fun unscheduleDrawable(who: Drawable, what: Runnable) {
                unscheduleSelf(what)
            }
        }
    }

    override fun draw(canvas: Canvas) {
        lottieDrawable.bounds = bounds
        lottieDrawable.draw(canvas)
    }

    override fun setAlpha(alpha: Int) {
        lottieDrawable.alpha = alpha
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        lottieDrawable.colorFilter = colorFilter
    }

    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

    override fun start() {
        lottieDrawable.playAnimation()
    }

    override fun stop() {
        lottieDrawable.stop()
    }

    override fun isRunning(): Boolean = lottieDrawable.isAnimating
}