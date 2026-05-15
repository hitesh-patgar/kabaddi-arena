package com.kabaddi.arena

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class TouchableCourtView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val courtPaint = Paint().apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }

    private val markerPaint = Paint().apply {
        color = Color.parseColor("#FFD600") // Yellow marker
        style = Paint.Style.FILL
    }

    private val textPaint = Paint().apply {
        color = Color.WHITE
        textSize = 32f
        textAlign = Paint.Align.CENTER
    }

    private var markerX: Float? = null
    private var markerY: Float? = null
    
    var onCourtTapped: ((Float, Float) -> Unit)? = null

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()
        val padding = 20f

        // Draw Court Boundary
        canvas.drawRect(padding, padding, w - padding, h - padding, courtPaint)

        // Draw Mid Line
        canvas.drawLine(padding, h / 2, w - padding, h / 2, courtPaint)

        // Draw Baulk Lines
        canvas.drawLine(padding, h * 0.35f, w - padding, h * 0.35f, courtPaint)
        canvas.drawLine(padding, h * 0.65f, w - padding, h * 0.65f, courtPaint)

        // Draw Bonus Lines
        canvas.drawLine(padding, h * 0.3f, w - padding, h * 0.3f, courtPaint)
        canvas.drawLine(padding, h * 0.7f, w - padding, h * 0.7f, courtPaint)

        // Draw instruction text
        canvas.drawText("TAP WHERE EVENT HAPPENED", w / 2, h / 2, textPaint)

        // Draw marker if position selected
        markerX?.let { x ->
            markerY?.let { y ->
                canvas.drawCircle(x, y, 15f, markerPaint)
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val x = event.x
            val y = event.y
            
            val w = width.toFloat()
            val h = height.toFloat()
            val padding = 20f

            // Check if touch is within court bounds
            if (x >= padding && x <= w - padding && y >= padding && y <= h - padding) {
                markerX = x
                markerY = y
                
                // Convert to normalized coordinates (0.0 to 1.0)
                val normalizedX = (x - padding) / (w - 2 * padding)
                val normalizedY = (y - padding) / (h - 2 * padding)
                
                invalidate()
                onCourtTapped?.invoke(normalizedX, normalizedY)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    fun clearMarker() {
        markerX = null
        markerY = null
        invalidate()
    }
}
