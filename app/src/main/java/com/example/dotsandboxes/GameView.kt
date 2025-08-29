package com.example.dotsandboxes

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class GameView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    private val logic = GameLogic()
    private val gridSize = 5
    private var spacing = 0f

    private val paintDot = Paint().apply { color = Color.BLACK }
    private val paintLine = Paint().apply { color = Color.BLUE; strokeWidth = 10f }
    private val paintBox1 = Paint().apply { color = Color.argb(100, 255, 0, 0) }
    private val paintBox2 = Paint().apply { color = Color.argb(100, 0, 0, 255) }

    init {
        logic.initGame(gridSize)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        spacing = (width.coerceAtMost(height) / gridSize.toFloat())

        // Draw dots
        for (i in 0 until gridSize) {
            for (j in 0 until gridSize) {
                canvas.drawCircle(j * spacing, i * spacing, 15f, paintDot)
            }
        }

        // Draw boxes
        for (i in 0 until gridSize - 1) {
            for (j in 0 until gridSize - 1) {
                val owner = logic.getBoxOwner(i, j)
                if (owner == 1) {
                    canvas.drawRect(j * spacing, i * spacing, (j + 1) * spacing, (i + 1) * spacing, paintBox1)
                } else if (owner == 2) {
                    canvas.drawRect(j * spacing, i * spacing, (j + 1) * spacing, (i + 1) * spacing, paintBox2)
                }
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val row = (event.y / spacing).toInt()
            val col = (event.x / spacing).toInt()

            // TODO: determine if closer to horizontal or vertical line
            val placed = logic.drawLine(row, col, true) // example horizontal
            if (placed) invalidate()
        }
        return true
    }
}
