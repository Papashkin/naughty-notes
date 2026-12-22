package com.antsfamily.domain

import com.antsfamily.domain.model.UseCaseResult
import com.antsfamily.domain.repository.SettingsRepository
import com.antsfamily.naughtynotes.core.biometrics.AppBiometricManager
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(MockitoJUnitRunner::class)
class GetSecuritySettingsUseCaseTest {

    private val repository: SettingsRepository =
        Mockito.mock(SettingsRepository::class.java)

    private val appBiometricManager: AppBiometricManager =
        Mockito.mock(AppBiometricManager::class.java)

    private lateinit var getSecuritySettingsUseCase: GetSecuritySettingsUseCase

    @Before
    fun setUp() {
        Mockito.`when`(appBiometricManager.isAvailable()).thenReturn(true)
        getSecuritySettingsUseCase = GetSecuritySettingsUseCase(repository, appBiometricManager)
    }

    @Test
    fun `get disabled both PIN and biometrics`() = runTest {
        Mockito.`when`(repository.isPinCodeSet()).thenReturn(false)
        Mockito.`when`(repository.getIsBiometricsEnabled()).thenReturn(false)

        val result = getSecuritySettingsUseCase()

        assert(result is UseCaseResult.Success)
        (result as? UseCaseResult.Success)?.let {
            assertFalse(result.data.isPinEnabled)
            assertTrue(result.data.isBiometricsAvailable)
            assertFalse(result.data.isBiometricsEnabled)
        }
    }

    @Test
    fun `get enabled PIN and disabled biometrics`() = runTest {
        Mockito.`when`(repository.isPinCodeSet()).thenReturn(true)
        Mockito.`when`(repository.getIsBiometricsEnabled()).thenReturn(false)

        val result = getSecuritySettingsUseCase()

        assert(result is UseCaseResult.Success)
        (result as? UseCaseResult.Success)?.let {
            assertTrue(result.data.isPinEnabled)
            assertTrue(result.data.isBiometricsAvailable)
            assertFalse(result.data.isBiometricsEnabled)
        }
    }


    @Test
    fun `get enabled PIN and unavailable biometrics`() = runTest {
        Mockito.`when`(repository.isPinCodeSet()).thenReturn(true)
        Mockito.`when`(appBiometricManager.isAvailable()).thenReturn(false)
        Mockito.`when`(repository.getIsBiometricsEnabled()).thenReturn(false)

        val result = getSecuritySettingsUseCase()

        assert(result is UseCaseResult.Success)
        (result as? UseCaseResult.Success)?.let {
            assertTrue(result.data.isPinEnabled)
            assertFalse(result.data.isBiometricsAvailable)
            assertFalse(result.data.isBiometricsEnabled)
        }
    }

    @Test
    fun `get enabled both PIN and biometrics`() = runTest {
        Mockito.`when`(repository.isPinCodeSet()).thenReturn(true)
        Mockito.`when`(repository.getIsBiometricsEnabled()).thenReturn(true)

        val result = getSecuritySettingsUseCase()

        assert(result is UseCaseResult.Success)
        (result as? UseCaseResult.Success)?.let {
            assertTrue(result.data.isBiometricsAvailable)
            assertTrue(result.data.isBiometricsEnabled)
            assertTrue(result.data.isPinEnabled)
        }
    }

    @Test
    fun `get moves failure`() = runTest {
        Mockito
            .`when`(repository.isPinCodeSet())
            .thenThrow(RuntimeException("error occurred"))

        val result = getSecuritySettingsUseCase()

        assert(result is UseCaseResult.Error)
    }
}