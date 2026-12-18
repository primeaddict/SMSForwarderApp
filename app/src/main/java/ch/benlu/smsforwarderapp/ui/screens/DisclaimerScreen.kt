package ch.benlu.smsforwarderapp.ui.screens

import android.annotation.SuppressLint
import android.content.res.Configuration
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import ch.benlu.smsforwarderapp.R
import ch.benlu.smsforwarderapp.ui.ThemePreview
import ch.benlu.smsforwarderapp.ui.theme.SMSForwarderAppTheme
import timber.log.Timber

/**
 * Screen that displays the disclaimer/terms using WebView
 * Can be shown as a first-launch screen or from settings
 */
@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("LocalContextConfigurationRead")
@Composable
fun DisclaimerScreen(
    modifier: Modifier = Modifier,
    isFirstLaunch: Boolean,
    onAccept: () -> Unit,
    onDecline: (() -> Unit)? = null
) {
    // Prevent back navigation on first launch until user makes a choice
    if (isFirstLaunch) {
        BackHandler(enabled = true) {
            // Do nothing - user must explicitly accept or decline
            Timber.d("Back button pressed on disclaimer, ignoring (first launch)")
        }
    }

    val context = LocalContext.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.disclaimer_title)) }
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .navigationBarsPadding(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isFirstLaunch) {
                        if (onDecline != null) {
                            OutlinedButton(
                                onClick = onDecline,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(stringResource(R.string.decline))
                            }
                        }
                        Button(
                            onClick = onAccept,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.accept_and_continue))
                        }
                    } else {
                        Button(
                            onClick = onAccept,
                            modifier = Modifier.fillMaxWidth(0.5f)
                        ) {
                            Text(stringResource(R.string.close))
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        // WebView to display the HTML disclaimer
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.apply {
                        javaScriptEnabled = false // Security: no JS needed for static HTML
                        loadWithOverviewMode = true
                        useWideViewPort = true
                        setSupportZoom(true)
                        builtInZoomControls = true
                        displayZoomControls = false
                    }

                    // Enable dark mode support if available
                    if (WebViewFeature.isFeatureSupported(WebViewFeature.FORCE_DARK)) {
                        val nightMode = ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                        if (nightMode == Configuration.UI_MODE_NIGHT_YES) {
                            @Suppress("DEPRECATION")
                            WebSettingsCompat.setForceDark(settings, WebSettingsCompat.FORCE_DARK_ON)
                        }
                    }

                    // For Android 13+ (API 33+), use the newer algorithm-based dark mode
                    if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
                        try {
                            WebSettingsCompat.setAlgorithmicDarkeningAllowed(settings, true)
                        } catch (e: Exception) {
                            Timber.w(e, "Failed to enable algorithmic darkening")
                        }
                    }

                    loadUrl("file:///android_asset/disclaimer.html")
                }
            },
            update = { webView ->
                // Update dark mode when theme changes
                if (WebViewFeature.isFeatureSupported(WebViewFeature.FORCE_DARK)) {
                    val nightMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                    @Suppress("DEPRECATION")
                    if (nightMode == Configuration.UI_MODE_NIGHT_YES) {
                        WebSettingsCompat.setForceDark(webView.settings, WebSettingsCompat.FORCE_DARK_ON)
                    } else {
                        WebSettingsCompat.setForceDark(webView.settings, WebSettingsCompat.FORCE_DARK_OFF)
                    }
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        )
    }
}

// ========== Previews ==========

@ThemePreview
@Composable
private fun DisclaimerScreenFirstLaunchPreview() {
    SMSForwarderAppTheme {
        DisclaimerScreen(
            isFirstLaunch = true,
            onAccept = {},
            onDecline = {}
        )
    }
}

@ThemePreview
@Composable
private fun DisclaimerScreenFromSettingsPreview() {
    SMSForwarderAppTheme {
        DisclaimerScreen(
            isFirstLaunch = false,
            onAccept = {}
        )
    }
}