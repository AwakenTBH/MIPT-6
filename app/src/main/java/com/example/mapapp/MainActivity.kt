package com.example.mapapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mapapp.ui.auth.AuthScreen
import com.example.mapapp.ui.auth.AuthViewModel
import com.example.mapapp.ui.map.MapScreen
import com.example.mapapp.ui.map.MapViewModel
import com.example.mapapp.ui.theme.MapAppTheme

class MainActivity : ComponentActivity() {
    private val appContainer by lazy { (application as MapAppApplication).appContainer }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MapAppTheme {
                MapAppRoot(appContainer = appContainer)
            }
        }
    }
}

@Composable
private fun MapAppRoot(appContainer: AppContainer) {
    val authRepository = remember(appContainer) { appContainer.authRepository }
    val currentUser by authRepository.authState.collectAsStateWithLifecycle()

    if (currentUser == null) {
        val authViewModel: AuthViewModel = viewModel(
            factory = AuthViewModel.factory(authRepository)
        )
        AuthScreen(viewModel = authViewModel)
    } else {
        val mapViewModel: MapViewModel = viewModel(
            factory = MapViewModel.factory(
                authRepository = authRepository,
                stationsRepository = appContainer.hydroStationsRepository
            )
        )
        MapScreen(viewModel = mapViewModel)
    }
}
