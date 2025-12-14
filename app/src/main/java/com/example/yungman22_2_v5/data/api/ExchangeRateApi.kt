package com.example.yungman22_2_v5.data.api


import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ExchangeRateApi {
    private const val BASE_URL = "https://api.exchangerate-api.com"

    const val API_KEY = "c3a733e005d52f7db393dd64"

    val service: ExchangeRateApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExchangeRateApiService::class.java)
    }
}