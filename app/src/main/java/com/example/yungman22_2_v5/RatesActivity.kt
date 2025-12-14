package com.example.yungman22_2_v5

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yungman22_2_v5.data.api.ExchangeRateApi
import com.example.yungman22_2_v5.data.db.AppDatabase
import com.example.yungman22_2_v5.data.db.CurrencyPair
import com.example.yungman22_2_v5.databinding.ActivityRatesBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RatesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRatesBinding
    private lateinit var adapter: CurrencyPairAdapter
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRatesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getInstance(this)
        setupRecyclerView()
        loadPairs()

        binding.btnAddPair.setOnClickListener {
            showAddPairDialog()
        }
    }

    private fun setupRecyclerView() {
        adapter = CurrencyPairAdapter(
            onItemClick = { pair ->
                updateRateForPair(pair)
            },
            onItemLongClick = { pair ->
                showDeleteDialog(pair)
                true
            }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun updateRateForPair(pair: CurrencyPair) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = ExchangeRateApi.service.getRates(pair.baseCurrency, ExchangeRateApi.API_KEY)
                var newRate = "—"
                if (response.isSuccessful && response.body() != null) {
                    val rateValue = response.body()?.rates?.get(pair.targetCurrency)
                    if (rateValue != null) {
                        newRate = rateValue.toString()
                    }
                }

                val updatedPair = pair.copy(lastRate = newRate)
                db.currencyPairDao().update(updatedPair)

                withContext(Dispatchers.Main) {
                    loadPairs()
                    Toast.makeText(this@RatesActivity, "Курс обновлён", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@RatesActivity, "Не удалось обновить курс", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun loadPairs() {
        CoroutineScope(Dispatchers.IO).launch {
            val pairs = db.currencyPairDao().getAll()
            withContext(Dispatchers.Main) {
                adapter.updateItems(pairs)
            }
        }
    }

    private fun showAddPairDialog() {
        val view = layoutInflater.inflate(R.layout.dialog_add_pair, null)
        val baseCurrency = view.findViewById<android.widget.EditText>(R.id.et_base)
        val targetCurrency = view.findViewById<android.widget.EditText>(R.id.et_target)

        AlertDialog.Builder(this)
            .setTitle("Добавить валютную пару")
            .setView(view)
            .setPositiveButton("Добавить", null)
            .setNegativeButton("Отмена", null)
            .show()
            .also { dialog ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                    val base = baseCurrency.text.toString().trim().uppercase()
                    val target = targetCurrency.text.toString().trim().uppercase()

                    if (base.length != 3 || target.length != 3 || base == target) {
                        Toast.makeText(this, "Введите корректные коды (например, USD, RUB)", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }

                    dialog.dismiss()

                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val response = ExchangeRateApi.service.getRates(base, ExchangeRateApi.API_KEY)

                            var rateToShow = "—"
                            if (response.isSuccessful && response.body() != null) {
                                val rateValue = response.body()?.rates?.get(target)
                                if (rateValue != null) {
                                    rateToShow = rateValue.toString()
                                }
                            }

                            val pair = CurrencyPair(
                                baseCurrency = base,
                                targetCurrency = target,
                                lastRate = rateToShow
                            )
                            db.currencyPairDao().insert(pair)

                            withContext(Dispatchers.Main) {
                                loadPairs()
                                if (rateToShow == "—") {
                                    Toast.makeText(this@RatesActivity, "Пара добавлена, но курс не получен", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(this@RatesActivity, "Курс $rateToShow успешно получен", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } catch (e: Exception) {
                            withContext(Dispatchers.Main) {
                                Toast.makeText(this@RatesActivity, "Ошибка сети: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
    }

    private fun showDeleteDialog(pair: CurrencyPair) {
        AlertDialog.Builder(this)
            .setTitle("Удалить пару?")
            .setMessage("${pair.baseCurrency} → ${pair.targetCurrency}")
            .setPositiveButton("Удалить") { _, _ ->
                CoroutineScope(Dispatchers.IO).launch {
                    db.currencyPairDao().delete(pair)
                    withContext(Dispatchers.Main) {
                        loadPairs()
                    }
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}