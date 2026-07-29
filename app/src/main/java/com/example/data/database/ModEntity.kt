package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mods")
data class ModEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val category: String,
    val version: String,
    val downloadSize: String,
    val downloadCount: String,
    val rating: Float,
    val iconType: String,
    val downloadUrl: String,
    val isUpdateAvailable: Boolean = false,
    val updateNotes: String = "",
    val isFeatured: Boolean = false,
    val isRecommended: Boolean = false,
    val addedBy: String = "المالك",
    val createdAt: Long = System.currentTimeMillis()
)
