package com.example.recyclercolorsk

import android.graphics.Color
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class ColorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    private val label = itemView.findViewById<TextView>(R.id.color)

    init {
        itemView.setOnClickListener {
            Toast.makeText(itemView.context, label.text, Toast.LENGTH_SHORT).show()
        }
    }

    fun bindTo(color: Int) {
        label.setBackgroundColor(color)
        label.setTextColor(if (Color.luminance(color) > 0.18f) Color.BLACK else Color.WHITE)
        label.text = itemView.context.getString(R.string.template, color and 0xFFFFFF)
    }
}
