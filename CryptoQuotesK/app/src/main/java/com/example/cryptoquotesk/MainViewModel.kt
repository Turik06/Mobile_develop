package com.example.cryptoquotesk

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import org.json.JSONException
import java.io.IOException
import java.text.DateFormat
import java.util.Date
import java.util.concurrent.Executors

class MainViewModel : ViewModel() {
    val quote = MutableLiveData<String>()
    val history = MutableLiveData<List<String>>(emptyList())
    val loading = MutableLiveData(false)
    val error = MutableLiveData<Int?>()

    private val api = QuoteApi()
    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var cleared = false

    fun refresh(coin: String, currency: String) {
        if (loading.value == true) return
        if (BuildConfig.CRYPTO_API_KEY.isEmpty()) {
            error.value = R.string.missing_key
            return
        }
        error.value = null
        loading.value = true
        worker.execute {
            val price = try {
                api.load(coin, currency)
            } catch (_: IOException) {
                null
            } catch (_: JSONException) {
                null
            }

            main.post {
                if (cleared) return@post
                if (price == null) {
                    error.value = R.string.network_error
                } else {
                    val text = "1 $coin = $price $currency"
                    val time = DateFormat.getTimeInstance().format(Date())
                    quote.value = text
                    history.value = listOf("$time   $text") + history.value.orEmpty()
                }
                loading.value = false
            }
        }
    }

    override fun onCleared() {
        cleared = true
        worker.shutdownNow()
    }
}
