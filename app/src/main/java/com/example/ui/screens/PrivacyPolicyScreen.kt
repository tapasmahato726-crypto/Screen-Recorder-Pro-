package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
  val scrollState = rememberScrollState()

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Privacy Policy", fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
      )
    }
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .background(MaterialTheme.colorScheme.background)
        .verticalScroll(scrollState)
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      Text(
        text = "Screen Recorder Pro Privacy Policy",
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        color = MaterialTheme.colorScheme.primary
      )
      Text(
        text = "Developer: Shambhu Nath Mahato\nLast Updated: December 2026",
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Divider(color = MaterialTheme.colorScheme.surfaceVariant)

      PrivacySection(
        title = "1. Data Storage & Local Processing",
        content = "All screen recordings and captured audio are stored directly on your device inside scoped storage (Movies/ScreenRecorder Pro). Your recordings never leave your device unless you explicitly share them using Android's Sharesheet."
      )

      PrivacySection(
        title = "2. Permissions Usage",
        content = "• MediaProjection: Used solely to capture your device screen during active recording sessions initiated by you.\n• Microphone (RECORD_AUDIO): Used only when microphone audio recording is enabled in settings.\n• Foreground Service: Ensures stable recording execution without interruption."
      )

      PrivacySection(
        title = "3. No Analytics or Cloud Uploads",
        content = "Screen Recorder Pro does not collect personal data, telemetry, or analytics, and does not upload recordings to any cloud servers."
      )

      PrivacySection(
        title = "4. Ads & Monetization",
        content = "Optional AdMob banner advertisements are displayed on non-recording screens using standard Google Mobile Ads SDK test IDs during development."
      )
    }
  }
}

@Composable
fun PrivacySection(title: String, content: String) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
    Text(text = content, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 20.sp)
  }
}
