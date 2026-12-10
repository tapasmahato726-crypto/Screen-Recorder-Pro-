package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  resolution: String,
  fps: Int,
  audioSource: String,
  countdown: Int,
  darkMode: Boolean,
  haptic: Boolean,
  onResolutionChanged: (String) -> Unit,
  onFpsChanged: (Int) -> Unit,
  onAudioSourceChanged: (String) -> Unit,
  onCountdownChanged: (Int) -> Unit,
  onDarkModeChanged: (Boolean) -> Unit,
  onHapticChanged: (Boolean) -> Unit,
  onBack: () -> Unit,
  onNavigateToPrivacy: () -> Unit
) {
  val scrollState = rememberScrollState()

  var showResDialog by remember { mutableStateOf(false) }
  var showFpsDialog by remember { mutableStateOf(false) }
  var showAudioDialog by remember { mutableStateOf(false) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Settings", fontWeight = FontWeight.Bold) },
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
        text = "Recording Preferences",
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        fontSize = 14.sp
      )

      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
      ) {
        Column {
          SettingsItem(
            title = "Resolution",
            subtitle = resolution,
            icon = Icons.Default.HighQuality,
            onClick = { showResDialog = true }
          )
          Divider(color = MaterialTheme.colorScheme.background)
          SettingsItem(
            title = "Frame Rate (FPS)",
            subtitle = "$fps FPS",
            icon = Icons.Default.Speed,
            onClick = { showFpsDialog = true }
          )
          Divider(color = MaterialTheme.colorScheme.background)
          SettingsItem(
            title = "Audio Source",
            subtitle = audioSource,
            icon = Icons.Default.Mic,
            onClick = { showAudioDialog = true }
          )
        }
      }

      Text(
        text = "App Preferences",
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        fontSize = 14.sp
      )

      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
      ) {
        Column {
          SettingsSwitchItem(
            title = "Dark Theme",
            subtitle = "Use dark color palette",
            icon = Icons.Default.DarkMode,
            checked = darkMode,
            onCheckedChange = onDarkModeChanged
          )
          Divider(color = MaterialTheme.colorScheme.background)
          SettingsSwitchItem(
            title = "Haptic Feedback",
            subtitle = "Vibrate on button taps",
            icon = Icons.Default.Vibration,
            checked = haptic,
            onCheckedChange = onHapticChanged
          )
        }
      }

      Text(
        text = "About & Legal",
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        fontSize = 14.sp
      )

      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
      ) {
        Column {
          SettingsItem(
            title = "Privacy Policy",
            subtitle = "Read our data & privacy terms",
            icon = Icons.Default.Security,
            onClick = onNavigateToPrivacy
          )
          Divider(color = MaterialTheme.colorScheme.background)
          SettingsItem(
            title = "Developer",
            subtitle = "Shambhu Nath Mahato",
            icon = Icons.Default.Person,
            onClick = {}
          )
          Divider(color = MaterialTheme.colorScheme.background)
          SettingsItem(
            title = "App Version",
            subtitle = "1.0 (Production)",
            icon = Icons.Default.Info,
            onClick = {}
          )
        }
      }
    }

    // Resolution Dialog
    if (showResDialog) {
      AlertDialog(
        onDismissRequest = { showResDialog = false },
        title = { Text("Select Resolution") },
        text = {
          Column {
            listOf("1080p", "720p", "480p").forEach { res ->
              TextButton(
                onClick = {
                  onResolutionChanged(res)
                  showResDialog = false
                },
                modifier = Modifier.fillMaxWidth()
              ) {
                Text(res, fontSize = 16.sp)
              }
            }
          }
        },
        confirmButton = {
          TextButton(onClick = { showResDialog = false }) { Text("Cancel") }
        }
      )
    }

    // FPS Dialog
    if (showFpsDialog) {
      AlertDialog(
        onDismissRequest = { showFpsDialog = false },
        title = { Text("Select Frame Rate") },
        text = {
          Column {
            listOf(30, 60).forEach { f ->
              TextButton(
                onClick = {
                  onFpsChanged(f)
                  showFpsDialog = false
                },
                modifier = Modifier.fillMaxWidth()
              ) {
                Text("$f FPS", fontSize = 16.sp)
              }
            }
          }
        },
        confirmButton = {
          TextButton(onClick = { showFpsDialog = false }) { Text("Cancel") }
        }
      )
    }

    // Audio Dialog
    if (showAudioDialog) {
      AlertDialog(
        onDismissRequest = { showAudioDialog = false },
        title = { Text("Select Audio Source") },
        text = {
          Column {
            listOf("Mic", "Mute").forEach { src ->
              TextButton(
                onClick = {
                  onAudioSourceChanged(src)
                  showAudioDialog = false
                },
                modifier = Modifier.fillMaxWidth()
              ) {
                Text(src, fontSize = 16.sp)
              }
            }
          }
        },
        confirmButton = {
          TextButton(onClick = { showAudioDialog = false }) { Text("Cancel") }
        }
      )
    }
  }
}

@Composable
fun SettingsItem(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
  Surface(
    onClick = onClick,
    color = MaterialTheme.colorScheme.surfaceVariant
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(imageVector = icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
      Spacer(modifier = Modifier.width(16.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(text = title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
        Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Icon(Icons.Default.ChevronRight, contentDescription = "Open", tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
fun SettingsSwitchItem(
  title: String,
  subtitle: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(16.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(imageVector = icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
    Spacer(modifier = Modifier.width(16.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(text = title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
      Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}
