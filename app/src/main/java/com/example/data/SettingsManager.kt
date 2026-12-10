package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "screen_recorder_settings")

class SettingsManager(private val context: Context) {
  companion object {
    val RESOLUTION_KEY = stringPreferencesKey("resolution")
    val FPS_KEY = intPreferencesKey("fps")
    val AUDIO_SOURCE_KEY = stringPreferencesKey("audio_source")
    val COUNTDOWN_KEY = intPreferencesKey("countdown")
    val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")
    val HAPTIC_KEY = booleanPreferencesKey("haptic")
  }

  val resolutionFlow: Flow<String> = context.dataStore.data.map { prefs -> prefs[RESOLUTION_KEY] ?: "720p" }
  val fpsFlow: Flow<Int> = context.dataStore.data.map { prefs -> prefs[FPS_KEY] ?: 30 }
  val audioSourceFlow: Flow<String> = context.dataStore.data.map { prefs -> prefs[AUDIO_SOURCE_KEY] ?: "Mic" }
  val countdownFlow: Flow<Int> = context.dataStore.data.map { prefs -> prefs[COUNTDOWN_KEY] ?: 3 }
  val darkModeFlow: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[DARK_MODE_KEY] ?: true }
  val hapticFlow: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[HAPTIC_KEY] ?: true }

  suspend fun setResolution(res: String) {
    context.dataStore.edit { prefs -> prefs[RESOLUTION_KEY] = res }
  }

  suspend fun setFps(fps: Int) {
    context.dataStore.edit { prefs -> prefs[FPS_KEY] = fps }
  }

  suspend fun setAudioSource(source: String) {
    context.dataStore.edit { prefs -> prefs[AUDIO_SOURCE_KEY] = source }
  }

  suspend fun setCountdown(countdown: Int) {
    context.dataStore.edit { prefs -> prefs[COUNTDOWN_KEY] = countdown }
  }

  suspend fun setDarkMode(enabled: Boolean) {
    context.dataStore.edit { prefs -> prefs[DARK_MODE_KEY] = enabled }
  }

  suspend fun setHaptic(enabled: Boolean) {
    context.dataStore.edit { prefs -> prefs[HAPTIC_KEY] = enabled }
  }
}
