package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FilterVintage
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.PhotoShot
import com.example.data.model.RollFilter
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
import java.util.Locale

@Composable
fun RollScreen(
    shots: List<PhotoShot>,
    activeFilter: RollFilter,
    onFilterChange: (RollFilter) -> Unit,
    onShotClick: (PhotoShot) -> Unit,
    onToggleFavorite: (PhotoShot) -> Unit,
    onOpenCamera: () -> Unit,
    onOpenLooks: () -> Unit,
    onOpenSettings: () -> Unit
) {
    BackHandler { onOpenCamera() }

    val filteredShots = remember(shots, activeFilter) {
        when (activeFilter) {
            RollFilter.ALL -> shots
            RollFilter.PHOTOS -> shots.filter { !it.isVideo }
            RollFilter.VIDEOS -> shots.filter { it.isVideo }
            RollFilter.FAVORITES -> shots.filter { it.isFavorite }
        }
    }

    Scaffold(
        containerColor = Obsidian,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenCamera,
                containerColor = BrassGold,
                contentColor = Obsidian,
                shape = CircleShape,
                modifier = Modifier.testTag("roll_camera_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = "Open camera"
                )
            }
        },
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
                    selected = true,
                    onClick = { },
                    icon = { Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Film Roll") },
                    label = { Text("Roll", style = MaterialTheme.typography.bodySmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrassGold,
                        selectedTextColor = BrassGold,
                        indicatorColor = com.example.ui.theme.PixelBlueContainer
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onOpenLooks,
                    icon = { Icon(Icons.Rounded.FilterVintage, contentDescription = "Film Stock") },
                    label = { Text("Looks", style = MaterialTheme.typography.bodySmall) },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = CoolSilver,
                        unselectedTextColor = CoolSilver
                    )
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
        ) {
            // Editorial Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Film Roll",
                        style = MaterialTheme.typography.headlineLarge,
                        color = IvoryPaper
                    )
                    Text(
                        text = "${shots.size} FRAMES DEVELOPED",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        color = BrassGold
                    )
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("roll_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                        tint = IvoryPaper
                    )
                }
            }

            // Filter Pills
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(RollFilter.entries) { filter ->
                    val selected = filter == activeFilter
                    FilterChip(
                        selected = selected,
                        onClick = { onFilterChange(filter) },
                        label = {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Charcoal,
                            labelColor = CoolSilver,
                            selectedContainerColor = BrassGold,
                            selectedLabelColor = Obsidian
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = WarmAsh,
                            selectedBorderColor = BrassGold
                        ),
                        modifier = Modifier.testTag("roll_filter_${filter.name.lowercase(Locale.US)}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (filteredShots.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = null,
                            tint = CoolSilver.copy(alpha = 0.5f),
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "No frames here yet",
                            fontFamily = PlayfairDisplayFontFamily,
                            fontSize = 22.sp,
                            color = IvoryPaper
                        )
                        Text(
                            text = "Point Cadre at any scene and press the shutter to fill your contact sheet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CoolSilver
                        )
                    }
                }
            } else {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Adaptive(minSize = 160.dp),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 96.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalItemSpacing = 14.dp,
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredShots, key = { it.id }) { shot ->
                        RollContactCard(
                            shot = shot,
                            onClick = { onShotClick(shot) },
                            onToggleFavorite = { onToggleFavorite(shot) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RollContactCard(
    shot: PhotoShot,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Surface(
        color = Charcoal,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, WarmAsh.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("roll_shot_card_${shot.id}")
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Box {
                CadreFramedPhoto(
                    sourceUri = shot.sourceUri,
                    recipe = shot.toRecipe(),
                    exifLine = "${shot.focalLength} · ${shot.aperture}",
                    createdAtMillis = shot.createdAtMillis,
                    contentDescription = shot.title,
                    showFrameChrome = false,
                    cornerRadius = 11.dp,
                    modifier = Modifier.fillMaxWidth()
                )

                // Video badge
                if (shot.isVideo) {
                    Surface(
                        color = Obsidian.copy(alpha = 0.80f),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Video reel",
                                tint = CinemaRed,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = String.format(Locale.US, "0:%02d", shot.videoDurationSeconds),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.sp,
                                color = IvoryPaper
                            )
                        }
                    }
                }

                // Favorite button
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .minimumInteractiveComponentSize()
                        .size(34.dp)
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(Obsidian.copy(alpha = 0.68f))
                        .clickable(onClick = onToggleFavorite),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (shot.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_favorite),
                        tint = if (shot.isFavorite) CinemaRed else IvoryPaper,
                        modifier = Modifier.size(15.dp)
                    )
                }

                // Film stock pill
                Surface(
                    color = Obsidian.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = shot.filmLook.shortCode,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = BrassGold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = shot.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 13.sp,
                        color = IvoryPaper,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = shot.location,
                        style = MaterialTheme.typography.bodySmall,
                        color = CoolSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (shot.scanScore != null) {
                    Surface(
                        color = BrassGoldSoft,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "${shot.scanScore}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = BrassGold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}
