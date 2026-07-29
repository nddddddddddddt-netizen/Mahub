package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mod_requests")
data class ModRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val modName: String,
    val details: String,
    val fileOrLinkUrl: String,
    val requesterName: String,
    val status: String = "قيد المراجعة",
    val createdAt: Long = System.currentTimeMillis()
)
