package com.example.mapapp.data.network

import com.example.mapapp.data.model.HydroStation
import com.example.mapapp.data.model.HydroStationDto
import com.example.mapapp.data.model.toDomainOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

interface HydroStationsApi {
    suspend fun fetchHydroStations(): List<HydroStation>
}

class MeteoHydroStationsApi(
    private val client: OkHttpClient,
    private val json: Json = DefaultJson,
    private val endpointUrl: String = HYDRO_STATIONS_URL
) : HydroStationsApi {

    override suspend fun fetchHydroStations(): List<HydroStation> = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(endpointUrl)
            .get()
            .header("Accept", "application/json")
            .build()

        val bodyString = awaitBody(client.newCall(request))
        val dtos = json.decodeFromString<List<HydroStationDto>>(bodyString)
        dtos.mapNotNull { it.toDomainOrNull() }
    }

    private suspend fun awaitBody(call: Call): String = suspendCancellableCoroutine { continuation ->
        continuation.invokeOnCancellation { call.cancel() }
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (continuation.isActive) {
                    continuation.resumeWithException(e)
                }
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { res ->
                    if (!res.isSuccessful) {
                        if (continuation.isActive) {
                            continuation.resumeWithException(
                                IOException("HTTP ${res.code} while fetching hydrological stations")
                            )
                        }
                        return
                    }
                    val body = res.body?.string()
                    if (body.isNullOrBlank()) {
                        if (continuation.isActive) {
                            continuation.resumeWithException(
                                IOException("Empty response from hydrological stations service")
                            )
                        }
                        return
                    }
                    if (continuation.isActive) {
                        continuation.resume(body)
                    }
                }
            }
        })
    }

    companion object {
        const val HYDRO_STATIONS_URL = "https://api.meteo.lt/v1/hydro-stations"

        val DefaultJson = Json {
            ignoreUnknownKeys = true
            isLenient = true
        }
    }
}
