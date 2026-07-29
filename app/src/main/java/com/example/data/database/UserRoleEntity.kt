package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_role")
data class UserRoleEntity(
    @PrimaryKey val id: Int = 1,
    val role: String = "USER", // "USER", "SUPERVISOR", "OWNER"
    val username: String = "مستخدم عادي",
    val secretKeyUsed: String = ""
)
