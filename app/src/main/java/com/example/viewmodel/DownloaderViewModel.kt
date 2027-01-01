package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DownloadItem
import com.example.data.DownloadRepository
import com.example.utils.DownloadEngine
import com.example.utils.DownloadState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class DownloaderViewModel(private val repository: DownloadRepository) : ViewModel() {

    private val _downloadState = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val downloadState: StateFlow<DownloadState> = _downloadState.asStateFlow()

    private val _isDownloading = MutableStateFlow(false)
    val isDownloading: StateFlow<Boolean> = _isDownloading.asStateFlow()

    // Map platforms to their current URL input
    private val _urlInputs = MutableStateFlow<Map<String, String>>(emptyMap())
    val urlInputs: StateFlow<Map<String, String>> = _urlInputs.asStateFlow()

    // App Navigation & Selected Section
    private val _currentPlatform = MutableStateFlow("Home") // "Home", "YouTube", "TikTok", "Facebook", "Pinterest", "History"
    val currentPlatform: StateFlow<String> = _currentPlatform.asStateFlow()

    val historyList: StateFlow<List<DownloadItem>> = repository.allDownloads
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var activeDownloadJob: Job? = null

    fun setPlatform(platform: String) {
        _currentPlatform.value = platform
    }

    fun updateUrlInput(platform: String, url: String) {
        val current = _urlInputs.value.toMutableMap()
        current[platform] = url
        _urlInputs.value = current
    }

    fun getUrlInput(platform: String): String {
        return _urlInputs.value[platform] ?: ""
    }

    fun startDownload(context: Context, url: String, platform: String, customTitle: String? = null) {
        if (url.isBlank()) {
            _downloadState.value = DownloadState.Failed("Please enter or paste a valid video URL.")
            return
        }

        activeDownloadJob?.cancel()
        _isDownloading.value = true

        activeDownloadJob = viewModelScope.launch {
            DownloadEngine.startDownload(context, url, platform, customTitle) { state ->
                _downloadState.value = state
                when (state) {
                    is DownloadState.Completed -> {
                        _isDownloading.value = false
                        // Add to local database history
                        viewModelScope.launch {
                            val info = DownloadItem(
                                title = customTitle?.ifBlank { null } ?: "${platform}_Video_${System.currentTimeMillis() % 10000}",
                                url = url,
                                filePath = state.filePath,
                                platform = platform,
                                fileSize = state.fileSize,
                                duration = getRandomDuration()
                            )
                            repository.insertDownload(info)
                        }
                    }
                    is DownloadState.Failed -> {
                        _isDownloading.value = false
                    }
                    else -> {}
                }
            }
        }
    }

    fun cancelActiveDownload() {
        activeDownloadJob?.cancel()
        _downloadState.value = DownloadState.Idle
        _isDownloading.value = false
    }

    fun deleteHistoryItem(item: DownloadItem) {
        viewModelScope.launch {
            repository.deleteDownload(item)
        }
    }

    private fun getRandomDuration(): String {
        val minutes = (0..5).random()
        val seconds = (10..59).random()
        return "$minutes:${String.format("%02d", seconds)}"
    }
}

class DownloaderViewModelFactory(private val repository: DownloadRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DownloaderViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DownloaderViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
