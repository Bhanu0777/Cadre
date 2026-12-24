package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.PhotoShot
import com.example.ui.components.CadreFramedPhoto
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldSoft
import com.example.ui.theme.Charcoal
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.Graphite
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Obsidian
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.WarmAsh
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DetailScreen(
    shot: PhotoShot,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit
) {
    BackHandler { onBack() }

    var showDeleteConfirm by remember { mutableStateOf(false) }
    val exifLine = remember(shot) {
        "${shot.focalLength} · ${shot.aperture} · ${shot.shutterSpeed} · ${shot.iso}"
    }
    val dateLabel = remember(shot.createdAtMillis) {
        SimpleDateFormat("MMM dd, yyyy · h:mm a", Locale.US).format(Date(shot.createdAtMillis))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("detail_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = IvoryPaper
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("detail_favorite_button")
                ) {
                    Icon(
                        imageVector = if (shot.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_favorite),
                        tint = if (shot.isFavorite) CinemaRed else IvoryPaper
                    )
                }
                IconButton(
                    onClick = onExport,
                    modifier = Modifier.testTag("detail_export_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Download,
                        contentDescription = "Save to gallery",
                        tint = IvoryPaper
                    )
                }
                IconButton(
                    onClick = onShare,
                    modifier = Modifier.testTag("detail_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.cd_share),
                        tint = IvoryPaper
                    )
                }
                IconButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier.testTag("detail_delete_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = stringResource(R.string.cd_delete),
                        tint = CoolSilver
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CadreFramedPhoto(
                sourceUri = shot.sourceUri,
                recipe = shot.toRecipe(),
                exifLine = exifLine,
                createdAtMillis = shot.createdAtMillis,
                contentDescription = shot.title,
                cornerRadius = 14.dp,
                modifier = Modifier.fillMaxWidth()
            )

            // Title & Location
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = shot.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = IvoryPaper
                    )
                    Text(
                        text = "${shot.location} · $dateLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = CoolSilver
                    )
                }
                if (shot.isVideo) {
                    Surface(
                        color = CinemaRed.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "REEL 0:${String.format(Locale.US, "%02d", shot.videoDurationSeconds)}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = CinemaRed,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Optical EXIF Strip
            Surface(
                color = Charcoal,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, WarmAsh, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ExifCell("LENS", shot.focalLength)
                    ExifCell("APERTURE", shot.aperture)
                    ExifCell("SHUTTER", shot.shutterSpeed)
                    ExifCell("ISO", shot.iso.removePrefix("ISO "))
                    ExifCell("FILM", shot.filmLook.shortCode)
                }
            }

            // AI Composition Analysis Card
            if (shot.scanSubject != null || shot.scanRationale != null) {
                Surface(
                    color = Graphite,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BrassGold.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = BrassGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "COMPOSITION READ",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = BrassGold
                                )
                            }
                            if (shot.scanScore != null) {
                                Surface(
                                    color = BrassGoldSoft,
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = "SCORE ${shot.scanScore}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        color = BrassGold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        shot.scanRationale?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryPaper
                            )
                        }
                        shot.scanSubject?.let {
                            Text(
                                text = "Subject: $it",
                                style = MaterialTheme.typography.bodySmall,
                                color = CoolSilver
                            )
                        }
                        shot.scanLight?.let {
                            Text(
                                text = "Light: $it",
                                style = MaterialTheme.typography.bodySmall,
                                color = CoolSilver
                            )
                        }
                        shot.scanComposition?.let {
                            Text(
                                text = "Frame: $it",
                                style = MaterialTheme.typography.bodySmall,
                                color = CoolSilver
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Primary Bottom Action
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Graphite)
                .border(1.dp, WarmAsh.copy(alpha = 0.5f))
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Button(
                onClick = onEdit,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrassGold,
                    contentColor = Obsidian
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("detail_edit_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Edit photo",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = Charcoal,
            titleContentColor = IvoryPaper,
            textContentColor = CoolSilver,
            title = { Text("Delete this frame?", fontFamily = PlayfairDisplayFontFamily) },
            text = { Text("This removes \"${shot.title}\" from your Film Roll.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    }
                ) {
                    Text("Delete", color = CinemaRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = IvoryPaper)
                }
            }
        )
    }
}

@Composable
private fun ExifCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 8.5.sp,
            color = CoolSilver
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            color = IvoryPaper
        )
    }
}
