package ch.benlu.smsforwarderapp.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ch.benlu.smsforwarderapp.BuildConfig
import ch.benlu.smsforwarderapp.R
import ch.benlu.smsforwarderapp.ui.ThemePreview
import ch.benlu.smsforwarderapp.ui.theme.SMSForwarderAppTheme
import timber.log.Timber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    isBackgroundServiceEnabled: Boolean = false,
    isBatteryOptimizationIgnored: Boolean = false,
    isRcsNotificationForwardingEnabled: Boolean = false,
    isNotificationAccessGranted: Boolean = false,
    onBackgroundServiceToggle: (Boolean) -> Unit = {},
    onRequestBatteryOptimization: () -> Unit = {},
    onRcsNotificationForwardingToggle: (Boolean) -> Unit = {},
    onRequestNotificationAccess: () -> Unit = {},
    isAdPrivacyOptionsRequired: Boolean = false,
    onManageAdPrivacy: () -> Unit = {},
    onViewDisclaimer: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Background Service Section
        Text(
            text = stringResource(R.string.settings_background_service),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                // Toggle row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onBackgroundServiceToggle(!isBackgroundServiceEnabled) }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_background_service_toggle),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = stringResource(R.string.settings_background_service_description),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isBackgroundServiceEnabled,
                        onCheckedChange = onBackgroundServiceToggle
                    )
                }

                // Battery optimization row
                SettingsItem(
                    icon = if (isBatteryOptimizationIgnored) Icons.Default.BatteryChargingFull else Icons.Default.BatteryAlert,
                    title = stringResource(R.string.settings_battery_optimization),
                    subtitle = if (isBatteryOptimizationIgnored) {
                        stringResource(R.string.settings_battery_unrestricted)
                    } else {
                        stringResource(R.string.settings_battery_restricted)
                    },
                    onClick = {
                        Timber.d("Battery optimization clicked")
                        onRequestBatteryOptimization()
                    }
                )
            }
        }

        // Optional Messaging App Notifications (RCS) Section
        Text(
            text = stringResource(R.string.settings_rcs_section),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 16.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                // Toggle row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onRcsNotificationForwardingToggle(!isRcsNotificationForwardingEnabled) }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_rcs_toggle),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = stringResource(R.string.settings_rcs_toggle_description),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isRcsNotificationForwardingEnabled,
                        onCheckedChange = onRcsNotificationForwardingToggle
                    )
                }

                // Notification access row
                SettingsItem(
                    icon = Icons.Default.Notifications,
                    title = stringResource(R.string.settings_notification_access),
                    subtitle = if (isNotificationAccessGranted) {
                        stringResource(R.string.settings_notification_access_granted)
                    } else {
                        stringResource(R.string.settings_notification_access_not_granted)
                    },
                    onClick = {
                        Timber.d("Notification access clicked")
                        onRequestNotificationAccess()
                    }
                )
            }
        }

        Text(
            text = stringResource(R.string.settings_rcs_privacy_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Legal Section
        Text(
            text = stringResource(R.string.settings_terms_privacy),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 16.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                SettingsItem(
                    icon = Icons.Default.Policy,
                    title = stringResource(R.string.settings_view_disclaimer),
                    subtitle = "Terms of Use & Privacy Policy",
                    onClick = {
                        Timber.d("View disclaimer clicked")
                        onViewDisclaimer()
                    }
                )
                if (isAdPrivacyOptionsRequired) {
                    SettingsItem(
                        icon = Icons.Default.PrivacyTip,
                        title = stringResource(R.string.settings_ad_privacy),
                        subtitle = stringResource(R.string.settings_ad_privacy_subtitle),
                        onClick = {
                            Timber.d("Manage ad privacy clicked")
                            onManageAdPrivacy()
                        }
                    )
                }
            }
        }

        // App Information Section
        Text(
            text = stringResource(R.string.settings_about),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 16.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InfoRow(label = stringResource(R.string.settings_version), value = BuildConfig.VERSION_NAME)
                InfoRow(label = stringResource(R.string.settings_build), value = if (BuildConfig.DEBUG) "Debug" else "Release")
            }
        }
    }
}

@Composable
private fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

// ========== Previews ==========

@ThemePreview
@Composable
private fun SettingsScreenPreview() {
    SMSForwarderAppTheme {
        Surface {
            SettingsScreen(
                isBackgroundServiceEnabled = true,
                isBatteryOptimizationIgnored = true,
                isAdPrivacyOptionsRequired = true
            )
        }
    }
}

@ThemePreview
@Composable
private fun SettingsScreenOffPreview() {
    SMSForwarderAppTheme {
        Surface {
            SettingsScreen(
                isBackgroundServiceEnabled = false,
                isBatteryOptimizationIgnored = false
            )
        }
    }
}

@ThemePreview
@Composable
private fun SettingsItemPreview() {
    SMSForwarderAppTheme {
        Surface {
            Card {
                SettingsItem(
                    icon = Icons.Default.Policy,
                    title = "Terms of Use & Privacy Policy",
                    subtitle = "View disclaimer",
                    onClick = {}
                )
            }
        }
    }
}

@ThemePreview
@Composable
private fun InfoRowPreview() {
    SMSForwarderAppTheme {
        Surface {
            Card(modifier = Modifier.padding(16.dp)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InfoRow(label = "Version", value = "1.0.0")
                    InfoRow(label = "Build", value = "Debug")
                    InfoRow(label = "API Level", value = "34")
                }
            }
        }
    }
}
