package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.remote.AppUpdateChecker
import com.example.data.remote.AppUpdateInfo
import com.example.ui.icons.filled.CloudDownload
import com.example.ui.theme.TurquoiseContainer

fun launchUpdateDownloadUrl(context: Context, url: String): Boolean {
    if (!AppUpdateChecker.isSafeHttpsUrl(url)) return false
    return runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url.trim())).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}

@Composable
fun AppUpdateBannerCard(
    updateInfo: AppUpdateInfo,
    installedVersionName: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = TurquoiseContainer,
            contentColor = Color(0xFF0F2F2C)
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_app_update_banner")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CloudDownload,
                    contentDescription = "Nueva actualización disponible",
                    tint = Color(0xFF0F524C)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Nueva actualización disponible (v${updateInfo.versionName})",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF0F2F2C)
                    )
                    Text(
                        text = "Tienes v$installedVersionName instalada. Descarga el APK y tócalo para actualizar manteniendo tus perfiles.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF134E4A)
                    )
                }
            }
            if (updateInfo.releaseNotes.isNotBlank()) {
                Text(
                    text = updateInfo.releaseNotes,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF134E4A),
                    maxLines = 3
                )
            }
            Button(
                onClick = { launchUpdateDownloadUrl(context, updateInfo.downloadUrl) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0F524C),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_download_update_button")
            ) {
                Icon(Icons.Filled.CloudDownload, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Actualizar ahora a v${updateInfo.versionName}")
            }
        }
    }
}
