package com.example.data.repository

import com.example.data.database.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class ModRepository(private val dao: ModDao) {

    val allMods: Flow<List<ModEntity>> = dao.getAllMods()
    val featuredMods: Flow<List<ModEntity>> = dao.getFeaturedMods()
    val recommendedMods: Flow<List<ModEntity>> = dao.getRecommendedMods()

    val allRequests: Flow<List<ModRequestEntity>> = dao.getAllModRequests()
    val allActivityLogs: Flow<List<ActivityLogEntity>> = dao.getAllActivityLogs()
    val allSupervisorKeys: Flow<List<SupervisorKeyEntity>> = dao.getAllSupervisorKeys()
    val allNotifications: Flow<List<NotificationEntity>> = dao.getAllNotifications()
    val userRole: Flow<UserRoleEntity?> = dao.getUserRole()

    suspend fun seedInitialDataIfNeeded() {
        val count = dao.getModCount()
        if (count == 0) {
            // Seed notifications
            dao.insertNotification(
                NotificationEntity(
                    title = "مرحباً بك في التطبيق!",
                    message = "تم إنشاء قاعدة البيانات بنجاح.",
                    type = "GENERAL"
                )
            )

            // Seed user role
            val currentRole = dao.getUserRole().firstOrNull()
            if (currentRole == null) {
                dao.setUserRole(UserRoleEntity(id = 1, role = "USER", username = "مستخدم عادي"))
            }
        }
    }

    suspend fun addMod(mod: ModEntity, adminName: String) {
        dao.insertMod(mod)
        dao.insertActivityLog(
            ActivityLogEntity(
                adminName = adminName,
                action = "إضافة مود جديد",
                details = "قام بإضافة المود (${mod.title}) في تصنيف ${mod.category}"
            )
        )
        // Send notification to users about new mod release!
        dao.insertNotification(
            NotificationEntity(
                title = "مود جديد: ${mod.title} 🚀",
                message = "تم إضافة مود جديد (${mod.title}) الإصدار ${mod.version}. احصل عليه الآن!",
                type = "NEW_MOD"
            )
        )
    }

    suspend fun updateMod(mod: ModEntity, adminName: String, notifyUsersOfUpdate: Boolean) {
        dao.updateMod(mod)
        dao.insertActivityLog(
            ActivityLogEntity(
                adminName = adminName,
                action = "تعديل مود",
                details = "قام بتحديث بيانات المود (${mod.title})"
            )
        )
        if (notifyUsersOfUpdate || mod.isUpdateAvailable) {
            dao.insertNotification(
                NotificationEntity(
                    title = "تحديث جديد لمود ${mod.title} ⚡",
                    message = if (mod.updateNotes.isNotBlank()) mod.updateNotes else "تم صدور تحديث جديد لمود ${mod.title} (${mod.version})",
                    type = "MOD_UPDATE"
                )
            )
        }
    }

    suspend fun deleteMod(modId: Long, modTitle: String, adminName: String) {
        dao.deleteMod(modId)
        dao.insertActivityLog(
            ActivityLogEntity(
                adminName = adminName,
                action = "حذف مود",
                details = "قام بحذف المود ($modTitle)"
            )
        )
    }

    suspend fun submitModRequest(request: ModRequestEntity) {
        dao.insertModRequest(request)
        // Send alert notification to Admin
        dao.insertNotification(
            NotificationEntity(
                title = "طلب مود جديد من ${request.requesterName} 🔔",
                message = "وصل طلب جديد للمود: ${request.modName}",
                type = "REQUEST_ALERT"
            )
        )
    }

    suspend fun updateModRequestStatus(requestId: Long, newStatus: String, adminName: String) {
        dao.getAllModRequests().firstOrNull()?.find { it.id == requestId }?.let { request ->
            val updated = request.copy(status = newStatus)
            dao.updateModRequest(updated)
            dao.insertActivityLog(
                ActivityLogEntity(
                    adminName = adminName,
                    action = "تغيير حالة طلب مود",
                    details = "تم تغيير حالة طلب المود (${request.modName}) إلى $newStatus"
                )
            )
        }
    }

    suspend fun deleteModRequest(id: Long) {
        dao.deleteModRequest(id)
    }

    suspend fun createSupervisorKey(keySecret: String, assignedTo: String, permissions: String, creatorName: String) {
        val entity = SupervisorKeyEntity(
            keySecret = keySecret,
            assignedTo = assignedTo,
            permissions = permissions,
            isUsed = false
        )
        dao.insertSupervisorKey(entity)
        dao.insertActivityLog(
            ActivityLogEntity(
                adminName = creatorName,
                action = "إنشاء مفتاح تفعيل مشرف",
                details = "تم إنشاء مفتاح سر لبدء الصلاحيات للمشرف ($assignedTo)"
            )
        )
    }

    suspend fun tryActivateSecretKey(inputKey: String): String {
        val trimmed = inputKey.trim()
        if (trimmed == "owuzjbsu") {
            // Owner master secret key!
            val newRole = UserRoleEntity(id = 1, role = "OWNER", username = "المالك (Super Admin)", secretKeyUsed = trimmed)
            dao.setUserRole(newRole)
            dao.insertActivityLog(
                ActivityLogEntity(
                    adminName = "المالك",
                    action = "تسجيل دخول المالك",
                    details = "تم تفعيل صلاحيات المالك عبر المفتاح السري الرئيسي"
                )
            )
            return "OWNER_SUCCESS"
        }

        // Check supervisor key
        val keyFound = dao.findUnusedSupervisorKey(trimmed)
        if (keyFound != null) {
            val updatedKey = keyFound.copy(isUsed = true)
            dao.updateSupervisorKey(updatedKey)
            val newRole = UserRoleEntity(
                id = 1,
                role = "SUPERVISOR",
                username = if (keyFound.assignedTo.isNotBlank()) keyFound.assignedTo else "مشرف",
                secretKeyUsed = trimmed
            )
            dao.setUserRole(newRole)
            dao.insertActivityLog(
                ActivityLogEntity(
                    adminName = newRole.username,
                    action = "تفعيل حساب مشرف",
                    details = "تم استخدام مفتاح التفعيل السرّي بنجاح للصلاحيات: ${keyFound.permissions}"
                )
            )
            return "SUPERVISOR_SUCCESS"
        }

        return "INVALID_KEY"
    }

    suspend fun switchRoleToUser() {
        dao.setUserRole(UserRoleEntity(id = 1, role = "USER", username = "مستخدم عادي", secretKeyUsed = ""))
    }
}
