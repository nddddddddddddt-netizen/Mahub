package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.database.ModEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.ModViewModel

@Composable
fun HomeScreen(
    viewModel: ModViewModel,
    onNavigateToMods: (String) -> Unit,
    onNavigateToAdmin: () -> Unit
) {
    val context = LocalContext.current
    val featuredMods by viewModel.featuredMods.collectAsState()
    val recommendedMods by viewModel.recommendedMods.collectAsState()
    val allMods by viewModel.allMods.collectAsState()
    val userRoleState by viewModel.userRoleState.collectAsState()

    val userRoleName = when (userRoleState?.role) {
        "OWNER" -> "👑 المالك (Super Admin)"
        "SUPERVISOR" -> "🛡️ مشرف (${userRoleState?.username})"
        else -> "مستخدم عادي"
    }

    val selectedModForDetails by viewModel.selectedModForDetails.collectAsState()

    selectedModForDetails?.let { mod ->
        ModDetailsModalDialog(
            mod = mod,
            userRole = userRoleState?.role,
            onDismiss = { viewModel.selectModForDetails(null) },
            onDownloadClick = { viewModel.openModDownloadLink(context, mod.downloadUrl) },
            onEditClick = {
                viewModel.openEditModDialog(mod)
                onNavigateToAdmin()
            },
            onDeleteClick = { viewModel.deleteMod(mod) }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        // Top Header
        Surface(
            color = DarkSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ElectricBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "MN",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "MN HUB",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = NeonCyan
                        )
                        Text(
                            text = "عالم المودات والإضافات",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Admin Role Badge Button
                    Surface(
                        onClick = {
                            if (userRoleState?.role == "USER") {
                                viewModel.openSecretKeyDialog()
                            } else {
                                onNavigateToAdmin()
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = if (userRoleState?.role == "USER") DarkSurfaceVariant else ElectricBlueContainer,
                        border = BorderStroke(1.dp, if (userRoleState?.role == "USER") DarkBorder else NeonCyan)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (userRoleState?.role == "USER") Icons.Default.Key else Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = if (userRoleState?.role == "USER") TextSecondary else NeonCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = userRoleName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (userRoleState?.role == "USER") TextSecondary else TextPrimary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Hero Banner Card
        PaddingBox {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.6f))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner),
                        contentDescription = "Hero Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        DarkBackground.copy(alpha = 0.95f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = "أفضل المودات والإضافات!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "لتجربة ماينكرافت خرافية وتحديثات تلقائية مستمرة",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { onNavigateToMods("الكل") },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(text = "استكشف الآن", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Quick Categories Grid
        PaddingBox {
            Text(
                text = "الأقسام السريعة",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                CategoryIconButton(
                    title = "المودات",
                    icon = Icons.Default.Extension,
                    accentColor = NeonPurple,
                    isSelected = false
                ) { onNavigateToMods("أداء") }

                CategoryIconButton(
                    title = "الإضافات",
                    icon = Icons.Default.Widgets,
                    accentColor = ElectricBlue,
                    isSelected = false
                ) { onNavigateToMods("تقنيات") }

                CategoryIconButton(
                    title = "الخرائط",
                    icon = Icons.Default.Map,
                    accentColor = CyberGreen,
                    isSelected = false
                ) { onNavigateToMods("خريطة") }

                CategoryIconButton(
                    title = "السكنات",
                    icon = Icons.Default.Checkroom,
                    accentColor = AccentAmber,
                    isSelected = false
                ) { onNavigateToMods("عوالم") }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // App Download Banner
        PaddingBox {
            AppDownloadBannerCard(
                onDownloadClick = { viewModel.downloadApp(context) }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Most Downloaded Section (الأكثر تحميلاً)
        PaddingBox {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الأكثر تحميلاً 📥",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                TextClickable(text = "عرض الكل") { onNavigateToMods("الكل") }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (allMods.isEmpty()) {
            PaddingBox {
                EmptyModsCard()
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(allMods.take(6)) { mod ->
                    ModGridCard(
                        mod = mod,
                        onClick = { viewModel.selectModForDetails(mod) },
                        onDownloadClick = { viewModel.openModDownloadLink(context, mod.downloadUrl) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Discord Community Banner
        PaddingBox {
            DiscordBannerCard(
                onJoinClick = { viewModel.openDiscordChannel(context) }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Recommended For You Section (موصى بها لك)
        PaddingBox {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "موصى بها لك ⭐",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                TextClickable(text = "عرض الكل") { onNavigateToMods("الكل") }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (recommendedMods.isEmpty()) {
                EmptyModsCard()
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    recommendedMods.forEach { mod ->
                        ModCardItem(
                            mod = mod,
                            onClick = { viewModel.selectModForDetails(mod) },
                            onDownloadClick = { viewModel.openModDownloadLink(context, mod.downloadUrl) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PaddingBox(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        content = content
    )
}

@Composable
fun TextClickable(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = NeonCyan,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.clickable { onClick() }
    )
}

@Composable
fun EmptyModsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, DarkBorder)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.FolderOpen,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "لا توجد مودات حالياً في هذا القسم",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "يقوم المشرفون والمالك بإضافة وتحديث المودات بانتظام",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}
