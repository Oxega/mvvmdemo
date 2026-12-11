package com.example.mvvmdemo

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel : ViewModel() {

    private val repository = CryptoRepository()

    val currentRate = MutableLiveData<String>()
    val historyList = MutableLiveData<MutableList<String>>(mutableListOf())
    val isTimerRunning = MutableLiveData(false)

    private var timerJob: Job? = null

    fun loadRate(crypto: String, fiat: String) {
        viewModelScope.launch {
            try {
                val price = repository.fetchRate(crypto, fiat)
                val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                val formattedRate = "1 $crypto = $price $fiat"

                currentRate.value = formattedRate

                val currentHistory = historyList.value ?: mutableListOf()
                currentHistory.add(0, "[$time] $formattedRate")
                historyList.value = currentHistory
            } catch (e: Exception) {
                currentRate.value = "Ошибка: ${e.localizedMessage ?: "нет сети"}"
            }
        }
    }

    fun toggleTimer(crypto: String, fiat: String, intervalSeconds: Long) {
        if (isTimerRunning.value == true) {
            stopTimer()
        } else {
            val safeInterval = if (intervalSeconds > 0) intervalSeconds else 5L
            isTimerRunning.value = true
            timerJob = viewModelScope.launch {
                while (isActive) {
                    loadRate(crypto, fiat)
                    delay(safeInterval * 1000L)
                }
            }
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
        isTimerRunning.value = false
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
    }
}