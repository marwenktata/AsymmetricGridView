package com.sheepfarm.manager.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "births")
data class Birth(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val motherId: Int,
    val fatherId: Int?,
    val numberOfLambs: Int,
    val birthDate: Long,
    val birthWeight: Float
)
