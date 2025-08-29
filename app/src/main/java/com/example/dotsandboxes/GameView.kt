package com.example.dotsandboxes

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class GameView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    interface OnTurnChangedListener {
        fun onTurnChanged(player: Int)
        fun onGameOver(scores: IntArray)
    }

    private var listener: OnTurnChangedListener? = null

    fun setOnTurnChangedListener(listener: OnTurnChangedListener) {
        this.listener = listener
    }

    private val logic = GameLogic()
    private val gridSize = 5
    private var spacing = 0f

    private val paintDot = Paint().apply { color = Color.BLACK }
    private val paintLine = Paint().apply { color = Color.BLUE; strokeWidth = 10f }
    private val paintBox1 = Paint().apply { color = Color.argb(100, 255, 0, 0) }
    private val paintBox2 = Paint().apply { color = Color.argb(100, 0, 0, 255) }

    private val handler = Handler(Looper.getMainLooper())

    init {
        logic.initGame(gridSize)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val padding = 15f
        spacing = ((width.coerceAtMost(height) - 2 * padding) / (gridSize - 1).toFloat())

        // Draw dots
        for (i in 0 until gridSize) {
            for (j in 0 until gridSize) {
                canvas.drawCircle(padding + j * spacing, padding + i * spacing, 15f, paintDot)
            }
        }

        // Draw boxes
        for (i in 0 until gridSize - 1) {
            for (j in 0 until gridSize - 1) {
                val owner = logic.getBoxOwner(i, j)
                if (owner == 1) {
                    canvas.drawRect(padding + j * spacing, padding + i * spacing, padding + (j + 1) * spacing, padding + (i + 1) * spacing, paintBox1)
                } else if (owner == 2) {
                    canvas.drawRect(padding + j * spacing, padding + i * spacing, padding + (j + 1) * spacing, padding + (i + 1) * spacing, paintBox2)
                }
            }
        }

        // Draw horizontal lines
        for (i in 0 until gridSize) {
            for (j in 0 until gridSize - 1) {
                if (logic.getHorizontalLine(i, j)) {
                    canvas.drawLine(padding + j * spacing, padding + i * spacing, padding + (j + 1) * spacing, padding + i * spacing, paintLine)
                }
            }
        }

        // Draw vertical lines
        for (i in 0 until gridSize - 1) {
            for (j in 0 until gridSize) {
                if (logic.getVerticalLine(i, j)) {
                    canvas.drawLine(padding + j * spacing, padding + i * spacing, padding + j * spacing, padding + (i + 1) * spacing, paintLine)
                }
            }
        }
    }

    private var isSinglePlayer = false

    fun setSinglePlayer(isSinglePlayer: Boolean) {
        this.isSinglePlayer = isSinglePlayer
    }

    fun restartGame() {
        logic.initGame(gridSize)
        invalidate()
        listener?.onTurnChanged(1)
    }

    private fun makeComputerMove() {
        handler.postDelayed({
            val bestMove = logic.findBestMove()
            if (bestMove.isNotEmpty()) {
                val newPlayer = logic.drawLine(bestMove[0], bestMove[1], bestMove[2] == 1)
                if (newPlayer != 0) {
                    invalidate()
                    if (logic.isGameOver()) {
                        listener?.onGameOver(logic.getScores())
                    } else {
                        listener?.onTurnChanged(newPlayer)
                        if (isSinglePlayer && newPlayer == 2) {
                            makeComputerMove()
                        }
                    }
                }
            }
        }, 1000)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            if (isSinglePlayer && logic.getCurrentPlayer() == 2) {
                return true // Not human's turn
            }

            val padding = 15f
            val x = event.x - padding
            val y = event.y - padding

            val gridX = x / spacing
            val gridY = y / spacing

            val col = gridX.toInt()
            val row = gridY.toInt()

            val fracX = gridX - col
            val fracY = gridY - row

            if (col < gridSize - 1 && row < gridSize - 1) {
                val distTop = fracY
                val distBottom = 1 - fracY
                val distLeft = fracX
                val distRight = 1 - fracX

                val minDist = minOf(distTop, distBottom, distLeft, distRight)

                val newPlayer = when (minDist) {
                    distTop -> logic.drawLine(row, col, true)
                    distBottom -> logic.drawLine(row + 1, col, true)
                    distLeft -> logic.drawLine(row, col, false)
                    distRight -> logic.drawLine(row, col + 1, false)
                    else -> 0
                }

                if (newPlayer != 0) {
                    invalidate()
                    if (logic.isGameOver()) {
                        listener?.onGameOver(logic.getScores())
                    } else {
                        listener?.onTurnChanged(newPlayer)
                        if (isSinglePlayer && newPlayer == 2) {
                            makeComputerMove()
                        }
                    }
                }
            }
        }
        return true
    }
}