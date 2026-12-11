package com.example.coloredballsk

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import kotlin.random.Random

class GameView(context: Context) : View(context) {
    private class Circle(var x: Float, var y: Float, val radius: Float, val color: Int) {
        fun contains(touchX: Float, touchY: Float): Boolean {
            val dx = touchX - x
            val dy = touchY - y
            return dx * dx + dy * dy <= radius * radius
        }

        fun fitsIn(rect: RectF): Boolean {
            return x - radius >= rect.left && x + radius <= rect.right &&
                y - radius >= rect.top && y + radius <= rect.bottom
        }
    }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pocket = RectF()
    private val circles = mutableListOf<Circle>()
    private val colors = listOf(0xFFE04B4B, 0xFF3274DE, 0xFF299B60, 0xFFE8AF25, 0xFF8A55C9)
    private val gameOver = context.getString(R.string.game_over)
    private val messageSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 28f, resources.displayMetrics)

    private var draggedCircle: Circle? = null
    private var offsetX = 0f
    private var offsetY = 0f

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w <= 0 || h <= 0) return

        draggedCircle = null
        contentDescription = null
        circles.clear()
        pocket.set(w * 0.23f, h * 0.74f, w * 0.77f, h * 0.92f)

        // Размещаем по одному кружку в каждой выбранной клетке, чтобы они не пересекались.
        val cellWidth = w / 3f
        val cellHeight = h * 0.32f
        val radius = minOf(cellWidth * 0.28f, cellHeight * 0.28f, pocket.height() * 0.36f)
        val cells = (0..5).shuffled()
        for ((index, color) in colors.shuffled().withIndex()) {
            val cell = cells[index]
            val x = (cell % 3 + 0.3f + Random.nextFloat() * 0.4f) * cellWidth
            val y = h * 0.04f + (cell / 3 + 0.3f + Random.nextFloat() * 0.4f) * cellHeight
            circles.add(Circle(x, y, radius, color.toInt()))
        }
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawColor(0xFFF5F5F5.toInt())
        val target = circles.firstOrNull()
        if (target == null) {
            paint.color = Color.DKGRAY
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = minOf(width * 0.08f, messageSize)
            val centerY = (height - paint.ascent() - paint.descent()) / 2f
            canvas.drawText(gameOver, width / 2f, centerY, paint)
            return
        }

        paint.color = target.color
        canvas.drawRect(pocket, paint)
        for (circle in circles) {
            paint.color = circle.color
            canvas.drawCircle(circle.x, circle.y, circle.radius, paint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val circle = circles.lastOrNull { it.contains(event.x, event.y) } ?: return false
                draggedCircle = circle
                offsetX = event.x - circle.x
                offsetY = event.y - circle.y
            }
            MotionEvent.ACTION_MOVE, MotionEvent.ACTION_UP -> {
                val circle = draggedCircle ?: return true
                circle.x = (event.x - offsetX).coerceIn(circle.radius, width - circle.radius)
                circle.y = (event.y - offsetY).coerceIn(circle.radius, height - circle.radius)
                if (event.actionMasked == MotionEvent.ACTION_UP) {
                    draggedCircle = null
                    if (circle.color == circles.first().color && circle.fitsIn(pocket)) {
                        circles.remove(circle)
                        if (circles.isEmpty()) contentDescription = gameOver
                    }
                }
                invalidate()
            }
            MotionEvent.ACTION_POINTER_UP -> if (event.actionIndex == 0) draggedCircle = null
            MotionEvent.ACTION_CANCEL -> draggedCircle = null
        }
        return true
    }
}
