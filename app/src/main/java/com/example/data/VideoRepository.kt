package com.example.data

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class VideoRepository(private val context: Context) {

  suspend fun getRecordings(): List<VideoModel> = withContext(Dispatchers.IO) {
    val list = mutableListOf<VideoModel>()
    val collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
    val projection = arrayOf(
      MediaStore.Video.Media._ID,
      MediaStore.Video.Media.TITLE,
      MediaStore.Video.Media.DISPLAY_NAME,
      MediaStore.Video.Media.DURATION,
      MediaStore.Video.Media.SIZE,
      MediaStore.Video.Media.DATE_ADDED,
      MediaStore.Video.Media.RELATIVE_PATH
    )
    val selection = "${MediaStore.Video.Media.RELATIVE_PATH} LIKE ?"
    val selectionArgs = arrayOf("%ScreenRecorder Pro%")

    val sortOrder = "${MediaStore.Video.Media.DATE_ADDED} DESC"

    try {
      context.contentResolver.query(
        collection,
        projection,
        selection,
        selectionArgs,
        sortOrder
      )?.use { cursor ->
        val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
        val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE)
        val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
        val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
        val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
        val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)

        while (cursor.moveToNext()) {
          val id = cursor.getLong(idCol)
          val title = cursor.getString(titleCol) ?: cursor.getString(nameCol) ?: "Recording"
          val duration = cursor.getLong(durationCol)
          val size = cursor.getLong(sizeCol)
          val date = cursor.getLong(dateCol) * 1000
          val uri = ContentUris.withAppendedId(collection, id)

          list.add(VideoModel(id, title, uri, duration, size, date))
        }
      }
    } catch (e: Exception) {
      e.printStackTrace()
    }
    // If none found with RELATIVE_PATH, fallback to all recent videos or empty
    if (list.isEmpty()) {
      try {
        context.contentResolver.query(
          collection,
          projection,
          null,
          null,
          sortOrder
        )?.use { cursor ->
          val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
          val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE)
          val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
          val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
          val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
          val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)

          var count = 0
          while (cursor.moveToNext() && count < 20) {
            val id = cursor.getLong(idCol)
            val title = cursor.getString(titleCol) ?: cursor.getString(nameCol) ?: "Recording"
            val duration = cursor.getLong(durationCol)
            val size = cursor.getLong(sizeCol)
            val date = cursor.getLong(dateCol) * 1000
            val uri = ContentUris.withAppendedId(collection, id)
            list.add(VideoModel(id, title, uri, duration, size, date))
            count++
          }
        }
      } catch (e: Exception) {
        e.printStackTrace()
      }
    }
    list
  }

  suspend fun deleteVideo(uri: android.net.Uri): Boolean = withContext(Dispatchers.IO) {
    try {
      context.contentResolver.delete(uri, null, null) > 0
    } catch (e: Exception) {
      e.printStackTrace()
      false
    }
  }
}
