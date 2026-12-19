package ch.benlu.smsforwarderapp.ui.screens.rules

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ch.benlu.smsforwarderapp.R
import ch.benlu.smsforwarderapp.data.model.ContentMatchType
import ch.benlu.smsforwarderapp.data.model.FilterLogic
import ch.benlu.smsforwarderapp.data.model.ForwardingMode
import ch.benlu.smsforwarderapp.data.model.Rule
import ch.benlu.smsforwarderapp.data.model.SenderMatchType
import ch.benlu.smsforwarderapp.ui.ThemePreview
import ch.benlu.smsforwarderapp.ui.theme.SMSForwarderAppTheme
import ch.benlu.smsforwarderapp.utils.PermissionsHelper
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Stateful wrapper — owns the ViewModel, collects state, handles permissions and dialogs.
 */
@Composable
fun RulesScreen(
    modifier: Modifier = Modifier,
    viewModel: RulesViewModel = hiltViewModel(),
    onAddRuleClick: () -> Unit = {},
    reliabilityMessage: String? = null,
    onOpenReliabilitySettings: () -> Unit = {}
) {
    val rules by viewModel.rules.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var pendingRule by remember { mutableStateOf<Rule?>(null) }

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            Timber.d("All SMS permissions granted")
            pendingRule?.let { rule ->
                if (rule.id == 0L) {
                    viewModel.addRule(rule)
                } else {
                    viewModel.updateRule(rule)
                }
                pendingRule = null
            }
        } else {
            Timber.w("SMS permissions denied")
            pendingRule = null
        }
    }

    RulesScreenContent(
        modifier = modifier,
        rules = rules,
        onToggleEnabled = { rule -> viewModel.toggleRuleEnabled(rule) },
        onRuleClick = { rule -> viewModel.showEditRuleDialog(rule) },
        onDeleteClick = { rule -> viewModel.showDeleteRuleDialog(rule) },
        reliabilityMessage = reliabilityMessage,
        onOpenReliabilitySettings = onOpenReliabilitySettings
    )

    // Add/Edit Rule Dialog
    if (uiState.showAddEditRuleDialog) {
        AddEditRuleDialog(
            onDismiss = { viewModel.hideAddEditRuleDialog() },
            onSave = { rule ->
                scope.launch {
                    val hasExistingRules = viewModel.hasExistingRules()

                    if (!hasExistingRules && !PermissionsHelper.hasAllSmsPermissions(context)) {
                        Timber.d("First rule - need to request SMS permissions")
                        pendingRule = rule
                        viewModel.hideAddEditRuleDialog()
                        viewModel.showPermissionRationale()
                    } else {
                        if (uiState.selectedRule == null) {
                            viewModel.addRule(rule)
                        } else {
                            viewModel.updateRule(rule)
                        }
                    }
                }
            },
            rule = uiState.selectedRule
        )
    }

    // Delete Confirmation Dialog
    if (uiState.showDeleteRuleDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.hideDeleteRuleDialog() },
            title = { Text(stringResource(R.string.rule_delete_title)) },
            text = {
                Text(stringResource(R.string.rule_delete_message, uiState.selectedRule?.name ?: ""))
            },
            confirmButton = {
                Button(
                    onClick = {
                        uiState.selectedRule?.let { viewModel.deleteRule(it) }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.hideDeleteRuleDialog() }
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    // Permission Rationale Dialog
    if (uiState.showPermissionRationale) {
        AlertDialog(
            onDismissRequest = {
                viewModel.hidePermissionRationale()
                pendingRule = null
            },
            title = { Text(stringResource(R.string.permissions_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.permissions_message),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = stringResource(R.string.permissions_receive_sms),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = stringResource(R.string.permissions_send_sms),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.permissions_privacy_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.hidePermissionRationale()
                        permissionLauncher.launch(PermissionsHelper.REQUIRED_SMS_PERMISSIONS)
                    }
                ) {
                    Text(stringResource(R.string.action_grant_permissions))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.hidePermissionRationale()
                        pendingRule = null
                    }
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

/**
 * Stateless content — takes plain data + callbacks, fully previewable.
 */
@Composable
fun RulesScreenContent(
    rules: List<Rule>,
    onToggleEnabled: (Rule) -> Unit,
    onRuleClick: (Rule) -> Unit,
    onDeleteClick: (Rule) -> Unit,
    modifier: Modifier = Modifier,
    reliabilityMessage: String? = null,
    onOpenReliabilitySettings: () -> Unit = {}
) {
    Column(modifier = modifier.fillMaxSize()) {
        if (reliabilityMessage != null) {
            ReliabilityBanner(
                message = reliabilityMessage,
                onOpenSettings = onOpenReliabilitySettings
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (rules.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(R.string.rules_empty_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.rules_empty_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(rules, key = { it.id }) { rule ->
                        RuleItem(
                            rule = rule,
                            onToggleEnabled = { onToggleEnabled(rule) },
                            onClick = { onRuleClick(rule) },
                            onDelete = { onDeleteClick(rule) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReliabilityBanner(
    message: String,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = stringResource(R.string.reliability_banner_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
            TextButton(onClick = onOpenSettings) {
                Text(stringResource(R.string.action_open_settings))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RuleItem(
    rule: Rule,
    onToggleEnabled: () -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteButton by remember { mutableStateOf(false) }

    val gradientColors = if (rule.enabled) {
        listOf(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
            MaterialTheme.colorScheme.surface
        )
    } else {
        listOf(
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
            MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = gradientColors,
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    )
                )
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Forwarding mode icon
            Icon(
                imageVector = Icons.Default.Message,
                contentDescription = null,
                tint = if (rule.enabled) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Rule details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = rule.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))

                // Filter info
                Text(
                    text = if (rule.filterAllMessages) {
                        stringResource(R.string.rule_forward_all)
                    } else {
                        buildString {
                            if (!rule.filterBySender.isNullOrBlank()) {
                                append(stringResource(R.string.rule_filter_from, rule.filterBySender))
                                if (rule.filterBySenderMatchType != SenderMatchType.CONTAINS) {
                                    append(" (")
                                    append(stringResource(senderMatchTypeLabel(rule.filterBySenderMatchType)))
                                    append(")")
                                }
                            }
                            if (!rule.filterByContent.isNullOrBlank()) {
                                if (isNotEmpty()) append(" ${rule.filterLogic.name} ")
                                val contentLabel = if (rule.filterByContentMatchType == ContentMatchType.CONTAINS) {
                                    stringResource(R.string.rule_filter_contains, rule.filterByContent)
                                } else {
                                    stringResource(
                                        R.string.rule_filter_content_match,
                                        rule.filterByContent,
                                        stringResource(contentMatchTypeLabel(rule.filterByContentMatchType))
                                    )
                                }
                                append(contentLabel)
                            }
                            if (!rule.excludeContent.isNullOrBlank()) {
                                if (isNotEmpty()) append(" ")
                                append(stringResource(R.string.rule_filter_exclude, rule.excludeContent))
                            }
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Recipients count
                Text(
                    text = if (rule.recipients.size == 1) {
                        stringResource(R.string.rule_recipients_count, rule.recipients.size)
                    } else {
                        stringResource(R.string.rule_recipients_count_plural, rule.recipients.size)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Delete button
            if (showDeleteButton) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.cd_delete),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Toggle switch
            Switch(
                checked = rule.enabled,
                onCheckedChange = { onToggleEnabled() }
            )
        }
        }
    }
}

private fun senderMatchTypeLabel(type: SenderMatchType): Int = when (type) {
    SenderMatchType.CONTAINS -> R.string.match_sender_contains
    SenderMatchType.EXACT -> R.string.match_sender_exact
    SenderMatchType.STARTS_WITH -> R.string.match_sender_starts_with
    SenderMatchType.ENDS_WITH -> R.string.match_sender_ends_with
    SenderMatchType.REGEX -> R.string.match_sender_regex
}

private fun contentMatchTypeLabel(type: ContentMatchType): Int = when (type) {
    ContentMatchType.CONTAINS -> R.string.match_content_contains
    ContentMatchType.EXACT_MESSAGE -> R.string.match_content_exact
    ContentMatchType.WHOLE_WORD -> R.string.match_content_whole_word
    ContentMatchType.STARTS_WITH -> R.string.match_content_starts_with
    ContentMatchType.ENDS_WITH -> R.string.match_content_ends_with
    ContentMatchType.REGEX -> R.string.match_content_regex
}

// ========== Previews ==========

private val sampleRules = listOf(
    Rule(
        id = 2,
        name = "Forward filtered to +1234567890 (SMS)",
        enabled = false,
        forwardingMode = ForwardingMode.SMS,
        recipients = listOf("+1234567890", "+9876543210"),
        filterAllMessages = false,
        filterBySender = "+1111111111",
        filterByContent = "urgent",
        filterLogic = FilterLogic.OR
    ),
    Rule(
        id = 3,
        name = "Forward all to +9876543210 +1 (SMS)",
        enabled = true,
        forwardingMode = ForwardingMode.SMS,
        recipients = listOf("+9876543210", "+5555555555"),
        filterAllMessages = true
    )
)

@ThemePreview
@Composable
private fun RulesScreenWithRulesPreview() {
    SMSForwarderAppTheme {
        Surface {
            RulesScreenContent(
                rules = sampleRules,
                onToggleEnabled = {},
                onRuleClick = {},
                onDeleteClick = {}
            )
        }
    }
}

@ThemePreview
@Composable
private fun RulesScreenEmptyPreview() {
    SMSForwarderAppTheme {
        Surface {
            RulesScreenContent(
                rules = emptyList(),
                onToggleEnabled = {},
                onRuleClick = {},
                onDeleteClick = {}
            )
        }
    }
}

@ThemePreview
@Composable
private fun RuleItemEnabledPreview() {
    SMSForwarderAppTheme {
        Surface {
            RuleItem(
                rule = sampleRules[0],
                onToggleEnabled = {},
                onClick = {},
                onDelete = {}
            )
        }
    }
}

@ThemePreview
@Composable
private fun RuleItemDisabledPreview() {
    SMSForwarderAppTheme {
        Surface {
            RuleItem(
                rule = sampleRules[1],
                onToggleEnabled = {},
                onClick = {},
                onDelete = {}
            )
        }
    }
}
