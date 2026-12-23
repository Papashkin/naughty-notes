package com.antsfamily.naughtynotes.design.navigation

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NavigationManagerImpl @Inject constructor(): INavigationManager {

    private val _commands = MutableSharedFlow<NavigationCommand>(
        extraBufferCapacity = 64
    )
    override val commands: SharedFlow<NavigationCommand> = _commands.asSharedFlow()

    override suspend fun navigateTo(
        destination: Route,
        launchSingleTop: Boolean,
        popUpToDestination: Route?,
        inclusive: Boolean,
        popUpToTop: Boolean
    ) {
        _commands.emit(
            NavigationCommand.NavigateTo(
                destination = destination,
                launchSingleTop = launchSingleTop,
                popUpToDestination = popUpToDestination,
                inclusive = inclusive,
                popUpToTop = popUpToTop,
            )
        )
    }

    override suspend fun navigateBack() {
        _commands.emit(NavigationCommand.PopBackStack)
    }
}
