package com.example.yungman22_2_v5.data.db


import androidx.room.*

@Dao
interface CurrencyPairDao {
    @Query("SELECT * FROM currency_pairs ORDER BY baseCurrency, targetCurrency")
    suspend fun getAll(): List<CurrencyPair>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pair: CurrencyPair)

    @Update
    suspend fun update(pair: CurrencyPair)

    @Delete
    suspend fun delete(pair: CurrencyPair)
}