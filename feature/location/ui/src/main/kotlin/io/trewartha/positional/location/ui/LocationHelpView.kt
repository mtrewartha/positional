package io.trewartha.positional.location.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.trewartha.positional.core.ui.PositionalTheme
import io.trewartha.positional.core.ui.components.HelpView

/**
 * Shows the help screen for the location feature.
 *
 * Only the top and bottom of [contentPadding] are applied, [onUpClick] runs when the user taps the up
 * button, and [modifier] applies to the screen as a whole.
 */
@Composable
public fun LocationHelpView(
    contentPadding: PaddingValues,
    onUpClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    HelpView(
        title = { Text(text = stringResource(id = R.string.feature_location_ui_help_title)) },
        markdownRes = R.raw.feature_location_ui_help,
        contentPadding = contentPadding,
        onUpClick = onUpClick,
        modifier = modifier
    )
}

@PreviewLightDark
@Composable
private fun Preview() {
    PositionalTheme {
        LocationHelpView(PaddingValues(), onUpClick = {})
    }
}
