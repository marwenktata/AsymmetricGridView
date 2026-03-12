package com.sheepfarm.manager.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.sheepfarm.manager.data.entity.Birth
import com.sheepfarm.manager.data.entity.HealthRecord
import com.sheepfarm.manager.data.entity.Sheep
import com.sheepfarm.manager.data.entity.WeightRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface FarmDao {
    @Query("SELECT * FROM sheep")
    fun getAllSheep(): Flow<List<Sheep>>

    @Query("SELECT * FROM sheep WHERE id = :id")
    fun getSheepById(id: Int): Flow<Sheep?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSheep(sheep: Sheep)

    @Query("SELECT COUNT(*) FROM sheep")
    fun getTotalSheepCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM sheep WHERE gender = 'Female'")
    fun getFemaleSheepCount(): Flow<Int>

    @Query("SELECT * FROM births ORDER BY birthDate DESC")
    fun getAllBirths(): Flow<List<Birth>>

    @Query("SELECT * FROM births WHERE motherId = :sheepId OR fatherId = :sheepId ORDER BY birthDate DESC")
    fun getBirthsForSheep(sheepId: Int): Flow<List<Birth>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBirth(birth: Birth)

    @Query("SELECT * FROM weight_records WHERE sheepId = :sheepId ORDER BY date ASC")
    fun getWeightRecordsForSheep(sheepId: Int): Flow<List<WeightRecord>>

    @Query("SELECT AVG(weight) FROM weight_records")
    fun getAverageWeight(): Flow<Float?>

    @Query("SELECT * FROM weight_records")
    fun getAllWeightRecords(): Flow<List<WeightRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightRecord(record: WeightRecord)

    @Query("SELECT * FROM health_records WHERE sheepId = :sheepId ORDER BY date DESC")
    fun getHealthRecordsForSheep(sheepId: Int): Flow<List<HealthRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealthRecord(record: HealthRecord)
}
