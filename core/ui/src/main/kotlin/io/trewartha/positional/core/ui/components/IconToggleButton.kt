package io.trewartha.positional.core.ui.components

import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * Shows [content] in a button that toggles between checked and unchecked, as described by
 * [checked].
 *
 * Tapping the button passes the opposite of [checked] to [onCheckedChange]. The button has a filled
 * background only while checked. [modifier] applies to the button.
 */
@Composable
public fun IconToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    IconToggleButton(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        content = content,
        colors = IconButtonDefaults.iconToggleButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            containerColor = if (checked) MaterialTheme.colorScheme.inverseSurface
            else Color.Transparent
        )
    )
}
