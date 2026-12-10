package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.provider.MediaStore
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScreenRecorderService : Service() {

  companion object {
    const val ACTION_START = "ACTION_START"
    const val ACTION_STOP = "ACTION_STOP"
    const val EXTRA_RESULT_CODE = "EXTRA_RESULT_CODE"
    const val EXTRA_RESULT_DATA = "EXTRA_RESULT_DATA"
    const val EXTRA_WIDTH = "EXTRA_WIDTH"
    const val EXTRA_HEIGHT = "EXTRA_HEIGHT"
    const val EXTRA_DPI = "EXTRA_DPI"
    const val EXTRA_FPS = "EXTRA_FPS"
    const val EXTRA_AUDIO = "EXTRA_AUDIO"

    private val _isRecordingFlow = MutableStateFlow(false)
    val isRecordingFlow: StateFlow<Boolean> = _isRecordingFlow

    private val _elapsedTimeFlow = MutableStateFlow(0L)
    val elapsedTimeFlow: StateFlow<Long> = _elapsedTimeFlow
  }

  private var mediaProjection: MediaProjection? = null
  private var mediaRecorder: MediaRecorder? = null
  private var virtualDisplay: VirtualDisplay? = null
  private var timerJob: Job? = null
  private var startTime = 0L

  private val serviceScope = CoroutineScope(Dispatchers.IO + Job())

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (intent != null) {
      when (intent.action) {
        ACTION_START -> {
          val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, 0)
          val resultData = intent.getParcelableExtra<Intent>(EXTRA_RESULT_DATA)
          val width = intent.getIntExtra(EXTRA_WIDTH, 720)
          val height = intent.getIntExtra(EXTRA_HEIGHT, 1280)
          val dpi = intent.getIntExtra(EXTRA_DPI, 300)
          val fps = intent.getIntExtra(EXTRA_FPS, 30)
          val audio = intent.getStringExtra(EXTRA_AUDIO) ?: "Mic"

          if (resultCode != 0 && resultData != null) {
            startRecording(resultCode, resultData, width, height, dpi, fps, audio)
          }
        }
        ACTION_STOP -> {
          stopRecording()
        }
      }
    }
    return START_NOT_STICKY
  }

  private fun startRecording(
    resultCode: Int,
    resultData: Intent,
    width: Int,
    height: Int,
    dpi: Int,
    fps: Int,
    audio: String
  ) {
    if (_isRecordingFlow.value) return

    createNotificationChannel()
    val notification = createNotification()
    startForeground(1001, notification)

    try {
      val projectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
      mediaProjection = projectionManager.getMediaProjection(resultCode, resultData)

      mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        MediaRecorder(this)
      } else {
        @Suppress("DEPRECATION")
        MediaRecorder()
      }

      val contentValues = ContentValues().apply {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        put(MediaStore.Video.Media.DISPLAY_NAME, "ScreenRec_$timeStamp.mp4")
        put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
        put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/ScreenRecorder Pro")
      }

      val resolver = contentResolver
      val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, contentValues)

      if (uri != null) {
        val pfd = resolver.openFileDescriptor(uri, "w")
        if (pfd != null) {
          if (audio == "Mic") {
            mediaRecorder?.setAudioSource(MediaRecorder.AudioSource.MIC)
          }
          mediaRecorder?.setVideoSource(MediaRecorder.VideoSource.SURFACE)
          mediaRecorder?.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
          if (audio == "Mic") {
            mediaRecorder?.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
          }
          mediaRecorder?.setVideoEncoder(MediaRecorder.VideoEncoder.H264)
          mediaRecorder?.setVideoEncodingBitRate(width * height * 4)
          mediaRecorder?.setVideoFrameRate(fps)
          mediaRecorder?.setVideoSize(width, height)
          mediaRecorder?.setOutputFile(pfd.fileDescriptor)
          mediaRecorder?.prepare()

          mediaRecorder?.start()

          virtualDisplay = mediaProjection?.createVirtualDisplay(
            "ScreenRecorderPro",
            width,
            height,
            dpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            mediaRecorder?.surface,
            null,
            null
          )

          _isRecordingFlow.value = true
          startTime = SystemClock.elapsedRealtime()
          startTimer()
        }
      }
    } catch (e: Exception) {
      e.printStackTrace()
      stopRecording()
    }
  }

  private fun startTimer() {
    timerJob?.cancel()
    timerJob = serviceScope.launch {
      while (_isRecordingFlow.value) {
        val elapsed = SystemClock.elapsedRealtime() - startTime
        _elapsedTimeFlow.value = elapsed
        delay(1000L)
      }
    }
  }

  private fun stopRecording() {
    try {
      mediaRecorder?.stop()
      mediaRecorder?.reset()
      mediaRecorder?.release()
    } catch (e: Exception) {
      e.printStackTrace()
    }
    mediaRecorder = null

    virtualDisplay?.release()
    virtualDisplay = null

    mediaProjection?.stop()
    mediaProjection = null

    timerJob?.cancel()
    _isRecordingFlow.value = false
    _elapsedTimeFlow.value = 0L

    stopForeground(STOP_FOREGROUND_REMOVE)
    stopSelf()
  }

  private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel = NotificationChannel(
        "screen_recorder_channel",
        "Screen Recorder Service",
        NotificationManager.IMPORTANCE_LOW
      )
      val manager = getSystemService(NotificationManager::class.java)
      manager?.createNotificationChannel(channel)
    }
  }

  private fun createNotification(): Notification {
    val stopIntent = Intent(this, ScreenRecorderService::class.java).apply {
      action = ACTION_STOP
    }
    val stopPendingIntent = PendingIntent.getService(
      this,
      0,
      stopIntent,
      PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    val mainIntent = Intent(this, MainActivity::class.java)
    val mainPendingIntent = PendingIntent.getActivity(
      this,
      0,
      mainIntent,
      PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    return NotificationCompat.Builder(this, "screen_recorder_channel")
      .setContentTitle("Screen Recorder Pro")
      .setContentText("Recording screen in progress...")
      .setSmallIcon(android.R.drawable.ic_menu_camera)
      .setContentIntent(mainPendingIntent)
      .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", stopPendingIntent)
      .setOngoing(true)
      .build()
  }

  override fun onDestroy() {
    super.onDestroy()
    stopRecording()
  }
}
