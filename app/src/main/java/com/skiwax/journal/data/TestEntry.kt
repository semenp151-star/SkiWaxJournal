
package com.skiwax.journal.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// ==========================================
// 1. ПРОФИЛЬ ИЗМЕРИТЕЛЬНОГО ПРИБОРА
// ==========================================

@Entity(tableName = "devices")
data class DeviceProfile(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val model: String = "",
    val measuredMetric: String,
    val unit: String,
    val higherIsBetter: Boolean
)

// ==========================================
// 2. СПРАВОЧНИК ПОРОШКОВ
// ==========================================

@Entity(tableName = "powders")
data class Powder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val brand: String = "",
    val series: String = "",
    val notes: String = ""
)

// ==========================================
// 3. ПАСПОРТ ЛЫЖ
// ==========================================

@Entity(tableName = "ski_pairs")
data class SkiPair(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val brand: String = "",
    val model: String = "",
    val lengthCm: Int? = null,
    val skiStyle: String,
    val flex: String = "",
    val structure: String = "",
    val serialNumber: String = "",
    val notes: String = ""
)

// ==========================================
// ОБЩИЕ УСЛОВИЯ ИСПЫТАНИЙ
// ==========================================

data class TestConditions(
    val date: String,
    val city: String,
    val track: String = "",
    val airTemp: String = "",
    val snowTemp: String = "",
    val humidity: String = "",
    val snowType: String = "",
    val snowStructure: String = ""
)

// ==========================================
// 4. ИСПЫТАНИЕ ПОРОШКА
// ==========================================

@Entity(tableName = "powder_tests")
data class PowderTest(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val powderId: Long? = null,
    val powderName: String,
    val deviceId: Long? = null,
    val date: String,
    val city: String,
    val track: String = "",
    val airTemp: String = "",
    val snowTemp: String = "",
    val humidity: String = "",
    val snowType: String = "",
    val snowStructure: String = "",
    val comment: String = ""
)

// ==========================================
// 5. ОТДЕЛЬНОЕ ИСПЫТАНИЕ ЛЫЖ
// ==========================================

@Entity(tableName = "ski_tests")
data class SkiTest(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val skiPairId: Long,
    val deviceId: Long? = null,
    val date: String,
    val city: String,
    val track: String = "",
    val airTemp: String = "",
    val snowTemp: String = "",
    val humidity: String = "",
    val snowType: String = "",
    val snowStructure: String = "",
    val glideScore: Int? = null,
    val realSpeed: Double? = null,
    val comment: String = ""
)

// ==========================================
// 6. ИСПЫТАНИЕ ЛЫЖ С ПОРОШКОМ
// ==========================================

@Entity(tableName = "ski_powder_tests")
data class SkiPowderTest(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val skiPairId: Long,
    val powderId: Long? = null,
    val powderName: String,
    val deviceId: Long? = null,
    val relatedPowderTestId: Long? = null,
    val relatedSkiTestId: Long? = null,
    val date: String,
    val city: String,
    val track: String = "",
    val airTemp: String = "",
    val snowTemp: String = "",
    val humidity: String = "",
    val snowType: String = "",
    val snowStructure: String = "",
    val glideScore: Int? = null,
    val realSpeed: Double? = null,
    val comment: String = ""
)

// ==========================================
// 7. ОТДЕЛЬНЫЕ ПОКАЗАНИЯ КАЖДОГО ПРОХОДА
// ==========================================

@Entity(tableName = "measurement_passes")
data class MeasurementPass(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val testType: String,
    val testId: Long,
    val passNumber: Int,
    val value: Double,
    val measuredAt: String = "",
    val comment: String = ""
)
