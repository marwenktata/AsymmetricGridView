package com.sheepfarm.manager.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.sheepfarm.manager.data.dao.FarmDao
import com.sheepfarm.manager.data.entity.Birth
import com.sheepfarm.manager.data.entity.HealthRecord
import com.sheepfarm.manager.data.entity.Sheep
import com.sheepfarm.manager.data.entity.WeightRecord

@Database(
    entities = [Sheep::class, Birth::class, WeightRecord::class, HealthRecord::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun farmDao(): FarmDao
}
