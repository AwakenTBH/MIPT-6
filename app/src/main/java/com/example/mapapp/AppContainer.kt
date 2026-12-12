package com.example.mapapp

import com.example.mapapp.data.auth.AuthRepository
import com.example.mapapp.data.auth.FirebaseAuthRepository
import com.example.mapapp.data.network.HydroStationsApi
import com.example.mapapp.data.network.MeteoHydroStationsApi
import com.example.mapapp.data.repository.AuthGatedHydroStationsRepository
import com.example.mapapp.data.repository.HydroStationsRepository
import com.google.firebase.auth.FirebaseAuth
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class AppContainer {
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    val authRepository: AuthRepository by lazy {
        FirebaseAuthRepository(FirebaseAuth.getInstance())
    }

    private val hydroStationsApi: HydroStationsApi by lazy {
        MeteoHydroStationsApi(client = okHttpClient)
    }

    val hydroStationsRepository: HydroStationsRepository by lazy {
        AuthGatedHydroStationsRepository(
            authRepository = authRepository,
            api = hydroStationsApi
        )
    }
}
