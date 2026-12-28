package com.skiwax.journal.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TestDao {
    @Query("SELECT * FROM tests ORDER BY id DESC")
    fun observeAll(): Flow<List<TestEntry>>

    @Insert
    suspend fun insert(entry: TestEntry)

    @Delete
    suspend fun delete(entry: TestEntry)

    @Query("SELECT COUNT(*) FROM tests")
    fun observeCount(): Flow<Int>
}
