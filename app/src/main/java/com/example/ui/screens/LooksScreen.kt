package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FilterVintage
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AspectRatioPreset
import com.example.data.model.EditRecipe
import com.example.data.model.FilmLook
import com.example.data.model.FrameStyle
import com.example.ui.components.CadreFramedPhoto
import com.example.ui.theme.BrassGold
import com.example.ui.theme.Charcoal
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.Graphite
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Obsidian
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.WarmAsh
import kotlin.math.abs

@Composable
fun LooksScreen(
    activeCameraLook: FilmLook,
    onShootWithLook: (FilmLook) -> Unit,
    onOpenCamera: () -> Unit,
    onOpenRoll: () -> Unit
) {
    BackHandler { onOpenCamera() }

    val previewDrawables = listOf(
        "drawable:img_scene_cafe",
        "drawable:img_scene_coast",
        "drawable:img_scene_street",
        "drawable:img_scene_terrace"
    )

    Scaffold(
        containerColor = Obsidian,
        bottomBar = {
            NavigationBar(
                containerColor = Graphite,
                contentColor = IvoryPaper
            ) {
                NavigationBarItem(
                    selected = false,
                    onClick = onOpenCamera,
                    icon = { Icon(Icons.Rounded.CameraAlt, contentDescription = "Camera") },
                    label = { Text("Camera", style = MaterialTheme.typography.bodySmall) },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = CoolSilver,
                        unselectedTextColor = CoolSilver
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onOpenRoll,
                    icon = { Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Film Roll") },
                    label = { Text("Roll", style = MaterialTheme.typography.bodySmall) },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = CoolSilver,
                        unselectedTextColor = CoolSilver
                    )
                )
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Icon(Icons.Rounded.FilterVintage, contentDescription = "Film Stock") },
                    label = { Text("Looks", style = MaterialTheme.typography.bodySmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrassGold,
                        selectedTextColor = BrassGold,
                        indicatorColor = com.example.ui.theme.PixelBlueContainer
                    )
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Film Stock",
                        style = MaterialTheme.typography.headlineLarge,
                        color = IvoryPaper
                    )
                    Text(
                        text = "Curated analog emulsions calibrated for real-time shooting and darkroom printing.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CoolSilver
                    )
                }
            }

            itemsIndexed(FilmLook.entries.filter { it != FilmLook.ORIGINAL }) { index, look ->
                val isActive = look == activeCameraLook
                val sampleUri = previewDrawables[index % previewDrawables.size]
                Surface(
                    color = Charcoal,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isActive) 1.5.dp else 1.dp,
                            color = if (isActive) BrassGold else WarmAsh,
                            shape = RoundedCornerShape(20.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CadreFramedPhoto(
                                sourceUri = sampleUri,
                                recipe = EditRecipe(
                                    filmLook = look,
                                    lookIntensity = 0.92f,
                                    frameStyle = FrameStyle.NONE,
                                    aspectRatio = AspectRatioPreset.RATIO_4_5
                                ),
                                exifLine = "",
                                createdAtMillis = System.currentTimeMillis(),
                                showFrameChrome = false,
                                cornerRadius = 12.dp,
                                modifier = Modifier.width(108.dp)
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = look.shortCode,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        color = BrassGold,
                                        modifier = Modifier
                                            .background(Obsidian, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                    if (isActive) {
                                        Text(
                                            text = "LOADED",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 9.sp,
                                            color = BrassGold
                                        )
                                    }
                                }
                                Text(
                                    text = look.displayName,
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontSize = 22.sp,
                                    color = IvoryPaper
                                )
                                Text(
                                    text = look.characteristic,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CoolSilver
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            LookSpecMeter("CONTRAST", (look.contrast + 40f) / 80f, Modifier.weight(1f))
                            LookSpecMeter("WARMTH", (look.warmth + 40f) / 80f, Modifier.weight(1f))
                            LookSpecMeter("GRAIN", look.grain / 42f, Modifier.weight(1f))
                        }

                        Button(
                            onClick = { onShootWithLook(look) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isActive) WarmAsh else BrassGold,
                                contentColor = if (isActive) IvoryPaper else Obsidian
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shoot_with_${look.id.lowercase(java.util.Locale.US)}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isActive) "Active in Viewfinder" else "Shoot with ${look.displayName}",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun LookSpecMeter(
    label: String,
    fraction: Float,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 8.5.sp,
            color = CoolSilver
        )
        LinearProgressIndicator(
            progress = { fraction.coerceIn(0.1f, 1f) },
            color = BrassGold,
            trackColor = Obsidian,
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
        )
    }
}
