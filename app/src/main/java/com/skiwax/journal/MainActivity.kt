
package com.skiwax.journal.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// ==========================================
// ПРИБОРЫ
// ==========================================

@Dao
interface DeviceDao {

    @Query("SELECT * FROM devices ORDER BY name")
    fun observeAll(): Flow<List<DeviceProfile>>

    @Insert
    suspend fun insert(device: DeviceProfile): Long

    @Update
    suspend fun update(device: DeviceProfile)

    @Delete
    suspend fun delete(device: DeviceProfile)
}

// ==========================================
// ПОРОШКИ
// ==========================================

@Dao
interface PowderDao {

    @Query("SELECT * FROM powders ORDER BY name")
    fun observeAll(): Flow<List<Powder>>

    @Insert
    suspend fun insert(powder: Powder): Long

    @Update
    suspend fun update(powder: Powder)

    @Delete
    suspend fun delete(powder: Powder)

    @Query("SELECT * FROM powders WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Powder?
}

// ==========================================
// ПАРЫ ЛЫЖ
// ==========================================

@Dao
interface SkiPairDao {

    @Query("SELECT * FROM ski_pairs ORDER BY name")
    fun observeAll(): Flow<List<SkiPair>>

    @Insert
    suspend fun insert(skiPair: SkiPair): Long

    @Update
    suspend fun update(skiPair: SkiPair)

    @Delete
    suspend fun delete(skiPair: SkiPair)

    @Query("SELECT * FROM ski_pairs WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SkiPair?
}

// ==========================================
// ИСПЫТАНИЯ ПОРОШКА
// ==========================================

@Dao
interface PowderTestDao {

    @Query("SELECT * FROM powder_tests ORDER BY id DESC")
    fun observeAll(): Flow<List<PowderTest>>

    @Insert
    suspend fun insert(test: PowderTest): Long

    @Update
    suspend fun update(test: PowderTest)

    @Delete
    suspend fun delete(test: PowderTest)

    @Query("SELECT * FROM powder_tests WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): PowderTest?
}

// ==========================================
// ИСПЫТАНИЯ ЛЫЖ
// ==========================================

@Dao
interface SkiTestDao {

    @Query("SELECT * FROM ski_tests ORDER BY id DESC")
    fun observeAll(): Flow<List<SkiTest>>

    @Insert
    suspend fun insert(test: SkiTest): Long

    @Update
    suspend fun update(test: SkiTest)

    @Delete
    suspend fun delete(test: SkiTest)

    @Query("SELECT * FROM ski_tests WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SkiTest?
}

// ==========================================
// ИСПЫТАНИЯ ЛЫЖ + ПОРОШОК
// ==========================================

@Dao
interface SkiPowderTestDao {

    @Query("SELECT * FROM ski_powder_tests ORDER BY id DESC")
    fun observeAll(): Flow<List<SkiPowderTest>>

    @Insert
    suspend fun insert(test: SkiPowderTest): Long

    @Update
    suspend fun update(test: SkiPowderTest)

    @Delete
    suspend fun delete(test: SkiPowderTest)

    @Query("SELECT * FROM ski_powder_tests WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SkiPowderTest?
}

// ==========================================
// ПОКАЗАНИЯ КАЖДОГО ПРОХОДА
// ==========================================

@Dao
interface MeasurementPassDao {

    @Query(
        """
        SELECT * FROM measurement_passes
        WHERE testType = :testType AND testId = :testId
        ORDER BY passNumber
        """
    )
    fun observePasses(
        testType: String,
        testId: Long
    ): Flow<List<MeasurementPass>>

    @Insert
    suspend fun insert(pass: MeasurementPass): Long

    @Insert
    suspend fun insertAll(passes: List<MeasurementPass>)

    @Update
    suspend fun update(pass: MeasurementPass)

    @Delete
    suspend fun delete(pass: MeasurementPass)

    @Query(
        """
        DELETE FROM measurement_passes
        WHERE testType = :testType AND testId = :testId
        """
    )
    suspend fun deleteForTest(testType: String, testId: Long)
}


