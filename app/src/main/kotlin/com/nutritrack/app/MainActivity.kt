package com.nutritrack.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.nutritrack.app.ui.theme.NutriTrackTheme

class MainActivity : ComponentActivity() {

    private val pendingShortcutAction = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        handleShortcutIntent(intent)
        enableEdgeToEdge()
        setContent {
            NutriTrackTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainNavigation(
                        initialAction = pendingShortcutAction.value,
                        onActionConsumed = { pendingShortcutAction.value = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShortcutIntent(intent)
    }

    private fun handleShortcutIntent(intent: Intent?) {
        val data = intent?.data
        if (intent?.action == Intent.ACTION_VIEW &&
            data?.scheme.equals("nutritrack", ignoreCase = true) &&
            data?.host.equals("receipt-scanner", ignoreCase = true)
        ) {
            pendingShortcutAction.value = ACTION_SCAN_RECEIPT
            return
        }
        when (intent?.action) {
            ACTION_SCAN_BARCODE, ACTION_ADD_WATER, ACTION_QUICK_LOG, ACTION_SCAN_RECEIPT -> {
                pendingShortcutAction.value = intent.action
            }
        }
    }

    companion object {
        const val ACTION_SCAN_BARCODE = "com.nutritrack.app.ACTION_SCAN_BARCODE"
        const val ACTION_ADD_WATER = "com.nutritrack.app.ACTION_ADD_WATER"
        const val ACTION_QUICK_LOG = "com.nutritrack.app.ACTION_QUICK_LOG"
        const val ACTION_SCAN_RECEIPT = "com.nutritrack.app.ACTION_SCAN_RECEIPT"
    }
}
