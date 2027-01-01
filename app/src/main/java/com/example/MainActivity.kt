package com.example

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.DownloadRepository
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlatformDownloadScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.theme.LightingMode
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.DownloaderViewModel
import com.example.viewmodel.DownloaderViewModelFactory

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: DownloaderViewModel

    private val permissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> }

    sealed class Screen {
        data object Home : Screen()
        data class PlatformChannel(val name: String) : Screen()
        data object History : Screen()
        data class Player(val filePath: String, val videoTitle: String) : Screen()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )

        val database = AppDatabase.getDatabase(this)
        val repository = DownloadRepository(database.downloadDao())
        val factory = DownloaderViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[DownloaderViewModel::class.java]

        requestNeededPermissions()

        setContent {
            val context = LocalContext.current
            val prefs = remember {
                context.getSharedPreferences("sh_downloader_prefs", Context.MODE_PRIVATE)
            }
            var lightingMode by remember {
                val saved = prefs.getString("lighting_mode", LightingMode.NEON_AURORA.name)
                val initial = LightingMode.entries.firstOrNull { it.name == saved }
                    ?: LightingMode.NEON_AURORA
                mutableStateOf(initial)
            }

            MyApplicationTheme(lightingMode = lightingMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Transparent
                ) {
                    MainScreenContent(
                        viewModel = viewModel,
                        lightingMode = lightingMode,
                        onSelectLightingMode = { newMode ->
                            lightingMode = newMode
                            prefs.edit().putString("lighting_mode", newMode.name).apply()
                        }
                    )
                }
            }
        }
    }

    private fun requestNeededPermissions() {
        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }
        if (permissions.isNotEmpty()) {
            permissionsLauncher.launch(permissions.toTypedArray())
        }
    }
}

private fun screenDepth(screen: MainActivity.Screen): Int = when (screen) {
    is MainActivity.Screen.Home -> 0
    is MainActivity.Screen.PlatformChannel -> 1
    is MainActivity.Screen.History -> 1
    is MainActivity.Screen.Player -> 2
}

@Composable
fun MainScreenContent(
    viewModel: DownloaderViewModel,
    lightingMode: LightingMode,
    onSelectLightingMode: (LightingMode) -> Unit
) {
    var currentScreen by remember { mutableStateOf<MainActivity.Screen>(MainActivity.Screen.Home) }
    var previousScreen by remember { mutableStateOf<MainActivity.Screen>(MainActivity.Screen.Home) }

    fun navigateTo(screen: MainActivity.Screen) {
        if (screen != currentScreen) {
            previousScreen = currentScreen
            currentScreen = screen
        }
    }

    fun navigateBack() {
        when (currentScreen) {
            is MainActivity.Screen.Home -> Unit
            is MainActivity.Screen.PlatformChannel -> navigateTo(MainActivity.Screen.Home)
            is MainActivity.Screen.History -> navigateTo(MainActivity.Screen.Home)
            is MainActivity.Screen.Player -> {
                val target = if (previousScreen is MainActivity.Screen.Player) {
                    MainActivity.Screen.History
                } else {
                    previousScreen
                }
                currentScreen = target
                previousScreen = MainActivity.Screen.Home
            }
        }
    }

    BackHandler(enabled = currentScreen !is MainActivity.Screen.Home) {
        navigateBack()
    }

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            val isForward = screenDepth(targetState) >= screenDepth(initialState)
            if (isForward) {
                (slideInHorizontally(tween(320, easing = FastOutSlowInEasing)) { it / 3 } +
                    fadeIn(tween(260)) +
                    scaleIn(tween(320), initialScale = 0.96f)) togetherWith
                    (slideOutHorizontally(tween(280, easing = FastOutSlowInEasing)) { -it / 4 } +
                        fadeOut(tween(200)))
            } else {
                (slideInHorizontally(tween(320, easing = FastOutSlowInEasing)) { -it / 4 } +
                    fadeIn(tween(260))) togetherWith
                    (slideOutHorizontally(tween(280, easing = FastOutSlowInEasing)) { it / 3 } +
                        fadeOut(tween(200)))
            }
        },
        label = "screen_transition"
    ) { screen ->
        when (screen) {
            is MainActivity.Screen.Home -> {
                HomeScreen(
                    viewModel = viewModel,
                    lightingMode = lightingMode,
                    onSelectLightingMode = onSelectLightingMode,
                    onNavigateToPlatform = { platformName ->
                        navigateTo(MainActivity.Screen.PlatformChannel(platformName))
                    },
                    onNavigateToHistory = {
                        navigateTo(MainActivity.Screen.History)
                    }
                )
            }
            is MainActivity.Screen.PlatformChannel -> {
                PlatformDownloadScreen(
                    platformName = screen.name,
                    viewModel = viewModel,
                    onBack = { navigateTo(MainActivity.Screen.Home) },
                    onPlayVideo = { path, name ->
                        navigateTo(MainActivity.Screen.Player(path, name))
                    }
                )
            }
            is MainActivity.Screen.History -> {
                HistoryScreen(
                    viewModel = viewModel,
                    onBack = { navigateTo(MainActivity.Screen.Home) },
                    onPlayVideo = { path, title ->
                        navigateTo(MainActivity.Screen.Player(path, title))
                    }
                )
            }
            is MainActivity.Screen.Player -> {
                VideoPlayerScreen(
                    filePath = screen.filePath,
                    title = screen.videoTitle,
                    onBack = { navigateBack() }
                )
            }
        }
    }
}
