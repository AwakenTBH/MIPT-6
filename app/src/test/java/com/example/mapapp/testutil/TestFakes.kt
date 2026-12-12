package com.example.mapapp.testutil

import com.example.mapapp.data.auth.AuthRepository
import com.example.mapapp.data.auth.AuthUser
import com.example.mapapp.data.model.HydroStation
import com.example.mapapp.data.network.HydroStationsApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val dispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

class FakeAuthRepository(initialUser: AuthUser? = null) : AuthRepository {
    private val _authState = MutableStateFlow(initialUser)
    override val authState: StateFlow<AuthUser?> = _authState.asStateFlow()

    override val currentUser: AuthUser?
        get() = _authState.value

    var signInResult: Result<AuthUser> = Result.success(AuthUser("uid-1", "user@example.com"))
    var registerResult: Result<AuthUser> = Result.success(AuthUser("uid-2", "new@example.com"))
    var signInCalls = 0
    var registerCalls = 0
    var signOutCalls = 0

    override suspend fun signIn(email: String, password: String): Result<AuthUser> {
        signInCalls++
        signInResult.onSuccess { _authState.value = it }
        return signInResult
    }

    override suspend fun register(email: String, password: String): Result<AuthUser> {
        registerCalls++
        registerResult.onSuccess { _authState.value = it }
        return registerResult
    }

    override fun signOut() {
        signOutCalls++
        _authState.value = null
    }

    fun setUser(user: AuthUser?) {
        _authState.value = user
    }
}

class FakeHydroStationsApi : HydroStationsApi {
    var fetchCalls = 0
    var stationsToReturn: List<HydroStation> = emptyList()
    var errorToThrow: Throwable? = null

    override suspend fun fetchHydroStations(): List<HydroStation> {
        fetchCalls++
        errorToThrow?.let { throw it }
        return stationsToReturn
    }
}
