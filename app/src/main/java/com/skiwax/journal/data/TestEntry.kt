package com.skiwax.journal.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tests")
data class TestEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val powder: String,
    val city: String,
    val track: String,
    val airTemp: String,
    val snowTemp: String,
    val humidity: String,
    val snowType: String,
    val skiStyle: String,
    val glideScore: Int,
    val comment: String
)
