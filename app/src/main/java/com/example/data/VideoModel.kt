package com.example.data

import android.net.Uri

data class VideoModel(
  val id: Long,
  val title: String,
  val uri: Uri,
  val duration: Long, // in ms
  val size: Long, // in bytes
  val dateAdded: Long
)
