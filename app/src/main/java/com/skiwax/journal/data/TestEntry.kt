package com.skiwax.journal.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Профиль измерительного прибора
@Entity(tableName = "device_profiles")
data class DeviceProfile(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val model: String = "",
    val measuredMetric: String = "Скольжение",
    val unit: String = "",
    val higherIsBetter: Boolean = false
)

// Справочник порошков
@Entity(tableName = "powders")
data class Powder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val brand: String = "",
    val series: String = "",
    val notes: String = ""
)

// Паспорт пары лыж
@Entity(tableName = "ski_pairs")
data class SkiPair(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val brand: String = "",
    val model: String = "",
    val lengthCm: String = "",
    val skiStyle: String = "Конёк",
    val flex: String = "",
    val structure: String = "",
    val serialNumber: String = "",
    val notes: String = ""
)

// Общие погодные условия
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

// Испытание порошка на специальном приборе
@Entity(tableName = "powder_tests")
data class PowderTest(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val powderId: Long,
    val powderName: String,
    val deviceId: Long,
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

// Испытание отдельной пары лыж
@Entity(tableName = "ski_tests")
data class SkiTest(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val skiPairId: Long,
    val deviceId: Long,
    val date: String,
    val city: String,
    val track: String = "",
    val airTemp: String = "",
    val snowTemp: String = "",
    val humidity: String = "",
    val snowType: String = "",
    val snowStructure: String = "",
    val glideScore: String = "",
    val realSpeed: String = "",
    val comment: String = ""
)

// Испытание пары лыж с конкретным порошком
@Entity(tableName = "ski_powder_tests")
data class SkiPowderTest(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val skiPairId: Long,
    val powderId: Long,
    val powderName: String,
    val deviceId: Long,
    val relatedPowderTestId: Long = 0,
    val relatedSkiTestId: Long = 0,
    val date: String,
    val city: String,
    val track: String = "",
    val airTemp: String = "",
    val snowTemp: String = "",
    val humidity: String = "",
    val snowType: String = "",
    val snowStructure: String = "",
    val glideScore: String = "",
    val realSpeed: String = "",
    val comment: String = ""
)

// Отдельные измерения каждого прохода
@Entity(tableName = "measurement_passes")
data class MeasurementPass(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val testType: String,
    val testId: Long,
    val passNumber: Int,
    val value: String,
    val measuredAt: String = "",
    val comment: String = ""
)
