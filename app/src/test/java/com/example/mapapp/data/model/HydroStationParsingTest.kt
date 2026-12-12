package com.example.mapapp.data.model

import com.example.mapapp.data.network.MeteoHydroStationsApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HydroStationParsingTest {

    @Test
    fun `parses valid hydro stations json and ignores unknown fields`() {
        val rawJson = """
            [
              {
                "code": "nemajunu-vms",
                "name": "Nemajūnai",
                "waterBody": "Nemunas",
                "extraField": "ignored",
                "coordinates": {
                  "latitude": 54.58,
                  "longitude": 24.12
                }
              },
              {
                "code": "no-water-body",
                "name": "Test Station",
                "waterBody": null,
                "coordinates": {
                  "latitude": 55.10,
                  "longitude": 23.90
                }
              },
              {
                "code": "missing-coords",
                "name": "Invalid Station",
                "waterBody": "Neris",
                "coordinates": null
              }
            ]
        """.trimIndent()

        val dtos = MeteoHydroStationsApi.DefaultJson.decodeFromString<List<HydroStationDto>>(rawJson)
        val stations = dtos.mapNotNull { it.toDomainOrNull() }

        assertEquals(2, stations.size)
        assertEquals("nemajunu-vms", stations[0].code)
        assertEquals("Nemajūnai", stations[0].name)
        assertEquals("Nemunas", stations[0].waterBody)
        assertEquals(54.58, stations[0].latitude, 0.0001)
        assertEquals(24.12, stations[0].longitude, 0.0001)

        assertEquals("Unknown", stations[1].waterBody)
        assertNull(dtos[2].toDomainOrNull())
    }
}
