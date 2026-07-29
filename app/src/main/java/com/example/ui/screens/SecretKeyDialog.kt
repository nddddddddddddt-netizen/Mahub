package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.ModViewModel

@Composable
fun SecretKeyModalDialog(
    viewModel: ModViewModel
) {
    var inputKey by remember { mutableStateOf("") }
    val validationMessage by viewModel.keyValidationResult.collectAsState()

    AlertDialog(
        onDismissRequest = { viewModel.closeSecretKeyDialog() },
        confirmButton = {
            Button(
                onClick = {
                    if (inputKey.isNotBlank()) {
                        viewModel.submitSecretKey(inputKey)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.VpnKey, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "تفعيل الصلاحيات الآن 🔐", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = { viewModel.closeSecretKeyDialog() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "إلغاء", color = TextSecondary)
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Key,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "رمز التفعيل السري للإدارة",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "أدخل المفتاح السري المخصص للوصول إلى لوحة تحكم المالك أو المشرفين وتعيين الصلاحيات",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Start
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = inputKey,
                    onValueChange = { inputKey = it },
                    label = { Text("المفتاح السري") },
                    placeholder = { Text("ادخل الرمز هنا") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (validationMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    val isSuccess = validationMessage!!.contains("بنجاح")
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSuccess) CyberGreen.copy(alpha = 0.2f) else Color(0xFF7F1D1D),
                        border = BorderStroke(1.dp, if (isSuccess) CyberGreen else Color(0xFFEF4444)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = validationMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSuccess) CyberGreen else Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        },
        containerColor = DarkSurface,
        shape = RoundedCornerShape(24.dp)
    )
}
