package com.antsfamily.naughtynotes.presentation.changepincode

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antsfamily.naughtynotes.R
import com.antsfamily.naughtynotes.presentation.changepincode.model.ChangePinCodeButtonState
import com.antsfamily.naughtynotes.presentation.changepincode.model.ChangePinCodeStep
import com.antsfamily.naughtynotes.presentation.common.FullScreenLoading
import com.antsfamily.naughtynotes.presentation.noteform.model.LoadingButton
import com.antsfamily.naughtynotes.presentation.noteform.view.SuccessDialog
import com.antsfamily.naughtynotes.presentation.pincode.view.PinCodeKeyboard
import com.antsfamily.naughtynotes.presentation.pincode.view.PinCodeView
import com.antsfamily.naughtynotes.presentation.util.toStringId
import com.antsfamily.naughtynotes.ui.theme.Padding

@Composable
fun ChangeExistingPinCodeScreen(
    viewModel: ChangeExistingPinCodeViewModel = hiltViewModel(),
) {
    val (isSuccessDialogVisible, setIsSuccessDialogVisible) = remember {
        mutableStateOf(false)
    }

    val state = viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.showSuccessfulPinSaveFlow.collect {
            setIsSuccessDialogVisible(true)
        }
    }

    ChangeExistingPinCodeScreen(state.value, viewModel::sendIntent)

    if (isSuccessDialogVisible) {
        SuccessDialog {
            setIsSuccessDialogVisible(false)
            viewModel.sendIntent(ChangeExistingPinCodeIntent.NavigateBack)
        }
    }
}

@Composable
fun ChangeExistingPinCodeScreen(
    state: ChangeExistingPinCodeUiState,
    onIntentReceived: (ChangeExistingPinCodeIntent) -> Unit,
) {
    when (state) {
        ChangeExistingPinCodeUiState.Loading -> FullScreenLoading()

        is ChangeExistingPinCodeUiState.Loaded.ExistedCode,
        is ChangeExistingPinCodeUiState.Loaded.NewCode,
        is ChangeExistingPinCodeUiState.Loaded.RepeatNewCode,
            -> ChangeExistingPinCodeScreen_Loaded(
            state = state,
            onIntentReceived = onIntentReceived,
        )
    }
}


@Composable
fun ChangeExistingPinCodeScreen_Loaded(
    state: ChangeExistingPinCodeUiState.Loaded,
    modifier: Modifier = Modifier,
    onIntentReceived: (ChangeExistingPinCodeIntent) -> Unit,
) {
    val (isPinCodeVisible, setIsPinCodeVisible) = remember {
        mutableStateOf(false)
    }

    val isPinCodeValid = remember(state.pinCode) {
        state.pinCode.length == Constants.PIN_CODE_MAX_DIGITS
    }

    val error = state.errorType

    val subtitleId =
        when (state) {
            is ChangeExistingPinCodeUiState.Loaded.ExistedCode -> R.string.change_existing_pin_code_screen_subtitle_1
            is ChangeExistingPinCodeUiState.Loaded.NewCode -> R.string.change_existing_pin_code_screen_subtitle_2
            is ChangeExistingPinCodeUiState.Loaded.RepeatNewCode -> R.string.change_existing_pin_code_screen_subtitle_3
        }
    val buttonState =
        when (state) {
            is ChangeExistingPinCodeUiState.Loaded.ExistedCode -> ChangePinCodeButtonState.PROCEED
            is ChangeExistingPinCodeUiState.Loaded.NewCode -> ChangePinCodeButtonState.PROCEED
            is ChangeExistingPinCodeUiState.Loaded.RepeatNewCode -> ChangePinCodeButtonState.SAVE
        }

    val currentStep =
        when (state) {
            is ChangeExistingPinCodeUiState.Loaded.ExistedCode -> ChangePinCodeStep.ExistedCode
            is ChangeExistingPinCodeUiState.Loaded.NewCode -> ChangePinCodeStep.NewCode
            is ChangeExistingPinCodeUiState.Loaded.RepeatNewCode -> ChangePinCodeStep.RepeatNewCode(state.newCode)
        }

    Column(
        modifier = modifier
            .background(color = MaterialTheme.colorScheme.surface)
            .fillMaxSize()
            .padding(Padding.large),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            modifier = Modifier
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium
                )
                .size(64.dp)
                .padding(Padding.regular),
            imageVector = ImageVector.vectorResource(R.drawable.ic_lock),
            contentDescription = null
        )

        Text(
            modifier = Modifier.padding(top = Padding.medium),
            text = stringResource(R.string.change_existing_pin_code_screen_title),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            modifier = Modifier.padding(top = Padding.small),
            text = stringResource(subtitleId),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium
        )

        PinCodeView(
            modifier = Modifier.padding(Padding.small),
            isCodeVisible = isPinCodeVisible,
            code = state.pinCode,
            isError = state.errorType != null,
        )

        if (error != null) {
            Text(
                modifier = Modifier.height(40.dp),
                text = stringResource(error.toStringId()),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        } else {
            Spacer(modifier = Modifier.height(40.dp))
        }

        PinCodeKeyboard(
            modifier = Modifier.padding(top = Padding.large),
            isCodeVisible = isPinCodeVisible,
            onKeyClick = {
                onIntentReceived(
                    ChangeExistingPinCodeIntent.ChangeCode(state.pinCode.plus(it))
                )
            },
            onDeleteClick = {
                onIntentReceived(
                    ChangeExistingPinCodeIntent.ChangeCode(state.pinCode.dropLast(1))
                )
            },
            onShowCodeClick = {
                setIsPinCodeVisible(!isPinCodeVisible)
            }
        )

        Spacer(Modifier.weight(1f))

        LoadingButton(
            onClick = {
                onIntentReceived(
                    ChangeExistingPinCodeIntent.ProceedButtonClick(
                        code = state.pinCode,
                        step = currentStep,
                    )
                )
            },
            enabled = isPinCodeValid,
        ) {
            Text(
                text = stringResource(buttonState.toStringId())
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PinCodeVerificationScreen_Preview_Step_ExistedCode() {
    ChangeExistingPinCodeScreen_Loaded(
        state =
            ChangeExistingPinCodeUiState.Loaded.ExistedCode(
                pinCode = "12",
                errorType = null,
            ),
        onIntentReceived = {},
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PinCodeVerificationScreen_Preview_Step_NewCode() {
    ChangeExistingPinCodeScreen_Loaded(
        state =
            ChangeExistingPinCodeUiState.Loaded.NewCode(
                pinCode = "112",
                errorType = null,
            ),
        onIntentReceived = {},
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PinCodeVerificationScreen_Preview_Step_RepeatNewCode() {
    ChangeExistingPinCodeScreen_Loaded(
        state =
            ChangeExistingPinCodeUiState.Loaded.RepeatNewCode(
                pinCode = "9831",
                errorType = null,
                newCode = "1123",
            ),
        onIntentReceived = {},
    )
}
