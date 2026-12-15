package com.nava.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nava.app.ui.NavaRoot
import com.nava.app.ui.NavaViewModel
import com.nava.app.ui.NavaViewModelFactory
import com.nava.app.ui.theme.NavaTheme

class MainActivity : ComponentActivity() {
    private val notifPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.setBackgroundDrawable(null)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        val app = application as NavaApp
        setContent {
            val vm: NavaViewModel = viewModel(factory = NavaViewModelFactory(app.container))
            val settings by vm.settings.collectAsState()

            DisposableEffect(settings.darkMode) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !settings.darkMode
                controller.isAppearanceLightNavigationBars = !settings.darkMode
                onDispose { }
            }

            NavaTheme(accentKey = settings.accentKey, darkTheme = settings.darkMode) {
                NavaRoot(vm = vm)
            }
        }
    }
}
