package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.Shelf
import kotlinx.coroutines.flow.Flow

@Dao
interface ShelfDao {
    @Query("SELECT * FROM shelves ORDER BY code ASC")
    fun observeAllShelves(): Flow<List<Shelf>>

    @Query("SELECT * FROM shelves WHERE id = :id")
    suspend fun getShelfById(id: Long): Shelf?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShelf(shelf: Shelf): Long

    @Update
    suspend fun updateShelf(shelf: Shelf)

    @Delete
    suspend fun deleteShelf(shelf: Shelf)

    @Query("DELETE FROM shelves")
    suspend fun deleteAllShelves()
}
