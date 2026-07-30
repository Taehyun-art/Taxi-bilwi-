package com.example.model

data class LocationPoint(
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val speedKmh: Float = 0f
)

data class BilwiLandmark(
    val id: String,
    val name: String,
    val zoneName: String,
    val latitude: Double,
    val longitude: Double,
    val description: String = ""
)

data class TariffConfig(
    val baseRateNio: Double = 25.0,        // Tarifa base estándar urbana en Bilwi
    val ratePerKmNio: Double = 15.0,       // Costo por kilómetro
    val ratePerMinuteNio: Double = 2.0,    // Costo por minuto
    val nightMultiplier: Double = 1.3,     // 30% recargo nocturno (8pm - 5am)
    val extraPassengerFeeNio: Double = 10.0,// Por pasajero adicional
    val luggageFeeNio: Double = 15.0,      // Por equipaje pesado
    val rainFeeNio: Double = 10.0,         // Recargo por lluvia costera
    val exchangeRateUsd: Double = 36.65    // Tipo de cambio C$ a USD
)

data class TripState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val startTimeMillis: Long = 0,
    val elapsedTimeSeconds: Long = 0,
    val distanceKm: Double = 0.0,
    val currentSpeedKmh: Float = 0f,
    val currentFareNio: Double = 25.0,
    val passengerCount: Int = 1,
    val isNightFare: Boolean = false,
    val hasLuggage: Boolean = false,
    val isRainSurcharge: Boolean = false,
    val taxiCode: String = "TX-042",
    val driverName: String = "Don Carlos - Taxi Bilwi",
    val locationHistory: List<LocationPoint> = emptyList(),
    val isSimulatorActive: Boolean = true
)

object BilwiLocations {
    val LANDMARKS = listOf(
        BilwiLandmark("aero", "Aeropuerto Puerto Cabezas (PUZ)", "Zona Aeropuerto", 14.0456, -83.3881, "Terminal de vuelos locales"),
        BilwiLandmark("muelle", "Muelle Municipal / Punta Fría", "Zona del Muelle", 14.0321, -83.3761, "Puerto de carga y pesca"),
        BilwiLandmark("parque", "Parque Central / Alcaldía", "Barrio El Central", 14.0385, -83.3822, "Centro histórico y comercio"),
        BilwiLandmark("mercado", "Mercado Municipal", "Barrio El Central", 14.0360, -83.3840, "Sector comercial principal"),
        BilwiLandmark("hospital", "Hospital Regional Nuevo", "Barrio San Pedro", 14.0410, -83.3895, "Atención médica regional"),
        BilwiLandmark("uraccan", "Universidad URACCAN", "Barrio Kamla Norte", 14.0532, -83.3790, "Recinto universitario principal"),
        BilwiLandmark("bicu", "Universidad BICU", "Barrio Span", 14.0480, -83.3830, "Bluefields Indian & Caribbean University"),
        BilwiLandmark("kamla", "Barrio Kamla / Lamlaya", "Periferia Sur", 14.0210, -83.3950, "Comunidad y muelle de cabotaje"),
        BilwiLandmark("sanpedro", "Barrio San Pedro", "Zona San Pedro", 14.0430, -83.3810, "Sector residencial"),
        BilwiLandmark("santaines", "Barrio Santa Inés", "Zona Norte", 14.0460, -83.3920, "Entrada principal a Bilwi")
    )
}
