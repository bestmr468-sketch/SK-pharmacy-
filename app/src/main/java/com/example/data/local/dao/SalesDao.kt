package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.local.entity.SaleLineItem
import com.example.data.local.entity.SaleTransaction
import com.example.data.local.entity.SaleWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface SalesDao {
    @Transaction
    @Query("SELECT * FROM sale_transactions ORDER BY soldAtMillis DESC")
    fun observeAllSalesWithItems(): Flow<List<SaleWithItems>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: SaleTransaction): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLineItems(items: List<SaleLineItem>)

    @Query("DELETE FROM sale_line_items")
    suspend fun deleteAllLineItems()

    @Query("DELETE FROM sale_transactions")
    suspend fun deleteAllTransactions()
}
