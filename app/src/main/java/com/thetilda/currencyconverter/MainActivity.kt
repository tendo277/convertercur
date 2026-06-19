package com.thetilda.currencyconverter

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private val currencies = listOf("RUB", "USD", "EUR")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val amountInput = findViewById<EditText>(R.id.amountInput)
        val fromSpinner = findViewById<Spinner>(R.id.fromSpinner)
        val toSpinner = findViewById<Spinner>(R.id.toSpinner)
        val usdRateInput = findViewById<EditText>(R.id.usdRateInput)
        val eurRateInput = findViewById<EditText>(R.id.eurRateInput)
        val convertBtn = findViewById<Button>(R.id.convertBtn)
        val resultView = findViewById<TextView>(R.id.resultView)

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        fromSpinner.adapter = adapter
        toSpinner.adapter = adapter
        fromSpinner.setSelection(1) // USD
        toSpinner.setSelection(0)   // RUB

        convertBtn.setOnClickListener {
            val amount = amountInput.text.toString().trim()
                .replace(',', '.').toDoubleOrNull()
            if (amount == null || amount < 0) {
                toast("Введите корректную сумму")
                return@setOnClickListener
            }

            val usdRate = usdRateInput.text.toString().trim()
                .replace(',', '.').toDoubleOrNull()
            if (usdRate == null || usdRate <= 0) {
                toast("Курс USD→RUB должен быть > 0")
                return@setOnClickListener
            }

            val eurRate = eurRateInput.text.toString().trim()
                .replace(',', '.').toDoubleOrNull()
            if (eurRate == null || eurRate <= 0) {
                toast("Курс EUR→RUB должен быть > 0")
                return@setOnClickListener
            }

            val from = currencies[fromSpinner.selectedItemPosition]
            val to = currencies[toSpinner.selectedItemPosition]

            val result = convert(amount, from, to, usdRate, eurRate)
            resultView.text = "${fmt(amount)} $from = ${fmt(result)} $to"
        }
    }

    private fun convert(amount: Double, from: String, to: String,
                        usdRate: Double, eurRate: Double): Double {
        if (from == to) return amount
        val rub = when (from) {
            "RUB" -> amount
            "USD" -> amount * usdRate
            "EUR" -> amount * eurRate
            else -> 0.0
        }
        return when (to) {
            "RUB" -> rub
            "USD" -> rub / usdRate
            "EUR" -> rub / eurRate
            else -> 0.0
        }
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    private fun fmt(v: Double): String = String.format(Locale("ru"), "%.2f", v)
}
