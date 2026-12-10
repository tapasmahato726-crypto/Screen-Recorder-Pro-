package com.example

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.SettingsManager
import com.example.data.VideoModel
import com.example.data.VideoRepository
import com.example.service.ScreenRecorderService
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
  private lateinit var settingsManager: SettingsManager
  private lateinit var videoRepository: VideoRepository

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    settingsManager = SettingsManager(applicationContext)
    videoRepository = VideoRepository(applicationContext)
    com.google.android.gms.ads.MobileAds.initialize(this) {}

    setContent {
      val darkMode by settingsManager.darkModeFlow.collectAsStateWithLifecycle(initialValue = true)
      val resolution by settingsManager.resolutionFlow.collectAsStateWithLifecycle(initialValue = "720p")
      val fps by settingsManager.fpsFlow.collectAsStateWithLifecycle(initialValue = 30)
      val audioSource by settingsManager.audioSourceFlow.collectAsStateWithLifecycle(initialValue = "Mic")
      val countdown by settingsManager.countdownFlow.collectAsStateWithLifecycle(initialValue = 3)
      val haptic by settingsManager.hapticFlow.collectAsStateWithLifecycle(initialValue = true)

      val isRecording by ScreenRecorderService.isRecordingFlow.collectAsStateWithLifecycle()
      val elapsedTime by ScreenRecorderService.elapsedTimeFlow.collectAsStateWithLifecycle()

      var videos by remember { mutableStateOf<List<VideoModel>>(emptyList()) }
      val coroutineScope = rememberCoroutineScope()

      fun loadVideos() {
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
          val list = videoRepository.getRecordings()
          kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
            videos = list
          }
        }
      }

      LaunchedEffect(Unit) {
        loadVideos()
      }

      val navController = rememberNavController()

      // Permission launchers
      val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
      ) { _ -> }

      LaunchedEffect(Unit) {
        val permissions = mutableListOf(android.Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          permissions.add(android.Manifest.permission.POST_NOTIFICATIONS)
        }
        permissionLauncher.launch(permissions.toTypedArray())
      }

      val screenCaptureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
      ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
          // Calculate width & height based on resolution selection
          val (w, h) = when (resolution) {
            "1080p" -> Pair(1080, 1920)
            "480p" -> Pair(480, 854)
            else -> Pair(720, 1280) // 720p
          }

          val serviceIntent = Intent(applicationContext, ScreenRecorderService::class.java).apply {
            action = ScreenRecorderService.ACTION_START
            putExtra(ScreenRecorderService.EXTRA_RESULT_CODE, result.resultCode)
            putExtra(ScreenRecorderService.EXTRA_RESULT_DATA, result.data)
            putExtra(ScreenRecorderService.EXTRA_WIDTH, w)
            putExtra(ScreenRecorderService.EXTRA_HEIGHT, h)
            putExtra(ScreenRecorderService.EXTRA_DPI, resources.displayMetrics.densityDpi)
            putExtra(ScreenRecorderService.EXTRA_FPS, fps)
            putExtra(ScreenRecorderService.EXTRA_AUDIO, audioSource)
          }
          ContextCompat.startForegroundService(applicationContext, serviceIntent)
        }
      }

      MyApplicationTheme(darkTheme = darkMode) {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background
        ) {
          NavHost(navController = navController, startDestination = "home") {
            composable("home") {
              HomeScreen(
                isRecording = isRecording,
                elapsedTime = elapsedTime,
                resolution = resolution,
                fps = fps,
                audioSource = audioSource,
                countdown = countdown,
                recentVideos = videos,
                onStartRecordClicked = {
                  val projectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                  screenCaptureLauncher.launch(projectionManager.createScreenCaptureIntent())
                },
                onStopRecordClicked = {
                  val stopIntent = Intent(applicationContext, ScreenRecorderService::class.java).apply {
                    action = ScreenRecorderService.ACTION_STOP
                  }
                  startService(stopIntent)
                  // Refresh videos after a short delay
                  kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.Main) {
                    kotlinx.coroutines.delay(1000)
                    loadVideos()
                  }
                },
                onNavigateToLibrary = { navController.navigate("library") },
                onNavigateToSettings = { navController.navigate("settings") },
                onNavigateToPrivacy = { navController.navigate("privacy") },
                onVideoClick = { video ->
                  val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(video.uri, "video/mp4")
                    flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                  }
                  try {
                    startActivity(intent)
                  } catch (e: Exception) {
                    e.printStackTrace()
                  }
                }
              )
            }
            composable("library") {
              LibraryScreen(
                videos = videos,
                onBack = { navController.popBackStack() },
                onDelete = { video ->
                  kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    videoRepository.deleteVideo(video.uri)
                    val list = videoRepository.getRecordings()
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                      videos = list
                    }
                  }
                },
                onRefresh = { loadVideos() }
              )
            }
            composable("settings") {
              SettingsScreen(
                resolution = resolution,
                fps = fps,
                audioSource = audioSource,
                countdown = countdown,
                darkMode = darkMode,
                haptic = haptic,
                onResolutionChanged = { res ->
                  kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    settingsManager.setResolution(res)
                  }
                },
                onFpsChanged = { f ->
                  kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    settingsManager.setFps(f)
                  }
                },
                onAudioSourceChanged = { src ->
                  kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    settingsManager.setAudioSource(src)
                  }
                },
                onCountdownChanged = { c ->
                  kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    settingsManager.setCountdown(c)
                  }
                },
                onDarkModeChanged = { dark ->
                  kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    settingsManager.setDarkMode(dark)
                  }
                },
                onHapticChanged = { hap ->
                  kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    settingsManager.setHaptic(hap)
                  }
                },
                onBack = { navController.popBackStack() },
                onNavigateToPrivacy = { navController.navigate("privacy") }
              )
            }
            composable("privacy") {
              PrivacyPolicyScreen(onBack = { navController.popBackStack() })
            }
          }
        }
      }
    }
  }
}
