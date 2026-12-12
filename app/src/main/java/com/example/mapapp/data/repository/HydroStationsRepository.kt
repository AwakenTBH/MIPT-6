package com.example.mapapp.data.repository

import com.example.mapapp.data.auth.AuthRepository
import com.example.mapapp.data.model.HydroStation
import com.example.mapapp.data.network.HydroStationsApi
import kotlinx.coroutines.CancellationException

class UnauthorizedApiAccessException :
    SecurityException("Authentication required before requesting hydrological stations.")

interface HydroStationsRepository {
    suspend fun getHydroStations(): Result<List<HydroStation>>
}

class AuthGatedHydroStationsRepository(
    private val authRepository: AuthRepository,
    private val api: HydroStationsApi
) : HydroStationsRepository {

    override suspend fun getHydroStations(): Result<List<HydroStation>> {
        if (authRepository.currentUser == null) {
            return Result.failure(UnauthorizedApiAccessException())
        }
        return try {
            val stations = api.fetchHydroStations()
            Result.success(stations)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
