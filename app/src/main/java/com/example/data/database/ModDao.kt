package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ModDao {
    // Mods
    @Query("SELECT * FROM mods ORDER BY id DESC")
    fun getAllMods(): Flow<List<ModEntity>>

    @Query("SELECT * FROM mods WHERE id = :id")
    suspend fun getModById(id: Long): ModEntity?

    @Query("SELECT * FROM mods WHERE isFeatured = 1 ORDER BY id DESC")
    fun getFeaturedMods(): Flow<List<ModEntity>>

    @Query("SELECT * FROM mods WHERE isRecommended = 1 ORDER BY id DESC")
    fun getRecommendedMods(): Flow<List<ModEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMod(mod: ModEntity): Long

    @Update
    suspend fun updateMod(mod: ModEntity)

    @Query("DELETE FROM mods WHERE id = :id")
    suspend fun deleteMod(id: Long)

    @Query("DELETE FROM mods")
    suspend fun deleteAllMods()

    @Query("SELECT COUNT(*) FROM mods")
    suspend fun getModCount(): Int

    // Mod Requests
    @Query("SELECT * FROM mod_requests ORDER BY id DESC")
    fun getAllModRequests(): Flow<List<ModRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModRequest(request: ModRequestEntity): Long

    @Update
    suspend fun updateModRequest(request: ModRequestEntity)

    @Query("DELETE FROM mod_requests WHERE id = :id")
    suspend fun deleteModRequest(id: Long)

    // Activity Logs
    @Query("SELECT * FROM activity_logs ORDER BY id DESC")
    fun getAllActivityLogs(): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(log: ActivityLogEntity): Long

    // Supervisor Keys
    @Query("SELECT * FROM supervisor_keys ORDER BY id DESC")
    fun getAllSupervisorKeys(): Flow<List<SupervisorKeyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupervisorKey(key: SupervisorKeyEntity): Long

    @Query("SELECT * FROM supervisor_keys WHERE keySecret = :secret AND isUsed = 0 LIMIT 1")
    suspend fun findUnusedSupervisorKey(secret: String): SupervisorKeyEntity?

    @Update
    suspend fun updateSupervisorKey(key: SupervisorKeyEntity)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY id DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationAsRead(id: Long)

    // User Role State
    @Query("SELECT * FROM user_role WHERE id = 1")
    fun getUserRole(): Flow<UserRoleEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setUserRole(userRole: UserRoleEntity)
}
