package com.example.mvvmdemo

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider

class MainActivity : AppCompatActivity() {

    lateinit var viewModel: MainViewModel

    private lateinit var spinnerCrypto: Spinner
    private lateinit var spinnerFiat: Spinner
    private lateinit var textCurrentRate: TextView
    private lateinit var btnUpdate: Button
    private lateinit var editInterval: EditText
    private lateinit var btnTimer: Button
    private lateinit var listHistory: ListView

    private lateinit var historyAdapter: ArrayAdapter<String>
    private val displayHistory = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val provider = ViewModelProvider(this)
        viewModel = provider.get(MainViewModel::class.java)

        initView()
        observeViewModel()
    }

    fun initView() {
        spinnerCrypto = findViewById(R.id.spinner_crypto)
        spinnerFiat = findViewById(R.id.spinner_fiat)
        textCurrentRate = findViewById(R.id.text_current_rate)
        btnUpdate = findViewById(R.id.btn_update)
        editInterval = findViewById(R.id.edit_interval)
        btnTimer = findViewById(R.id.btn_timer)
        listHistory = findViewById(R.id.list_history)

        // Настройка списков криптовалют и фиатных валют
        val cryptoAdapter = ArrayAdapter.createFromResource(
            this,
            R.array.crypto_currencies,
            android.R.layout.simple_spinner_item
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        spinnerCrypto.adapter = cryptoAdapter

        val fiatAdapter = ArrayAdapter.createFromResource(
            this,
            R.array.fiat_currencies,
            android.R.layout.simple_spinner_item
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
        spinnerFiat.adapter = fiatAdapter

        // Адаптер для истории котировок
        historyAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, displayHistory)
        listHistory.adapter = historyAdapter

        // Кнопка разового обновления
        btnUpdate.setOnClickListener {
            val crypto = spinnerCrypto.selectedItem.toString()
            val fiat = spinnerFiat.selectedItem.toString()
            viewModel.loadRate(crypto, fiat)
        }

        // Кнопка запуска/остановки таймера (на доп. балл)
        btnTimer.setOnClickListener {
            val crypto = spinnerCrypto.selectedItem.toString()
            val fiat = spinnerFiat.selectedItem.toString()
            val interval = editInterval.text.toString().toLongOrNull() ?: 5L
            viewModel.toggleTimer(crypto, fiat, interval)
        }
    }

    fun observeViewModel() {
        viewModel.currentRate.observe(this) { rateText ->
            textCurrentRate.text = rateText
        }

        viewModel.historyList.observe(this) { updatedList ->
            displayHistory.clear()
            displayHistory.addAll(updatedList)
            historyAdapter.notifyDataSetChanged()
        }

        viewModel.isTimerRunning.observe(this) { running ->
            btnTimer.text = if (running) {
                getString(R.string.btn_stop_timer)
            } else {
                getString(R.string.btn_start_timer)
            }
            // Блокируем изменение параметров, пока работает таймер
            editInterval.isEnabled = !running
            spinnerCrypto.isEnabled = !running
            spinnerFiat.isEnabled = !running
        }
    }
}