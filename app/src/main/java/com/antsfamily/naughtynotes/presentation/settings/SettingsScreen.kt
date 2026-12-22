package com.antsfamily.naughtynotes.presentation.settings

import androidx.biometric.AuthenticationRequest
import androidx.biometric.AuthenticationResult
import androidx.biometric.compose.rememberAuthenticationLauncher
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antsfamily.domain.model.ErrorType
import com.antsfamily.naughtynotes.R
import com.antsfamily.naughtynotes.presentation.common.FullScreenError
import com.antsfamily.naughtynotes.presentation.common.FullScreenLoading
import com.antsfamily.naughtynotes.presentation.home.TopBar
import com.antsfamily.naughtynotes.presentation.pincode.PinCodeBottomSheetDialog
import com.antsfamily.naughtynotes.presentation.settings.component.SettingItem
import com.antsfamily.naughtynotes.presentation.settings.component.SettingsSection
import com.antsfamily.naughtynotes.presentation.util.debouncedClickable
import com.antsfamily.naughtynotes.ui.theme.Padding

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onStatisticsNavigate: () -> Unit,
    onChangePinNavigate: () -> Unit,
) {
    val state = viewModel.state.collectAsStateWithLifecycle()

    val launcher = rememberAuthenticationLauncher { result ->
        when (result) {
            is AuthenticationResult.Success ->
                viewModel.sendIntent(SettingsIntent.SetBiometrics(true))

            is AuthenticationResult.Error,
            is AuthenticationResult.CustomFallbackSelected,
                -> viewModel.sendIntent(SettingsIntent.SetBiometrics(false))
        }
    }

    LaunchedEffect(Unit) {
        viewModel.navigateToStatisticsEvent.collect {
            onStatisticsNavigate()
        }
    }
    LaunchedEffect(Unit) {
        viewModel.navigateToChangePinEvent.collect {
            onChangePinNavigate()
        }
    }
    LaunchedEffect(Unit) {
        viewModel.promptBiometricEvent.collect {
            launcher.launch(
                AuthenticationRequest.biometricRequest(
                    title = "Enable biometrics",
                    AuthenticationRequest.Biometric.Fallback.DeviceCredential,
                ) {
                    setSubtitle("Verify your identity")
                }
            )
        }
    }

    SettingsScreen(
        state = state.value,
        onNavigateBack = onNavigateBack,
        onIntentChanged = viewModel::sendIntent,
    )
}

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onNavigateBack: () -> Unit,
    onIntentChanged: (SettingsIntent) -> Unit,
) {
    Column(
        modifier = Modifier
            .background(color = MaterialTheme.colorScheme.surface)
    ) {
        TopBar(
            title = stringResource(R.string.settings_screen_title),
            onNavigationBack = { onNavigateBack() }
        )
        when (state) {
            is SettingsUiState.Loading -> FullScreenLoading()
            is SettingsUiState.Error -> FullScreenError(state.type)
            is SettingsUiState.Loaded -> SettingsScreen_Loaded(
                state = state,
                onIntentChanged = onIntentChanged,
            )
        }
    }
}

@Composable
fun SettingsScreen_Loaded(
    state: SettingsUiState.Loaded,
    onIntentChanged: (SettingsIntent) -> Unit,
) {
    Box(
        modifier = Modifier
            .background(color = MaterialTheme.colorScheme.surface)
            .fillMaxHeight()
            .statusBarsPadding()
            .padding(start = Padding.medium, end = Padding.medium, top = Padding.large)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Padding.medium),
        ) {
            SettingsSection(
                title = "Information",
                content = {
                    SettingItem(
                        title = stringResource(R.string.statistic_screen_title),
                        icon = ImageVector.vectorResource(R.drawable.ic_settings_stats),
                        onItemClick = {
                            onIntentChanged(SettingsIntent.OpenStatistics)
                        },
                        trailingContent = {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null)
                        }
                    )
                }
            )

            SettingsSection(
                title = stringResource(R.string.settings_screen_settings_security),
                content = {
                    SettingItem(
                        title = stringResource(R.string.settings_screen_settings_pin),
                        icon = ImageVector.vectorResource(R.drawable.ic_settings_keypad),
                        trailingContent = {
                            Switch(
                                checked = state.isPinEnabled,
                                onCheckedChange = { onIntentChanged(SettingsIntent.ChangePinCode(it)) },
                            )
                        }
                    )

                    if (state.isPinEnabled) {
                        ListItem(
                            modifier = Modifier
                                .padding(bottom = Padding.x_small)
                                .clip(MaterialTheme.shapes.medium)
                                .debouncedClickable { onIntentChanged(SettingsIntent.ChangePin) },
                            colors = ListItemDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer
                            ),
                            headlineContent = {
                                Text(
                                    text = stringResource(R.string.settings_screen_pincode_change_PIN),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            },
                            trailingContent = {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null)
                            }
                        )
                    }

                    if (state.isPinEnabled && state.isBiometricsAvailable) {
                        SettingItem(
                            title = stringResource(R.string.settings_screen_settings_biometrics),
                            icon = ImageVector.vectorResource(R.drawable.ic_settings_keypad),
                            trailingContent = {
                                Switch(
                                    checked = state.isBiometricsEnabled,
                                    onCheckedChange = { isChecked ->
                                        if (isChecked) {
                                            onIntentChanged(SettingsIntent.PromptEnableBiometrics)
                                        } else {
                                            onIntentChanged(SettingsIntent.SetBiometrics(false))
                                        }
                                    },
                                )
                            }
                        )
                    }
                }
            )

            SettingsSection(
                title = stringResource(R.string.settings_screen_appearance_title),
                content = {
                    SettingItem(
                        title = stringResource(R.string.settings_screen_settings_dark_mode),
                        icon = ImageVector.vectorResource(R.drawable.ic_settings_palette),
                        trailingContent = {
                            Switch(
                                modifier = Modifier
                                    .semantics { testTagsAsResourceId = true }
                                    .testTag("dark_mode_switch"),
                                checked = state.isDarkMode,
                                onCheckedChange = { onIntentChanged(SettingsIntent.SwitchTheme(it)) },
                            )
                        }
                    )
                }
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        ) {
            Text(
                stringResource(R.string.app_name),
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = state.appVersion.orEmpty(),
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Padding.x_small)
            )
        }
    }

    if (state is SettingsUiState.Loaded.PinCodeDialog) {
        PinCodeBottomSheetDialog(
            onSuccessfulPinSaved = { onIntentChanged(SettingsIntent.HidePinCodeDialog) },
            onDismiss = { onIntentChanged(SettingsIntent.HidePinCodeDialog) }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SettingsScreenPreview_Loading() {
    SettingsScreen(
        state = SettingsUiState.Loading,
        onNavigateBack = {},
        onIntentChanged = {},
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SettingsScreenPreview_Error() {
    SettingsScreen(
        state = SettingsUiState.Error(
            ErrorType.NETWORK,
        ),
        onNavigateBack = {},
        onIntentChanged = {},
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SettingsScreenPreview_ContentWithoutPin() {
    SettingsScreen(
        state = SettingsUiState.Loaded.Content(
            isPinEnabled = false,
            isBiometricsAvailable = true,
            isBiometricsEnabled = false,
            isDarkMode = false,
            appVersion = "1.0.0 (110)"
        ),
        onNavigateBack = {},
        onIntentChanged = {},
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SettingsScreenPreview_ContentWithPin() {
    SettingsScreen(
        state = SettingsUiState.Loaded.Content(
            isPinEnabled = true,
            isBiometricsAvailable = true,
            isBiometricsEnabled = false,
            isDarkMode = false,
            appVersion = "1.0.0 (110)"
        ),
        onNavigateBack = {},
        onIntentChanged = {},
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SettingsScreenPreview_ContentWithBiometrics() {
    SettingsScreen(
        state = SettingsUiState.Loaded.Content(
            isPinEnabled = true,
            isBiometricsAvailable = true,
            isBiometricsEnabled = true,
            isDarkMode = false,
            appVersion = "1.0.0 (110)"
        ),
        onNavigateBack = {},
        onIntentChanged = {},
    )
}
