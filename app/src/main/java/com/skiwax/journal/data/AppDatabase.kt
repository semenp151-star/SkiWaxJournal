package com.skiwax.journal.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        DeviceProfile::class,
        Powder::class,
        SkiPair::class,
        PowderTest::class,
        SkiTest::class,
        SkiPowderTest::class,
        MeasurementPass::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun deviceDao(): DeviceDao
    abstract fun powderDao(): PowderDao
    abstract fun skiPairDao(): SkiPairDao
    abstract fun powderTestDao(): PowderTestDao
    abstract fun skiTestDao(): SkiTestDao
    abstract fun skiPowderTestDao(): SkiPowderTestDao
    abstract fun measurementPassDao(): MeasurementPassDao
}
