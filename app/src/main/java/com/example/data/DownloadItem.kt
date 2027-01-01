package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "download_history")
data class DownloadItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val url: String,
    val filePath: String,
    val platform: String, // "YouTube", "TikTok", "Facebook", "Pinterest"
    val timestamp: Long = System.currentTimeMillis(),
    val fileSize: Long, // in bytes
    val duration: String = "0:30"
)
