package com.antsfamily.domain

import com.antsfamily.domain.model.UseCaseResult
import com.antsfamily.domain.repository.SettingsRepository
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

    private lateinit var getSecuritySettingsUseCase: GetSecuritySettingsUseCase

    @Before
    fun setUp() {
        getSecuritySettingsUseCase = GetSecuritySettingsUseCase(repository)
    }

    @Test
    fun `get disabled both PIN and biometrics`() = runTest {
        Mockito
            .`when`(repository.isPinCodeSet())
            .thenReturn(false)

        Mockito
            .`when`(repository.getIsBiometricsEnabled())
            .thenReturn(false)

        val result = getSecuritySettingsUseCase()

        assert(result is UseCaseResult.Success)
        (result as? UseCaseResult.Success)?.let {
            assertFalse(result.data.isBiometricsEnabled)
            assertFalse(result.data.isPinEnabled)
        }
    }

    @Test
    fun `get enabled PIN and disabled biometrics`() = runTest {
        Mockito
            .`when`(repository.isPinCodeSet())
            .thenReturn(true)

        Mockito
            .`when`(repository.getIsBiometricsEnabled())
            .thenReturn(false)

        val result = getSecuritySettingsUseCase()

        assert(result is UseCaseResult.Success)
        (result as? UseCaseResult.Success)?.let {
            assertFalse(result.data.isBiometricsEnabled)
            assertTrue(result.data.isPinEnabled)
        }
    }

    @Test
    fun `get enabled both PIN and biometrics`() = runTest {
        Mockito
            .`when`(repository.isPinCodeSet())
            .thenReturn(true)

        Mockito
            .`when`(repository.getIsBiometricsEnabled())
            .thenReturn(true)

        val result = getSecuritySettingsUseCase()

        assert(result is UseCaseResult.Success)
        (result as? UseCaseResult.Success)?.let {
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