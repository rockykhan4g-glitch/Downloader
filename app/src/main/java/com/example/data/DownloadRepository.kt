package com.example.data

import kotlinx.coroutines.flow.Flow
import java.io.File

class DownloadRepository(private val downloadDao: DownloadDao) {
    val allDownloads: Flow<List<DownloadItem>> = downloadDao.getAllDownloads()

    suspend fun insertDownload(item: DownloadItem): Long {
        return downloadDao.insertDownload(item)
    }

    suspend fun deleteDownload(item: DownloadItem) {
        // Delete local file from storage if present
        try {
            val file = File(item.filePath)
            if (file.exists()) {
                file.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        downloadDao.deleteDownload(item)
    }

    suspend fun deleteDownloadById(id: Int) {
        downloadDao.deleteDownloadById(id)
    }
}
