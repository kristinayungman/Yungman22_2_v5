package com.example.yungman22_2_v5.data.api


import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ExchangeRateApiService {
    @GET("/v4/latest/{baseCurrency}")
    suspend fun getRates(
        @Path("baseCurrency") baseCurrency: String,
        @Query("apikey") apiKey: String
    ): Response<ExchangeRateResponse>
}