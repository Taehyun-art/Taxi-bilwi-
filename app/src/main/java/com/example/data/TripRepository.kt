package com.example.data

import kotlinx.coroutines.flow.Flow

class TripRepository(private val tripDao: TripDao) {
    val allTrips: Flow<List<TripEntity>> = tripDao.getAllTrips()
    val totalEarningsNio: Flow<Double?> = tripDao.getTotalEarningsNio()
    val tripCount: Flow<Int> = tripDao.getTripCount()

    suspend fun insertTrip(trip: TripEntity): Long = tripDao.insertTrip(trip)

    suspend fun deleteTrip(trip: TripEntity) = tripDao.deleteTrip(trip)

    suspend fun clearHistory() = tripDao.clearAll()
}
