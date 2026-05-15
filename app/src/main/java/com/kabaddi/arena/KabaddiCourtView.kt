package com.kabaddi.arena

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.kabaddi.arena.data.entity.MatchEvent

class KabaddiCourtView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val courtPaint = Paint().apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 5f
    }

    private val raidSuccessPaint = Paint().apply {
        color = Color.parseColor("#4CAF50") // Success Green
        style = Paint.Style.FILL
    }

    private val raidFailPaint = Paint().apply {
        color = Color.parseColor("#F44336") // Fail Red
        style = Paint.Style.FILL
    }

    private val tackleSuccessPaint = Paint().apply {
        color = Color.parseColor("#2196F3") // Accent Blue
        style = Paint.Style.FILL
    }

    private val bonusPointPaint = Paint().apply {
        color = Color.parseColor("#FFD600") // Industrial Yellow (bonus)
        style = Paint.Style.FILL
    }

    private val touchPointPaint = Paint().apply {
        color = Color.parseColor("#FF9800") // Orange (touch points)
        style = Paint.Style.FILL
    }

    private var events: List<MatchEvent> = emptyList()

    fun setEvents(newEvents: List<MatchEvent>) {
        events = newEvents
        android.util.Log.d("KabaddiCourtView", "setEvents called with ${newEvents.size} events")
        newEvents.forEach { event ->
            android.util.Log.d("KabaddiCourtView", "Event: ${event.eventType} at (${event.zoneX}, ${event.zoneY})")
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()
        val padding = 40f

        // Draw Court Boundary
        canvas.drawRect(padding, padding, w - padding, h - padding, courtPaint)

        // Draw Mid Line
        canvas.drawLine(padding, h / 2, w - padding, h / 2, courtPaint)

        // Draw Baulk Lines (approx)
        canvas.drawLine(padding, h * 0.35f, w - padding, h * 0.35f, courtPaint)
        canvas.drawLine(padding, h * 0.65f, w - padding, h * 0.65f, courtPaint)

        // Draw Bonus Lines (approx)
        canvas.drawLine(padding, h * 0.3f, w - padding, h * 0.3f, courtPaint)
        canvas.drawLine(padding, h * 0.7f, w - padding, h * 0.7f, courtPaint)

        // Plot Events
        // zoneX and zoneY should be normalized (0.0 to 1.0)
        android.util.Log.d("KabaddiCourtView", "onDraw: Drawing ${events.size} events")
        events.forEach { event ->
            val px = padding + (event.zoneX * (w - 2 * padding))
            val py = padding + (event.zoneY * (h - 2 * padding))
            
            android.util.Log.d("KabaddiCourtView", "Drawing ${event.eventType} at ($px, $py)")
            
            val paint = when (event.eventType) {
                "RAID_SUCCESS" -> raidSuccessPaint
                "RAID_FAIL" -> raidFailPaint
                "TACKLE_SUCCESS" -> tackleSuccessPaint
                "EMPTY_RAID" -> raidSuccessPaint  // Empty raid is also a success
                "BONUS_POINT" -> bonusPointPaint  // Yellow for bonus
                "TOUCH_POINT" -> touchPointPaint  // Orange for touch points
                else -> null
            }
            
            paint?.let {
                canvas.drawCircle(px, py, 20f, it)  // Increased size from 12f to 20f
            }
        }
    }
}
