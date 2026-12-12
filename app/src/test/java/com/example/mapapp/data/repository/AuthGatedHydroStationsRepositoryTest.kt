package com.example.mapapp.data.repository

import com.example.mapapp.data.auth.AuthUser
import com.example.mapapp.data.model.HydroStation
import com.example.mapapp.testutil.FakeAuthRepository
import com.example.mapapp.testutil.FakeHydroStationsApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class AuthGatedHydroStationsRepositoryTest {

    @Test
    fun `blocks API request when user is not logged in`() = runTest {
        val authRepo = FakeAuthRepository(initialUser = null)
        val api = FakeHydroStationsApi()
        val repository = AuthGatedHydroStationsRepository(authRepo, api)

        val result = repository.getHydroStations()

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is UnauthorizedApiAccessException)
        assertEquals(0, api.fetchCalls)
    }

    @Test
    fun `fetches stations when user is logged in`() = runTest {
        val authRepo = FakeAuthRepository(initialUser = AuthUser("uid-1", "test@example.com"))
        val expected = listOf(
            HydroStation("nemajunu-vms", "Nemajūnai", "Nemunas", 54.58, 24.12)
        )
        val api = FakeHydroStationsApi().apply { stationsToReturn = expected }
        val repository = AuthGatedHydroStationsRepository(authRepo, api)

        val result = repository.getHydroStations()

        assertTrue(result.isSuccess)
        assertEquals(expected, result.getOrNull())
        assertEquals(1, api.fetchCalls)
    }

    @Test
    fun `returns failure when API throws`() = runTest {
        val authRepo = FakeAuthRepository(initialUser = AuthUser("uid-1", "test@example.com"))
        val api = FakeHydroStationsApi().apply { errorToThrow = IOException("Timeout") }
        val repository = AuthGatedHydroStationsRepository(authRepo, api)

        val result = repository.getHydroStations()

        assertTrue(result.isFailure)
        assertEquals("Timeout", result.exceptionOrNull()?.message)
    }
}
