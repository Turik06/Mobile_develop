package com.example.colortiles

import android.app.Activity
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.RadioGroup
import android.widget.Toast
import kotlin.random.Random

class MainActivity : Activity() {
    private lateinit var tiles: Array<Array<View>>
    private lateinit var canvas: TilesCanvasView
    private lateinit var mode: RadioGroup
    private lateinit var colors: BooleanArray
    private lateinit var lightTint: ColorStateList
    private lateinit var darkTint: ColorStateList
    private var victoryToast: Toast? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tiles = arrayOf(
            arrayOf(findViewById(R.id.t00), findViewById(R.id.t01), findViewById(R.id.t02), findViewById(R.id.t03)),
            arrayOf(findViewById(R.id.t10), findViewById(R.id.t11), findViewById(R.id.t12), findViewById(R.id.t13)),
            arrayOf(findViewById(R.id.t20), findViewById(R.id.t21), findViewById(R.id.t22), findViewById(R.id.t23)),
            arrayOf(findViewById(R.id.t30), findViewById(R.id.t31), findViewById(R.id.t32), findViewById(R.id.t33))
        )
        tiles.forEachIndexed { row, views ->
            views.forEachIndexed { column, tile ->
                tile.clipToOutline = true
                tile.setOnClickListener { playMove(row, column) }
            }
        }

        canvas = findViewById(R.id.canvas)
        mode = findViewById(R.id.board_mode)
        lightTint = ColorStateList.valueOf(getColor(R.color.tile_light))
        darkTint = ColorStateList.valueOf(getColor(R.color.tile_dark))
        colors = savedInstanceState?.getBooleanArray(STATE_COLORS) ?: randomBoard()

        mode.check(savedInstanceState?.getInt(STATE_MODE, R.id.mode_views) ?: R.id.mode_views)
        mode.setOnCheckedChangeListener { _, _ -> render() }
        findViewById<View>(R.id.restart).setOnClickListener {
            victoryToast?.cancel()
            colors = randomBoard()
            render()
        }
        render()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBooleanArray(STATE_COLORS, colors)
        outState.putInt(STATE_MODE, mode.checkedRadioButtonId)
    }

    private fun randomBoard(): BooleanArray {
        val board = BooleanArray(SIZE * SIZE)
        do {
            for (index in board.indices) {
                board[index] = Random.nextBoolean()
            }
        } while (isSolved(board))
        return board
    }

    private fun playMove(row: Int, column: Int) {
        for (index in 0 until SIZE) {
            val horizontal = row * SIZE + index
            colors[horizontal] = !colors[horizontal]

            if (index != row) {
                val vertical = index * SIZE + column
                colors[vertical] = !colors[vertical]
            }
        }
        render()
        if (isSolved(colors)) {
            victoryToast = Toast.makeText(this, R.string.victory, Toast.LENGTH_LONG)
            victoryToast?.show()
        }
    }

    private fun isSolved(board: BooleanArray): Boolean = board.all { it == board[0] }

    private fun render() {
        val useCanvas = mode.checkedRadioButtonId == R.id.mode_canvas
        val solved = isSolved(colors)
        canvas.visibility = if (useCanvas) View.VISIBLE else View.GONE
        if (useCanvas) {
            canvas.setColors(colors)
        }

        tiles.forEachIndexed { row, views ->
            views.forEachIndexed { column, tile ->
                val dark = colors[row * SIZE + column]
                val color = if (dark) R.string.dark else R.string.light
                tile.backgroundTintList = when {
                    useCanvas -> TRANSPARENT_TINT
                    dark -> darkTint
                    else -> lightTint
                }
                tile.contentDescription = getString(R.string.tile_description, row + 1, column + 1, getString(color))
                tile.isEnabled = !solved
            }
        }
    }

    companion object {
        const val SIZE = 4
        private const val STATE_COLORS = "colors"
        private const val STATE_MODE = "mode"
        private val TRANSPARENT_TINT = ColorStateList.valueOf(Color.TRANSPARENT)
    }
}
