package com.example

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

class CrosshairView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var crosshairColor: Int = Color.parseColor("#00FF88")
        set(value) {
            field = value
            invalidate()
        }

    var armLengthPx: Float = 24f
        set(value) {
            field = value
            invalidate()
        }

    var gapPx: Float = 8f
        set(value) {
            field = value
            invalidate()
        }

    var strokeWidthPx: Float = 3f
        set(value) {
            field = value
            invalidate()
        }

    var dotRadiusPx: Float = 3.5f
        set(value) {
            field = value
            invalidate()
        }

    var showCenterDot: Boolean = true
        set(value) {
            field = value
            invalidate()
        }

    var showOutline: Boolean = true
        set(value) {
            field = value
            invalidate()
        }

    var reticleOpacity: Float = 1f
        set(value) {
            field = value.coerceIn(0.1f, 1f)
            invalidate()
        }

    var crosshairStyle: CrosshairStyle = CrosshairStyle.CROSS
        set(value) {
            field = value
            invalidate()
        }

    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = Color.BLACK
    }

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val dotOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.BLACK
    }

    fun applySettings(settings: CrosshairSettings) {
        crosshairColor = runCatching { Color.parseColor(settings.colorHex) }
            .getOrElse { Color.parseColor("#00FF88") }
        armLengthPx = settings.armLengthPx
        gapPx = settings.gapPx
        strokeWidthPx = settings.strokeWidthPx
        dotRadiusPx = settings.dotRadiusPx
        showCenterDot = settings.showCenterDot
        showOutline = settings.showOutline
        reticleOpacity = settings.opacity
        crosshairStyle = settings.style
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val alphaInt = (reticleOpacity * 255f).toInt().coerceIn(25, 255)
        val outlineAlpha = (reticleOpacity * 195f).toInt().coerceIn(20, 220)

        strokePaint.color = crosshairColor
        strokePaint.alpha = alphaInt
        strokePaint.strokeWidth = strokeWidthPx

        outlinePaint.alpha = outlineAlpha
        outlinePaint.strokeWidth = strokeWidthPx + 2.6f

        dotPaint.color = crosshairColor
        dotPaint.alpha = alphaInt
        dotOutlinePaint.alpha = outlineAlpha

        when (crosshairStyle) {
            CrosshairStyle.CROSS -> drawOrthogonalArms(canvas, cx, cy, includeTop = true)
            CrosshairStyle.T_SHAPE -> drawOrthogonalArms(canvas, cx, cy, includeTop = false)
            CrosshairStyle.CIRCLE_DOT -> drawCircleReticle(canvas, cx, cy)
            CrosshairStyle.DIAGONAL_X -> drawDiagonalArms(canvas, cx, cy)
            CrosshairStyle.DOT -> Unit
        }

        if (showCenterDot || crosshairStyle == CrosshairStyle.DOT) {
            if (showOutline) {
                canvas.drawCircle(cx, cy, dotRadiusPx + 1.5f, dotOutlinePaint)
            }
            canvas.drawCircle(cx, cy, dotRadiusPx, dotPaint)
        }
    }

    private fun drawOrthogonalArms(canvas: Canvas, cx: Float, cy: Float, includeTop: Boolean) {
        val inner = gapPx
        val outer = gapPx + armLengthPx
        if (showOutline) {
            canvas.drawLine(cx - outer, cy, cx - inner, cy, outlinePaint)
            canvas.drawLine(cx + inner, cy, cx + outer, cy, outlinePaint)
            if (includeTop) {
                canvas.drawLine(cx, cy - outer, cx, cy - inner, outlinePaint)
            }
            canvas.drawLine(cx, cy + inner, cx, cy + outer, outlinePaint)
        }
        canvas.drawLine(cx - outer, cy, cx - inner, cy, strokePaint)
        canvas.drawLine(cx + inner, cy, cx + outer, cy, strokePaint)
        if (includeTop) {
            canvas.drawLine(cx, cy - outer, cx, cy - inner, strokePaint)
        }
        canvas.drawLine(cx, cy + inner, cx, cy + outer, strokePaint)
    }

    private fun drawDiagonalArms(canvas: Canvas, cx: Float, cy: Float) {
        val angles = doubleArrayOf(Math.PI / 4, 3 * Math.PI / 4, 5 * Math.PI / 4, 7 * Math.PI / 4)
        val inner = gapPx
        val outer = gapPx + armLengthPx
        for (angle in angles) {
            val dx = cos(angle).toFloat()
            val dy = sin(angle).toFloat()
            val x1 = cx + dx * inner
            val y1 = cy + dy * inner
            val x2 = cx + dx * outer
            val y2 = cy + dy * outer
            if (showOutline) {
                canvas.drawLine(x1, y1, x2, y2, outlinePaint)
            }
            canvas.drawLine(x1, y1, x2, y2, strokePaint)
        }
    }

    private fun drawCircleReticle(canvas: Canvas, cx: Float, cy: Float) {
        val radius = (gapPx + armLengthPx * 0.55f).coerceAtLeast(10f)
        if (showOutline) {
            canvas.drawCircle(cx, cy, radius, outlinePaint)
        }
        canvas.drawCircle(cx, cy, radius, strokePaint)
        val tickOuter = radius + armLengthPx * 0.35f
        val tickInner = radius - (armLengthPx * 0.14f).coerceAtMost(6f)
        if (showOutline) {
            canvas.drawLine(cx - tickOuter, cy, cx - tickInner, cy, outlinePaint)
            canvas.drawLine(cx + tickInner, cy, cx + tickOuter, cy, outlinePaint)
            canvas.drawLine(cx, cy - tickOuter, cx, cy - tickInner, outlinePaint)
            canvas.drawLine(cx, cy + tickInner, cx, cy + tickOuter, outlinePaint)
        }
        canvas.drawLine(cx - tickOuter, cy, cx - tickInner, cy, strokePaint)
        canvas.drawLine(cx + tickInner, cy, cx + tickOuter, cy, strokePaint)
        canvas.drawLine(cx, cy - tickOuter, cx, cy - tickInner, strokePaint)
        canvas.drawLine(cx, cy + tickInner, cx, cy + tickOuter, strokePaint)
    }
}
