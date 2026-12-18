package com.example.colortiles

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout

class SquareBoardLayout(context: Context, attrs: AttributeSet) : FrameLayout(context, attrs) {
    private val maxSize = resources.getDimensionPixelSize(R.dimen.board_max_size)

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val side = minOf(resolveSize(maxSize, widthMeasureSpec), resolveSize(maxSize, heightMeasureSpec))
        val squareSpec = MeasureSpec.makeMeasureSpec(side, MeasureSpec.EXACTLY)
        super.onMeasure(squareSpec, squareSpec)
    }
}
