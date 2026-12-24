package ch.benlu.smsforwarderapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import ch.benlu.smsforwarderapp.ads.AdConsentManager
import ch.benlu.smsforwarderapp.ui.screens.MainScreen
import ch.benlu.smsforwarderapp.ui.theme.SMSForwarderAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Gather Google UMP consent (shows a form where required) before any ad request.
        if (savedInstanceState == null) {
            AdConsentManager.refreshConsent(this)
        }

        setContent {
            SMSForwarderAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(
                        onStatusBarStyleChange = { useDarkIcons ->
                            enableEdgeToEdge(
                                statusBarStyle = if (useDarkIcons) {
                                    SystemBarStyle.light(
                                        scrim = android.graphics.Color.TRANSPARENT,
                                        darkScrim = android.graphics.Color.TRANSPARENT
                                    )
                                } else {
                                    SystemBarStyle.dark(
                                        scrim = android.graphics.Color.TRANSPARENT
                                    )
                                }
                            )
                        }
                    )
                }
            }
        }
    }
}