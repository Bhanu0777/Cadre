package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.outlined.Compare
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.FilterVintage
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.PhotoSizeSelectLarge
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.media.ImageRenderEngine
import com.example.data.model.AdjustParameter
import com.example.data.model.AspectRatioPreset
import com.example.data.model.EditRecipe
import com.example.data.model.EditorTab
import com.example.data.model.FilmLook
import com.example.data.model.FrameStyle
import com.example.ui.components.CadreFramedPhoto
import com.example.ui.components.resolveImageModel
import com.example.ui.theme.BrassGold
import com.example.ui.theme.Charcoal
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.Graphite
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Obsidian
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.WarmAsh
import com.example.ui.viewmodel.EditorState
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun EditorScreen(
    state: EditorState,
    onBack: () -> Unit,
    onSetTab: (EditorTab) -> Unit,
    onSelectAdjustParam: (AdjustParameter) -> Unit,
    onComparingChange: (Boolean) -> Unit,
    onSelectFilmLook: (FilmLook) -> Unit,
    onIntensityChange: (Float) -> Unit,
    onAdjustChange: (AdjustParameter, Float) -> Unit,
    onSelectFrame: (FrameStyle) -> Unit,
    onDateStampChange: (Boolean) -> Unit,
    onCaptionChange: (String) -> Unit,
    onSelectAspect: (AspectRatioPreset) -> Unit,
    onRotate90: () -> Unit,
    onFlipHorizontal: () -> Unit,
    onReset: () -> Unit,
    onSave: (Boolean) -> Unit,
    onShare: () -> Unit
) {
    BackHandler { onBack() }

    val shot = state.shot
    if (shot == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Obsidian),
            contentAlignment = Alignment.Center
        ) {
            Text("No photo selected", color = CoolSilver)
        }
        return
    }

    val exifLine = remember(shot) {
        "${shot.focalLength} · ${shot.aperture} · ${shot.shutterSpeed} · ${shot.iso}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Editorial Darkroom Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("editor_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = IvoryPaper
                    )
                }
                Text(
                    text = "Editor",
                    style = MaterialTheme.typography.titleLarge,
                    color = IvoryPaper
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onReset,
                    modifier = Modifier.testTag("editor_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reset edits",
                        tint = CoolSilver,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onShare,
                    modifier = Modifier.testTag("editor_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.cd_share),
                        tint = IvoryPaper,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = { onSave(true) },
                    modifier = Modifier.testTag("editor_export_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Download,
                        contentDescription = "Export to photo library",
                        tint = IvoryPaper,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Surface(
                    onClick = { onSave(false) },
                    enabled = !state.isSaving,
                    color = BrassGold,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .testTag("editor_save_button")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                color = Obsidian,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = "Save",
                                style = MaterialTheme.typography.labelLarge,
                                color = Obsidian
                            )
                        }
                    }
                }
            }
        }

        // Photo Stage with Live Film Looks, Grain, Vignette, Frame & Hold-to-Compare
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            onComparingChange(true)
                            tryAwaitRelease()
                            onComparingChange(false)
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            CadreFramedPhoto(
                sourceUri = shot.sourceUri,
                recipe = state.recipe,
                exifLine = exifLine,
                createdAtMillis = shot.createdAtMillis,
                isComparingOriginal = state.isComparingOriginal,
                contentDescription = shot.title,
                cornerRadius = 10.dp,
                modifier = Modifier
                    .fillMaxWidth(if (state.recipe.frameStyle == FrameStyle.NONE) 0.94f else 0.90f)
            )

            // Hold-to-compare badge
            Surface(
                color = Obsidian.copy(alpha = 0.72f),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .border(
                        1.dp,
                        if (state.isComparingOriginal) BrassGold else WarmAsh,
                        RoundedCornerShape(999.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Compare,
                        contentDescription = stringResource(R.string.cd_compare),
                        tint = if (state.isComparingOriginal) BrassGold else CoolSilver,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (state.isComparingOriginal) "ORIGINAL" else "HOLD COMPARE",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp,
                        color = if (state.isComparingOriginal) BrassGold else CoolSilver
                    )
                }
            }
        }

        // Control Deck Surface
        Surface(
            color = Graphite,
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = WarmAsh.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnimatedContent(
                    targetState = state.activeTab,
                    label = "editor_tab_content"
                ) { tab ->
                    when (tab) {
                        EditorTab.LOOKS -> LooksEditorPanel(
                            sourceUri = shot.sourceUri,
                            selectedLook = state.recipe.filmLook,
                            intensity = state.recipe.lookIntensity,
                            onSelectLook = onSelectFilmLook,
                            onIntensityChange = onIntensityChange
                        )
                        EditorTab.ADJUST -> AdjustEditorPanel(
                            recipe = state.recipe,
                            selectedParam = state.selectedAdjustParam,
                            onSelectParam = onSelectAdjustParam,
                            onValueChange = onAdjustChange
                        )
                        EditorTab.FRAMES -> FramesEditorPanel(
                            recipe = state.recipe,
                            onSelectFrame = onSelectFrame,
                            onDateStampChange = onDateStampChange,
                            onCaptionChange = onCaptionChange
                        )
                        EditorTab.CROP -> CropEditorPanel(
                            selectedAspect = state.recipe.aspectRatio,
                            onSelectAspect = onSelectAspect,
                            onRotate90 = onRotate90,
                            onFlipHorizontal = onFlipHorizontal
                        )
                    }
                }

                // Bottom Tool Tab Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EditorTab.entries.forEach { tab ->
                        val selected = tab == state.activeTab
                        val icon = when (tab) {
                            EditorTab.LOOKS -> Icons.Rounded.FilterVintage
                            EditorTab.ADJUST -> Icons.Rounded.Tune
                            EditorTab.FRAMES -> Icons.Rounded.PhotoSizeSelectLarge
                            EditorTab.CROP -> Icons.Rounded.Crop
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSetTab(tab) }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                                .testTag("editor_tab_${tab.name.lowercase(Locale.US)}")
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                                tint = if (selected) BrassGold else CoolSilver,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = tab.label,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = if (selected) BrassGold else CoolSilver
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LooksEditorPanel(
    sourceUri: String,
    selectedLook: FilmLook,
    intensity: Float,
    onSelectLook: (FilmLook) -> Unit,
    onIntensityChange: (Float) -> Unit
) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (selectedLook != FilmLook.ORIGINAL) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "INTENSITY",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = CoolSilver
                )
                Slider(
                    value = intensity,
                    onValueChange = onIntensityChange,
                    valueRange = 0f..1f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = BrassGold,
                        activeTrackColor = BrassGold,
                        inactiveTrackColor = WarmAsh
                    )
                )
                Text(
                    text = "${(intensity * 100).roundToInt()}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    color = IvoryPaper,
                    modifier = Modifier.width(30.dp)
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(FilmLook.entries) { look ->
                val selected = look == selectedLook
                val previewFilter = remember(look) {
                    if (look == FilmLook.ORIGINAL) null
                    else ColorFilter.colorMatrix(
                        ColorMatrix(
                            ImageRenderEngine.buildColorMatrix(
                                EditRecipe(filmLook = look, lookIntensity = 1f)
                            ).array
                        )
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(72.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectLook(look) }
                        .padding(vertical = 2.dp)
                        .testTag("look_option_${look.id.lowercase(Locale.US)}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) BrassGold else WarmAsh,
                                shape = RoundedCornerShape(10.dp)
                            )
                    ) {
                        AsyncImage(
                            model = resolveImageModel(context, sourceUri),
                            contentDescription = look.displayName,
                            contentScale = ContentScale.Crop,
                            colorFilter = previewFilter,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            color = Obsidian.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(topStart = 6.dp),
                            modifier = Modifier.align(Alignment.BottomEnd)
                        ) {
                            Text(
                                text = look.shortCode,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 8.sp,
                                color = if (selected) BrassGold else IvoryPaper,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = look.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) BrassGold else CoolSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun AdjustEditorPanel(
    recipe: EditRecipe,
    selectedParam: AdjustParameter,
    onSelectParam: (AdjustParameter) -> Unit,
    onValueChange: (AdjustParameter, Float) -> Unit
) {
    val currentValue = when (selectedParam) {
        AdjustParameter.EXPOSURE -> recipe.exposure
        AdjustParameter.CONTRAST -> recipe.contrast
        AdjustParameter.WARMTH -> recipe.warmth
        AdjustParameter.SATURATION -> recipe.saturation
        AdjustParameter.HIGHLIGHTS -> recipe.highlights
        AdjustParameter.FADE -> recipe.fade
        AdjustParameter.GRAIN -> recipe.grain
        AdjustParameter.VIGNETTE -> recipe.vignette
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = selectedParam.label.uppercase(Locale.US),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = BrassGold,
                modifier = Modifier.width(80.dp)
            )
            Slider(
                value = currentValue,
                onValueChange = { onValueChange(selectedParam, it) },
                valueRange = selectedParam.min..selectedParam.max,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(
                    thumbColor = IvoryPaper,
                    activeTrackColor = BrassGold,
                    inactiveTrackColor = WarmAsh
                )
            )
            Text(
                text = (if (currentValue > 0.5f) "+" else "") + currentValue.roundToInt().toString(),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = IvoryPaper,
                modifier = Modifier.width(34.dp)
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AdjustParameter.entries) { param ->
                val selected = param == selectedParam
                val value = when (param) {
                    AdjustParameter.EXPOSURE -> recipe.exposure
                    AdjustParameter.CONTRAST -> recipe.contrast
                    AdjustParameter.WARMTH -> recipe.warmth
                    AdjustParameter.SATURATION -> recipe.saturation
                    AdjustParameter.HIGHLIGHTS -> recipe.highlights
                    AdjustParameter.FADE -> recipe.fade
                    AdjustParameter.GRAIN -> recipe.grain
                    AdjustParameter.VIGNETTE -> recipe.vignette
                }
                val isModified = kotlin.math.abs(value) > 0.5f
                Surface(
                    onClick = { onSelectParam(param) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) BrassGold else Charcoal,
                    modifier = Modifier.border(
                        1.dp,
                        when {
                            selected -> BrassGold
                            isModified -> BrassGold.copy(alpha = 0.55f)
                            else -> WarmAsh
                        },
                        RoundedCornerShape(14.dp)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = param.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 11.sp,
                            color = if (selected) Obsidian else IvoryPaper
                        )
                        Text(
                            text = value.roundToInt().toString(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.5.sp,
                            color = if (selected) Obsidian.copy(alpha = 0.78f) else CoolSilver
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FramesEditorPanel(
    recipe: EditRecipe,
    onSelectFrame: (FrameStyle) -> Unit,
    onDateStampChange: (Boolean) -> Unit,
    onCaptionChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(FrameStyle.entries) { frame ->
                val selected = frame == recipe.frameStyle
                Surface(
                    onClick = { onSelectFrame(frame) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) BrassGold else Charcoal,
                    modifier = Modifier
                        .border(
                            1.dp,
                            if (selected) BrassGold else WarmAsh,
                            RoundedCornerShape(14.dp)
                        )
                        .testTag("frame_option_${frame.id.lowercase(Locale.US)}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = frame.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 12.sp,
                            color = if (selected) Obsidian else IvoryPaper
                        )
                        Text(
                            text = frame.caption,
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 9.sp,
                            color = if (selected) Obsidian.copy(alpha = 0.75f) else CoolSilver
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (recipe.frameStyle == FrameStyle.INSTANT || recipe.frameStyle == FrameStyle.CONTACT) {
                OutlinedTextField(
                    value = recipe.frameCaption,
                    onValueChange = onCaptionChange,
                    placeholder = { Text("Frame caption", style = MaterialTheme.typography.bodySmall) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = IvoryPaper),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrassGold,
                        unfocusedBorderColor = WarmAsh,
                        focusedContainerColor = Charcoal,
                        unfocusedContainerColor = Charcoal,
                        cursorColor = BrassGold
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            } else {
                Text(
                    text = "QUARTZ DATE STAMP",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = CoolSilver,
                    modifier = Modifier.weight(1f)
                )
            }

            Switch(
                checked = recipe.showDateStamp,
                onCheckedChange = onDateStampChange,
                modifier = Modifier.testTag("switch_date_stamp"),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Obsidian,
                    checkedTrackColor = BrassGold,
                    uncheckedThumbColor = CoolSilver,
                    uncheckedTrackColor = CharcoalElevated
                )
            )
        }
    }
}

@Composable
private fun CropEditorPanel(
    selectedAspect: AspectRatioPreset,
    onSelectAspect: (AspectRatioPreset) -> Unit,
    onRotate90: () -> Unit,
    onFlipHorizontal: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AspectRatioPreset.entries) { ratio ->
                val selected = ratio == selectedAspect
                Surface(
                    onClick = { onSelectAspect(ratio) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) BrassGold else Charcoal,
                    modifier = Modifier.border(
                        1.dp,
                        if (selected) BrassGold else WarmAsh,
                        RoundedCornerShape(12.dp)
                    )
                ) {
                    Text(
                        text = ratio.label,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = if (selected) Obsidian else IvoryPaper,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = onRotate90,
                color = Charcoal,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, WarmAsh, RoundedCornerShape(12.dp))
                    .testTag("crop_rotate_button")
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.RotateRight,
                        contentDescription = "Rotate 90 degrees",
                        tint = IvoryPaper,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Rotate 90°", style = MaterialTheme.typography.labelLarge, color = IvoryPaper)
                }
            }
            Surface(
                onClick = onFlipHorizontal,
                color = Charcoal,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, WarmAsh, RoundedCornerShape(12.dp))
                    .testTag("crop_flip_button")
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Flip,
                        contentDescription = "Flip horizontally",
                        tint = IvoryPaper,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Flip", style = MaterialTheme.typography.labelLarge, color = IvoryPaper)
                }
            }
        }
    }
}
