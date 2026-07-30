package com.example.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import com.example.model.LocationPoint
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class TaxiLocationManager(private val context: Context) {

    private val fusedLocationClient: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    private val locationManager: LocationManager by lazy {
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    }

    private val _currentLocation = MutableStateFlow<LocationPoint?>(null)
    val currentLocation: StateFlow<LocationPoint?> = _currentLocation.asStateFlow()

    private val _isSimulating = MutableStateFlow(true)
    val isSimulating: StateFlow<Boolean> = _isSimulating.asStateFlow()

    private var simulatorJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    // Pre-defined Bilwi route points for simulation (Aeropuerto -> Parque -> Muelle -> Hospital -> URACCAN)
    private val simWaypoints = listOf(
        LocationPoint(14.0456, -83.3881, speedKmh = 28f), // Aeropuerto
        LocationPoint(14.0435, -83.3860, speedKmh = 35f), // Av Aeropuerto
        LocationPoint(14.0410, -83.3840, speedKmh = 32f), // Entrada Central
        LocationPoint(14.0385, -83.3822, speedKmh = 25f), // Parque Central
        LocationPoint(14.0360, -83.3840, speedKmh = 20f), // Mercado
        LocationPoint(14.0340, -83.3800, speedKmh = 30f), // Bajada Muelle
        LocationPoint(14.0321, -83.3761, speedKmh = 15f), // Muelle
        LocationPoint(14.0350, -83.3780, speedKmh = 28f), // Retorno
        LocationPoint(14.0410, -83.3895, speedKmh = 35f), // Hospital Nuevo
        LocationPoint(14.0480, -83.3830, speedKmh = 40f), // BICU
        LocationPoint(14.0532, -83.3790, speedKmh = 38f)  // URACCAN
    )

    private var simIndex = 0
    private var simStepProgress = 0f

    private var locationCallback: LocationCallback? = null

    fun setSimulatorActive(active: Boolean) {
        _isSimulating.value = active
    }

    @SuppressLint("MissingPermission")
    fun startTracking(onLocationUpdate: (LocationPoint, Double) -> Unit) {
        simIndex = 0
        simStepProgress = 0f

        if (_isSimulating.value) {
            startSimulation(onLocationUpdate)
        } else {
            startRealGpsTracking(onLocationUpdate)
        }
    }

    private fun startSimulation(onLocationUpdate: (LocationPoint, Double) -> Unit) {
        stopTracking()
        simulatorJob = scope.launch {
            var lastLat = simWaypoints[0].latitude
            var lastLng = simWaypoints[0].longitude

            _currentLocation.value = simWaypoints[0]

            while (true) {
                delay(1200)

                val startPoint = simWaypoints[simIndex]
                val endPoint = simWaypoints[(simIndex + 1) % simWaypoints.size]

                simStepProgress += 0.15f
                if (simStepProgress >= 1.0f) {
                    simStepProgress = 0f
                    simIndex = (simIndex + 1) % simWaypoints.size
                }

                // Interpolate
                val currentLat = startPoint.latitude + (endPoint.latitude - startPoint.latitude) * simStepProgress
                val currentLng = startPoint.longitude + (endPoint.longitude - startPoint.longitude) * simStepProgress
                val speed = startPoint.speedKmh + (endPoint.speedKmh - startPoint.speedKmh) * simStepProgress

                val newPoint = LocationPoint(currentLat, currentLng, System.currentTimeMillis(), speed)
                val distMeters = calculateDistanceMeters(lastLat, lastLng, currentLat, currentLng)
                val distKm = distMeters / 1000.0

                lastLat = currentLat
                lastLng = currentLng

                _currentLocation.value = newPoint
                onLocationUpdate(newPoint, distKm)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun startRealGpsTracking(onLocationUpdate: (LocationPoint, Double) -> Unit) {
        stopTracking()
        var lastLocation: Location? = null

        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000)
            .setMinUpdateIntervalMillis(1000)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                for (location in result.locations) {
                    val speedKmh = if (location.hasSpeed()) location.speed * 3.6f else 0f
                    val newPoint = LocationPoint(
                        latitude = location.latitude,
                        longitude = location.longitude,
                        timestamp = location.time,
                        speedKmh = speedKmh
                    )

                    var deltaKm = 0.0
                    if (lastLocation != null) {
                        deltaKm = lastLocation!!.distanceTo(location).toDouble() / 1000.0
                    }
                    lastLocation = location

                    _currentLocation.value = newPoint
                    onLocationUpdate(newPoint, deltaKm)
                }
            }
        }

        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback!!,
                Looper.getMainLooper()
            )
        } catch (e: Exception) {
            // Fallback to simulator if GPS fails or lacks permission
            startSimulation(onLocationUpdate)
        }
    }

    fun stopTracking() {
        simulatorJob?.cancel()
        simulatorJob = null
        locationCallback?.let {
            fusedLocationClient.removeLocationUpdates(it)
        }
        locationCallback = null
    }

    companion object {
        fun calculateDistanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
            val r = 6371000.0 // Earth radius in meters
            val dLat = Math.toRadians(lat2 - lat1)
            val dLon = Math.toRadians(lon2 - lon1)
            val a = sin(dLat / 2) * sin(dLat / 2) +
                    cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                    sin(dLon / 2) * sin(dLon / 2)
            val c = 2 * atan2(sqrt(a), sqrt(1 - a))
            return r * c
        }
    }
}
