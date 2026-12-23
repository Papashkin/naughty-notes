package com.antsfamily.naughtynotes.presentation.changepincode

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antsfamily.domain.SavePinUseCase
import com.antsfamily.domain.VerifyPinCodeUseCase
import com.antsfamily.naughtynotes.design.navigation.INavigationManager
import com.antsfamily.naughtynotes.presentation.changepincode.model.ChangePinCodeStep
import com.antsfamily.naughtynotes.presentation.changepincode.model.ChangePinErrorType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

internal object Constants {
    const val PIN_CODE_MAX_DIGITS = 4
}

@HiltViewModel
class ChangeExistingPinCodeViewModel @Inject constructor(
    private val verifyPinCodeUseCase: VerifyPinCodeUseCase,
    private val savePinUseCase: SavePinUseCase,
    private val navigationManager: INavigationManager,
) : ViewModel() {

    private val intents = MutableSharedFlow<ChangeExistingPinCodeIntent>()
    private val code = MutableStateFlow("")
    private val step = MutableStateFlow<ChangePinCodeStep>(ChangePinCodeStep.ExistedCode)
    private val error = MutableStateFlow<ChangePinErrorType?>(null)

    private val _showSuccessfulPinSaveFlow = MutableSharedFlow<Unit>()
    val showSuccessfulPinSaveFlow: SharedFlow<Unit>
        get() = _showSuccessfulPinSaveFlow.asSharedFlow()

    val state: StateFlow<ChangeExistingPinCodeUiState> =
        combine(
            step,
            code,
            error,
        ) { step, code, error ->
            when (step) {
                ChangePinCodeStep.ExistedCode ->
                    ChangeExistingPinCodeUiState.Loaded.ExistedCode(
                        pinCode = code,
                        errorType = error,
                    )

                ChangePinCodeStep.NewCode ->
                    ChangeExistingPinCodeUiState.Loaded.NewCode(
                        pinCode = code,
                        errorType = error,
                    )

                is ChangePinCodeStep.RepeatNewCode ->
                    ChangeExistingPinCodeUiState.Loaded.RepeatNewCode(
                        pinCode = code,
                        newCode = step.code,
                        errorType = error,
                    )
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            ChangeExistingPinCodeUiState.Loading,
        )

    init {
        viewModelScope.launch {
            intents.collect { intent -> handleIntent(intent) }
        }
    }

    fun sendIntent(intent: ChangeExistingPinCodeIntent) {
        viewModelScope.launch {
            intents.emit(intent)
        }
    }

    private fun handleIntent(intent: ChangeExistingPinCodeIntent) {
        when (intent) {
            ChangeExistingPinCodeIntent.NavigateBack -> viewModelScope.launch {
                navigationManager.navigateBack()
            }

            is ChangeExistingPinCodeIntent.ProceedButtonClick -> {
                onProceedClicked(intent.code, intent.step)
            }

            is ChangeExistingPinCodeIntent.ChangeCode -> viewModelScope.launch {
                if (intent.code.length <= Constants.PIN_CODE_MAX_DIGITS) {
                    error.emit(null)
                    code.emit(intent.code)
                }
            }
        }
    }

    fun onProceedClicked(
        pinCode: String,
        currentStep: ChangePinCodeStep,
    ) = viewModelScope.launch {
        error.emit(null)
        code.emit("")
        when (currentStep) {
            ChangePinCodeStep.ExistedCode -> verifyExistedPinCode(pinCode)

            ChangePinCodeStep.NewCode -> {
                step.emit(ChangePinCodeStep.RepeatNewCode(pinCode))
            }

            is ChangePinCodeStep.RepeatNewCode -> verifyNewPinCode(
                newPinCode = currentStep.code,
                repeatedNewPinCode = pinCode,
            )
        }
    }

    private suspend fun verifyExistedPinCode(pinCode: String) {
        try {
            val isVerified = verifyPinCodeUseCase(code = pinCode)
            if (isVerified) {
                step.emit(ChangePinCodeStep.NewCode)
            } else {
                error.emit(ChangePinErrorType.WRONG_PIN)
            }
        } catch (_: Exception) {
            error.emit(ChangePinErrorType.UNKNOWN)
        }
    }

    private suspend fun verifyNewPinCode(
        newPinCode: String,
        repeatedNewPinCode: String,
    ) {
        if (newPinCode == repeatedNewPinCode) {
            savePinUseCase(newPinCode)
            _showSuccessfulPinSaveFlow.emit(Unit)
        } else {
            error.emit(ChangePinErrorType.PINS_NOT_MATCH)
        }
    }
}