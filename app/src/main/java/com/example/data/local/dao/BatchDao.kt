package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.MedicineBatch
import kotlinx.coroutines.flow.Flow

@Dao
interface BatchDao {
    @Query("SELECT * FROM medicine_batches ORDER BY expiryDateMillis ASC")
    fun observeAllBatches(): Flow<List<MedicineBatch>>

    @Query("SELECT * FROM medicine_batches WHERE medicineId = :medicineId ORDER BY expiryDateMillis ASC")
    fun observeBatchesForMedicine(medicineId: Long): Flow<List<MedicineBatch>>

    @Query(
        "SELECT * FROM medicine_batches WHERE medicineId = :medicineId AND quantity > 0 AND expiryDateMillis > :nowMillis ORDER BY expiryDateMillis ASC"
    )
    suspend fun getAvailableFefoBatches(medicineId: Long, nowMillis: Long): List<MedicineBatch>

    @Query("SELECT * FROM medicine_batches WHERE id = :id")
    suspend fun getBatchById(id: Long): MedicineBatch?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatch(batch: MedicineBatch): Long

    @Update
    suspend fun updateBatch(batch: MedicineBatch)

    @Delete
    suspend fun deleteBatch(batch: MedicineBatch)

    @Query("DELETE FROM medicine_batches")
    suspend fun deleteAllBatches()
}
