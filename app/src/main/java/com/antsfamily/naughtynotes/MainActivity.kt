package com.antsfamily.naughtynotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antsfamily.naughtynotes.design.navigation.INavigationManager
import com.antsfamily.naughtynotes.design.navigation.Navigator
import com.antsfamily.naughtynotes.presentation.notification.NotificationHelper
import com.antsfamily.naughtynotes.ui.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var navigationManager: INavigationManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MainContent(navigationManager)
        }
    }
}

@Composable
fun MainContent(
    navigationManager: INavigationManager,
    viewModel: MainViewModel = hiltViewModel(),
) {
    val state = viewModel.state.collectAsStateWithLifecycle()

    AppTheme(state.value) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Navigator(navigationManager)
            NotificationHelper(
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}
