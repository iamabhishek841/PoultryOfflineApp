package com.example.poultryapp.repository

import com.example.poultryapp.data.*
import kotlinx.coroutines.flow.Flow

class PoultryRepository(private val dao: PoultryDao) {

    // User Operations
    suspend fun insertUser(user: UserEntity) = dao.insertUser(user)
    suspend fun getUser(userId: String) = dao.getUser(userId)
    suspend fun getUserCount() = dao.getUserCount()
    suspend fun updateUser(user: UserEntity) = dao.updateUser(user)

    // Loading Session Operations
    suspend fun startSession(session: LoadingSessionEntity) = dao.insertLoadingSession(session)
    fun observeSessions(): Flow<List<LoadingSessionEntity>> = dao.observeLoadingSessions()
    fun observeSession(id: Long): Flow<LoadingSessionEntity?> = dao.observeLoadingSession(id)
    suspend fun getSession(id: Long) = dao.getLoadingSession(id)
    suspend fun finalizeSession(sessionId: Long) = dao.finalizeLoadingSession(sessionId)
    suspend fun getSessionsInRange(from: Long, to: Long) = dao.getSessionsInRange(from, to)
    suspend fun getSessionsByIds(ids: List<Long>) = dao.getSessionsByIds(ids)
    suspend fun deleteSession(session: LoadingSessionEntity) = dao.deleteLoadingSession(session)

    // Vehicle Operations
    suspend fun addVehicle(vehicle: VehicleEntity): Long {
        val count = dao.getVehicleCountInSession(vehicle.loadingSessionId)
        val title = "Vehicle ${count + 1}"
        val id = dao.insertVehicle(vehicle.copy(vehicleTitle = title))
        // Update session totals when vehicle is added
        val session = dao.getLoadingSession(vehicle.loadingSessionId)
        if (session != null) {
            dao.updateLoadingSession(session.copy(totalVehicles = count + 1))
        }
        return id
    }
    fun observeVehicles(sessionId: Long) = dao.observeVehiclesBySession(sessionId)
    suspend fun getVehicles(sessionId: Long) = dao.getVehiclesBySession(sessionId)
    suspend fun getVehicle(id: Long) = dao.getVehicle(id)
    fun observeVehicle(id: Long) = dao.observeVehicle(id)

    // Weight Entry Operations
    suspend fun addWeightEntry(entry: WeightEntryEntity) {
        dao.insertWeightEntry(entry)
        dao.updateVehicleAndSessionTotals(entry.vehicleId)
    }
    suspend fun updateWeightEntry(entry: WeightEntryEntity) {
        dao.updateWeightEntry(entry)
        dao.updateVehicleAndSessionTotals(entry.vehicleId)
    }
    suspend fun deleteWeightEntry(entry: WeightEntryEntity) {
        dao.deleteWeightEntry(entry)
        dao.updateVehicleAndSessionTotals(entry.vehicleId)
    }
    fun observeWeightEntries(vehicleId: Long) = dao.observeWeightEntries(vehicleId)
    suspend fun getWeightEntries(vehicleId: Long) = dao.getWeightEntriesByVehicle(vehicleId)
}
