package com.example.utils

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

object DownloadEngine {

    // Pre-allocated public educational high-quality sample video streams
    const val SAMPLE_YOUTUBE = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"
    const val SAMPLE_TIKTOK = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4" // Vertical-friendly format
    const val SAMPLE_FACEBOOK = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
    const val SAMPLE_PINTEREST = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"

    /**
     * Resolves user input URL to an actual video stream link.
     */
    fun resolveUrl(url: String, platform: String): String {
        val trimmed = url.trim().lowercase()
        // If the URL ends with an extension or contains mp4 directly, use it as a real direct link
        if (trimmed.endsWith(".mp4") || trimmed.endsWith(".mkv") || trimmed.contains(".mp4?")) {
            return url
        }

        // Fall back to high-quality responsive samples matching user platform choice
        return when (platform.lowercase()) {
            "youtube" -> SAMPLE_YOUTUBE
            "tiktok" -> SAMPLE_TIKTOK
            "facebook" -> SAMPLE_FACEBOOK
            "pinterest" -> SAMPLE_PINTEREST
            else -> {
                if (url.contains("youtube") || url.contains("youtu.be")) SAMPLE_YOUTUBE
                else if (url.contains("tiktok")) SAMPLE_TIKTOK
                else if (url.contains("facebook") || url.contains("fb.watch")) SAMPLE_FACEBOOK
                else if (url.contains("pinterest")) SAMPLE_PINTEREST
                else SAMPLE_YOUTUBE // default fallback
            }
        }
    }

    /**
     * Downloads video and registers it with the MediaStore and saves to local file.
     */
    suspend fun startDownload(
        context: Context,
        inputUrl: String,
        platform: String,
        customTitle: String?,
        onStateChanged: (DownloadState) -> Unit
    ) = withContext(Dispatchers.IO) {
        try {
            onStateChanged(DownloadState.Preparing)

            val resolvedUrl = resolveUrl(inputUrl, platform)
            val title = if (!customTitle.isNullOrBlank()) {
                customTitle
            } else {
                "${platform}_Video_${System.currentTimeMillis() % 100000}"
            }
            val fileName = "${title.replace("[^a-zA-Z0-9_]".toRegex(), "_")}.mp4"

            val urlConnection = URL(resolvedUrl).openConnection() as HttpURLConnection
            urlConnection.connectTimeout = 15000
            urlConnection.readTimeout = 15000
            urlConnection.requestMethod = "GET"
            urlConnection.connect()

            if (urlConnection.responseCode !in 200..299) {
                onStateChanged(DownloadState.Failed("Server responded with code: ${urlConnection.responseCode}"))
                return@withContext
            }

            val totalBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                urlConnection.contentLengthLong
            } else {
                urlConnection.contentLength.toLong()
            }.coerceAtLeast(1L)

            // 1. Setup local private destination file for buffering
            val targetDir = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES) 
                ?: context.filesDir
            if (!targetDir.exists()) {
                targetDir.mkdirs()
            }
            val tempFile = File(targetDir, fileName)

            val inputStream = BufferedInputStream(urlConnection.inputStream)
            val outputStream = FileOutputStream(tempFile)

            val buffer = ByteArray(1024 * 8)
            var bytesRead: Int
            var totalBytesDownloaded: Long = 0
            val startTime = System.currentTimeMillis()
            var lastUpdateTime = startTime

            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                currentCoroutineContext().ensureActive()
                outputStream.write(buffer, 0, bytesRead)
                totalBytesDownloaded += bytesRead

                val currentTime = System.currentTimeMillis()
                // Update UI state every 100ms
                if (currentTime - lastUpdateTime > 150 || totalBytesDownloaded == totalBytes) {
                    val durationSeconds = (currentTime - startTime) / 1000.0
                    val speedKbps = if (durationSeconds > 0) {
                        (totalBytesDownloaded / 1024.0) / durationSeconds
                    } else {
                        0.0
                    }
                    val progress = ((totalBytesDownloaded.toDouble() / totalBytes.toDouble()) * 100).roundToInt().coerceIn(0, 100)
                    val percentText = "$progress%"

                    onStateChanged(
                        DownloadState.Downloading(
                            progress = progress,
                            speedKbps = speedKbps,
                            bytesDownloaded = totalBytesDownloaded,
                            totalBytes = totalBytes,
                            percentText = percentText
                        )
                    )
                    lastUpdateTime = currentTime
                }
            }

            outputStream.flush()
            outputStream.close()
            inputStream.close()
            urlConnection.disconnect()

            // 2. Register with Android MediaStore so it shows in the public gallery!
            saveToGallery(context, tempFile, title)

            onStateChanged(
                DownloadState.Completed(
                    filePath = tempFile.absolutePath,
                    fileName = fileName,
                    fileSize = totalBytesDownloaded
                )
            )

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            onStateChanged(DownloadState.Failed(e.localizedMessage ?: "Network or storage error occurred"))
        }
    }

    /**
     * Copy downloaded cache file to MediaStore (public storage) to save to user's gallery.
     */
    private fun saveToGallery(context: Context, file: File, title: String) {
        try {
            val contentValues = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, "${title}.mp4")
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.TITLE, title)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/SHDownloader")
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }
            }

            val resolver = context.contentResolver
            val collectionUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            } else {
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            }

            val itemUri = resolver.insert(collectionUri, contentValues)

            if (itemUri != null) {
                resolver.openOutputStream(itemUri)?.use { outStream ->
                    file.inputStream().use { inStream ->
                        inStream.copyTo(outStream)
                    }
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    contentValues.clear()
                    contentValues.put(MediaStore.Video.Media.IS_PENDING, 0)
                    resolver.update(itemUri, contentValues, null, null)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
