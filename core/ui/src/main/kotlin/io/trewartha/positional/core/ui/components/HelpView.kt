package io.trewartha.positional.core.ui.components

import androidx.annotation.RawRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import io.trewartha.positional.core.ui.R

/**
 * Shows a help screen with a top app bar above the scrollable, rendered Markdown of the raw resource
 * [markdownRes].
 *
 * The app bar shows [title] and an up button that runs [onUpClick]. Only the top and bottom of
 * [contentPadding] are applied. [modifier] applies to the screen as a whole.
 */
@Composable
public fun HelpView(
    title: @Composable () -> Unit,
    @RawRes markdownRes: Int,
    contentPadding: PaddingValues,
    onUpClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = title,
                navigationIcon = {
                    IconButton(onClick = onUpClick) {
                        Icon(
                            painterResource(R.drawable.core_ui_arrow_back_24px),
                            contentDescription = stringResource(id = R.string.core_ui_up)
                        )
                    }
                },
                scrollBehavior = scrollBehavior
            )
        },
        contentWindowInsets = WindowInsets(
            top = contentPadding.calculateTopPadding(),
            bottom = contentPadding.calculateBottomPadding()
        )
    ) { innerContentPadding ->
        val helpMarkdownContent = LocalResources.current
            .openRawResource(markdownRes).reader().readText()
        Markdown(
            content = helpMarkdownContent,
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState())
                .padding(innerContentPadding)
                .padding(dimensionResource(R.dimen.core_ui_standard_padding))
                .navigationBarsPadding()
        )
    }
}
