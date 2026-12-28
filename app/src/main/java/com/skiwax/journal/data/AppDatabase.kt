
package com.skiwax.journal.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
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

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "skiwax-journal.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
