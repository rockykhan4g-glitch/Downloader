package com.example.utils

sealed class DownloadState {
    object Idle : DownloadState()
    object Preparing : DownloadState()
    data class Downloading(
        val progress: Int,
        val speedKbps: Double,
        val bytesDownloaded: Long,
        val totalBytes: Long,
        val percentText: String
    ) : DownloadState()
    data class Completed(val filePath: String, val fileName: String, val fileSize: Long) : DownloadState()
    data class Failed(val errorMsg: String) : DownloadState()
}
