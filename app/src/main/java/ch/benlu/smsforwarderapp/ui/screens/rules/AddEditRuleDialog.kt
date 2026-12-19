package ch.benlu.smsforwarderapp.ui.screens.rules

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.platform.LocalContext
import ch.benlu.smsforwarderapp.R
import ch.benlu.smsforwarderapp.data.model.ContentMatchType
import ch.benlu.smsforwarderapp.data.model.FilterLogic
import ch.benlu.smsforwarderapp.data.model.ForwardingMode
import ch.benlu.smsforwarderapp.data.model.Rule
import ch.benlu.smsforwarderapp.data.model.RuleMatcher
import ch.benlu.smsforwarderapp.data.model.SenderMatchType
import ch.benlu.smsforwarderapp.ui.ThemePreview
import ch.benlu.smsforwarderapp.ui.theme.SMSForwarderAppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditRuleDialog(
    onDismiss: () -> Unit,
    onSave: (Rule) -> Unit,
    rule: Rule? = null
) {
    val forwardingMode = ForwardingMode.SMS

    val smsRecipients = remember { mutableStateListOf<String>().apply {
        if (rule != null && rule.recipients.isNotEmpty()) {
            addAll(rule.recipients)
        } else {
            add("") // Start with one empty field
        }
    }}
    val recipientErrors = remember { mutableStateListOf<String?>().apply {
        repeat(smsRecipients.size) { add(null) }
    }}

    val recipients = smsRecipients

    var filterAllMessages by remember { mutableStateOf(rule?.filterAllMessages ?: true) }
    var filterBySender by remember { mutableStateOf(rule?.filterBySender ?: "") }
    var filterByContent by remember { mutableStateOf(rule?.filterByContent ?: "") }
    var filterBySenderMatchType by remember {
        mutableStateOf(rule?.filterBySenderMatchType ?: SenderMatchType.CONTAINS)
    }
    var filterByContentMatchType by remember {
        mutableStateOf(rule?.filterByContentMatchType ?: ContentMatchType.CONTAINS)
    }
    var excludeContent by remember { mutableStateOf(rule?.excludeContent ?: "") }
    var filterLogic by remember { mutableStateOf(rule?.filterLogic ?: FilterLogic.AND) }

    val senderRegexInvalid = filterBySenderMatchType == SenderMatchType.REGEX &&
        filterBySender.isNotBlank() && !RuleMatcher.isValidRegex(filterBySender.trim())
    val contentRegexInvalid = filterByContentMatchType == ContentMatchType.REGEX &&
        filterByContent.isNotBlank() && !RuleMatcher.isValidRegex(filterByContent.trim())

    // Auto-generate rule name based on configuration
    val generatedName = remember(recipients.toList(), forwardingMode, filterAllMessages) {
        val validRecipients = recipients.map { it.trim() }.filter { it.isNotBlank() }

        val recipientText = if (validRecipients.isNotEmpty()) {
            if (validRecipients.size == 1) validRecipients[0]
            else "${validRecipients[0]} +${validRecipients.size - 1}"
        } else {
            "..."
        }

        if (filterAllMessages) {
            "Forward all to $recipientText (SMS)"
        } else {
            "Forward filtered to $recipientText (SMS)"
        }
    }

    val context = LocalContext.current

    // Validation function
    fun validatePhoneNumber(phone: String): String? {
        return when {
            phone.isBlank() -> null // Allow empty for now, check on save
            phone.length < 5 -> "Phone number too short"
            else -> null
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.tertiary
                                ),
                                start = Offset.Zero,
                                end = Offset(Float.POSITIVE_INFINITY, 0f)
                            )
                        )
                ) {
                    TopAppBar(
                        title = {
                            Text(
                                text = if (rule == null) stringResource(R.string.dialog_add_rule_title) else stringResource(R.string.dialog_edit_rule_title),
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = onDismiss) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.cd_close),
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = MaterialTheme.colorScheme.onPrimary,
                            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            },
            bottomBar = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .navigationBarsPadding(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.action_cancel))
                        }
                        Button(
                            onClick = {
                                // Validation
                                var hasError = false

                                // Validate all recipients
                                recipients.forEachIndexed { index, recipient ->
                                    val trimmedRecipient = recipient.trim()
                                    if (trimmedRecipient.isBlank()) {
                                        recipientErrors[index] = context.getString(R.string.error_recipient_required)
                                        hasError = true
                                    } else {
                                        val validationError = validatePhoneNumber(trimmedRecipient)
                                        if (validationError != null) {
                                            recipientErrors[index] = validationError
                                            hasError = true
                                        }
                                    }
                                }

                                val validRecipients = recipients.map { it.trim() }.filter { it.isNotBlank() }
                                if (validRecipients.isEmpty()) {
                                    // Show error on first field if all are empty
                                    if (recipients.isNotEmpty()) {
                                        recipientErrors[0] = context.getString(R.string.error_recipient_required)
                                    }
                                    hasError = true
                                }

                                if (hasError) return@Button

                                // Do not save a rule with an invalid regular expression.
                                if (senderRegexInvalid || contentRegexInvalid) return@Button

                                // Create rule with auto-generated name
                                val newRule = Rule(
                                    id = rule?.id ?: 0,
                                    name = generatedName,
                                    enabled = rule?.enabled ?: true,
                                    forwardingMode = forwardingMode,
                                    recipients = validRecipients,
                                    filterAllMessages = filterAllMessages,
                                    filterBySender = filterBySender.ifBlank { null },
                                    filterByContent = filterByContent.ifBlank { null },
                                    filterBySenderMatchType = filterBySenderMatchType,
                                    filterByContentMatchType = filterByContentMatchType,
                                    excludeContent = excludeContent.ifBlank { null },
                                    filterLogic = filterLogic,
                                    priority = rule?.priority ?: 0
                                )

                                onSave(newRule)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.action_save))
                        }
                    }
                }
            }
        ) { paddingValues ->
            // Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Show auto-generated rule name preview with gradient
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Transparent
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        MaterialTheme.colorScheme.secondaryContainer
                                    ),
                                    start = Offset.Zero,
                                    end = Offset(Float.POSITIVE_INFINITY, 0f)
                                )
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.rule_name_auto_generated),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                            Text(
                                text = generatedName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Forwarding Mode
                Text(
                    text = stringResource(R.string.rule_forwarding_mode),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = true,
                        onClick = { },
                        label = { Text(stringResource(R.string.mode_sms)) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Recipients
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.rule_recipients),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(
                        onClick = {
                            recipients.add("")
                            recipientErrors.add(null)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.cd_add_rule),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Individual recipient fields with animation
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    recipients.forEachIndexed { index, recipient ->
                        AnimatedVisibility(
                            visible = true,
                            enter = expandVertically(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            ) + fadeIn(
                                animationSpec = tween(300)
                            ),
                            exit = shrinkVertically(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            ) + fadeOut(
                                animationSpec = tween(200)
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                OutlinedTextField(
                                    value = recipient,
                                    onValueChange = { newValue ->
                                        recipients[index] = newValue
                                        // Validate on change
                                        recipientErrors[index] = validatePhoneNumber(newValue)
                                    },
                                    label = {
                                        Text(
                                            stringResource(R.string.label_phone_numbers)
                                        )
                                    },
                                    placeholder = {
                                        Text(
                                            stringResource(R.string.placeholder_phone_numbers).split(",").firstOrNull()?.trim() ?: ""
                                        )
                                    },
                                    supportingText = {
                                        recipientErrors.getOrNull(index)?.let { error ->
                                            Text(error)
                                        }
                                    },
                                    isError = recipientErrors.getOrNull(index) != null,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )

                                // Delete button (only show if more than one recipient)
                                if (recipients.size > 1) {
                                    IconButton(
                                        onClick = {
                                            recipients.removeAt(index)
                                            recipientErrors.removeAt(index)
                                        },
                                        modifier = Modifier.padding(top = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = stringResource(R.string.action_delete),
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Filters Section
                HorizontalDivider()

                Text(
                    text = stringResource(R.string.rule_filters),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                // Forward All Messages Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.filter_forward_all))
                        Text(
                            text = stringResource(R.string.filter_forward_all_description),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = filterAllMessages,
                        onCheckedChange = { filterAllMessages = it }
                    )
                }

                // Filter Options (only show when not forwarding all messages) with animation
                AnimatedVisibility(
                    visible = !filterAllMessages,
                    enter = expandVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    ) + fadeIn(
                        animationSpec = tween(300)
                    ),
                    exit = shrinkVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    ) + fadeOut(
                        animationSpec = tween(200)
                    )
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Filter by Sender
                            OutlinedTextField(
                                value = filterBySender,
                                onValueChange = { filterBySender = it },
                                label = { Text(stringResource(R.string.filter_by_sender)) },
                                placeholder = { Text(stringResource(R.string.placeholder_sender_filter)) },
                                supportingText = {
                                    Text(
                                        stringResource(
                                            if (senderRegexInvalid) R.string.error_invalid_regex
                                            else R.string.hint_sender_filter
                                        )
                                    )
                                },
                                isError = senderRegexInvalid,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                text = stringResource(R.string.filter_sender_match_type),
                                style = MaterialTheme.typography.labelMedium
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SenderMatchType.entries.forEach { type ->
                                    FilterChip(
                                        selected = filterBySenderMatchType == type,
                                        onClick = { filterBySenderMatchType = type },
                                        label = { Text(stringResource(senderMatchTypeLabel(type))) }
                                    )
                                }
                            }

                            // Filter by Content
                            OutlinedTextField(
                                value = filterByContent,
                                onValueChange = { filterByContent = it },
                                label = { Text(stringResource(R.string.filter_by_content)) },
                                placeholder = { Text(stringResource(R.string.placeholder_content_filter)) },
                                supportingText = {
                                    Text(
                                        stringResource(
                                            if (contentRegexInvalid) R.string.error_invalid_regex
                                            else R.string.hint_content_filter
                                        )
                                    )
                                },
                                isError = contentRegexInvalid,
                                minLines = 2,
                                maxLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                text = stringResource(R.string.filter_content_match_type),
                                style = MaterialTheme.typography.labelMedium
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ContentMatchType.entries.forEach { type ->
                                    FilterChip(
                                        selected = filterByContentMatchType == type,
                                        onClick = { filterByContentMatchType = type },
                                        label = { Text(stringResource(contentMatchTypeLabel(type))) }
                                    )
                                }
                            }

                            // Exclude messages containing certain keywords
                            OutlinedTextField(
                                value = excludeContent,
                                onValueChange = { excludeContent = it },
                                label = { Text(stringResource(R.string.filter_exclude_content)) },
                                placeholder = { Text(stringResource(R.string.placeholder_exclude_content)) },
                                supportingText = { Text(stringResource(R.string.hint_exclude_content)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Filter Logic (only show if both filters have values)
                            if (filterBySender.isNotBlank() && filterByContent.isNotBlank()) {
                                Text(
                                    text = stringResource(R.string.filter_logic),
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = filterLogic == FilterLogic.AND,
                                        onClick = { filterLogic = FilterLogic.AND },
                                        label = { Text(stringResource(R.string.filter_logic_and)) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilterChip(
                                        selected = filterLogic == FilterLogic.OR,
                                        onClick = { filterLogic = FilterLogic.OR },
                                        label = { Text(stringResource(R.string.filter_logic_or)) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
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

@ThemePreview
@Composable
private fun AddRuleDialogPreview() {
    SMSForwarderAppTheme {
        AddEditRuleDialog(
            onDismiss = {},
            onSave = {}
        )
    }
}

@ThemePreview
@Composable
private fun EditRuleDialogPreview() {
    SMSForwarderAppTheme {
        AddEditRuleDialog(
            onDismiss = {},
            onSave = {},
            rule = Rule(
                id = 1,
                name = "Forward filtered to +1234567890 (SMS)",
                enabled = true,
                forwardingMode = ForwardingMode.SMS,
                recipients = listOf("+1234567890", "+9876543210"),
                filterAllMessages = false,
                filterBySender = "+1234567890",
                filterByContent = "urgent"
            )
        )
    }
}
