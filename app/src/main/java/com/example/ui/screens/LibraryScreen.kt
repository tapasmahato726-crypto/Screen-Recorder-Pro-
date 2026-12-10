package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.example.data.VideoModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
  videos: List<VideoModel>,
  onBack: () -> Unit,
  onDelete: (VideoModel) -> Unit,
  onRefresh: () -> Unit
) {
  val context = LocalContext.current
  var videoToDelete by remember { mutableStateOf<VideoModel?>(null) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Video Library", fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(onClick = onRefresh) {
            Icon(Icons.Default.Refresh, contentDescription = "Refresh")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
      )
    }
  ) { padding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .background(MaterialTheme.colorScheme.background)
    ) {
      if (videos.isEmpty()) {
        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.Center,
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Icon(
            imageVector = Icons.Default.VideoLibrary,
            contentDescription = "Empty",
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(16.dp))
          Text(
            text = "No recordings found in Movies/ScreenRecorder Pro",
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          items(videos) { video ->
            VideoItemCard(
              video = video,
              onPlay = {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                  setDataAndType(video.uri, "video/mp4")
                  flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                }
                try {
                  context.startActivity(intent)
                } catch (e: Exception) {
                  e.printStackTrace()
                }
              },
              onShare = {
                val intent = Intent(Intent.ACTION_SEND).apply {
                  type = "video/mp4"
                  putExtra(Intent.EXTRA_STREAM, video.uri)
                  flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                }
                context.startActivity(Intent.createChooser(intent, "Share Recording"))
              },
              onDelete = { videoToDelete = video }
            )
          }
        }
      }

      // Delete Confirmation Dialog
      if (videoToDelete != null) {
        AlertDialog(
          onDismissRequest = { videoToDelete = null },
          title = { Text("Delete Recording") },
          text = { Text("Are you sure you want to delete '${videoToDelete?.title}'?") },
          confirmButton = {
            TextButton(
              onClick = {
                videoToDelete?.let { onDelete(it) }
                videoToDelete = null
              }
            ) {
              Text("Delete", color = Color.Red)
            }
          },
          dismissButton = {
            TextButton(onClick = { videoToDelete = null }) {
              Text("Cancel")
            }
          }
        )
      }
    }
  }
}

@Composable
fun VideoItemCard(
  video: VideoModel,
  onPlay: () -> Unit,
  onShare: () -> Unit,
  onDelete: () -> Unit
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(64.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
          .clickable(onClick = onPlay),
        contentAlignment = Alignment.Center
      ) {
        Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = MaterialTheme.colorScheme.primary)
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = video.title,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        val sizeMb = video.size / (1024 * 1024)
        Text(
          text = "${SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(video.dateAdded))} • ${sizeMb}MB",
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      IconButton(onClick = onShare) {
        Icon(Icons.Default.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.primary)
      }
      IconButton(onClick = onDelete) {
        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.8f))
      }
    }
  }
}
