package com.ehsaan.compressor

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowOutward
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ehsaan.compressor.engine.ImageCompressorEngine
import com.ehsaan.compressor.model.CompressedImageResult
import com.ehsaan.compressor.model.CompressionMode
import com.ehsaan.compressor.model.CompressionSettings
import com.ehsaan.compressor.model.CompressorStage
import com.ehsaan.compressor.model.OutputFormat
import com.ehsaan.compressor.model.ThemeAccent
import com.ehsaan.compressor.ui.SettingsAppearanceScreen
import com.ehsaan.compressor.ui.SettingsChangelogScreen
import com.ehsaan.compressor.ui.SettingsDefaultsScreen
import com.ehsaan.compressor.ui.SettingsDeveloperScreen
import com.ehsaan.compressor.ui.SettingsHubScreen
import com.material3.expressive.components.ContainmentStyle
import com.material3.expressive.components.ExpressiveContainmentCard
import com.material3.expressive.components.ExpressiveSectionHeader
import com.material3.expressive.components.ExpressiveSlider
import com.material3.expressive.components.ExpressiveTopAppBar
import com.material3.expressive.components.ExpressiveTopBarStyle
import com.material3.expressive.icons.ExpressiveSolidIcon
import com.material3.expressive.icons.M3SolidIcons
import com.material3.expressive.theme.ExpressiveDarkColorScheme
import com.material3.expressive.theme.ExpressiveLightColorScheme
import com.material3.expressive.theme.M3ExpressiveTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private const val GITHUB_REPO_URL = "https://github.com/ehsaanullah0/ehsaancompress"

data class BatchInputItem(
    val uri: Uri,
    val previewBitmap: Bitmap?,
    val sizeBytes: Long
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EhsaanCompressorApp()
        }
    }
}

@Composable
fun EhsaanCompressorApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val prefs = remember { context.getSharedPreferences("ehsaan_prefs", Context.MODE_PRIVATE) }

    var darkTheme by remember { mutableStateOf(prefs.getBoolean("dark_theme", false)) }
    var dynamicColor by remember { mutableStateOf(prefs.getBoolean("dynamic_color", true)) }
    var accent by remember {
        val name = prefs.getString("accent_name", ThemeAccent.LAVENDER.name) ?: ThemeAccent.LAVENDER.name
        mutableStateOf(ThemeAccent.entries.firstOrNull { it.name == name } ?: ThemeAccent.LAVENDER)
    }
    var primaryOverride by remember {
        val raw = prefs.getInt("primary_override", Int.MIN_VALUE)
        mutableStateOf(if (raw != Int.MIN_VALUE) Color(raw) else null)
    }
    var secondaryEnabled by remember { mutableStateOf(prefs.getBoolean("secondary_enabled", false)) }
    var secondaryOverride by remember {
        val raw = prefs.getInt("secondary_override", Int.MIN_VALUE)
        mutableStateOf(if (raw != Int.MIN_VALUE) Color(raw) else null)
    }
    var hapticEnabled by remember { mutableStateOf(prefs.getBoolean("haptic_enabled", true)) }
    var hapticIntensity by remember { mutableFloatStateOf(prefs.getFloat("haptic_intensity", 0.7f)) }
    var hasDownloadedOnce by remember { mutableStateOf(prefs.getBoolean("has_shown_github_star", false)) }

    var stage by remember { mutableStateOf(CompressorStage.HOME) }
    var batchItems by remember { mutableStateOf<List<BatchInputItem>>(emptyList()) }
    var settings by remember { mutableStateOf(CompressionSettings()) }
    var progress by remember { mutableFloatStateOf(0f) }
    var processingIndex by remember { mutableIntStateOf(1) }
    var processingBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var results by remember { mutableStateOf<List<CompressedImageResult>>(emptyList()) }
    var totalSavedBytes by remember { mutableLongStateOf(0L) }
    var compressionJob by remember { mutableStateOf<Job?>(null) }
    var showSparks by remember { mutableStateOf(false) }
    var showGitHubDialog by remember { mutableStateOf(false) }
    var lastBackPressMs by remember { mutableLongStateOf(0L) }

    val primaryColor by animateColorAsState(primaryOverride ?: accent.swatch, tween(150), label = "primary")
    val containerColor by animateColorAsState(
        if (primaryOverride != null) lerp(Color.White, primaryOverride!!, 0.28f) else accent.container,
        tween(150),
        label = "container"
    )
    val activeSecondary = if (secondaryEnabled) (secondaryOverride ?: accent.defaultSecondary) else primaryColor
    val secondaryColor by animateColorAsState(activeSecondary, tween(150), label = "secondary")
    val secondaryContainerColor = if (darkTheme) lerp(Color(0xFF141512), secondaryColor, 0.28f) else lerp(Color.White, secondaryColor, 0.24f)
    val tertiaryColor = if (secondaryEnabled) lerp(primaryColor, secondaryColor, 0.5f) else primaryColor

    val customColorScheme = if (darkTheme) {
        val darkSurface = Color(0xFF141512)
        ExpressiveDarkColorScheme.copy(
            primary = containerColor,
            onPrimary = Color(0xFF1D1B20),
            primaryContainer = lerp(darkSurface, primaryColor, 0.35f),
            onPrimaryContainer = containerColor,
            secondary = secondaryColor,
            secondaryContainer = secondaryContainerColor,
            onSecondaryContainer = Color.White,
            tertiary = tertiaryColor,
            background = darkSurface,
            surface = darkSurface,
            surfaceContainerLowest = Color(0xFF0E0F0D),
            surfaceContainerLow = lerp(darkSurface, primaryColor, 0.08f),
            surfaceContainer = lerp(darkSurface, primaryColor, 0.14f),
            surfaceContainerHigh = lerp(darkSurface, primaryColor, 0.22f),
            surfaceContainerHighest = lerp(darkSurface, primaryColor, 0.28f)
        )
    } else {
        val lightSurface = Color(0xFFFCFBF7)
        ExpressiveLightColorScheme.copy(
            primary = primaryColor,
            onPrimary = Color.White,
            primaryContainer = containerColor,
            onPrimaryContainer = Color(0xFF1D1B20),
            secondary = secondaryColor,
            secondaryContainer = secondaryContainerColor,
            onSecondaryContainer = Color(0xFF1D1B20),
            tertiary = tertiaryColor,
            background = lightSurface,
            surface = lightSurface,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = lerp(lightSurface, containerColor, 0.18f),
            surfaceContainer = lerp(lightSurface, containerColor, 0.28f),
            surfaceContainerHigh = lerp(lightSurface, containerColor, 0.42f),
            surfaceContainerHighest = lerp(lightSurface, containerColor, 0.52f)
        )
    }

    val dynamicScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val base = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        if (secondaryEnabled && secondaryOverride != null) {
            base.copy(
                secondary = secondaryColor,
                secondaryContainer = secondaryContainerColor,
                onSecondaryContainer = if (darkTheme) Color.White else Color(0xFF1D1B20),
                tertiary = lerp(base.primary, secondaryColor, 0.5f)
            )
        } else if (secondaryEnabled) {
            base
        } else {
            base.copy(secondary = base.primary, secondaryContainer = base.primaryContainer, tertiary = base.primary)
        }
    } else null

    val pickImagesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 20)
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val loaded = withContext(Dispatchers.IO) {
                    uris.map { uri ->
                        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        val decoded = bytes?.let {
                            val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                            BitmapFactory.decodeByteArray(it, 0, it.size, opts)
                        }
                        BatchInputItem(uri = uri, previewBitmap = decoded, sizeBytes = bytes?.size?.toLong() ?: 0L)
                    }
                }
                val combined = (batchItems + loaded).distinctBy { it.uri }
                batchItems = combined
                val totalKb = (combined.sumOf { it.sizeBytes } / 1024f).roundToInt().coerceAtLeast(1)
                val avgKb = (totalKb / combined.size.coerceAtLeast(1)).coerceAtLeast(1)
                settings = settings.copy(
                    mode = CompressionMode.TARGET_SIZE,
                    targetSizeKb = (avgKb * 0.6f).roundToInt().coerceIn(0, avgKb)
                )
                stage = CompressorStage.CONFIGURE
            }
        }
    }

    M3ExpressiveTheme(
        darkTheme = darkTheme,
        dynamicColor = false,
        colorSchemeOverride = dynamicScheme ?: customColorScheme
    ) {
        BackHandler {
            when (stage) {
                CompressorStage.SETTINGS_CHANGELOG,
                CompressorStage.SETTINGS_APPEARANCE,
                CompressorStage.SETTINGS_DEFAULTS,
                CompressorStage.SETTINGS_DEVELOPER -> stage = CompressorStage.SETTINGS
                CompressorStage.SETTINGS,
                CompressorStage.CONFIGURE -> stage = CompressorStage.HOME
                CompressorStage.RESULT -> stage = CompressorStage.CONFIGURE
                CompressorStage.PROCESSING -> {
                    compressionJob?.cancel()
                    stage = CompressorStage.CONFIGURE
                }
                CompressorStage.HOME -> {
                    val now = System.currentTimeMillis()
                    if (now - lastBackPressMs < 2000L) {
                        (context as? ComponentActivity)?.finish()
                    } else {
                        lastBackPressMs = now
                        Toast.makeText(context, "Press back again to exit", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                topBar = {
                    if (stage != CompressorStage.PROCESSING) {
                        ExpressiveTopAppBar(
                            title = if (stage == CompressorStage.HOME) "" else "Ehsaan Compressor",
                            style = ExpressiveTopBarStyle.Small,
                            navigationIcon = if (stage != CompressorStage.HOME) M3SolidIcons.ArrowBack else null,
                            onNavigationClick = {
                                stage = when (stage) {
                                    CompressorStage.CONFIGURE -> CompressorStage.HOME
                                    CompressorStage.RESULT -> CompressorStage.CONFIGURE
                                    CompressorStage.SETTINGS -> CompressorStage.HOME
                                    CompressorStage.SETTINGS_CHANGELOG,
                                    CompressorStage.SETTINGS_APPEARANCE,
                                    CompressorStage.SETTINGS_DEFAULTS,
                                    CompressorStage.SETTINGS_DEVELOPER -> CompressorStage.SETTINGS
                                    else -> CompressorStage.HOME
                                }
                            },
                            actions = {
                                FilledTonalIconButton(onClick = {
                                    darkTheme = !darkTheme
                                    prefs.edit().putBoolean("dark_theme", darkTheme).apply()
                                }) {
                                    ExpressiveSolidIcon(
                                        icon = if (darkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                        contentDescription = "Toggle dark/light theme"
                                    )
                                }
                                Spacer(Modifier.width(4.dp))
                                FilledTonalIconButton(onClick = { stage = CompressorStage.SETTINGS }) {
                                    ExpressiveSolidIcon(icon = M3SolidIcons.Settings, contentDescription = "Settings")
                                }
                            }
                        )
                    }
                }
            ) { innerPadding ->
                AnimatedContent(
                    targetState = stage,
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(150)) },
                    label = "stageTransition"
                ) { currentStage ->
                    when (currentStage) {
                        CompressorStage.HOME -> HomeStage(
                            totalSavedBytes = totalSavedBytes,
                            onPickImage = {
                                batchItems = emptyList()
                                pickImagesLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            onOpenGitHub = {
                                if (hapticEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_REPO_URL)))
                            },
                            onOpenSupport = {
                                if (hapticEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://ehsaan.odoo.com/support")))
                            }
                        )
                        CompressorStage.CONFIGURE -> ConfigureStage(
                            batchItems = batchItems,
                            settings = settings,
                            onSettingsChange = { settings = it },
                            onRemoveItem = { uri ->
                                val updated = batchItems.filterNot { it.uri == uri }
                                batchItems = updated
                                if (updated.isEmpty()) stage = CompressorStage.HOME
                            },
                            onAddAnother = {
                                pickImagesLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            onCompress = {
                                if (batchItems.isEmpty()) return@ConfigureStage
                                stage = CompressorStage.PROCESSING
                                progress = 0.05f
                                processingIndex = 1
                                compressionJob = scope.launch {
                                    try {
                                        val outList = mutableListOf<CompressedImageResult>()
                                        batchItems.forEachIndexed { idx, item ->
                                            processingIndex = idx + 1
                                            processingBitmap = item.previewBitmap
                                            val res = ImageCompressorEngine.compress(context, item.uri, settings) { p ->
                                                progress = (idx + p) / batchItems.size
                                            }
                                            outList.add(res)
                                        }
                                        delay(250)
                                        results = outList
                                        totalSavedBytes += outList.sumOf { it.savedBytes }
                                        stage = CompressorStage.RESULT
                                    } catch (e: Exception) {
                                        Toast.makeText(context, e.message ?: "Compression failed", Toast.LENGTH_SHORT).show()
                                        stage = CompressorStage.CONFIGURE
                                    }
                                }
                            }
                        )
                        CompressorStage.PROCESSING -> ProcessingStage(
                            previewBitmap = processingBitmap,
                            currentIndex = processingIndex,
                            totalCount = batchItems.size,
                            targetKb = settings.targetSizeKb,
                            progress = progress,
                            onCancel = {
                                compressionJob?.cancel()
                                stage = CompressorStage.CONFIGURE
                            }
                        )
                        CompressorStage.SETTINGS -> SettingsHubScreen(
                            onOpenChangelog = { stage = CompressorStage.SETTINGS_CHANGELOG },
                            onOpenAppearance = { stage = CompressorStage.SETTINGS_APPEARANCE },
                            onOpenDefaults = { stage = CompressorStage.SETTINGS_DEFAULTS },
                            onOpenDeveloper = { stage = CompressorStage.SETTINGS_DEVELOPER }
                        )
                        CompressorStage.SETTINGS_CHANGELOG -> SettingsChangelogScreen()
                        CompressorStage.SETTINGS_APPEARANCE -> SettingsAppearanceScreen(
                            darkTheme = darkTheme,
                            onDarkThemeChange = {
                                darkTheme = it
                                prefs.edit().putBoolean("dark_theme", it).apply()
                            },
                            dynamicColor = dynamicColor,
                            onDynamicColorChange = {
                                dynamicColor = it
                                prefs.edit().putBoolean("dynamic_color", it).apply()
                            },
                            accent = accent,
                            onAccentChange = {
                                accent = it
                                primaryOverride = null
                                secondaryOverride = null
                                prefs.edit().putString("accent_name", it.name).remove("primary_override").remove("secondary_override").apply()
                            },
                            primaryColor = primaryColor,
                            onPrimaryColorChange = {
                                primaryOverride = it
                                prefs.edit().putInt("primary_override", it.toArgb()).apply()
                            },
                            secondaryEnabled = secondaryEnabled,
                            onSecondaryEnabledChange = {
                                secondaryEnabled = it
                                prefs.edit().putBoolean("secondary_enabled", it).apply()
                            },
                            secondaryColor = activeSecondary,
                            onSecondaryColorChange = {
                                secondaryOverride = it
                                prefs.edit().putInt("secondary_override", it.toArgb()).apply()
                            },
                            hapticEnabled = hapticEnabled,
                            onHapticEnabledChange = {
                                hapticEnabled = it
                                prefs.edit().putBoolean("haptic_enabled", it).apply()
                            },
                            hapticIntensity = hapticIntensity,
                            onHapticIntensityChange = {
                                hapticIntensity = it
                                prefs.edit().putFloat("haptic_intensity", it).apply()
                                if (hapticEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        )
                        CompressorStage.SETTINGS_DEFAULTS -> SettingsDefaultsScreen(settings = settings, onSettingsChange = { settings = it })
                        CompressorStage.SETTINGS_DEVELOPER -> SettingsDeveloperScreen()
                        CompressorStage.RESULT -> if (results.isNotEmpty()) {
                            ResultStage(
                                results = results,
                                onSaveAll = {
                                    scope.launch {
                                        var savedCount = 0
                                        results.forEach { res ->
                                            if (ImageCompressorEngine.saveToGallery(context, res) != null) savedCount++
                                        }
                                        if (savedCount > 0) {
                                            showSparks = true
                                            Toast.makeText(context, "Saved $savedCount image(s) to Pictures/EhsaanCompressor", Toast.LENGTH_SHORT).show()
                                            if (!hasDownloadedOnce) {
                                                hasDownloadedOnce = true
                                                prefs.edit().putBoolean("has_shown_github_star", true).apply()
                                                showGitHubDialog = true
                                            }
                                        } else {
                                            Toast.makeText(context, "Save failed", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                onShare = {
                                    scope.launch {
                                        val first = results.first()
                                        val savedUri = ImageCompressorEngine.saveToGallery(context, first)
                                        if (savedUri != null) {
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = first.outputFormat.mimeType
                                                putExtra(Intent.EXTRA_STREAM, savedUri)
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "Share compressed image"))
                                        }
                                    }
                                },
                                onCompressAnother = {
                                    batchItems = emptyList()
                                    stage = CompressorStage.HOME
                                }
                            )
                        }
                    }
                }
            }

            if (showSparks) {
                FallingCrackerSparks(
                    themeColor = MaterialTheme.colorScheme.primary,
                    accentColor = MaterialTheme.colorScheme.primaryContainer,
                    onFinished = { showSparks = false }
                )
            }
        }

        if (showGitHubDialog) {
            AlertDialog(
                onDismissRequest = { showGitHubDialog = false },
                title = { Text("Free Forever!", fontWeight = FontWeight.Bold) },
                text = { Text("This app is free forever so give star on GitHub.") },
                confirmButton = {
                    Button(
                        onClick = {
                            showGitHubDialog = false
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_REPO_URL)))
                        },
                        shape = CircleShape
                    ) {
                        Icon(M3SolidIcons.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Star on GitHub")
                    }
                },
                dismissButton = { TextButton(onClick = { showGitHubDialog = false }) { Text("Later") } }
            )
        }
    }
}

@Composable
private fun FallingCrackerSparks(themeColor: Color, accentColor: Color, onFinished: () -> Unit) {
    val progress = remember { Animatable(0f) }
    val sparks = remember { List(55) { Triple(Random.nextFloat(), Random.nextFloat() * 0.35f, 0.7f + Random.nextFloat() * 0.8f) } }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, animationSpec = tween(1200, easing = LinearEasing))
        onFinished()
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val p = progress.value
        sparks.forEachIndexed { idx, (xFrac, yStart, speed) ->
            val x = xFrac * size.width + (sin((p * 8f + idx).toDouble()).toFloat() * 16f)
            val y = (-yStart * size.height) + (p * speed * size.height * 1.15f)
            val alpha = (1f - p).coerceIn(0f, 1f)
            val color = if (idx % 2 == 0) themeColor else accentColor
            drawLine(color = color.copy(alpha = alpha), start = Offset(x, y), end = Offset(x, y - 14.dp.toPx()), strokeWidth = 3.dp.toPx())
            drawCircle(color = color.copy(alpha = alpha), radius = 3.dp.toPx(), center = Offset(x, y))
        }
    }
}

@Composable
private fun PillSegmentedModeBar(selectedMode: CompressionMode, onModeSelected: (CompressionMode) -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Row(modifier = Modifier.fillMaxWidth().padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            CompressionMode.entries.forEach { mode ->
                val selected = mode == selectedMode
                val bgColor by animateColorAsState(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent, tween(150), label = "pillBg")
                val textColor by animateColorAsState(if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, tween(150), label = "pillText")
                Box(
                    modifier = Modifier.weight(1f).clip(CircleShape).background(bgColor).clickable { onModeSelected(mode) }.padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(mode.label, style = MaterialTheme.typography.labelLarge, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = textColor)
                }
            }
        }
    }
}

@Composable
private fun HomeStage(totalSavedBytes: Long, onPickImage: () -> Unit, onOpenGitHub: () -> Unit, onOpenSupport: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(modifier = Modifier.size(56.dp), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.ArrowOutward, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(28.dp))
                }
            }
            Text("EHSAAN COMPRESS", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            Text("Client-side image compressor · Target KB, % & quality", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Surface(
                modifier = Modifier.size(112.dp).clip(RoundedCornerShape(32.dp)).clickable(onClick = onPickImage),
                shape = RoundedCornerShape(32.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                shadowElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(M3SolidIcons.Add, contentDescription = "Select images", tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(44.dp))
                }
            }
            Text("Select images to compress", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("JPEG, PNG, WEBP · Batch supported", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                Text("You've saved ${ImageCompressorEngine.formatBytes(totalSavedBytes)} of storage", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onOpenGitHub, modifier = Modifier.weight(1f).height(50.dp), shape = CircleShape) {
                Text("GitHub", fontWeight = FontWeight.SemiBold)
            }
            FilledTonalButton(onClick = onOpenSupport, modifier = Modifier.weight(1f).height(50.dp), shape = CircleShape) {
                Icon(M3SolidIcons.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Support", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConfigureStage(
    batchItems: List<BatchInputItem>,
    settings: CompressionSettings,
    onSettingsChange: (CompressionSettings) -> Unit,
    onRemoveItem: (Uri) -> Unit,
    onAddAnother: () -> Unit,
    onCompress: () -> Unit
) {
    val totalOriginalBytes = batchItems.sumOf { it.sizeBytes }
    val avgKb = ((totalOriginalBytes / 1024f) / batchItems.size.coerceAtLeast(1)).roundToInt().coerceAtLeast(1)
    val estimatedTotalKb = when (settings.mode) {
        CompressionMode.TARGET_SIZE -> settings.targetSizeKb.coerceIn(0, avgKb) * batchItems.size
        CompressionMode.PERCENTAGE -> ((totalOriginalBytes / 1024f) * (100 - settings.reducePercentage) / 100f).roundToInt().coerceAtLeast(1)
        CompressionMode.QUALITY -> ((totalOriginalBytes / 1024f) * (settings.quality / 100f)).roundToInt().coerceAtLeast(1)
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ExpressiveContainmentCard(style = ContainmentStyle.Filled) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Original", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(ImageCompressorEngine.formatBytes(totalOriginalBytes), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("${batchItems.size} image(s) selected", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                VerticalDivider(modifier = Modifier.height(48.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text("Estimated", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text("$estimatedTotalKb KB", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    val totalKb = (totalOriginalBytes / 1024f).roundToInt().coerceAtLeast(1)
                    val pct = (100 - (estimatedTotalKb.toFloat() / totalKb * 100)).roundToInt()
                    Text("-${pct.coerceAtLeast(0)}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                batchItems.forEach { item ->
                    Box(modifier = Modifier.size(58.dp)) {
                        if (item.previewBitmap != null) {
                            Image(
                                bitmap = item.previewBitmap.asImageBitmap(),
                                contentDescription = "Selected thumbnail",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(54.dp).align(Alignment.BottomStart).clip(RoundedCornerShape(14.dp))
                            )
                        }
                        Surface(
                            modifier = Modifier.size(20.dp).align(Alignment.TopEnd).clickable { onRemoveItem(item.uri) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.onSurface
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(M3SolidIcons.Close, contentDescription = "Remove", tint = MaterialTheme.colorScheme.surface, modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            FilledTonalButton(onClick = onAddAnother, shape = CircleShape) {
                Icon(M3SolidIcons.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add")
            }
        }

        PillSegmentedModeBar(selectedMode = settings.mode, onModeSelected = { onSettingsChange(settings.copy(mode = it)) })
        ExpressiveSectionHeader(title = "Advanced Options", leadingIcon = M3SolidIcons.Tune)

        when (settings.mode) {
            CompressionMode.TARGET_SIZE -> {
                val useMb = avgKb >= 1024
                fun formatTarget(kb: Int): String = if (useMb) String.format("%.2f MB", kb / 1024f) else "$kb KB"
                ExpressiveSlider(
                    value = (settings.targetSizeKb.toFloat() / avgKb).coerceIn(0f, 1f),
                    onValueChange = { frac -> onSettingsChange(settings.copy(targetSizeKb = (frac * avgKb).roundToInt().coerceIn(0, avgKb))) },
                    label = if (useMb) "Target Size (0 – ${String.format("%.2f", avgKb / 1024f)} MB)" else "Target Size (0 – $avgKb KB)",
                    valueFormatter = { formatTarget(settings.targetSizeKb) }
                )
                val suggestedSizes = listOf((avgKb * 0.75f).roundToInt().coerceAtLeast(1), (avgKb * 0.50f).roundToInt().coerceAtLeast(1), (avgKb * 0.25f).roundToInt().coerceAtLeast(1)).distinct()
                FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    suggestedSizes.forEach { kb ->
                        FilterChip(selected = settings.targetSizeKb == kb, onClick = { onSettingsChange(settings.copy(targetSizeKb = kb)) }, label = { Text(formatTarget(kb)) }, shape = CircleShape)
                    }
                }
                OutlinedTextField(
                    value = if (settings.targetSizeKb == 0) "" else settings.targetSizeKb.toString(),
                    onValueChange = { raw ->
                        val parsed = raw.filter { it.isDigit() }.toIntOrNull() ?: 0
                        onSettingsChange(settings.copy(targetSizeKb = parsed.coerceIn(0, avgKb)))
                    },
                    label = { Text("Custom Target (KB)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
            }
            CompressionMode.PERCENTAGE -> {
                ExpressiveSlider(
                    value = settings.reducePercentage / 95f,
                    onValueChange = { onSettingsChange(settings.copy(reducePercentage = (it * 95).roundToInt().coerceIn(5, 95))) },
                    label = "Reduce By",
                    valueFormatter = { "-${settings.reducePercentage}%" }
                )
            }
            CompressionMode.QUALITY -> {
                ExpressiveSlider(
                    value = settings.quality / 100f,
                    onValueChange = { onSettingsChange(settings.copy(quality = (it * 100).roundToInt().coerceIn(10, 100))) },
                    label = "Quality",
                    valueFormatter = { "${settings.quality}%" }
                )
            }
        }

        Text("Format", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutputFormat.entries.forEach { fmt ->
                FilterChip(selected = settings.format == fmt, onClick = { onSettingsChange(settings.copy(format = fmt)) }, label = { Text(fmt.label) }, shape = CircleShape)
            }
        }

        Text("Resolution", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0 to "Original", 1920 to "1920px", 1280 to "1280px", 800 to "800px").forEach { (dim, label) ->
                FilterChip(selected = settings.maxDimension == dim, onClick = { onSettingsChange(settings.copy(maxDimension = dim)) }, label = { Text(label) }, shape = CircleShape)
            }
        }

        Button(onClick = onCompress, modifier = Modifier.fillMaxWidth().height(56.dp), shape = CircleShape) {
            Icon(M3SolidIcons.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Start Compression", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ProcessingStage(previewBitmap: Bitmap?, currentIndex: Int, totalCount: Int, targetKb: Int, progress: Float, onCancel: () -> Unit) {
    val animatedProgress by animateFloatAsState(progress, tween(180), label = "compressProgress")
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
        if (previewBitmap != null) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(bottom = 16.dp).clip(RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(bitmap = previewBitmap.asImageBitmap(), contentDescription = "Compressing preview", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)), contentAlignment = Alignment.Center) {
                    Text("$targetKb KB", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        } else {
            Spacer(Modifier.height(1.dp))
        }

        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ExpressiveContainmentCard(style = ContainmentStyle.Filled) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (totalCount > 1) "COMPRESSING IMAGES ($currentIndex/$totalCount)" else "COMPRESSING IMAGE", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text("${(animatedProgress * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                val waveTransition = rememberInfiniteTransition(label = "waveProgress")
                val wavePhase by waveTransition.animateFloat(0f, (2 * Math.PI).toFloat(), infiniteRepeatable(tween(1200, easing = LinearEasing)), label = "wavePhase")
                val activeColor = MaterialTheme.colorScheme.primary
                val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                Canvas(modifier = Modifier.fillMaxWidth().height(14.dp)) {
                    val midY = size.height / 2f
                    drawLine(trackColor, Offset(0f, midY), Offset(size.width, midY), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
                    val filledW = (size.width * animatedProgress).coerceAtLeast(1f)
                    val path = Path()
                    var x = 0f
                    while (x <= filledW) {
                        val y = midY + sin((x / 24f + wavePhase).toDouble()).toFloat() * 3.5.dp.toPx()
                        if (x == 0f) path.moveTo(x, y) else path.lineTo(x, y)
                        x += 6f
                    }
                    drawPath(path = path, color = activeColor, style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round))
                }
            }
            Button(onClick = onCancel, modifier = Modifier.fillMaxWidth().height(52.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                Text("Cancel", color = MaterialTheme.colorScheme.onError, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ResultStage(results: List<CompressedImageResult>, onSaveAll: () -> Unit, onShare: () -> Unit, onCompressAnother: () -> Unit) {
    var selectedResultIndex by remember { mutableIntStateOf(0) }
    val totalOrig = results.sumOf { it.originalBytes }
    val totalComp = results.sumOf { it.compressedBytes.size.toLong() }
    val savedPct = if (totalOrig > 0) ((totalOrig - totalComp).toFloat() / totalOrig * 100f) else 0f
    val activeResult = results.getOrElse(selectedResultIndex) { results.first() }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(modifier = Modifier.size(60.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
            Box(contentAlignment = Alignment.Center) {
                Icon(M3SolidIcons.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            }
        }
        Text("Compression Complete!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            text = "${ImageCompressorEngine.formatBytes(totalOrig)} → ${ImageCompressorEngine.formatBytes(totalComp)} (-${String.format("%.1f", savedPct)}%)",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = if (results.size > 1) "${results.size} images compressed" else "${activeResult.compressedWidth}×${activeResult.compressedHeight} · ${activeResult.outputFormat.label}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (results.size > 1) {
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                results.forEachIndexed { idx, item ->
                    FilterChip(selected = idx == selectedResultIndex, onClick = { selectedResultIndex = idx }, label = { Text(item.fileName.take(18)) }, shape = CircleShape)
                }
            }
        }

        Surface(modifier = Modifier.fillMaxWidth().height(240.dp), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Image(bitmap = activeResult.compressedBitmap.asImageBitmap(), contentDescription = "Compressed image", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(12.dp))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onSaveAll, modifier = Modifier.weight(1f).height(52.dp), shape = CircleShape) {
                Icon(M3SolidIcons.Check, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(if (results.size > 1) "Download All" else "Download")
            }
            FilledTonalButton(onClick = onShare, modifier = Modifier.weight(1f).height(52.dp), shape = CircleShape) {
                Icon(M3SolidIcons.Share, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Share")
            }
        }

        TextButton(onClick = onCompressAnother) { Text("Compress Another Image") }
    }
}
