package com.example.scoretracker.ui.util

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import android.widget.ImageView

/**
 * Draws a circular avatar with the player's initials when no photo is available.
 * Each player gets a consistent color from a fixed palette based on their avatarColorIndex.
 */
object AvatarHelper {

    data class AvatarColor(val bg: Int, val text: Int)

    // Palette matches the prototype UI colors
    private val palette = listOf(
        AvatarColor(Color.parseColor("#0D2B28"), Color.parseColor("#46F0D2")), // teal
        AvatarColor(Color.parseColor("#2B1A0D"), Color.parseColor("#FBE2B4")), // warm
        AvatarColor(Color.parseColor("#1A0D2B"), Color.parseColor("#C57BF5")), // purple
        AvatarColor(Color.parseColor("#0D1A2B"), Color.parseColor("#7BB8F5")), // blue
        AvatarColor(Color.parseColor("#2B0D1A"), Color.parseColor("#F57BB8")), // pink
        AvatarColor(Color.parseColor("#1A2B0D"), Color.parseColor("#B8F57B")), // green
    )

    fun getColor(index: Int): AvatarColor = palette[index % palette.size]

    /**
     * Sets a circular initials drawable on the given ImageView.
     */
    fun setInitialsAvatar(imageView: ImageView, name: String, colorIndex: Int) {
        val (bgColor, textColor) = getColor(colorIndex)
        val initials = extractInitials(name)
        imageView.setImageDrawable(InitialsDrawable(initials, bgColor, textColor))
    }

    private fun extractInitials(name: String): String {
        val parts = name.trim().split(" ")
        return when {
            parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
            parts[0].length >= 2 -> parts[0].take(2).uppercase()
            else -> parts[0].first().uppercase()
        }
    }

    // ── Drawable ──────────────────────────────────────────────────────────────

    class InitialsDrawable(
        private val initials: String,
        private val bgColor: Int,
        private val textColor: Int
    ) : Drawable() {

        private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style     = Paint.Style.FILL
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        override fun draw(canvas: Canvas) {
            val bounds = bounds
            val cx = bounds.exactCenterX()
            val cy = bounds.exactCenterY()
            val radius = minOf(bounds.width(), bounds.height()) / 2f

            // Background circle
            bgPaint.color = bgColor
            canvas.drawCircle(cx, cy, radius, bgPaint)

            // Text
            textPaint.color = textColor
            textPaint.textSize = radius * 0.72f
            val textY = cy - (textPaint.descent() + textPaint.ascent()) / 2f
            canvas.drawText(initials, cx, textY, textPaint)
        }

        override fun setAlpha(alpha: Int) { bgPaint.alpha = alpha; textPaint.alpha = alpha }
        override fun setColorFilter(cf: ColorFilter?) { /* no-op */ }
        @Deprecated("Deprecated in Java")
        override fun getOpacity() = PixelFormat.TRANSLUCENT
    }
}