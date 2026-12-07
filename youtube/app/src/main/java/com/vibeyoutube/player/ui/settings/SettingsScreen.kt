@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
package com.vibeyoutube.player.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import com.vibeyoutube.player.ui.theme.divider
import com.vibeyoutube.player.ui.theme.glassBorder

import com.vibeyoutube.player.ui.theme.Typography
import androidx.compose.material3.MaterialTheme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vibeyoutube.player.R
import com.vibeyoutube.player.ui.components.GlassCard
import com.vibeyoutube.player.ui.components.GlassIconButton
import com.vibeyoutube.player.ui.components.GlassSurface
import com.vibeyoutube.player.ui.components.GlassElevation
import com.vibeyoutube.player.ui.components.GlassButton
import com.vibeyoutube.player.ui.components.GlassSlider
import com.vibeyoutube.player.ui.components.SliderColors
import com.vibeyoutube.player.ui.theme.VibeYouTubeTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier
) {
    val viewModel: SettingsViewModel = hiltViewModel()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Header
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text("Settings", style = Typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                Text("Customize your VibeYouTube experience", style = Typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Appearance
        item {
            SettingsSection(title = "Appearance") {
                SettingsItem(
                    title = "Theme",
                    subtitle = "Choose light, dark, or system theme",
                    trailing = {
                        ThemeSelector(currentTheme = settings.theme) { theme ->
                            viewModel.updateTheme(theme)
                        }
                    }
                )

                SettingsDivider()

                SettingsItem(
                    title = "Glass Intensity",
                    subtitle = "Adjust the transparency of glass surfaces",
                    trailing = {
                        GlassSlider(
                            modifier = Modifier.width(150.dp),
                            value = settings.glassIntensity,
                            onValueChange = { viewModel.updateGlassIntensity(it) },
                            colors = SliderColors(
                                trackColor = MaterialTheme.colorScheme.glassBorder.copy(alpha = 0.3f),
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                thumbColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                )

                SettingsDivider()

                SettingsItem(
                    title = "Reduced Motion",
                    subtitle = "Minimize animations for accessibility",
                    trailing = {
                        androidx.compose.material3.Switch(
                            checked = settings.reducedMotion,
                            onCheckedChange = { viewModel.updateReducedMotion(it) },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.primary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            )
                        )
                    }
                )
            }
        }

        // Playback
        item {
            SettingsSection(title = "Playback") {
                SettingsItem(
                    title = "Default Video Quality",
                    subtitle = "Set preferred quality for all videos",
                    trailing = {
                        QualitySelector(
                            currentQuality = settings.defaultQuality,
                            onQualityChange = { viewModel.updateDefaultQuality(it) }
                        )
                    }
                )

                SettingsDivider()

                SettingsItem(
                    title = "Auto-play Next Video",
                    subtitle = "Automatically play the next recommended video",
                    trailing = {
                        androidx.compose.material3.Switch(
                            checked = settings.autoPlay,
                            onCheckedChange = { viewModel.updateAutoPlay(it) },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.primary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            )
                        )
                    }
                )

                SettingsDivider()

                SettingsItem(
                    title = "Picture-in-Picture",
                    subtitle = "Continue watching in a floating window",
                    trailing = {
                        androidx.compose.material3.Switch(
                            checked = settings.pipEnabled,
                            onCheckedChange = { viewModel.updatePipEnabled(it) },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.primary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            )
                        )
                    }
                )

                SettingsDivider()

                SettingsItem(
                    title = "Background Playback",
                    subtitle = "Play audio when app is in background",
                    trailing = {
                        androidx.compose.material3.Switch(
                            checked = settings.backgroundPlay,
                            onCheckedChange = { viewModel.updateBackgroundPlay(it) },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.primary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            )
                        )
                    }
                )

                SettingsDivider()

                SettingsItem(
                    title = "Preload Next Video",
                    subtitle = "Buffer next video for instant playback",
                    trailing = {
                        androidx.compose.material3.Switch(
                            checked = settings.preloadVideos,
                            onCheckedChange = { viewModel.updatePreloadVideos(it) },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.primary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            )
                        )
                    }
                )
            }
        }

        // SponsorBlock
        item {
            SettingsSection(title = "SponsorBlock") {
                SettingsItem(
                    title = "Enable SponsorBlock",
                    subtitle = "Automatically skip sponsors, intros, and more",
                    trailing = {
                        androidx.compose.material3.Switch(
                            checked = settings.sponsorBlockEnabled,
                            onCheckedChange = { viewModel.updateSponsorBlockEnabled(it) },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.primary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            )
                        )
                    }
                )

                if (settings.sponsorBlockEnabled) {
                    SettingsDivider()

                    SettingsItem(
                        title = "Categories to Skip",
                        subtitle = "Choose which segment types to auto-skip",
                        trailing = {
                            SponsorBlockCategoryChips(
                                selectedCategories = settings.sponsorBlockCategories,
                                onCategoryChange = { categories ->
                                    viewModel.updateSponsorBlockCategories(categories)
                                }
                            )
                        }
                    )
                }
            }
        }

        // Data & Privacy
        item {
            SettingsSection(title = "Data & Privacy") {
                SettingsItem(
                    title = "Data Saver Mode",
                    subtitle = "Reduce data usage by lowering quality on mobile",
                    trailing = {
                        androidx.compose.material3.Switch(
                            checked = settings.dataSaver,
                            onCheckedChange = { viewModel.updateDataSaver(it) },
                            colors = androidx.compose.material3.SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.primary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            )
                        )
                    }
                )

                SettingsDivider()

                SettingsItem(
                    title = "Clear Cache",
                    subtitle = "Free up storage space",
                    trailing = {
                        GlassButton(onClick = { viewModel.clearCache() }) {
                            Text("Clear")
                        }
                    }
                )

                SettingsDivider()

                SettingsItem(
                    title = "Clear History",
                    subtitle = "Remove all watch history",
                    trailing = {
                        GlassButton(onClick = { viewModel.clearHistory() }) {
                            Text("Clear")
                        }
                    }
                )
            }
        }

        // Language & Region
        item {
            SettingsSection(title = "Language & Region") {
                SettingsItem(
                    title = "Language",
                    subtitle = "App display language",
                    trailing = {
                        LanguageSelector(
                            currentLanguage = settings.language,
                            onLanguageChange = { viewModel.updateLanguage(it) }
                        )
                    }
                )

                SettingsDivider()

                SettingsItem(
                    title = "Region",
                    subtitle = "Content region for recommendations",
                    trailing = {
                        RegionSelector(
                            currentRegion = settings.region,
                            onRegionChange = { viewModel.updateRegion(it) }
                        )
                    }
                )
            }
        }

        // About
        item {
            SettingsSection(title = "About") {
                SettingsItem(
                    title = "Version",
                    subtitle = "1.0.0",
                    trailing = { }
                )

                SettingsDivider()

                SettingsItem(
                    title = "Open Source Licenses",
                    subtitle = "View third-party licenses",
                    trailing = {
                        GlassIconButton(onClick = { /* open licenses */ }) {
                            Icon(painterResource(id = R.drawable.ic_chevron_right), contentDescription = "Open", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                )

                SettingsDivider()

                SettingsItem(
                    title = "Privacy Policy",
                    subtitle = "Read our privacy policy",
                    trailing = {
                        GlassIconButton(onClick = { /* open privacy policy */ }) {
                            Icon(painterResource(id = R.drawable.ic_chevron_right), contentDescription = "Open", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                )

                SettingsDivider()

                SettingsItem(
                    title = "GitHub Repository",
                    subtitle = "View source code and contribute",
                    trailing = {
                        GlassIconButton(onClick = { /* open GitHub */ }) {
                            Icon(painterResource(id = R.drawable.ic_github), contentDescription = "GitHub", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                )

                SettingsDivider()

                SettingsItem(
                    title = "Report a Bug",
                    subtitle = "Help us improve VibeYouTube",
                    trailing = {
                        GlassIconButton(onClick = { /* open bug report */ }) {
                            Icon(painterResource(id = R.drawable.ic_bug_report), contentDescription = "Bug report", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        elevation = GlassElevation.Level1
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Text(title, style = Typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(bottom = 16.dp))
            content()
        }
    }
}

@Composable
fun SettingsItem(
    title: String,
    subtitle: String,
    trailing: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = Typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = Typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        trailing()
    }
}

@Composable
fun SettingsDivider() {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .padding(vertical = 12.dp)
            .background(MaterialTheme.colorScheme.divider)
    )
}

@Composable
fun ThemeSelector(
    currentTheme: String,
    onThemeChange: (String) -> Unit
) {
    val themes = listOf(
        "system" to "System Default",
        "light" to "Light",
        "dark" to "Dark",
        "amoled" to "AMOLED Black"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        themes.forEach { (value, label) ->
            val isSelected = currentTheme == value
            GlassSurface(
                modifier = Modifier
                    .height(36.dp)
                    .padding(horizontal = 12.dp)
                    .combinedClickable(onClick = { onThemeChange(value) }, onLongClick = null),
                elevation = if (isSelected) GlassElevation.Level1 else GlassElevation.None,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = label,
                    style = Typography.labelSmall,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp).fillMaxSize().align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
fun QualitySelector(
    currentQuality: String,
    onQualityChange: (String) -> Unit
) {
    val qualities = listOf(
        "auto" to "Auto",
        "2160p" to "4K (2160p)",
        "1440p" to "1440p",
        "1080p" to "1080p",
        "720p" to "720p",
        "480p" to "480p",
        "360p" to "360p",
        "240p" to "240p",
        "144p" to "144p"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        qualities.forEach { (value, label) ->
            val isSelected = currentQuality == value
            GlassSurface(
                modifier = Modifier
                    .height(32.dp)
                    .padding(horizontal = 10.dp)
                    .combinedClickable(onClick = { onQualityChange(value) }, onLongClick = null),
                elevation = if (isSelected) GlassElevation.Level1 else GlassElevation.None,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = label,
                    style = Typography.labelSmall,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp).fillMaxSize().align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
fun SponsorBlockCategoryChips(
    selectedCategories: Set<String>,
    onCategoryChange: (Set<String>) -> Unit
) {
    val categories = listOf(
        "sponsor" to "Sponsor",
        "intro" to "Intro",
        "outro" to "Outro",
        "selfpromo" to "Self Promo",
        "interaction" to "Interaction",
        "music_offtopic" to "Off-topic Music",
        "filler" to "Filler",
        "chapter" to "Chapters"
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { (value, label) ->
                val isSelected = selectedCategories.contains(value)
                GlassSurface(
                    modifier = Modifier
                        .height(32.dp)
                        .padding(horizontal = 12.dp)
                        .combinedClickable(
                            onClick = {
                                val newSet = if (isSelected) selectedCategories - value else selectedCategories + value
                                onCategoryChange(newSet)
                            },
                            onLongClick = null
                        ),
                    elevation = if (isSelected) GlassElevation.Level1 else GlassElevation.None,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = label,
                        style = Typography.labelSmall,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp).fillMaxSize().align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@Composable
fun LanguageSelector(
    currentLanguage: String,
    onLanguageChange: (String) -> Unit
) {
    val languages = listOf(
        "en" to "English",
        "es" to "Español",
        "fr" to "Français",
        "de" to "Deutsch",
        "hi" to "हिन्दी",
        "ja" to "日本語",
        "ko" to "한국어",
        "zh" to "中文",
        "ar" to "العربية",
        "pt" to "Português",
        "ru" to "Русский"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        languages.forEach { (value, label) ->
            val isSelected = currentLanguage == value
            GlassSurface(
                modifier = Modifier
                    .height(36.dp)
                    .padding(horizontal = 12.dp)
                    .combinedClickable(onClick = { onLanguageChange(value) }, onLongClick = null),
                elevation = if (isSelected) GlassElevation.Level1 else GlassElevation.None,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = label,
                    style = Typography.labelSmall,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp).fillMaxSize().align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
fun RegionSelector(
    currentRegion: String,
    onRegionChange: (String) -> Unit
) {
    val regions = listOf(
        "US" to "United States",
        "GB" to "United Kingdom",
        "CA" to "Canada",
        "AU" to "Australia",
        "DE" to "Germany",
        "FR" to "France",
        "IN" to "India",
        "JP" to "Japan",
        "BR" to "Brazil",
        "KR" to "South Korea"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        regions.forEach { (value, label) ->
            val isSelected = currentRegion == value
            GlassSurface(
                modifier = Modifier
                    .height(36.dp)
                    .padding(horizontal = 12.dp)
                    .combinedClickable(onClick = { onRegionChange(value) }, onLongClick = null),
                elevation = if (isSelected) GlassElevation.Level1 else GlassElevation.None,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = label,
                    style = Typography.labelSmall,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp).fillMaxSize().align(Alignment.Center)
                )
            }
        }
    }
}