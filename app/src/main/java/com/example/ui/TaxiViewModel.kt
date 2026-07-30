package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.TripEntity
import com.example.data.TripRepository
import com.example.location.TaxiLocationManager
import com.example.model.BilwiLandmark
import com.example.model.BilwiLocations
import com.example.model.LocationPoint
import com.example.model.TariffConfig
import com.example.model.TripState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class TaxiViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TripRepository by lazy {
        val db = AppDatabase.getDatabase(application)
        TripRepository(db.tripDao())
    }

    private val locationManager: TaxiLocationManager by lazy {
        TaxiLocationManager(application)
    }

    val tripHistory: StateFlow<List<TripEntity>> = repository.allTrips
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val totalEarnings: StateFlow<Double?> = repository.totalEarningsNio
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    val tripCount: StateFlow<Int> = repository.tripCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    private val _tripState = MutableStateFlow(TripState())
    val tripState: StateFlow<TripState> = _tripState.asStateFlow()

    private val _tariffConfig = MutableStateFlow(TariffConfig())
    val tariffConfig: StateFlow<TariffConfig> = _tariffConfig.asStateFlow()

    private val _selectedOrigin = MutableStateFlow<BilwiLandmark>(BilwiLocations.LANDMARKS[0])
    val selectedOrigin: StateFlow<BilwiLandmark> = _selectedOrigin.asStateFlow()

    private val _selectedDestination = MutableStateFlow<BilwiLandmark>(BilwiLocations.LANDMARKS[2])
    val selectedDestination: StateFlow<BilwiLandmark> = _selectedDestination.asStateFlow()

    private val _lastCompletedTrip = MutableStateFlow<TripEntity?>(null)
    val lastCompletedTrip: StateFlow<TripEntity?> = _lastCompletedTrip.asStateFlow()

    private var timerJob: Job? = null

    init {
        // Observe current GPS location from location manager
        viewModelScope.launch {
            locationManager.currentLocation.collect { point ->
                if (point != null && _tripState.value.isRunning && !_tripState.value.isPaused) {
                    _tripState.update { current ->
                        val updatedHistory = current.locationHistory + point
                        current.copy(
                            currentSpeedKmh = point.speedKmh,
                            locationHistory = updatedHistory
                        )
                    }
                }
            }
        }
    }

    fun startTrip() {
        val initialPoint = LocationPoint(
            latitude = _selectedOrigin.value.latitude,
            longitude = _selectedOrigin.value.longitude
        )

        _tripState.update {
            TripState(
                isRunning = true,
                isPaused = false,
                startTimeMillis = System.currentTimeMillis(),
                elapsedTimeSeconds = 0,
                distanceKm = 0.0,
                currentSpeedKmh = 0f,
                currentFareNio = _tariffConfig.value.baseRateNio,
                passengerCount = it.passengerCount,
                isNightFare = it.isNightFare,
                hasLuggage = it.hasLuggage,
                isRainSurcharge = it.isRainSurcharge,
                taxiCode = it.taxiCode,
                locationHistory = listOf(initialPoint),
                isSimulatorActive = it.isSimulatorActive
            )
        }

        locationManager.setSimulatorActive(_tripState.value.isSimulatorActive)
        locationManager.startTracking { newPoint, deltaKm ->
            if (_tripState.value.isRunning && !_tripState.value.isPaused) {
                _tripState.update { current ->
                    val newDist = current.distanceKm + deltaKm
                    val newFare = calculateFare(newDist, current.elapsedTimeSeconds)
                    current.copy(
                        distanceKm = newDist,
                        currentFareNio = newFare
                    )
                }
            }
        }

        startTimer()
    }

    fun pauseTrip() {
        _tripState.update { it.copy(isPaused = true) }
    }

    fun resumeTrip() {
        _tripState.update { it.copy(isPaused = false) }
    }

    fun finishTrip() {
        if (!_tripState.value.isRunning) return

        locationManager.stopTracking()
        timerJob?.cancel()

        val state = _tripState.value
        val config = _tariffConfig.value

        val pointsJsonArray = JSONArray()
        state.locationHistory.takeLast(50).forEach { pt ->
            val obj = JSONObject()
            obj.put("lat", pt.latitude)
            obj.put("lng", pt.longitude)
            pointsJsonArray.put(obj)
        }

        val finalFareNio = calculateFare(state.distanceKm, state.elapsedTimeSeconds)
        val finalFareUsd = finalFareNio / config.exchangeRateUsd

        val tripEntity = TripEntity(
            originName = _selectedOrigin.value.name,
            destinationName = _selectedDestination.value.name,
            distanceKm = String.format("%.2f", state.distanceKm).toDouble(),
            durationSeconds = state.elapsedTimeSeconds,
            fareNio = String.format("%.2f", finalFareNio).toDouble(),
            fareUsd = String.format("%.2f", finalFareUsd).toDouble(),
            passengerCount = state.passengerCount,
            isNightFare = state.isNightFare,
            hasLuggage = state.hasLuggage,
            isRainSurcharge = state.isRainSurcharge,
            timestamp = System.currentTimeMillis(),
            taxiCode = state.taxiCode,
            routePointsJson = pointsJsonArray.toString()
        )

        viewModelScope.launch {
            repository.insertTrip(tripEntity)
            _lastCompletedTrip.value = tripEntity
        }

        _tripState.update {
            it.copy(
                isRunning = false,
                isPaused = false,
                currentFareNio = finalFareNio
            )
        }
    }

    fun resetTrip() {
        locationManager.stopTracking()
        timerJob?.cancel()
        _tripState.update { TripState(isSimulatorActive = it.isSimulatorActive) }
        _lastCompletedTrip.value = null
    }

    fun toggleSimulator(active: Boolean) {
        _tripState.update { it.copy(isSimulatorActive = active) }
        locationManager.setSimulatorActive(active)
    }

    fun setPassengerCount(count: Int) {
        _tripState.update { current ->
            val updated = current.copy(passengerCount = count.coerceIn(1, 6))
            val newFare = calculateFare(updated.distanceKm, updated.elapsedTimeSeconds, count, updated.isNightFare, updated.hasLuggage, updated.isRainSurcharge)
            updated.copy(currentFareNio = newFare)
        }
    }

    fun toggleNightFare() {
        _tripState.update { current ->
            val newValue = !current.isNightFare
            val newFare = calculateFare(current.distanceKm, current.elapsedTimeSeconds, current.passengerCount, newValue, current.hasLuggage, current.isRainSurcharge)
            current.copy(isNightFare = newValue, currentFareNio = newFare)
        }
    }

    fun toggleLuggage() {
        _tripState.update { current ->
            val newValue = !current.hasLuggage
            val newFare = calculateFare(current.distanceKm, current.elapsedTimeSeconds, current.passengerCount, current.isNightFare, newValue, current.isRainSurcharge)
            current.copy(hasLuggage = newValue, currentFareNio = newFare)
        }
    }

    fun toggleRainSurcharge() {
        _tripState.update { current ->
            val newValue = !current.isRainSurcharge
            val newFare = calculateFare(current.distanceKm, current.elapsedTimeSeconds, current.passengerCount, current.isNightFare, current.hasLuggage, newValue)
            current.copy(isRainSurcharge = newValue, currentFareNio = newFare)
        }
    }

    fun setOrigin(landmark: BilwiLandmark) {
        _selectedOrigin.value = landmark
    }

    fun setDestination(landmark: BilwiLandmark) {
        _selectedDestination.value = landmark
    }

    fun updateTariffConfig(config: TariffConfig) {
        _tariffConfig.value = config
        // Recalculate fare if trip is currently running
        if (_tripState.value.isRunning) {
            val state = _tripState.value
            val newFare = calculateFare(state.distanceKm, state.elapsedTimeSeconds)
            _tripState.update { it.copy(currentFareNio = newFare) }
        }
    }

    fun deleteHistoryTrip(trip: TripEntity) {
        viewModelScope.launch {
            repository.deleteTrip(trip)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun dismissReceipt() {
        _lastCompletedTrip.value = null
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                if (_tripState.value.isRunning && !_tripState.value.isPaused) {
                    _tripState.update { current ->
                        val newTime = current.elapsedTimeSeconds + 1
                        val newFare = calculateFare(current.distanceKm, newTime)
                        current.copy(
                            elapsedTimeSeconds = newTime,
                            currentFareNio = newFare
                        )
                    }
                }
            }
        }
    }

    fun calculateFare(
        distKm: Double,
        timeSec: Long,
        passengers: Int = _tripState.value.passengerCount,
        night: Boolean = _tripState.value.isNightFare,
        luggage: Boolean = _tripState.value.hasLuggage,
        rain: Boolean = _tripState.value.isRainSurcharge
    ): Double {
        val config = _tariffConfig.value
        val timeMinutes = timeSec / 60.0

        var fare = config.baseRateNio + (distKm * config.ratePerKmNio) + (timeMinutes * config.ratePerMinuteNio)

        // Additional passenger fees (1st passenger included in base fare)
        if (passengers > 1) {
            fare += (passengers - 1) * config.extraPassengerFeeNio
        }

        if (luggage) {
            fare += config.luggageFeeNio
        }

        if (rain) {
            fare += config.rainFeeNio
        }

        if (night) {
            fare *= config.nightMultiplier
        }

        return Math.round(fare * 10.0) / 10.0
    }

    fun calculateEstimate(origin: BilwiLandmark, dest: BilwiLandmark): Pair<Double, Pair<Double, Double>> {
        val distMeters = TaxiLocationManager.calculateDistanceMeters(
            origin.latitude, origin.longitude,
            dest.latitude, dest.longitude
        )
        val distKm = distMeters / 1000.0
        // Approx 30 km/h average speed in town
        val timeMin = (distKm / 30.0) * 60.0
        val estMinFare = calculateFare(distKm, (timeMin * 60).toLong(), passengers = 1, night = false, luggage = false, rain = false)
        val estMaxFare = calculateFare(distKm, (timeMin * 60).toLong(), passengers = 2, night = true, luggage = true, rain = true)

        return Pair(distKm, Pair(estMinFare, estMaxFare))
    }
}
