package com.example.cryptoquotesk

import org.json.JSONObject
import java.net.URL
import javax.net.ssl.HttpsURLConnection

class QuoteApi {
    fun load(coin: String, currency: String): String {
        val url = URL("https://min-api.cryptocompare.com/data/price?fsym=$coin&tsyms=$currency")
        val connection = url.openConnection() as HttpsURLConnection
        connection.connectTimeout = 8_000
        connection.readTimeout = 8_000
        connection.setRequestProperty("Authorization", "Apikey ${BuildConfig.CRYPTO_API_KEY}")
        try {
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            return JSONObject(body).getString(currency)
        } finally {
            connection.disconnect()
        }
    }
}
