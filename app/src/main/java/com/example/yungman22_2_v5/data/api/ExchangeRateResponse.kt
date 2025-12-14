package com.example.yungman22_2_v5.data.api


import androidx.room.Entity
import androidx.room.PrimaryKey

data class ExchangeRateResponse(
    val base: String,
    val rates: Map<String, Double>
)