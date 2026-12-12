package com.ehsaan.compressor.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ehsaan.compressor.R
import com.ehsaan.compressor.model.CompressionMode
import com.ehsaan.compressor.model.CompressionSettings
import com.ehsaan.compressor.model.OutputFormat
import com.ehsaan.compressor.model.ThemeAccent
import com.material3.expressive.components.ContainmentStyle
import com.material3.expressive.components.ExpressiveContainmentCard
import com.material3.expressive.icons.M3SolidIcons
import com.material3.expressive.theme.M3ExpressiveMotion

@Composable
fun SettingsHubScreen(
    onOpenChangelog: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenDefaults: () -> Unit,
    onOpenDeveloper: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("PREFERENCES", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text("Settings", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold)
        Text("Customize appearance, compression defaults, and developer info", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(Modifier.height(4.dp))
        SectionPillBadge(icon = Icons.Filled.History, label = "CHANGELOG & UPDATES")
        SettingsNavCard(Icons.Filled.History, "Changelog & Updates", "Version v1.0.7 · Release notes & improvements", onOpenChangelog)

        SectionPillBadge(icon = Icons.Filled.Palette, label = "APPEARANCE & LAYOUT")
        SettingsNavCard(Icons.Filled.Palette, "Appearance", "Light/Dark mode, Dynamic wallpaper, custom colours & haptics", onOpenAppearance)

        SectionPillBadge(icon = M3SolidIcons.Tune, label = "COMPRESSION DEFAULTS")
        SettingsNavCard(M3SolidIcons.Tune, "Default Settings", "Default mode, output format & EXIF metadata", onOpenDefaults)

        SectionPillBadge(icon = Icons.Filled.Person, label = "DEVELOPER & ECOSYSTEM")
        SettingsNavCard(Icons.Filled.Person, "About Developer", "Ehsaan Ullah · GitHub, Support & Other Products", onOpenDeveloper)

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SectionPillBadge(icon: ImageVector, label: String) {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
            Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
    }
}

@Composable
private fun SettingsNavCard(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(modifier = Modifier.size(44.dp), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(22.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(modifier = Modifier.size(32.dp), shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun SettingsChangelogScreen() {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Changelog · v1.0.7", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        ExpressiveContainmentCard(style = ContainmentStyle.Filled) {
            Text("What's New in v1.0.7", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("• Persistent theme & appearance preferences across app restarts", style = MaterialTheme.typography.bodyMedium)
            Text("• Full Material 3 Expressive primary, secondary & tertiary colour adaptation", style = MaterialTheme.typography.bodyMedium)
            Text("• Fixed custom secondary colour picker to apply exact selected colour", style = MaterialTheme.typography.bodyMedium)
        }
        ExpressiveContainmentCard(style = ContainmentStyle.Filled) {
            Text("Previous (v1.0.5 – v1.0.6)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("• Auto-switch KB to MB for images over 1 MB", style = MaterialTheme.typography.bodyMedium)
            Text("• Haptic feedback ON/OFF toggle & intensity slider", style = MaterialTheme.typography.bodyMedium)
            Text("• Double-back exit protection & batch compression", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun SettingsAppearanceScreen(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    dynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
    accent: ThemeAccent,
    onAccentChange: (ThemeAccent) -> Unit,
    primaryColor: Color,
    onPrimaryColorChange: (Color) -> Unit,
    secondaryEnabled: Boolean,
    onSecondaryEnabledChange: (Boolean) -> Unit,
    secondaryColor: Color,
    onSecondaryColorChange: (Color) -> Unit,
    hapticEnabled: Boolean,
    onHapticEnabledChange: (Boolean) -> Unit,
    hapticIntensity: Float,
    onHapticIntensityChange: (Float) -> Unit
) {
    var showPrimaryPicker by remember { mutableStateOf(false) }
    var showSecondaryPicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Appearance", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(selected = !darkTheme, onClick = { onDarkThemeChange(false) }, label = { Text("Light Theme") }, modifier = Modifier.weight(1f), shape = CircleShape)
            FilterChip(selected = darkTheme, onClick = { onDarkThemeChange(true) }, label = { Text("Dark Theme") }, modifier = Modifier.weight(1f), shape = CircleShape)
        }
        ExpressiveContainmentCard(style = ContainmentStyle.Filled) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Dynamic Theme (Wallpaper)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text("Use system wallpaper primary, secondary & tertiary colours", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = dynamicColor, onCheckedChange = onDynamicColorChange)
            }
        }
        if (!dynamicColor) {
            ExpressiveContainmentCard(style = ContainmentStyle.Filled) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Primary Colour", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(accent.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeAccent.entries.forEach { item ->
                                val isSelected = item == accent && primaryColor == item.swatch
                                val scale by animateFloatAsState(if (isSelected) 1.15f else 1f, M3ExpressiveMotion.spatialSpring(), label = "swatchScale")
                                Box(
                                    modifier = Modifier.size(28.dp).scale(scale).clip(CircleShape).background(item.swatch)
                                        .then(if (isSelected) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                                        .clickable { onAccentChange(item) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) Icon(M3SolidIcons.Check, contentDescription = item.label, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                    FilledTonalButton(onClick = { showPrimaryPicker = true }, modifier = Modifier.fillMaxWidth(), shape = CircleShape) {
                        Text("Custom Primary Colour Picker")
                    }
                }
            }
        }
        ExpressiveContainmentCard(style = ContainmentStyle.Filled) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Enable Secondary Colour", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text("Use an independent secondary accent colour", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = secondaryEnabled, onCheckedChange = onSecondaryEnabledChange)
            }
        }
        if (secondaryEnabled) {
            ExpressiveContainmentCard(style = ContainmentStyle.Filled) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Secondary Colour", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("Independent accent", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeAccent.entries.forEach { item ->
                                val isSelected = item.swatch == secondaryColor
                                Box(
                                    modifier = Modifier.size(24.dp).clip(CircleShape).background(item.swatch)
                                        .then(if (isSelected) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                                        .clickable { onSecondaryColorChange(item.swatch) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) Icon(M3SolidIcons.Check, contentDescription = item.label, tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                    FilledTonalButton(onClick = { showSecondaryPicker = true }, modifier = Modifier.fillMaxWidth(), shape = CircleShape) {
                        Text("Custom Secondary Colour Picker")
                    }
                }
            }
        }
        ExpressiveContainmentCard(style = ContainmentStyle.Filled) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Haptic Feedback", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("Tactile response on buttons & sliders", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = hapticEnabled, onCheckedChange = onHapticEnabledChange)
                }
                if (hapticEnabled) {
                    Text("Haptic Intensity (${(hapticIntensity * 100).toInt()}%)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(value = hapticIntensity, onValueChange = onHapticIntensityChange, valueRange = 0.2f..1f)
                }
            }
        }

        if (showPrimaryPicker) {
            CustomColorPickerDialog(initialColor = primaryColor, onDismiss = { showPrimaryPicker = false }) {
                onPrimaryColorChange(it)
                showPrimaryPicker = false
            }
        }
        if (showSecondaryPicker) {
            CustomColorPickerDialog(initialColor = secondaryColor, onDismiss = { showSecondaryPicker = false }) {
                onSecondaryColorChange(it)
                showSecondaryPicker = false
            }
        }
    }
}

@Composable
fun CustomColorPickerDialog(initialColor: Color, onDismiss: () -> Unit, onApply: (Color) -> Unit) {
    val initHsv = FloatArray(3).also { android.graphics.Color.colorToHSV(initialColor.toArgb(), it) }
    var hue by remember { mutableFloatStateOf(initHsv[0]) }
    var sat by remember { mutableFloatStateOf(initHsv[1]) }
    var value by remember { mutableFloatStateOf(initHsv[2]) }

    val currentColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value)))
    val argb = currentColor.toArgb()
    val r = (argb shr 16) and 0xFF
    val g = (argb shr 8) and 0xFF
    val b = argb and 0xFF
    val hex = String.format("#%06X", 0xFFFFFF and argb)

    val quickPalette = listOf(
        Color(0xFF000000), Color(0xFF1F242D), Color(0xFF3E444D), Color(0xFF6B7280),
        Color(0xFF9CA3AF), Color(0xFFD1D5DB), Color(0xFFF3F4F6), Color(0xFFFFFFFF),
        Color(0xFFEAB308), Color(0xFFF97316), Color(0xFFEF4444), Color(0xFFEC4899),
        Color(0xFF8B5CF6), Color(0xFF3B82F6), Color(0xFF06B6D4), Color(0xFF10B981)
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val hueColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
                Box(
                    modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(18.dp))
                        .pointerInput(hue) {
                            detectTapGestures { offset ->
                                sat = (offset.x / size.width).coerceIn(0f, 1f)
                                value = 1f - (offset.y / size.height).coerceIn(0f, 1f)
                            }
                        }
                        .pointerInput(hue) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                sat = (change.position.x / size.width).coerceIn(0f, 1f)
                                value = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(Brush.horizontalGradient(listOf(Color.White, hueColor)))
                        drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
                        drawCircle(Color.White, radius = 8.dp.toPx(), center = Offset(sat * size.width, (1f - value) * size.height), style = Stroke(2.dp.toPx()))
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(currentColor).border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape))
                    Box(
                        modifier = Modifier.weight(1f).height(22.dp).clip(CircleShape)
                            .pointerInput(Unit) { detectTapGestures { hue = ((it.x / size.width) * 360f).coerceIn(0f, 360f) } }
                            .pointerInput(Unit) { detectDragGestures { c, _ -> c.consume(); hue = ((c.position.x / size.width) * 360f).coerceIn(0f, 360f) } }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(Brush.horizontalGradient(listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)))
                            drawCircle(Color.White, radius = 9.dp.toPx(), center = Offset((hue / 360f) * size.width, size.height / 2f), style = Stroke(2.dp.toPx()))
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("R" to r, "G" to g, "B" to b).forEach { (lbl, num) ->
                        Surface(modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                            Column(modifier = Modifier.padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$num", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text(lbl, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("QUICK PALETTE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(hex, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    quickPalette.chunked(8).forEach { rowColors ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            rowColors.forEach { c ->
                                val selected = c.toArgb() == currentColor.toArgb()
                                Box(
                                    modifier = Modifier.weight(1f).height(28.dp).clip(RoundedCornerShape(8.dp)).background(c)
                                        .then(if (selected) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp)) else Modifier)
                                        .clickable {
                                            val h = FloatArray(3)
                                            android.graphics.Color.colorToHSV(c.toArgb(), h)
                                            hue = h[0]; sat = h[1]; value = h[2]
                                        }
                                )
                            }
                        }
                    }
                }
                Button(onClick = { onApply(currentColor) }, modifier = Modifier.fillMaxWidth().height(46.dp), shape = CircleShape) {
                    Text("Apply Color", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsDefaultsScreen(settings: CompressionSettings, onSettingsChange: (CompressionSettings) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Default Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Default Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CompressionMode.entries.forEach { mode ->
                FilterChip(selected = settings.mode == mode, onClick = { onSettingsChange(settings.copy(mode = mode)) }, label = { Text(mode.label) }, shape = CircleShape)
            }
        }
        Text("Default Output Format", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutputFormat.entries.forEach { fmt ->
                FilterChip(selected = settings.format == fmt, onClick = { onSettingsChange(settings.copy(format = fmt)) }, label = { Text(fmt.label) }, shape = CircleShape)
            }
        }
        ExpressiveContainmentCard(style = ContainmentStyle.Filled) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Strip EXIF Metadata", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text("Removes camera/location tags for smaller files", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = settings.stripMetadata, onCheckedChange = { onSettingsChange(settings.copy(stripMetadata = it)) })
            }
        }
    }
}

@Composable
fun SettingsDeveloperScreen() {
    val context = LocalContext.current
    val infiniteTransition = rememberInfiniteTransition(label = "devBg")
    val drift by infiniteTransition.animateFloat(0f, 1f, infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Reverse), label = "drift")
    val shapeColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(color = shapeColor, radius = 140.dp.toPx(), center = Offset(size.width * (0.2f + 0.1f * drift), size.height * 0.18f))
            drawCircle(color = shapeColor, radius = 110.dp.toPx(), center = Offset(size.width * (0.85f - 0.1f * drift), size.height * 0.55f))
        }
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.dev_avatar),
                contentDescription = "Developer Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(88.dp).clip(CircleShape).border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
            )
            Text("Ehsaan Ullah", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Native Android & Material 3 Expressive Developer", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/ehsaanullah0/ehsaancompress"))) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = CircleShape
                ) { Text("GitHub") }
                FilledTonalButton(
                    onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://ehsaan.odoo.com/support"))) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = CircleShape
                ) {
                    Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Support")
                }
            }

            Spacer(Modifier.height(4.dp))
            Text("Other Products", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ProductGridCard(Icons.Filled.PlayArrow, "EhsaanPlay", "Media Player", "https://github.com/ehsaanullah0/ehsaanplay", Modifier.weight(1f))
                ProductGridCard(Icons.Filled.QrCode2, "EhsaanQR", "QR Generator", "https://github.com/ehsaanullah0/ehsaanqr", Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ProductGridCard(Icons.Filled.Waves, "EhsaanFlow", "Workflow App", "https://github.com/ehsaanullah0/ehsaanflow", Modifier.weight(1f))
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ProductGridCard(icon: ImageVector, title: String, subtitle: String, url: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Surface(
        modifier = modifier.clip(RoundedCornerShape(22.dp)).clickable { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) },
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(modifier = Modifier.size(40.dp), shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(22.dp))
                }
            }
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
