package com.example.colortiles

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class TilesCanvasView(context: Context, attrs: AttributeSet) : View(context, attrs) {
    private val size = MainActivity.SIZE
    private val light = context.getColor(R.color.tile_light)
    private val dark = context.getColor(R.color.tile_dark)
    private val gap = resources.getDimension(R.dimen.tile_margin)
    private val radius = resources.getDimension(R.dimen.tile_radius)
    private val brush = Paint(Paint.ANTI_ALIAS_FLAG)
    private var colors = BooleanArray(size * size)

    fun setColors(board: BooleanArray) {
        colors = board
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cellWidth = width.toFloat() / size
        val cellHeight = height.toFloat() / size

        colors.forEachIndexed { index, isDark ->
            val left = (index % size) * cellWidth
            val top = (index / size) * cellHeight
            brush.color = if (isDark) dark else light
            canvas.drawRoundRect(
                left + gap, top + gap, left + cellWidth - gap, top + cellHeight - gap,
                radius, radius, brush
            )
        }
    }
}
