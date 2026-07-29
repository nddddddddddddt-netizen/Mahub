package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.ActivityLogEntity
import com.example.data.database.ModEntity
import com.example.data.database.ModRequestEntity
import com.example.data.database.SupervisorKeyEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.ModViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AdminPanelScreen(
    viewModel: ModViewModel
) {
    val context = LocalContext.current
    val userRoleState by viewModel.userRoleState.collectAsState()
    val allMods by viewModel.allMods.collectAsState()
    val allRequests by viewModel.allRequests.collectAsState()
    val allActivityLogs by viewModel.allActivityLogs.collectAsState()
    val allSupervisorKeys by viewModel.allSupervisorKeys.collectAsState()

    val showAddEditDialog by viewModel.showAddEditModDialog.collectAsState()
    val modBeingEdited by viewModel.modBeingEdited.collectAsState()

    var selectedAdminTab by remember { mutableStateOf(0) } // 0: المودات, 1: الطلبات, 2: المشرفين والمفاتيح, 3: سجل الأنشطة

    val isOwnerOrSupervisor = userRoleState?.role == "OWNER" || userRoleState?.role == "SUPERVISOR"

    if (showAddEditDialog) {
        AddEditModModalDialog(
            modToEdit = modBeingEdited,
            onDismiss = { viewModel.closeAddEditModDialog() },
            onSave = { id, title, desc, cat, ver, size, count, rating, icon, url, isUpdate, notes, isFeatured, isRec, notify ->
                viewModel.saveMod(id, title, desc, cat, ver, size, count, rating, icon, url, isUpdate, notes, isFeatured, isRec, notify)
                Toast.makeText(context, "تم حفظ المود بنجاح وإرسال التحديثات!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Admin Top Bar
        Surface(color = DarkSurface, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "لوحة تحكم الإدارة والمشرفين",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    if (isOwnerOrSupervisor) {
                        OutlinedButton(
                            onClick = { viewModel.switchToUserRole() },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(text = "خروج من الإدارة", fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "الحساب الحالي: ",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                    Text(
                        text = when (userRoleState?.role) {
                            "OWNER" -> "👑 المالك الرئيسي (Super Admin)"
                            "SUPERVISOR" -> "🛡️ مشرف (${userRoleState?.username})"
                            else -> "مستخدم عادي (لم يتم تفعيل الإدارة)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = NeonCyan
                    )
                }
            }
        }

        if (!isOwnerOrSupervisor) {
            // Lock screen state for non-admins
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, NeonCyan)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "لوحة التحكم محميّة!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "أدخل المفتاح السرّي للوصول كمالك أو ادخل مفتاح المشرف للتفعيل",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.openSecretKeyDialog() },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Key, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "إدخال الرمز السري الآن", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            // Admin Panel Tabs
            TabRow(
                selectedTabIndex = selectedAdminTab,
                containerColor = DarkSurface,
                contentColor = NeonCyan
            ) {
                Tab(
                    selected = selectedAdminTab == 0,
                    onClick = { selectedAdminTab = 0 },
                    text = { Text("المودات (${allMods.size})", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedAdminTab == 1,
                    onClick = { selectedAdminTab = 1 },
                    text = { Text("الطلبات (${allRequests.size})", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedAdminTab == 2,
                    onClick = { selectedAdminTab = 2 },
                    text = { Text("المشرفين", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedAdminTab == 3,
                    onClick = { selectedAdminTab = 3 },
                    text = { Text("سجل الأنشطة", fontWeight = FontWeight.Bold) }
                )
            }

            when (selectedAdminTab) {
                0 -> AdminModsTab(allMods = allMods, viewModel = viewModel)
                1 -> AdminRequestsTab(allRequests = allRequests, viewModel = viewModel)
                2 -> AdminSupervisorsTab(allKeys = allSupervisorKeys, viewModel = viewModel, userRole = userRoleState?.role)
                3 -> AdminActivityLogsTab(logs = allActivityLogs)
            }
        }
    }
}

@Composable
fun AdminModsTab(allMods: List<ModEntity>, viewModel: ModViewModel) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "قائمة المودات المتاحة",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Button(
                onClick = { viewModel.openAddModDialog() },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "إضافة مود جديد", fontWeight = FontWeight.Bold)
            }
        }

        if (allMods.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "لا يوجد مودات حالياً. اضغط على زر 'إضافة مود جديد' لبدء النشر",
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(allMods, key = { it.id }) { mod ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface),
                        border = BorderStroke(1.dp, DarkBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ModIconBadge(iconType = mod.iconType, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = mod.title, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text(text = "${mod.category} • ${mod.version}", fontSize = 12.sp, color = TextSecondary)
                            }

                            Row {
                                IconButton(onClick = { viewModel.openEditModDialog(mod) }) {
                                    Icon(imageVector = Icons.Default.Edit, contentDescription = "تعديل", tint = NeonCyan)
                                }
                                IconButton(onClick = { viewModel.deleteMod(mod) }) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "حذف", tint = Color(0xFFEF4444))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminRequestsTab(allRequests: List<ModRequestEntity>, viewModel: ModViewModel) {
    if (allRequests.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "لا يوجد طلبات مودات حالياً من المستخدمين", color = TextSecondary)
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(allRequests, key = { it.id }) { req ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, DarkBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = req.modName, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
                            Text(text = "الحالة: ${req.status}", color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        if (req.details.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = req.details, color = TextSecondary, fontSize = 13.sp)
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "الطالب: ${req.requesterName}", color = TextMuted, fontSize = 12.sp)

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.updateModRequestStatus(req.id, "تم القبول") },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(text = "قبول الطلب")
                            }
                            Button(
                                onClick = { viewModel.updateModRequestStatus(req.id, "مرفوض") },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C)),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(text = "رفض الطلب")
                            }
                            IconButton(onClick = { viewModel.deleteModRequest(req.id) }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = TextMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminSupervisorsTab(allKeys: List<SupervisorKeyEntity>, viewModel: ModViewModel, userRole: String?) {
    var assignedTo by remember { mutableStateOf("") }
    var permissions by remember { mutableStateOf("إضافة وتعديل المودات") }
    val generatedKeySecret = remember { "MOD-KEY-" + (1000..9999).random() }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, ElectricBlueContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "إنشاء مفتاح تفعيل سري لمشرف جديد 🔑",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NeonCyan
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "يرجى الاحتفاظ بالمفتاح السري الخاص بك في مكان آمن",
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentAmber,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = assignedTo,
                        onValueChange = { assignedTo = it },
                        label = { Text("اسم المشرف الجديد") },
                        placeholder = { Text("مثال: المشرف خالد") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = permissions,
                        onValueChange = { permissions = it },
                        label = { Text("الصلاحيات الممنوحة") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (assignedTo.isBlank()) return@Button
                            val key = "KEY-" + (10000..99999).random()
                            viewModel.createSupervisorKey(key, assignedTo, permissions)
                            assignedTo = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.VpnKey, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "توليد مفتاح تفعيل سري", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text(
                text = "قائمة المفاتيح السرية الصادرة للمشرفين",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        items(allKeys, key = { it.id }) { keyItem ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, DarkBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "المشرف: ${keyItem.assignedTo}", fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(text = "المفتاح السري: ${keyItem.keySecret}", color = NeonCyan, fontWeight = FontWeight.Bold)
                        Text(text = "الصلاحيات: ${keyItem.permissions}", fontSize = 12.sp, color = TextSecondary)
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (keyItem.isUsed) Color(0xFF334155) else CyberGreen.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = if (keyItem.isUsed) "مستخدم" else "متاح للتفعيل",
                            fontSize = 11.sp,
                            color = if (keyItem.isUsed) TextMuted else CyberGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminActivityLogsTab(logs: List<ActivityLogEntity>) {
    val dateFormat = remember { SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault()) }

    if (logs.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "لا يوجد أنشطة مسجلة حتى الآن", color = TextSecondary)
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(logs, key = { it.id }) { log ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, DarkBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "🛡️ ${log.adminName}", fontWeight = FontWeight.Bold, color = NeonCyan, fontSize = 14.sp)
                            Text(text = dateFormat.format(Date(log.timestamp)), fontSize = 11.sp, color = TextMuted)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = log.action, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = log.details, color = TextSecondary, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun AddEditModModalDialog(
    modToEdit: ModEntity?,
    onDismiss: () -> Unit,
    onSave: (
        id: Long,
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
        notifyUsers: Boolean
    ) -> Unit
) {
    var title by remember { mutableStateOf(modToEdit?.title ?: "") }
    var description by remember { mutableStateOf(modToEdit?.description ?: "") }
    var category by remember { mutableStateOf(modToEdit?.category ?: "أداء") }
    var version by remember { mutableStateOf(modToEdit?.version ?: "v1.0.0") }
    var downloadSize by remember { mutableStateOf(modToEdit?.downloadSize ?: "5.0 MB") }
    var downloadCount by remember { mutableStateOf(modToEdit?.downloadCount ?: "100K") }
    var ratingText by remember { mutableStateOf(modToEdit?.rating?.toString() ?: "4.7") }
    var iconType by remember { mutableStateOf(modToEdit?.iconType ?: "sodium") }
    var downloadUrl by remember { mutableStateOf(modToEdit?.downloadUrl ?: "https://www.mediafire.com") }
    var isUpdateAvailable by remember { mutableStateOf(modToEdit?.isUpdateAvailable ?: false) }
    var updateNotes by remember { mutableStateOf(modToEdit?.updateNotes ?: "") }
    var isFeatured by remember { mutableStateOf(modToEdit?.isFeatured ?: true) }
    var isRecommended by remember { mutableStateOf(modToEdit?.isRecommended ?: true) }
    var notifyUsers by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) return@Button
                    val rating = ratingText.toFloatOrNull() ?: 4.5f
                    onSave(
                        modToEdit?.id ?: 0L,
                        title,
                        description,
                        category,
                        version,
                        downloadSize,
                        downloadCount,
                        rating,
                        iconType,
                        downloadUrl,
                        isUpdateAvailable,
                        updateNotes,
                        isFeatured,
                        isRecommended,
                        notifyUsers
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = if (modToEdit == null) "نشر المود الآن 🚀" else "حفظ التعديلات وتحديث البيانات", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text(text = "إلغاء")
            }
        },
        title = {
            Text(
                text = if (modToEdit == null) "إضافة مود جديد" else "تعديل مود: ${modToEdit.title}",
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان المود *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("الوصف") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("التصنيف (أداء، تقنيات، خريطة، عوالم...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = version, onValueChange = { version = it }, label = { Text("الإصدار (مثل v1.20.4)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = downloadSize, onValueChange = { downloadSize = it }, label = { Text("حجم الملف (مثل 12.5 MB)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = downloadUrl, onValueChange = { downloadUrl = it }, label = { Text("رابط ميديا فاير / رابط التحميل Direct Link") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isUpdateAvailable, onCheckedChange = { isUpdateAvailable = it })
                    Text(text = "يوجد تحديث تلقائي جديد لهذا المود", color = TextPrimary)
                }

                if (isUpdateAvailable) {
                    OutlinedTextField(
                        value = updateNotes,
                        onValueChange = { updateNotes = it },
                        label = { Text("ملاحظات التحديث للـ Users") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = notifyUsers, onCheckedChange = { notifyUsers = it })
                    Text(text = "إرسال إشعار فوري للمستخدمين بهذا التحديث", color = NeonCyan, fontWeight = FontWeight.Bold)
                }
            }
        },
        containerColor = DarkSurface,
        shape = RoundedCornerShape(20.dp)
    )
}
