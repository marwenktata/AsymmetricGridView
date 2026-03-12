package com.sheepfarm.manager.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sheep")
data class Sheep(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tagNumber: String,
    val breed: String,
    val gender: String, // "Male" or "Female"
    val birthDate: Long,
    val motherId: Int?,
    val fatherId: Int?,
    val status: String // "Active", "Sold", "Deceased", etc.
)
