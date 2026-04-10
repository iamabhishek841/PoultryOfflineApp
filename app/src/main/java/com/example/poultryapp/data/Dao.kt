package com.example.poultryapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PoultryDao {
    // User Operations
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    suspend fun getUser(userId: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int

    @Update
    suspend fun updateUser(user: UserEntity)

    // Loading Session Operations
    @Insert
    suspend fun insertLoadingSession(session: LoadingSessionEntity): Long

    @Update
    suspend fun updateLoadingSession(session: LoadingSessionEntity)

    @Delete
    suspend fun deleteLoadingSession(session: LoadingSessionEntity)

    @Query("SELECT * FROM loading_sessions ORDER BY startTime DESC")
    fun observeLoadingSessions(): Flow<List<LoadingSessionEntity>>

    @Query("SELECT * FROM loading_sessions WHERE id = :id LIMIT 1")
    suspend fun getLoadingSession(id: Long): LoadingSessionEntity?

    @Query("SELECT * FROM loading_sessions WHERE id = :id")
    fun observeLoadingSession(id: Long): Flow<LoadingSessionEntity?>

    @Query("SELECT * FROM loading_sessions WHERE startTime BETWEEN :from AND :to AND status = 'COMPLETED' ORDER BY startTime DESC")
    suspend fun getSessionsInRange(from: Long, to: Long): List<LoadingSessionEntity>

    @Query("SELECT * FROM loading_sessions WHERE id IN (:ids) ORDER BY startTime DESC")
    suspend fun getSessionsByIds(ids: List<Long>): List<LoadingSessionEntity>

    // Vehicle Operations
    @Insert
    suspend fun insertVehicle(vehicle: VehicleEntity): Long

    @Update
    suspend fun updateVehicle(vehicle: VehicleEntity)

    @Query("SELECT * FROM vehicles WHERE loadingSessionId = :sessionId ORDER BY createdAt ASC")
    fun observeVehiclesBySession(sessionId: Long): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicles WHERE loadingSessionId = :sessionId ORDER BY createdAt ASC")
    suspend fun getVehiclesBySession(sessionId: Long): List<VehicleEntity>

    @Query("SELECT * FROM vehicles WHERE id = :id LIMIT 1")
    suspend fun getVehicle(id: Long): VehicleEntity?

    @Query("SELECT * FROM vehicles WHERE id = :id")
    fun observeVehicle(id: Long): Flow<VehicleEntity?>

    @Query("SELECT COUNT(*) FROM vehicles WHERE loadingSessionId = :sessionId")
    suspend fun getVehicleCountInSession(sessionId: Long): Int

    // Weight Entry Operations
    @Insert
    suspend fun insertWeightEntry(entry: WeightEntryEntity): Long

    @Update
    suspend fun updateWeightEntry(entry: WeightEntryEntity)

    @Delete
    suspend fun deleteWeightEntry(entry: WeightEntryEntity)

    @Query("SELECT * FROM weight_entries WHERE vehicleId = :vehicleId ORDER BY serialNo ASC")
    fun observeWeightEntries(vehicleId: Long): Flow<List<WeightEntryEntity>>

    @Query("SELECT * FROM weight_entries WHERE vehicleId = :vehicleId ORDER BY serialNo ASC")
    suspend fun getWeightEntriesByVehicle(vehicleId: Long): List<WeightEntryEntity>

    @Transaction
    suspend fun updateVehicleAndSessionTotals(vehicleId: Long) {
        val vehicle = getVehicle(vehicleId) ?: return
        val entries = getWeightEntriesByVehicle(vehicleId)
        val vTotalWeight = entries.sumOf { it.weightKg }
        val vTotalBirds = entries.size * vehicle.birdsPerLoad
        val overallAvg = if (vTotalBirds > 0) vTotalWeight / vTotalBirds else 0.0
        
        val updatedVehicle = vehicle.copy(
            totalEntries = entries.size,
            totalBirds = vTotalBirds,
            totalWeight = vTotalWeight,
            overallAverage = overallAvg
        )
        updateVehicle(updatedVehicle)

        val sessionId = vehicle.loadingSessionId
        val session = getLoadingSession(sessionId) ?: return
        val allVehicles = getVehiclesBySession(sessionId)
        
        // Sum all vehicles in the session (including the one just updated)
        val sTotalBirds = allVehicles.sumOf { if (it.id == vehicleId) vTotalBirds else it.totalBirds }
        val sTotalWeight = allVehicles.sumOf { if (it.id == vehicleId) vTotalWeight else it.totalWeight }
        
        updateLoadingSession(session.copy(
            totalVehicles = allVehicles.size,
            totalBirds = sTotalBirds,
            totalWeight = sTotalWeight
        ))
    }

    @Transaction
    suspend fun finalizeLoadingSession(sessionId: Long) {
        val session = getLoadingSession(sessionId) ?: return
        val vehicles = getVehiclesBySession(sessionId)
        
        val totalBirds = vehicles.sumOf { it.totalBirds }
        val totalWeight = vehicles.sumOf { it.totalWeight }
        
        updateLoadingSession(session.copy(
            endTime = System.currentTimeMillis(),
            totalVehicles = vehicles.size,
            totalBirds = totalBirds,
            totalWeight = totalWeight,
            status = "COMPLETED"
        ))
    }
}
