package com.antsfamily.naughtynotes.design.navigation

import kotlinx.coroutines.flow.SharedFlow


sealed class NavigationCommand {
    data class NavigateTo(
        val destination: Route,
        val launchSingleTop: Boolean = false,
        val popUpToDestination: Route? = null,
        val inclusive: Boolean = false,
        val popUpToTop: Boolean = false,
    ) : NavigationCommand()

    data object PopBackStack : NavigationCommand()
}

interface INavigationManager {
    val commands: SharedFlow<NavigationCommand>

    suspend fun navigateTo(
        destination: Route,
        launchSingleTop: Boolean = false,
        popUpToDestination: Route? = null,
        inclusive: Boolean = false,
        popUpToTop: Boolean = false,
    )

    suspend fun navigateBack()
}