package com.sheepfarm.manager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sheepfarm.manager.data.dao.FarmDao
import com.sheepfarm.manager.data.entity.Birth
import com.sheepfarm.manager.data.entity.HealthRecord
import com.sheepfarm.manager.data.entity.Sheep
import com.sheepfarm.manager.data.entity.WeightRecord
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class SheepViewModel @Inject constructor(
    private val dao: FarmDao
) : ViewModel() {

    init {
        viewModelScope.launch {
            if (dao.getTotalSheepCount().first() == 0) {
                populateSampleData()
            }
        }
    }

    val allSheep: StateFlow<List<Sheep>> = dao.getAllSheep()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalSheepCount: StateFlow<Int> = dao.getTotalSheepCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val femaleSheepCount: StateFlow<Int> = dao.getFemaleSheepCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val recentBirths: StateFlow<List<Birth>> = dao.getAllBirths()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val averageWeight: StateFlow<Float?> = dao.getAverageWeight()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allWeightRecords: StateFlow<List<WeightRecord>> = dao.getAllWeightRecords()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Removed .stateIn() to fix the recomposition loop issue identified in review
    fun getSheepById(id: Int): Flow<Sheep?> = dao.getSheepById(id)

    fun getWeightRecordsForSheep(sheepId: Int): Flow<List<WeightRecord>> = dao.getWeightRecordsForSheep(sheepId)

    fun getHealthRecordsForSheep(sheepId: Int): Flow<List<HealthRecord>> = dao.getHealthRecordsForSheep(sheepId)

    fun getBirthsForSheep(sheepId: Int): Flow<List<Birth>> = dao.getBirthsForSheep(sheepId)

    fun addSheep(sheep: Sheep) {
        viewModelScope.launch {
            dao.insertSheep(sheep)
        }
    }

    fun recordBirth(birth: Birth) {
        viewModelScope.launch {
            dao.insertBirth(birth)
        }
    }

    fun addWeightRecord(record: WeightRecord) {
        viewModelScope.launch {
            dao.insertWeightRecord(record)
        }
    }

    fun addHealthRecord(record: HealthRecord) {
        viewModelScope.launch {
            dao.insertHealthRecord(record)
        }
    }

    private suspend fun populateSampleData() {
        val now = Date().time
        val sheep1 = Sheep(1, "A001", "Merino", "Female", now - 86400000L * 365 * 2, null, null, "Active")
        val sheep2 = Sheep(2, "A002", "Suffolk", "Male", now - 86400000L * 365, null, null, "Active")
        val sheep3 = Sheep(3, "B001", "Dorper", "Female", now - 86400000L * 180, 1, 2, "Active")

        dao.insertSheep(sheep1)
        dao.insertSheep(sheep2)
        dao.insertSheep(sheep3)

        dao.insertBirth(Birth(1, 1, 2, 1, now - 86400000L * 180, 4.5f))

        dao.insertWeightRecord(WeightRecord(1, 1, 40.5f, now - 86400000L * 30))
        dao.insertWeightRecord(WeightRecord(2, 1, 42.0f, now - 86400000L * 15))
        dao.insertWeightRecord(WeightRecord(3, 1, 43.5f, now))

        dao.insertWeightRecord(WeightRecord(4, 2, 50.0f, now - 86400000L * 30))
        dao.insertWeightRecord(WeightRecord(5, 2, 52.0f, now))

        dao.insertHealthRecord(HealthRecord(1, 1, now - 86400000L * 60, "Vaccination", "Routine checkup"))
    }
}
