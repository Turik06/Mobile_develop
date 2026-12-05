package com.example.recyclercolorsk

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val colors = resources.obtainTypedArray(R.array.palette)
        val palette = List(colors.length()) { colors.getColor(it, 0) }
        colors.recycle()

        val list = findViewById<RecyclerView>(R.id.rview)
        val colorAdapter = ColorAdapter(layoutInflater)
        list.layoutManager = LinearLayoutManager(this)
        list.addItemDecoration(DividerItemDecoration(this, RecyclerView.VERTICAL))
        list.adapter = colorAdapter
        colorAdapter.submitList(palette)
    }
}
