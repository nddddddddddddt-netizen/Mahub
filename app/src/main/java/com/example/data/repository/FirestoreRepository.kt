package com.example.data.repository

import com.example.data.database.*
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreRepository {
    private val db = FirebaseFirestore.getInstance()

    val allMods: Flow<List<ModEntity>> = callbackFlow {
        val listener = db.collection("mods").addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val list = snapshot.documents.mapNotNull { it.toObject(ModEntity::class.java)?.copy(id = it.id.toLongOrNull() ?: System.currentTimeMillis()) }
                trySend(list)
            }
        }
        awaitClose { listener.remove() }
    }

    val featuredMods: Flow<List<ModEntity>> = callbackFlow {
        val listener = db.collection("mods").whereEqualTo("isFeatured", true).addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val list = snapshot.documents.mapNotNull { it.toObject(ModEntity::class.java)?.copy(id = it.id.toLongOrNull() ?: System.currentTimeMillis()) }
                trySend(list)
            }
        }
        awaitClose { listener.remove() }
    }

    val recommendedMods: Flow<List<ModEntity>> = callbackFlow {
        val listener = db.collection("mods").whereEqualTo("isRecommended", true).addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val list = snapshot.documents.mapNotNull { it.toObject(ModEntity::class.java)?.copy(id = it.id.toLongOrNull() ?: System.currentTimeMillis()) }
                trySend(list)
            }
        }
        awaitClose { listener.remove() }
    }

    val allRequests: Flow<List<ModRequestEntity>> = callbackFlow {
        val listener = db.collection("mod_requests").addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val list = snapshot.documents.mapNotNull { it.toObject(ModRequestEntity::class.java)?.copy(id = it.id.toLongOrNull() ?: System.currentTimeMillis()) }
                trySend(list)
            }
        }
        awaitClose { listener.remove() }
    }

    val allActivityLogs: Flow<List<ActivityLogEntity>> = callbackFlow {
        val listener = db.collection("activity_logs").addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val list = snapshot.documents.mapNotNull { it.toObject(ActivityLogEntity::class.java)?.copy(id = it.id.toLongOrNull() ?: System.currentTimeMillis()) }
                trySend(list)
            }
        }
        awaitClose { listener.remove() }
    }

    val allSupervisorKeys: Flow<List<SupervisorKeyEntity>> = callbackFlow {
        val listener = db.collection("supervisor_keys").addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val list = snapshot.documents.mapNotNull { it.toObject(SupervisorKeyEntity::class.java)?.copy(id = it.id.toLongOrNull() ?: System.currentTimeMillis()) }
                trySend(list)
            }
        }
        awaitClose { listener.remove() }
    }

    val allNotifications: Flow<List<NotificationEntity>> = callbackFlow {
        val listener = db.collection("notifications").addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val list = snapshot.documents.mapNotNull { it.toObject(NotificationEntity::class.java)?.copy(id = it.id.toLongOrNull() ?: System.currentTimeMillis()) }
                trySend(list)
            }
        }
        awaitClose { listener.remove() }
    }

    val userRole: Flow<UserRoleEntity?> = callbackFlow {
        val listener = db.collection("user_roles").document("current_user").addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(null)
                return@addSnapshotListener
            }
            if (snapshot != null && snapshot.exists()) {
                trySend(snapshot.toObject(UserRoleEntity::class.java))
            } else {
                val defaultRole = UserRoleEntity(id = 1, role = "USER", username = "مستخدم عادي")
                db.collection("user_roles").document("current_user").set(defaultRole)
                trySend(defaultRole)
            }
        }
        awaitClose { listener.remove() }
    }

    suspend fun tryActivateSecretKey(key: String): String {
        if (key == "owuzjbsu") {
            db.collection("user_roles").document("current_user")
                .set(UserRoleEntity(id = 1, role = "OWNER", username = "المالك الرئيسي"))
            return "OWNER_SUCCESS"
        }
        return "ERROR"
    }

    suspend fun switchRoleToUser() {
        db.collection("user_roles").document("current_user")
            .set(UserRoleEntity(id = 1, role = "USER", username = "مستخدم عادي"))
    }

    suspend fun addMod(mod: ModEntity, adminName: String) {
        val id = System.currentTimeMillis()
        val newMod = mod.copy(id = id)
        db.collection("mods").document(id.toString()).set(newMod)
        addActivityLog("إضافة مود", "تمت إضافة المود: ${mod.title}", adminName)
    }

    suspend fun updateMod(mod: ModEntity, adminName: String, notifyUsers: Boolean) {
        db.collection("mods").document(mod.id.toString()).set(mod)
        addActivityLog("تحديث مود", "تم تحديث المود: ${mod.title}", adminName)
        if (notifyUsers) {
            addNotification("تحديث مود ${mod.title}", "تم توفير إصدار جديد أو تحديث بيانات المود", "MOD_UPDATE")
        }
    }

    suspend fun deleteMod(modId: Long, title: String, adminName: String) {
        db.collection("mods").document(modId.toString()).delete()
        addActivityLog("حذف مود", "تم حذف المود: $title", adminName)
    }

    suspend fun submitModRequest(request: ModRequestEntity) {
        val id = System.currentTimeMillis()
        val req = request.copy(id = id)
        db.collection("mod_requests").document(id.toString()).set(req)
        addNotification("طلب مود جديد", "تم استلام طلب لمود: ${request.modName}", "REQUEST_SUBMITTED")
    }

    suspend fun updateModRequestStatus(requestId: Long, status: String, adminName: String) {
        db.collection("mod_requests").document(requestId.toString()).update("status", status)
        addActivityLog("تحديث حالة طلب", "تم تحديث حالة الطلب $requestId إلى $status", adminName)
    }

    suspend fun deleteModRequest(id: Long) {
        db.collection("mod_requests").document(id.toString()).delete()
    }

    suspend fun createSupervisorKey(keySecret: String, assignedTo: String, permissions: String, adminName: String) {
        val id = System.currentTimeMillis()
        val newKey = SupervisorKeyEntity(id = id, keySecret = keySecret, assignedTo = assignedTo, permissions = permissions, isUsed = false)
        db.collection("supervisor_keys").document(id.toString()).set(newKey)
        addActivityLog("إنشاء مفتاح مشرف", "تم إنشاء مفتاح جديد للمشرف: $assignedTo", adminName)
    }

    private suspend fun addActivityLog(action: String, details: String, adminName: String) {
        val id = System.currentTimeMillis()
        val log = ActivityLogEntity(id = id, adminName = adminName, action = action, details = details)
        db.collection("activity_logs").document(id.toString()).set(log)
    }

    private suspend fun addNotification(title: String, message: String, type: String) {
        val id = System.currentTimeMillis()
        val notif = NotificationEntity(id = id, title = title, message = message, type = type)
        db.collection("notifications").document(id.toString()).set(notif)
    }

    suspend fun seedInitialDataIfNeeded() {
        // Handled by userRole default value fallback
    }
}
