package com.vibeyoutube.player.ui.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vibeyoutube.player.data.repository.VideoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val videoRepository: VideoRepository
) : ViewModel() {

    private val themeKey = stringPreferencesKey("theme")
    private val glassIntensityKey = floatPreferencesKey("glass_intensity")
    private val defaultQualityKey = stringPreferencesKey("default_quality")
    private val autoPlayKey = booleanPreferencesKey("auto_play")
    private val pipEnabledKey = booleanPreferencesKey("pip_enabled")
    private val backgroundPlayKey = booleanPreferencesKey("background_play")
    private val sponsorBlockEnabledKey = booleanPreferencesKey("sponsorblock_enabled")
    private val sponsorBlockCategoriesKey = stringSetPreferencesKey("sponsorblock_categories")
    private val dataSaverKey = booleanPreferencesKey("data_saver")
    private val preloadVideosKey = booleanPreferencesKey("preload_videos")
    private val reducedMotionKey = booleanPreferencesKey("reduced_motion")
    private val languageKey = stringPreferencesKey("language")
    private val regionKey = stringPreferencesKey("region")

    private val _settings = MutableStateFlow(SettingsState())
    val settings: StateFlow<SettingsState> = _settings

    init {
        viewModelScope.launch {
            dataStore.data
                .catch { emit(emptyPreferences()) }
                .collect { preferences ->
                    _settings.value = SettingsState(
                        theme = preferences[themeKey] ?: "system",
                        glassIntensity = preferences[glassIntensityKey] ?: 0.8f,
                        defaultQuality = preferences[defaultQualityKey] ?: "auto",
                        autoPlay = preferences[autoPlayKey] ?: true,
                        pipEnabled = preferences[pipEnabledKey] ?: true,
                        backgroundPlay = preferences[backgroundPlayKey] ?: true,
                        sponsorBlockEnabled = preferences[sponsorBlockEnabledKey] ?: true,
                        sponsorBlockCategories = preferences[sponsorBlockCategoriesKey]
                            ?: setOf("sponsor", "intro", "outro", "selfpromo", "interaction", "filler"),
                        dataSaver = preferences[dataSaverKey] ?: false,
                        preloadVideos = preferences[preloadVideosKey] ?: true,
                        reducedMotion = preferences[reducedMotionKey] ?: false,
                        language = preferences[languageKey] ?: "en",
                        region = preferences[regionKey] ?: "US"
                    )
                }
        }
    }

    private fun <T> updateSetting(
        key: Preferences.Key<T>,
        value: T,
        transform: (SettingsState) -> SettingsState
    ) {
        viewModelScope.launch {
            dataStore.edit { preferences -> preferences[key] = value }
            _settings.value = transform(_settings.value)
        }
    }

    fun updateTheme(theme: String) =
        updateSetting(themeKey, theme) { it.copy(theme = theme) }

    fun updateGlassIntensity(intensity: Float) =
        updateSetting(glassIntensityKey, intensity) { it.copy(glassIntensity = intensity) }

    fun updateDefaultQuality(quality: String) =
        updateSetting(defaultQualityKey, quality) { it.copy(defaultQuality = quality) }

    fun updateAutoPlay(enabled: Boolean) =
        updateSetting(autoPlayKey, enabled) { it.copy(autoPlay = enabled) }

    fun updatePipEnabled(enabled: Boolean) =
        updateSetting(pipEnabledKey, enabled) { it.copy(pipEnabled = enabled) }

    fun updateBackgroundPlay(enabled: Boolean) =
        updateSetting(backgroundPlayKey, enabled) { it.copy(backgroundPlay = enabled) }

    fun updateSponsorBlockEnabled(enabled: Boolean) =
        updateSetting(sponsorBlockEnabledKey, enabled) { it.copy(sponsorBlockEnabled = enabled) }

    fun updateSponsorBlockCategories(categories: Set<String>) =
        updateSetting(sponsorBlockCategoriesKey, categories) {
            it.copy(sponsorBlockCategories = categories)
        }

    fun updateDataSaver(enabled: Boolean) =
        updateSetting(dataSaverKey, enabled) { it.copy(dataSaver = enabled) }

    fun updatePreloadVideos(enabled: Boolean) =
        updateSetting(preloadVideosKey, enabled) { it.copy(preloadVideos = enabled) }

    fun updateReducedMotion(enabled: Boolean) =
        updateSetting(reducedMotionKey, enabled) { it.copy(reducedMotion = enabled) }

    fun updateLanguage(language: String) =
        updateSetting(languageKey, language) { it.copy(language = language) }

    fun updateRegion(region: String) =
        updateSetting(regionKey, region) { it.copy(region = region) }

    fun clearCache() {
        viewModelScope.launch { videoRepository.clearVideoCache() }
    }

    fun clearHistory() {
        viewModelScope.launch { videoRepository.clearHistory() }
    }

    data class SettingsState(
        val theme: String = "system",
        val glassIntensity: Float = 0.8f,
        val defaultQuality: String = "auto",
        val autoPlay: Boolean = true,
        val pipEnabled: Boolean = true,
        val backgroundPlay: Boolean = true,
        val sponsorBlockEnabled: Boolean = true,
        val sponsorBlockCategories: Set<String> =
            setOf("sponsor", "intro", "outro", "selfpromo", "interaction", "filler"),
        val dataSaver: Boolean = false,
        val preloadVideos: Boolean = true,
        val reducedMotion: Boolean = false,
        val language: String = "en",
        val region: String = "US"
    )
}
