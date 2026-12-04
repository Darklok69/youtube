package com.vibeyoutube.player.ui.settings

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesKeys
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.mutations
import androidx.datastore.preferences.rxjava3.RxDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vibeyoutube.player.data.repository.VideoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.core.Single
import io.reactivex.rxjava3.schedulers.Schedulers
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val dataStore: RxDataStore<Preferences>,
    private val videoRepository: VideoRepository
) : ViewModel() {

    // Preferences keys
    private val THEME_KEY = PreferencesKeys.string("theme")
    private val GLASS_INTENSITY_KEY = PreferencesKeys.float("glass_intensity")
    private val DEFAULT_QUALITY_KEY = PreferencesKeys.string("default_quality")
    private val AUTO_PLAY_KEY = PreferencesKeys.boolean("auto_play")
    private val PIP_ENABLED_KEY = PreferencesKeys.boolean("pip_enabled")
    private val BACKGROUND_PLAY_KEY = PreferencesKeys.boolean("background_play")
    private val SPONSORBLOCK_ENABLED_KEY = PreferencesKeys.boolean("sponsorblock_enabled")
    private val SPONSORBLOCK_CATEGORIES_KEY = PreferencesKeys.stringSet("sponsorblock_categories")
    private val DATA_SAVER_KEY = PreferencesKeys.boolean("data_saver")
    private val PRELOAD_VIDEOS_KEY = PreferencesKeys.boolean("preload_videos")
    private val REDUCED_MOTION_KEY = PreferencesKeys.boolean("reduced_motion")
    private val LANGUAGE_KEY = PreferencesKeys.string("language")
    private val REGION_KEY = PreferencesKeys.string("region")

    // Default values
    private val DEFAULT_THEME = "system"
    private val DEFAULT_GLASS_INTENSITY = 0.8f
    private val DEFAULT_QUALITY = "auto"
    private val DEFAULT_AUTO_PLAY = true
    private val DEFAULT_PIP_ENABLED = true
    private val DEFAULT_BACKGROUND_PLAY = true
    private val DEFAULT_SPONSORBLOCK_ENABLED = true
    private val DEFAULT_SPONSORBLOCK_CATEGORIES = setOf("sponsor", "intro", "outro", "selfpromo", "interaction", "filler")
    private val DEFAULT_DATA_SAVER = false
    private val DEFAULT_PRELOAD_VIDEOS = true
    private val DEFAULT_REDUCED_MOTION = false
    private val DEFAULT_LANGUAGE = "en"
    private val DEFAULT_REGION = "US"

    // Settings state
    private val _settings = mutableStateOf(SettingsState())
    val settings: StateFlow<SettingsState> = _settings

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            val prefs = dataStore.data.firstOrNull()
            if (prefs != null) {
                _settings.value = SettingsState(
                    theme = prefs[THEME_KEY] ?: DEFAULT_THEME,
                    glassIntensity = prefs[GLASS_INTENSITY_KEY] ?: DEFAULT_GLASS_INTENSITY,
                    defaultQuality = prefs[DEFAULT_QUALITY_KEY] ?: DEFAULT_QUALITY,
                    autoPlay = prefs[AUTO_PLAY_KEY] ?: DEFAULT_AUTO_PLAY,
                    pipEnabled = prefs[PIP_ENABLED_KEY] ?: DEFAULT_PIP_ENABLED,
                    backgroundPlay = prefs[BACKGROUND_PLAY_KEY] ?: DEFAULT_BACKGROUND_PLAY,
                    sponsorBlockEnabled = prefs[SPONSORBLOCK_ENABLED_KEY] ?: DEFAULT_SPONSORBLOCK_ENABLED,
                    sponsorBlockCategories = prefs[SPONSORBLOCK_CATEGORIES_KEY]?.toSet() ?: DEFAULT_SPONSORBLOCK_CATEGORIES,
                    dataSaver = prefs[DATA_SAVER_KEY] ?: DEFAULT_DATA_SAVER,
                    preloadVideos = prefs[PRELOAD_VIDEOS_KEY] ?: DEFAULT_PRELOAD_VIDEOS,
                    reducedMotion = prefs[REDUCED_MOTION_KEY] ?: DEFAULT_REDUCED_MOTION,
                    language = prefs[LANGUAGE_KEY] ?: DEFAULT_LANGUAGE,
                    region = prefs[REGION_KEY] ?: DEFAULT_REGION
                )
            }
        }
    }

    fun updateTheme(theme: String) {
        updateSetting(THEME_KEY, theme) { _settings.value = _settings.value.copy(theme = theme) }
    }

    fun updateGlassIntensity(intensity: Float) {
        updateSetting(GLASS_INTENSITY_KEY, intensity) { _settings.value = _settings.value.copy(glassIntensity = intensity) }
    }

    fun updateDefaultQuality(quality: String) {
        updateSetting(DEFAULT_QUALITY_KEY, quality) { _settings.value = _settings.value.copy(defaultQuality = quality) }
    }

    fun updateAutoPlay(enabled: Boolean) {
        updateSetting(AUTO_PLAY_KEY, enabled) { _settings.value = _settings.value.copy(autoPlay = enabled) }
    }

    fun updatePipEnabled(enabled: Boolean) {
        updateSetting(PIP_ENABLED_KEY, enabled) { _settings.value = _settings.value.copy(pipEnabled = enabled) }
    }

    fun updateBackgroundPlay(enabled: Boolean) {
        updateSetting(BACKGROUND_PLAY_KEY, enabled) { _settings.value = _settings.value.copy(backgroundPlay = enabled) }
    }

    fun updateSponsorBlockEnabled(enabled: Boolean) {
        updateSetting(SPONSORBLOCK_ENABLED_KEY, enabled) { _settings.value = _settings.value.copy(sponsorBlockEnabled = enabled) }
    }

    fun updateSponsorBlockCategories(categories: Set<String>) {
        updateSetting(SPONSORBLOCK_CATEGORIES_KEY, categories) { _settings.value = _settings.value.copy(sponsorBlockCategories = categories) }
    }

    fun updateDataSaver(enabled: Boolean) {
        updateSetting(DATA_SAVER_KEY, enabled) { _settings.value = _settings.value.copy(dataSaver = enabled) }
    }

    fun updatePreloadVideos(enabled: Boolean) {
        updateSetting(PRELOAD_VIDEOS_KEY, enabled) { _settings.value = _settings.value.copy(preloadVideos = enabled) }
    }

    fun updateReducedMotion(enabled: Boolean) {
        updateSetting(REDUCED_MOTION_KEY, enabled) { _settings.value = _settings.value.copy(reducedMotion = enabled) }
    }

    fun updateLanguage(language: String) {
        updateSetting(LANGUAGE_KEY, language) { _settings.value = _settings.value.copy(language = language) }
    }

    fun updateRegion(region: String) {
        updateSetting(REGION_KEY, region) { _settings.value = _settings.value.copy(region = region) }
    }

    private fun <T> updateSetting(key: PreferencesKeys<T>, value: T, onUpdate: () -> Unit) {
        viewModelScope.launch {
            dataStore.updateDataAsync { prefs ->
                prefs.toMutablePreferences().apply { put(key, value) }
            }.await()
            onUpdate()
        }
    }

    suspend fun clearCache() {
        videoRepository.clearVideoCache()
    }

    suspend fun clearHistory() {
        videoRepository.clearHistory()
    }

    data class SettingsState(
        val theme: String = "system",
        val glassIntensity: Float = 0.8f,
        val defaultQuality: String = "auto",
        val autoPlay: Boolean = true,
        val pipEnabled: Boolean = true,
        val backgroundPlay: Boolean = true,
        val sponsorBlockEnabled: Boolean = true,
        val sponsorBlockCategories: Set<String> = setOf("sponsor", "intro", "outro", "selfpromo", "interaction", "filler"),
        val dataSaver: Boolean = false,
        val preloadVideos: Boolean = true,
        val reducedMotion: Boolean = false,
        val language: String = "en",
        val region: String = "US"
    )
}