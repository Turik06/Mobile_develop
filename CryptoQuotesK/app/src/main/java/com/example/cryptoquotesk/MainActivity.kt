package com.example.cryptoquotesk

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider

class MainActivity : AppCompatActivity() {
    private lateinit var viewModel: MainViewModel
    private lateinit var crypto: Spinner
    private lateinit var fiat: Spinner
    private lateinit var autoRefresh: CheckBox
    private lateinit var seconds: EditText
    private val handler = Handler(Looper.getMainLooper())
    private val tick = Runnable {
        if (autoRefresh.isChecked && scheduleNext()) refresh()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        crypto = findViewById(R.id.crypto)
        fiat = findViewById(R.id.fiat)
        autoRefresh = findViewById(R.id.autoRefresh)
        seconds = findViewById(R.id.seconds)
        if (savedInstanceState == null) seconds.setText("30")

        val quote = findViewById<TextView>(R.id.text_counter)
        val refresh = findViewById<Button>(R.id.btn_increment)
        val history = ArrayAdapter<String>(this, android.R.layout.simple_list_item_1)
        findViewById<ListView>(R.id.history).adapter = history

        viewModel.loading.observe(this) { loading ->
            refresh.isEnabled = !loading
            quote.text = when {
                loading -> getString(R.string.loading)
                viewModel.error.value != null -> getString(requireNotNull(viewModel.error.value))
                else -> viewModel.quote.value ?: getString(R.string.start)
            }
        }
        viewModel.error.observe(this) { error ->
            if (error != null) quote.setText(error)
        }
        viewModel.history.observe(this) { rows ->
            history.clear()
            history.addAll(rows)
        }

        refresh.setOnClickListener { refresh() }
        autoRefresh.setOnClickListener {
            handler.removeCallbacks(tick)
            if (autoRefresh.isChecked && scheduleNext()) refresh()
        }
    }

    override fun onResume() {
        super.onResume()
        if (autoRefresh.isChecked) scheduleNext()
    }

    override fun onPause() {
        handler.removeCallbacks(tick)
        super.onPause()
    }

    private fun refresh() {
        viewModel.refresh(crypto.selectedItem.toString(), fiat.selectedItem.toString())
    }

    private fun scheduleNext(): Boolean {
        val interval = seconds.text.toString().toLongOrNull()
        if (interval == null || interval !in 5..3600) {
            seconds.error = getString(R.string.interval_error)
            autoRefresh.isChecked = false
            return false
        }
        handler.postDelayed(tick, interval * 1000)
        return true
    }
}
