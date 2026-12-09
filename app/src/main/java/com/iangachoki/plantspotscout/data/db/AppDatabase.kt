package com.iangachoki.plantspotscout.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** The app's database. Use [getInstance] so there is only one per process. */
// Schema export is off for now; turn it on when migrations are needed.
@Database(
    entities = [PlantTypeEntity::class, SpotEntity::class, PlantEntity::class, ReadingEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(LightBandConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun plantTypeDao(): PlantTypeDao
    abstract fun spotDao(): SpotDao
    abstract fun plantDao(): PlantDao
    abstract fun readingDao(): ReadingDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, AppDatabase::class.java, "plant_spot_scout.db"
            ).build().also {
                instance = it
                seedIfEmpty(it)
            }
        }

        private fun seedIfEmpty(db: AppDatabase) {
            CoroutineScope(Dispatchers.IO).launch {
                val dao = db.plantTypeDao()
                if (dao.count() == 0) dao.insertAll(seedPlantTypes)
            }
        }
    }
}
