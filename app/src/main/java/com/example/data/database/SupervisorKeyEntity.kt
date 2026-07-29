package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "supervisor_keys")
data class SupervisorKeyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val keySecret: String,
    val assignedTo: String,
    val permissions: String,
    val isUsed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
