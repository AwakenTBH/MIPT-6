package com.example.mapapp.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mapapp.data.auth.AuthRepository
import com.example.mapapp.data.model.HydroStation
import com.example.mapapp.data.repository.HydroStationsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MapUiState(
    val userEmail: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val allStations: List<HydroStation> = emptyList(),
    val filteredStations: List<HydroStation> = emptyList(),
    val waterBodies: List<String> = emptyList(),
    val selectedWaterBody: String? = null,
    val searchQuery: String = "",
    val selectedStation: HydroStation? = null
)

class MapViewModel(
    private val authRepository: AuthRepository,
    private val stationsRepository: HydroStationsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState(userEmail = authRepository.currentUser?.email))
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private var fetchJob: Job? = null

    init {
        viewModelScope.launch {
            authRepository.authState
                .distinctUntilChangedBy { it?.uid }
                .collect { user ->
                    if (user == null) {
                        fetchJob?.cancel()
                        _uiState.value = MapUiState()
                    } else {
                        _uiState.update { it.copy(userEmail = user.email) }
                        fetchStations()
                    }
                }
        }
    }

    fun refreshStations() {
        fetchStations()
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { state ->
            applyFilters(state.copy(searchQuery = query))
        }
    }

    fun onWaterBodySelected(waterBody: String?) {
        _uiState.update { state ->
            val nextWaterBody = if (state.selectedWaterBody == waterBody) null else waterBody
            applyFilters(state.copy(selectedWaterBody = nextWaterBody))
        }
    }

    fun clearFilters() {
        _uiState.update { state ->
            applyFilters(state.copy(searchQuery = "", selectedWaterBody = null))
        }
    }

    fun onStationSelected(station: HydroStation?) {
        _uiState.update { it.copy(selectedStation = station) }
    }

    fun signOut() {
        fetchJob?.cancel()
        authRepository.signOut()
    }

    private fun fetchStations() {
        if (authRepository.currentUser == null) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "You must be logged in to load stations."
                )
            }
            return
        }

        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = stationsRepository.getHydroStations()
            result.fold(
                onSuccess = { stations ->
                    _uiState.update { state ->
                        val waterBodies = extractWaterBodies(stations)
                        val validSelectedWaterBody = state.selectedWaterBody
                            ?.takeIf { it in waterBodies }
                        applyFilters(
                            state.copy(
                                isLoading = false,
                                errorMessage = null,
                                allStations = stations,
                                waterBodies = waterBodies,
                                selectedWaterBody = validSelectedWaterBody
                            )
                        )
                    }
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message
                                ?: "Failed to load hydrological stations."
                        )
                    }
                }
            )
        }
    }

    private fun applyFilters(state: MapUiState): MapUiState {
        val filtered = filterStations(
            stations = state.allStations,
            searchQuery = state.searchQuery,
            selectedWaterBody = state.selectedWaterBody
        )
        val selectedStillVisible = state.selectedStation?.let { selected ->
            filtered.firstOrNull { it.code == selected.code }
        }
        return state.copy(
            filteredStations = filtered,
            selectedStation = selectedStillVisible
        )
    }

    companion object {
        fun extractWaterBodies(stations: List<HydroStation>): List<String> =
            stations.map { it.waterBody }
                .filter { it.isNotBlank() }
                .distinct()
                .sortedWith(String.CASE_INSENSITIVE_ORDER)

        fun filterStations(
            stations: List<HydroStation>,
            searchQuery: String,
            selectedWaterBody: String?
        ): List<HydroStation> {
            val trimmedQuery = searchQuery.trim()
            return stations.filter { station ->
                val matchesWaterBody =
                    selectedWaterBody == null || station.waterBody == selectedWaterBody
                val matchesQuery =
                    trimmedQuery.isEmpty() || station.name.contains(trimmedQuery, ignoreCase = true)
                matchesWaterBody && matchesQuery
            }
        }

        fun factory(
            authRepository: AuthRepository,
            stationsRepository: HydroStationsRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                MapViewModel(authRepository, stationsRepository) as T
        }
    }
}
