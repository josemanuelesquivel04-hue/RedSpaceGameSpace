package com.redspace.gamespace

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View

class CrosshairView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 4f
        style = Paint.Style.STROKE
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val color = ConfigManager.getCrosshairColor(context)
        paint.color = color
        dotPaint.color = color

        val cx = width / 2f
        val cy = height / 2f
        val r = width * 0.35f

        canvas.drawCircle(cx, cy, 4f, dotPaint)
        canvas.drawLine(cx - r, cy, cx - 8f, cy, paint)
        canvas.drawLine(cx + 8f, cy, cx + r, cy, paint)
        canvas.drawLine(cx, cy - r, cx, cy - 8f, paint)
        canvas.drawLine(cx, cy + 8f, cx, cy + r, paint)
    }
}

class JoyRingView(context: Context) : View(context) {
    private val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x9900E5FF.toInt()
        strokeWidth = 4f
        style = Paint.Style.STROKE
    }
    private val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x55FF2A55.toInt()
        strokeWidth = 3f
        style = Paint.Style.STROKE
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val radius = (minOf(width, height) / 2f) - 6f
        canvas.drawCircle(cx, cy, radius, outerPaint)
        canvas.drawCircle(cx, cy, radius * 0.55f, innerPaint)
    }
}
