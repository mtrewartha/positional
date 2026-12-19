package io.trewartha.positional.settings.ui

import android.annotation.SuppressLint
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import dev.zacsweers.metrox.viewmodel.metroViewModel
import io.trewartha.positional.core.measurement.Units
import io.trewartha.positional.core.ui.PositionalTheme
import io.trewartha.positional.core.ui.R as CoreR
import io.trewartha.positional.settings.CompassMode
import io.trewartha.positional.settings.CompassNorthVibration
import io.trewartha.positional.settings.CoordinatesFormat
import io.trewartha.positional.settings.LocationAccuracyVisibility
import io.trewartha.positional.settings.Theme

/**
 * Shows the settings screen with the user's current settings, and saves each change the user
 * makes.
 *
 * The content is padded by [contentPadding]. [onLicenseClick] and [onPrivacyPolicyClick] run when
 * the user taps the license and privacy policy entries.
 */
@Composable
public fun SettingsView(
    contentPadding: PaddingValues,
    onLicenseClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit,
) {
    val viewModel: SettingsViewModel = metroViewModel(checkNotNull(LocalViewModelStoreOwner.current))
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsView(
        state = state,
        contentPadding = contentPadding,
        onAction = viewModel::onAction,
        onLicenseClick = onLicenseClick,
        onPrivacyPolicyClick = onPrivacyPolicyClick,
    )
}

@Composable
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
internal fun SettingsView(
    state: SettingsState,
    contentPadding: PaddingValues,
    onAction: (SettingsAction) -> Unit,
    onLicenseClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = { Text(text = stringResource(R.string.feature_settings_ui_title)) },
                scrollBehavior = scrollBehavior
            )
        },
        contentWindowInsets = WindowInsets(
            top = contentPadding.calculateTopPadding(),
            bottom = contentPadding.calculateBottomPadding()
        )
    ) { innerContentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerContentPadding)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(CoreR.dimen.core_ui_standard_padding)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            ThemeSetting(
                value = state.theme,
                onValueChange = { onAction(SettingsAction.SetTheme(it)) },
                modifier = Modifier.fillMaxWidth()
            )
            UnitsSetting(
                value = state.units,
                onValueChange = { onAction(SettingsAction.SetUnits(it)) },
                modifier = Modifier.fillMaxWidth()
            )
            CoordinatesFormatSetting(
                value = state.coordinatesFormat,
                onValueChange = { onAction(SettingsAction.SetCoordinatesFormat(it)) },
                modifier = Modifier.fillMaxWidth()
            )
            CompassModeSetting(
                value = state.compassMode,
                onValueChange = { onAction(SettingsAction.SetCompassMode(it)) },
                modifier = Modifier.fillMaxWidth()
            )
            CompassNorthVibrationSetting(
                value = state.compassNorthVibration,
                onValueChange = { onAction(SettingsAction.SetCompassNorthVibration(it)) },
                modifier = Modifier.fillMaxWidth()
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                LocationAccuracyVisibilitySetting(
                    value = state.locationAccuracyVisibility,
                    onValueChange = { onAction(SettingsAction.SetLocationAccuracyVisibility(it)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            LicenseButton(onLicenseClick, modifier = Modifier.padding(top = 16.dp))
            PrivacyPolicyButton(onPrivacyPolicyClick)
        }
    }
}

@Composable
private fun LicenseButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(onClick = onClick, modifier) {
        Text(text = stringResource(id = R.string.feature_settings_ui_license_title))
    }
}

@Composable
private fun PrivacyPolicyButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(onClick = onClick, modifier) {
        Text(text = stringResource(id = R.string.feature_settings_ui_privacy_policy_title))
    }
}

@PreviewLightDark
@Composable
private fun LoadingPreviews() {
    PositionalTheme {
        SettingsView(
            state = SettingsState(),
            contentPadding = PaddingValues(),
            onAction = {},
            onLicenseClick = {},
            onPrivacyPolicyClick = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun LoadedPreviews() {
    PositionalTheme {
        SettingsView(
            state = SettingsState(
                compassMode = CompassMode.TRUE_NORTH,
                compassNorthVibration = CompassNorthVibration.SHORT,
                coordinatesFormat = CoordinatesFormat.DD,
                locationAccuracyVisibility = LocationAccuracyVisibility.SHOW,
                theme = Theme.DEVICE,
                units = Units.METRIC,
            ),
            contentPadding = PaddingValues(),
            onAction = {},
            onLicenseClick = {},
            onPrivacyPolicyClick = {}
        )
    }
}
