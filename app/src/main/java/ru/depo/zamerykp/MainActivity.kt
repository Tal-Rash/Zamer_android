package ru.depo.zamerykp

import android.Manifest
import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.SideEffect
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.shape.RoundedCornerShape
import ru.depo.zamerykp.ui.AppRoot
import ru.depo.zamerykp.ui.AppViewModel
import ru.depo.zamerykp.ui.AppViewModelFactory
import ru.depo.zamerykp.ui.LaunchSplashOverlay

class MainActivity : ComponentActivity() {
    private var audioManager: AudioManager? = null
    private var previousMusicVolume: Int? = null

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val container = (application as ZameryKpApp).container
        requestRuntimePermissions()
        setContent {
            val viewModel = androidx.lifecycle.viewmodel.compose.viewModel<AppViewModel>(
                factory = AppViewModelFactory(container)
            )
            val settings by viewModel.settings.collectAsState()
            SideEffect {
                if (settings.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }
            // Синяя цветовая схема на базе AppAccentBlue (#276EF1) вместо стандартной фиолетовой Material 3
            val appColorScheme = lightColorScheme(
                primary = Color(0xFF276EF1),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFDCE7FF),
                onPrimaryContainer = Color(0xFF0A2A66),
                secondary = Color(0xFF3F5F90),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFE3ECFA),
                onSecondaryContainer = Color(0xFF102A4C),
                tertiary = Color(0xFF1E88E5),
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFD7ECFF),
                onTertiaryContainer = Color(0xFF0A2E4D),
                surfaceTint = Color(0xFF276EF1)
            )
            MaterialTheme(
                colorScheme = appColorScheme,
                shapes = Shapes(
                    extraSmall = RoundedCornerShape(8.dp),
                    small = RoundedCornerShape(8.dp),
                    medium = RoundedCornerShape(8.dp),
                    large = RoundedCornerShape(8.dp),
                    extraLarge = RoundedCornerShape(8.dp)
                )
            ) {
                Surface {
                    // Показываем анимированную заставку только один раз при запуске (rememberSaveable переживает поворот экрана)
                    var showLaunchSplash by rememberSaveable { mutableStateOf(true) }
                    Box(modifier = Modifier.fillMaxSize()) {
                        AppRoot(viewModel = viewModel)
                        if (showLaunchSplash) {
                            LaunchSplashOverlay(
                                onFinished = { showLaunchSplash = false }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        maximizeMusicVolume()
    }

    override fun onStop() {
        restoreMusicVolume()
        super.onStop()
    }

    private fun requestRuntimePermissions() {
        val permissions = buildList {
            add(Manifest.permission.RECORD_AUDIO)
            if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
        }.toTypedArray()
        permissionLauncher.launch(permissions)
    }

    private fun maximizeMusicVolume() {
        val manager = audioManager ?: return
        if (previousMusicVolume == null) {
            previousMusicVolume = manager.getStreamVolume(AudioManager.STREAM_MUSIC)
        }
        manager.setStreamVolume(
            AudioManager.STREAM_MUSIC,
            manager.getStreamMaxVolume(AudioManager.STREAM_MUSIC),
            0
        )
    }

    private fun restoreMusicVolume() {
        val manager = audioManager ?: return
        val previous = previousMusicVolume ?: return
        manager.setStreamVolume(AudioManager.STREAM_MUSIC, previous, 0)
        previousMusicVolume = null
    }
}
