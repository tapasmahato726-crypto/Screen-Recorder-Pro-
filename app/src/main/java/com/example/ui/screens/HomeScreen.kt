package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VideoModel
import com.example.service.ScreenRecorderService
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  isRecording: Boolean,
  elapsedTime: Long,
  resolution: String,
  fps: Int,
  audioSource: String,
  countdown: Int,
  recentVideos: List<VideoModel>,
  onStartRecordClicked: () -> Unit,
  onStopRecordClicked: () -> Unit,
  onNavigateToLibrary: () -> Unit,
  onNavigateToSettings: () -> Unit,
  onNavigateToPrivacy: () -> Unit,
  onVideoClick: (VideoModel) -> Unit
) {
  val context = LocalContext.current
  val scrollState = rememberScrollState()

  // Pulse animation for recording button
  val infiniteTransition = rememberInfiniteTransition(label = "pulse")
  val scale by infiniteTransition.animateFloat(
    initialValue = 1f,
    targetValue = if (isRecording) 1.12f else 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(800, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "scale"
  )

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text("Screen Recorder Pro", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text("By Shambhu Nath Mahato", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        },
        actions = {
          IconButton(onClick = onNavigateToSettings) {
            Icon(Icons.Default.Settings, contentDescription = "Settings")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
      )
    },
    bottomBar = {
      NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        NavigationBarItem(
          icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
          label = { Text("Home") },
          selected = true,
          onClick = {}
        )
        NavigationBarItem(
          icon = { Icon(Icons.Default.VideoLibrary, contentDescription = "Videos") },
          label = { Text("Videos") },
          selected = false,
          onClick = onNavigateToLibrary
        )
        NavigationBarItem(
          icon = { Icon(Icons.Default.Security, contentDescription = "Privacy") },
          label = { Text("Privacy") },
          selected = false,
          onClick = onNavigateToPrivacy
        )
      }
    }
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .background(MaterialTheme.colorScheme.background)
        .verticalScroll(scrollState)
        .padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Status Card
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(12.dp)
              .clip(CircleShape)
              .background(if (isRecording) Color.Red else Color.Green)
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (isRecording) "Recording in Progress" else "Ready to Record",
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            if (isRecording) {
              Text(
                text = formatElapsedTime(elapsedTime),
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
              )
            } else {
              Text(
                text = "Tap button below to start",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(32.dp))

      // Prominent Circular Record Button
      Box(
        modifier = Modifier
          .size(140.dp)
          .scale(scale)
          .clip(CircleShape)
          .background(
            Brush.linearGradient(
              colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
            )
          )
          .clickable {
            if (isRecording) {
              onStopRecordClicked()
            } else {
              onStartRecordClicked()
            }
          },
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(
            imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.FiberSmartRecord,
            contentDescription = "Record Button",
            tint = Color.White,
            modifier = Modifier.size(56.dp)
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = if (isRecording) "STOP" else "RECORD",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
          )
        }
      }

      Spacer(modifier = Modifier.height(32.dp))

      // Quick Config Info Cards
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        ConfigInfoCard(title = "Resolution", value = resolution, modifier = Modifier.weight(1f))
        ConfigInfoCard(title = "Frame Rate", value = "$fps FPS", modifier = Modifier.weight(1f))
        ConfigInfoCard(title = "Audio", value = audioSource, modifier = Modifier.weight(1f))
      }

      Spacer(modifier = Modifier.height(24.dp))

      // Recent Recordings Section
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Recent Recordings",
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
          color = MaterialTheme.colorScheme.onBackground
        )
        TextButton(onClick = onNavigateToLibrary) {
          Text("View All")
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      if (recentVideos.isEmpty()) {
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "No recordings yet. Tap Record to start!",
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      } else {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          items(recentVideos.take(5)) { video ->
            RecentVideoCard(video = video, onClick = { onVideoClick(video) })
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      // AdMob Banner Placeholder
      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = "AdMob Banner (Test Ad)",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(4.dp))
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "Sponsored Ad Placeholder",
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.SemiBold
            )
          }
        }
      }
    }
  }
}

@Composable
fun ConfigInfoCard(title: String, value: String, modifier: Modifier = Modifier) {
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(text = title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Spacer(modifier = Modifier.height(4.dp))
      Text(text = value, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
    }
  }
}

@Composable
fun RecentVideoCard(video: VideoModel, onClick: () -> Unit) {
  Card(
    modifier = Modifier
      .width(160.dp)
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(90.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = MaterialTheme.colorScheme.primary)
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = video.title,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        maxLines = 1,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(video.dateAdded)),
        fontSize = 11.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

fun formatElapsedTime(ms: Long): String {
  val totalSecs = ms / 1000
  val minutes = totalSecs / 60
  val seconds = totalSecs % 60
  return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
}
