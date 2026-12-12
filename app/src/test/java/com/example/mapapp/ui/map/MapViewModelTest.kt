package com.example.mapapp.ui.map

import com.example.mapapp.data.auth.AuthUser
import com.example.mapapp.data.model.HydroStation
import com.example.mapapp.data.repository.AuthGatedHydroStationsRepository
import com.example.mapapp.testutil.FakeAuthRepository
import com.example.mapapp.testutil.FakeHydroStationsApi
import com.example.mapapp.testutil.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class MapViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sampleStations = listOf(
        HydroStation("nemajunu-vms", "Nemajūnai", "Nemunas", 54.58, 24.12),
        HydroStation("kauno-vms", "Kaunas", "Nemunas", 54.89, 23.90),
        HydroStation("vilniaus-vms", "Vilnius", "Neris", 54.68, 25.27)
    )

    @Test
    fun `does not fetch when user is logged out`() = runTest {
        val authRepo = FakeAuthRepository(initialUser = null)
        val api = FakeHydroStationsApi().apply { stationsToReturn = sampleStations }
        val viewModel = MapViewModel(authRepo, AuthGatedHydroStationsRepository(authRepo, api))

        assertEquals(0, api.fetchCalls)
        assertTrue(viewModel.uiState.value.allStations.isEmpty())
    }

    @Test
    fun `auto-fetches stations on login and supports search and water body filters`() = runTest {
        val authRepo = FakeAuthRepository(initialUser = AuthUser("uid-1", "a@b.com"))
        val api = FakeHydroStationsApi().apply { stationsToReturn = sampleStations }
        val viewModel = MapViewModel(authRepo, AuthGatedHydroStationsRepository(authRepo, api))

        assertEquals(1, api.fetchCalls)
        assertEquals(3, viewModel.uiState.value.filteredStations.size)
        assertEquals(listOf("Nemunas", "Neris"), viewModel.uiState.value.waterBodies)

        viewModel.onWaterBodySelected("Nemunas")
        assertEquals(2, viewModel.uiState.value.filteredStations.size)

        viewModel.onSearchQueryChanged("kau")
        assertEquals(listOf(sampleStations[1]), viewModel.uiState.value.filteredStations)

        viewModel.onStationSelected(sampleStations[1])
        assertEquals(sampleStations[1], viewModel.uiState.value.selectedStation)

        // Filtering out the selected station clears selectedStation
        viewModel.onWaterBodySelected("Neris")
        assertNull(viewModel.uiState.value.selectedStation)
        assertTrue(viewModel.uiState.value.filteredStations.isEmpty())

        viewModel.clearFilters()
        assertEquals(3, viewModel.uiState.value.filteredStations.size)
    }

    @Test
    fun `error state can be retried and logout clears stations`() = runTest {
        val authRepo = FakeAuthRepository(initialUser = AuthUser("uid-1", "a@b.com"))
        val api = FakeHydroStationsApi().apply { errorToThrow = IOException("No internet") }
        val viewModel = MapViewModel(authRepo, AuthGatedHydroStationsRepository(authRepo, api))

        assertEquals("No internet", viewModel.uiState.value.errorMessage)
        assertTrue(viewModel.uiState.value.allStations.isEmpty())

        api.errorToThrow = null
        api.stationsToReturn = sampleStations
        viewModel.refreshStations()

        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals(3, viewModel.uiState.value.allStations.size)

        viewModel.signOut()
        assertEquals(1, authRepo.signOutCalls)
        assertTrue(viewModel.uiState.value.allStations.isEmpty())
    }
}
