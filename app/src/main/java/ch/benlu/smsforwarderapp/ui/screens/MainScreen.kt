package ch.benlu.smsforwarderapp.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ch.benlu.smsforwarderapp.R
import ch.benlu.smsforwarderapp.ads.AdConsentManager
import ch.benlu.smsforwarderapp.ads.BannerAd
import ch.benlu.smsforwarderapp.ui.screens.log.ForwardLogViewModel
import ch.benlu.smsforwarderapp.ui.screens.log.ForwardingLogScreen
import ch.benlu.smsforwarderapp.ui.screens.rules.RulesScreen
import ch.benlu.smsforwarderapp.ui.screens.rules.RulesViewModel
import ch.benlu.smsforwarderapp.ui.screens.settings.SettingsScreen
import ch.benlu.smsforwarderapp.ui.screens.settings.SettingsViewModel
import timber.log.Timber

enum class AppScreen {
    RULES,
    LOG,
    SETTINGS
}

@Composable
fun gradientBrush(
    isVertical: Boolean = true,
    colors: List<androidx.compose.ui.graphics.Color>
): Brush {
    val endOffset = if (isVertical) {
        Offset(0f, Float.POSITIVE_INFINITY)
    } else {
        Offset(Float.POSITIVE_INFINITY, 0f)
    }

    return Brush.linearGradient(
        colors = colors,
        start = Offset.Zero,
        end = endOffset
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel = hiltViewModel(),
    rulesViewModel: RulesViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel(),
    logViewModel: ForwardLogViewModel = hiltViewModel(),
    onStatusBarStyleChange: (useDarkIcons: Boolean) -> Unit = {}
) {
    var currentScreen by rememberSaveable { mutableStateOf(AppScreen.RULES) }

    // Collect state from ViewModel
    val uiState by viewModel.uiState.collectAsState()
    val hasAcceptedDisclaimer by viewModel.hasAcceptedDisclaimer.collectAsState()
    val logEntries by logViewModel.entries.collectAsState()

    // Settings state
    val isBackgroundServiceEnabled by settingsViewModel.isBackgroundServiceEnabled.collectAsState()
    val isBatteryOptimizationIgnored by settingsViewModel.isBatteryOptimizationIgnored.collectAsState()
    val isRcsNotificationForwardingEnabled by settingsViewModel.isRcsNotificationForwardingEnabled.collectAsState()
    val isNotificationAccessGranted by settingsViewModel.isNotificationAccessGranted.collectAsState()
    val isAdPrivacyOptionsRequired by AdConsentManager.privacyOptionsRequired.collectAsState()
    val context = LocalContext.current

    val reliabilityMessage = when {
        !isBatteryOptimizationIgnored && !isBackgroundServiceEnabled ->
            stringResource(R.string.reliability_banner_battery_and_service)
        !isBatteryOptimizationIgnored ->
            stringResource(R.string.reliability_banner_battery)
        !isBackgroundServiceEnabled ->
            stringResource(R.string.reliability_banner_service)
        else -> null
    }

    val openNotificationAccessSettings = {
        try {
            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        } catch (e: Exception) {
            Timber.e(e, "Unable to open Notification access settings")
        }
    }

    // Refresh battery optimization and notification access status when returning from system settings
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                settingsViewModel.refreshBatteryOptimizationStatus()
                settingsViewModel.refreshNotificationAccessStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Track whether disclaimer is visible to control status bar icon color
    val isDisclaimerVisible = !hasAcceptedDisclaimer || uiState.showDisclaimer

    // Dark icons for disclaimer (light surface header), light icons for main app (dark gradient header)
    LaunchedEffect(isDisclaimerVisible) {
        onStatusBarStyleChange(isDisclaimerVisible)
    }

    // Show disclaimer on first launch
    if (!hasAcceptedDisclaimer) {
        DisclaimerScreen(
            modifier = Modifier.fillMaxSize(),
            isFirstLaunch = true,
            onAccept = {
                viewModel.acceptDisclaimer()
            },
            onDecline = {
                // User declined - could close the app, but for now just keep showing
                // In a real app, you might want to System.exit(0) or finish the activity
            }
        )
        return // Don't render the rest of the UI until disclaimer is accepted
    }

    // Handle back button press on secondary screens
    BackHandler(enabled = currentScreen != AppScreen.RULES) {
        currentScreen = AppScreen.RULES
    }

    // Show snackbar when message is available
    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.snackbarShown()
        }
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier.background(
                    brush = gradientBrush(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                )
            ) {
                TopAppBar(
                    title = {
                        Text(
                            when (currentScreen) {
                                AppScreen.RULES -> stringResource(R.string.title_sms_forwarder)
                                AppScreen.LOG -> stringResource(R.string.title_forwarding_log)
                                AppScreen.SETTINGS -> stringResource(R.string.title_settings)
                            }
                        )
                    },
                    navigationIcon = {
                        if (currentScreen != AppScreen.RULES) {
                            IconButton(onClick = { currentScreen = AppScreen.RULES }) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back)
                                )
                            }
                        }
                    },
                    actions = {
                        if (currentScreen == AppScreen.RULES) {
                            IconButton(onClick = { currentScreen = AppScreen.LOG }) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = stringResource(R.string.cd_history)
                                )
                            }
                            IconButton(onClick = { currentScreen = AppScreen.SETTINGS }) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = stringResource(R.string.cd_settings)
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        },
        bottomBar = {
            // Banner ads only on content screens. Settings, rule editing, dialogs, and
            // the forwarding path never show ads.
            if (currentScreen == AppScreen.RULES || currentScreen == AppScreen.LOG) {
                BannerAd()
            }
        },
        floatingActionButton = {
            if (currentScreen == AppScreen.RULES) {
                FloatingActionButton(
                    onClick = {
                        rulesViewModel.showAddRuleDialog()
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_add_rule))
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        when (currentScreen) {
            AppScreen.RULES -> RulesScreen(
                modifier = Modifier.padding(paddingValues),
                viewModel = rulesViewModel,
                reliabilityMessage = reliabilityMessage,
                onOpenReliabilitySettings = { currentScreen = AppScreen.SETTINGS }
            )
            AppScreen.LOG -> ForwardingLogScreen(
                modifier = Modifier.padding(paddingValues),
                entries = logEntries,
                onClearLogs = { logViewModel.clearLogs() }
            )
            AppScreen.SETTINGS -> SettingsScreen(
                modifier = Modifier.padding(paddingValues),
                isBackgroundServiceEnabled = isBackgroundServiceEnabled,
                isBatteryOptimizationIgnored = isBatteryOptimizationIgnored,
                isRcsNotificationForwardingEnabled = isRcsNotificationForwardingEnabled,
                isNotificationAccessGranted = isNotificationAccessGranted,
                onBackgroundServiceToggle = { enabled ->
                    settingsViewModel.setBackgroundServiceEnabled(enabled)
                },
                onRequestBatteryOptimization = {
                    val intent = Intent(
                        Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                        Uri.parse("package:${context.packageName}")
                    )
                    context.startActivity(intent)
                },
                onRcsNotificationForwardingToggle = { enabled ->
                    if (!settingsViewModel.setRcsNotificationForwardingEnabled(enabled)) {
                        openNotificationAccessSettings()
                    }
                },
                onRequestNotificationAccess = {
                    openNotificationAccessSettings()
                },
                isAdPrivacyOptionsRequired = isAdPrivacyOptionsRequired,
                onManageAdPrivacy = {
                    val activity = context.findActivity()
                    if (activity != null) {
                        AdConsentManager.showPrivacyOptionsForm(activity)
                    } else {
                        Timber.w("Unable to open ad privacy options: no Activity in context")
                    }
                },
                onViewDisclaimer = {
                    viewModel.showDisclaimerFromSettings()
                }
            )
        }
    }

    // Disclaimer Dialog (when viewing from Settings)
    if (uiState.showDisclaimer) {
        DisclaimerScreen(
            modifier = Modifier.fillMaxSize(),
            isFirstLaunch = false,
            onAccept = {
                viewModel.hideDisclaimer()
            }
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
