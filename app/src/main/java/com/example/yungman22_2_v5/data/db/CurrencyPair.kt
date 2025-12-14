package com.example.yungman22_2_v5.data.db


import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "currency_pairs")
data class CurrencyPair(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val baseCurrency: String,      // например, "USD"
    val targetCurrency: String,    // например, "RUB"
    var lastRate: String = "—"
)