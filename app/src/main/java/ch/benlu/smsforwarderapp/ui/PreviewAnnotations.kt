package ch.benlu.smsforwarderapp.ui

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

/**
 * Custom preview annotation that shows both light and dark mode previews.
 * Use this annotation instead of @Preview for comprehensive UI previews.
 *
 * Example:
 * ```
 * @ThemePreview
 * @Composable
 * fun MyComponentPreview() {
 *     SmsForwarderAppTheme {
 *         MyComponent()
 *     }
 * }
 * ```
 */
@Preview(
    name = "Light Mode",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Dark Mode",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
annotation class ThemePreview

/**
 * Preview annotation for phone-sized screens (default Android phone).
 */
@Preview(
    name = "Light - Phone",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    device = "spec:width=411dp,height=891dp"
)
@Preview(
    name = "Dark - Phone",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    device = "spec:width=411dp,height=891dp"
)
annotation class PhonePreview

/**
 * Preview annotation for tablet-sized screens.
 */
@Preview(
    name = "Light - Tablet",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    device = "spec:width=1280dp,height=800dp,dpi=240"
)
@Preview(
    name = "Dark - Tablet",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    device = "spec:width=1280dp,height=800dp,dpi=240"
)
annotation class TabletPreview
