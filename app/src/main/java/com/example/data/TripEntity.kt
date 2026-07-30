package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val originName: String,
    val destinationName: String,
    val distanceKm: Double,
    val durationSeconds: Long,
    val fareNio: Double,
    val fareUsd: Double,
    val passengerCount: Int,
    val isNightFare: Boolean,
    val hasLuggage: Boolean,
    val isRainSurcharge: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val taxiCode: String = "TX-042",
    val routePointsJson: String = "[]"
)
