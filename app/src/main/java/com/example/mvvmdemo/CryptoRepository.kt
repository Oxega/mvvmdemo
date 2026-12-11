package com.example.mvvmdemo

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class CryptoRepository {

    suspend fun fetchRate(crypto: String, fiat: String): Double = withContext(Dispatchers.IO) {
        val urlString = "https://api.coinbase.com/v2/prices/$crypto-$fiat/spot"
        val url = URL(urlString)
        val connection = url.openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", "Mozilla/5.0")
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            val responseText = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(responseText)

            // Ответ Coinbase имеет вид: {"data":{"base":"BTC","currency":"EUR","amount":"85420.50"}}
            val data = json.getJSONObject("data")
            data.getString("amount").toDouble()
        } finally {
            connection.disconnect()
        }
    }
}