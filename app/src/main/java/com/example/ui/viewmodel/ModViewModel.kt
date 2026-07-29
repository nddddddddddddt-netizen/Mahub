package com.example.ui.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.*
import com.example.data.repository.FirestoreRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ModViewModel(private val repository: FirestoreRepository) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfNeeded()
        }
    }

    val allMods: StateFlow<List<ModEntity>> = repository.allMods
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val featuredMods: StateFlow<List<ModEntity>> = repository.featuredMods
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recommendedMods: StateFlow<List<ModEntity>> = repository.recommendedMods
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRequests: StateFlow<List<ModRequestEntity>> = repository.allRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allActivityLogs: StateFlow<List<ActivityLogEntity>> = repository.allActivityLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSupervisorKeys: StateFlow<List<SupervisorKeyEntity>> = repository.allSupervisorKeys
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotifications: StateFlow<List<NotificationEntity>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userRoleState: StateFlow<UserRoleEntity?> = repository.userRole
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Filter states
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("الكل")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedSortOrder = MutableStateFlow("الأحدث")
    val selectedSortOrder: StateFlow<String> = _selectedSortOrder.asStateFlow()

    // Dialog & UI states
    private val _showSecretKeyDialog = MutableStateFlow(false)
    val showSecretKeyDialog: StateFlow<Boolean> = _showSecretKeyDialog.asStateFlow()

    private val _keyValidationResult = MutableStateFlow<String?>(null)
    val keyValidationResult: StateFlow<String?> = _keyValidationResult.asStateFlow()

    private val _selectedModForDetails = MutableStateFlow<ModEntity?>(null)
    val selectedModForDetails: StateFlow<ModEntity?> = _selectedModForDetails.asStateFlow()

    private val _showAddEditModDialog = MutableStateFlow(false)
    val showAddEditModDialog: StateFlow<Boolean> = _showAddEditModDialog.asStateFlow()

    private val _modBeingEdited = MutableStateFlow<ModEntity?>(null)
    val modBeingEdited: StateFlow<ModEntity?> = _modBeingEdited.asStateFlow()

    // Filtered mods list
    val filteredMods: StateFlow<List<ModEntity>> = combine(
        allMods,
        _searchQuery,
        _selectedCategory,
        _selectedSortOrder
    ) { mods, query, category, sort ->
        var list = mods

        // Filter by category
        if (category != "الكل") {
            list = list.filter { it.category.equals(category, ignoreCase = true) }
        }

        // Filter by search query
        if (query.isNotBlank()) {
            list = list.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true) ||
                        it.category.contains(query, ignoreCase = true)
            }
        }

        // Sort
        when (sort) {
            "الأكثر تحميلا" -> list.sortedByDescending { it.downloadCount }
            "الأعلى تقييماً" -> list.sortedByDescending { it.rating }
            else -> list.sortedByDescending { it.id } // "الأحدث"
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelect(category: String) {
        _selectedCategory.value = category
    }

    fun onSortOrderSelect(sort: String) {
        _selectedSortOrder.value = sort
    }

    fun openSecretKeyDialog() {
        _keyValidationResult.value = null
        _showSecretKeyDialog.value = true
    }

    fun closeSecretKeyDialog() {
        _showSecretKeyDialog.value = false
        _keyValidationResult.value = null
    }

    fun submitSecretKey(key: String) {
        viewModelScope.launch {
            val result = repository.tryActivateSecretKey(key)
            if (result == "OWNER_SUCCESS") {
                _keyValidationResult.value = "تم التفعيل بنجاح! مرحباً بك يا مالك التطبيق (Super Admin)"
                _showSecretKeyDialog.value = false
            } else if (result == "SUPERVISOR_SUCCESS") {
                _keyValidationResult.value = "تم التفعيل بنجاح! مرحباً بك في لوحة المشرفين"
                _showSecretKeyDialog.value = false
            } else {
                _keyValidationResult.value = "رمز التفعيل غير صحيح أو مستخدم سابقاً! الرمز السري للمالك هو: owuzjbsu"
            }
        }
    }

    fun switchToUserRole() {
        viewModelScope.launch {
            repository.switchRoleToUser()
        }
    }

    fun selectModForDetails(mod: ModEntity?) {
        _selectedModForDetails.value = mod
    }

    fun openAddModDialog() {
        _modBeingEdited.value = null
        _showAddEditModDialog.value = true
    }

    fun openEditModDialog(mod: ModEntity) {
        _modBeingEdited.value = mod
        _showAddEditModDialog.value = true
    }

    fun closeAddEditModDialog() {
        _showAddEditModDialog.value = false
        _modBeingEdited.value = null
    }

    fun saveMod(
        id: Long = 0,
        title: String,
        description: String,
        category: String,
        version: String,
        downloadSize: String,
        downloadCount: String,
        rating: Float,
        iconType: String,
        downloadUrl: String,
        isUpdateAvailable: Boolean,
        updateNotes: String,
        isFeatured: Boolean,
        isRecommended: Boolean,
        notifyUsers: Boolean = true
    ) {
        val currentRole = userRoleState.value
        val adminName = currentRole?.username ?: "الإدارة"

        viewModelScope.launch {
            if (id == 0L) {
                val newMod = ModEntity(
                    title = title,
                    description = description,
                    category = category,
                    version = version,
                    downloadSize = downloadSize,
                    downloadCount = downloadCount.ifBlank { "0" },
                    rating = rating,
                    iconType = iconType.ifBlank { "default" },
                    downloadUrl = downloadUrl.ifBlank { "https://www.mediafire.com" },
                    isUpdateAvailable = isUpdateAvailable,
                    updateNotes = updateNotes,
                    isFeatured = isFeatured,
                    isRecommended = isRecommended,
                    addedBy = adminName
                )
                repository.addMod(newMod, adminName)
            } else {
                val existingMod = _modBeingEdited.value
                val updated = ModEntity(
                    id = id,
                    title = title,
                    description = description,
                    category = category,
                    version = version,
                    downloadSize = downloadSize,
                    downloadCount = downloadCount,
                    rating = rating,
                    iconType = iconType,
                    downloadUrl = downloadUrl,
                    isUpdateAvailable = isUpdateAvailable,
                    updateNotes = updateNotes,
                    isFeatured = isFeatured,
                    isRecommended = isRecommended,
                    addedBy = existingMod?.addedBy ?: adminName
                )
                repository.updateMod(updated, adminName, notifyUsers)
            }
            closeAddEditModDialog()
        }
    }

    fun deleteMod(mod: ModEntity) {
        val adminName = userRoleState.value?.username ?: "الإدارة"
        viewModelScope.launch {
            repository.deleteMod(mod.id, mod.title, adminName)
            if (_selectedModForDetails.value?.id == mod.id) {
                _selectedModForDetails.value = null
            }
        }
    }

    fun submitModRequest(modName: String, details: String, link: String, requesterName: String) {
        viewModelScope.launch {
            val req = ModRequestEntity(
                modName = modName,
                details = details,
                fileOrLinkUrl = link,
                requesterName = requesterName.ifBlank { "مستخدم MN HUB" }
            )
            repository.submitModRequest(req)
        }
    }

    fun updateModRequestStatus(requestId: Long, status: String) {
        val adminName = userRoleState.value?.username ?: "الإدارة"
        viewModelScope.launch {
            repository.updateModRequestStatus(requestId, status, adminName)
        }
    }

    fun deleteModRequest(id: Long) {
        viewModelScope.launch {
            repository.deleteModRequest(id)
        }
    }

    fun createSupervisorKey(keySecret: String, assignedTo: String, permissions: String) {
        val creatorName = userRoleState.value?.username ?: "المالك"
        viewModelScope.launch {
            repository.createSupervisorKey(keySecret, assignedTo, permissions, creatorName)
        }
    }

    fun openDiscordChannel(context: Context) {
        val discordUrl = "https://discord.gg/NtybxFaQ8"
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(discordUrl))
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "الرابط: $discordUrl", Toast.LENGTH_LONG).show()
        }
    }

    fun downloadApp(context: Context) {
        val appUrl = "https://example.com/mn-hub-latest.apk" // Replace with real URL
        downloadFile(context, appUrl, "MN_HUB_Latest.apk", "جاري تحميل تطبيق MN HUB")
    }

    fun openModDownloadLink(context: Context, url: String) {
        val downloadUrl = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
        val fileName = Uri.parse(downloadUrl).lastPathSegment ?: "mod_file.zip"
        downloadFile(context, downloadUrl, fileName, "جاري تحميل المود")
    }

    private fun downloadFile(context: Context, url: String, fileName: String, title: String) {
        try {
            val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
            val request = android.app.DownloadManager.Request(Uri.parse(url))
                .setTitle(title)
                .setDescription(fileName)
                .setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_DOWNLOADS, fileName)
            
            downloadManager.enqueue(request)
            Toast.makeText(context, "بدأ التحميل...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "فشل بدء التحميل. تأكد من صحة الرابط.", Toast.LENGTH_LONG).show()
        }
    }
}

class ModViewModelFactory(private val repository: FirestoreRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ModViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ModViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
