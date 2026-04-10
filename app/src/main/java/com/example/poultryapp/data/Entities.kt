package com.example.poultryapp.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "users", indices = [Index(value = ["userId"], unique = true)])
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val farmName: String,
    val userId: String,
    val passwordHash: String,
    val resetPin: String,
    val createdAt: Long
)

@Entity(tableName = "loading_sessions")
data class LoadingSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionDate: String,
    val startTime: Long,
    val endTime: Long? = null,
    val totalVehicles: Int = 0,
    val totalBirds: Int = 0,
    val totalWeight: Double = 0.0,
    val status: String = "IN_PROGRESS", // IN_PROGRESS, COMPLETED
    val createdByUserId: String
)

@Entity(
    tableName = "vehicles",
    foreignKeys = [
        ForeignKey(
            entity = LoadingSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["loadingSessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("loadingSessionId")]
)
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val loadingSessionId: Long,
    val vehicleTitle: String, // Vehicle 1, Vehicle 2, etc.
    val vehicleNumber: String,
    val birdsPerLoad: Int,
    val totalEntries: Int = 0,
    val totalBirds: Int = 0,
    val totalWeight: Double = 0.0,
    val overallAverage: Double = 0.0,
    val createdAt: Long
)

@Entity(
    tableName = "weight_entries",
    foreignKeys = [
        ForeignKey(
            entity = VehicleEntity::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("vehicleId")]
)
data class WeightEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val serialNo: Int,
    val weightKg: Double,
    val averageWeight: Double,
    val createdAt: Long
)
