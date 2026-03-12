package com.sheepfarm.manager.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "health_records")
data class HealthRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sheepId: Int,
    val date: Long,
    val treatment: String,
    val notes: String
)
