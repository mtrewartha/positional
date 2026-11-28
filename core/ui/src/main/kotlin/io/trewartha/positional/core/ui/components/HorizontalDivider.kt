package io.trewartha.positional.core.ui.components

import androidx.compose.material3.HorizontalDivider as M3HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha

/**
 * Shows a faint horizontal line: the Material 3 divider at 30% opacity, adjusted by [modifier].
 */
@Composable
public fun HorizontalDivider(modifier: Modifier = Modifier) {
    M3HorizontalDivider(modifier = modifier.alpha(ALPHA))
}

private const val ALPHA = 0.3f
