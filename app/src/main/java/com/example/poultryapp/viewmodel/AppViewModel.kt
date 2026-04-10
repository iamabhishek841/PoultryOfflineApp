package com.example.poultryapp.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.poultryapp.data.*
import com.example.poultryapp.repository.PoultryRepository
import com.example.poultryapp.util.PdfGenerator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

data class UiMessage(val text: String, val pdfFile: File? = null)

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PoultryRepository(AppDatabase.getInstance(application).poultryDao())

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _hasUser = MutableStateFlow(false)
    val hasUser: StateFlow<Boolean> = _hasUser.asStateFlow()

    private val _message = MutableStateFlow<UiMessage?>(null)
    val message: StateFlow<UiMessage?> = _message.asStateFlow()

    val sessions: StateFlow<List<LoadingSessionEntity>> = repository.observeSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        checkUserExists()
    }

    private fun checkUserExists() {
        viewModelScope.launch {
            val count = repository.getUserCount()
            _hasUser.value = count > 0
        }
    }

    fun register(farmName: String, userId: String, pass: String, confirmPass: String, pin: String, onSuccess: () -> Unit) {
        if (pass != confirmPass) {
            _message.value = UiMessage("Passwords do not match")
            return
        }
        viewModelScope.launch {
            try {
                val user = UserEntity(
                    farmName = farmName,
                    userId = userId,
                    passwordHash = pass,
                    resetPin = pin,
                    createdAt = System.currentTimeMillis()
                )
                repository.insertUser(user)
                _hasUser.value = true
                onSuccess()
            } catch (e: Exception) {
                _message.value = UiMessage("User ID already exists")
            }
        }
    }

    fun login(userId: String, pass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val user = repository.getUser(userId)
            if (user != null && user.passwordHash == pass) {
                _currentUser.value = user
                _isLoggedIn.value = true
                onSuccess()
            } else {
                _message.value = UiMessage("Invalid credentials")
            }
        }
    }

    fun logout(onSuccess: () -> Unit) {
        _isLoggedIn.value = false
        _currentUser.value = null
        onSuccess()
    }

    fun resetPassword(userId: String, pin: String, newPass: String, confirmPass: String, onSuccess: () -> Unit) {
        if (newPass != confirmPass) {
            _message.value = UiMessage("Passwords do not match")
            return
        }
        viewModelScope.launch {
            val user = repository.getUser(userId)
            if (user != null && user.resetPin == pin) {
                repository.updateUser(user.copy(passwordHash = newPass))
                onSuccess()
            } else {
                _message.value = UiMessage("Invalid User ID or Reset PIN")
            }
        }
    }

    fun startSession(onSuccess: (Long) -> Unit) {
        viewModelScope.launch {
            val session = LoadingSessionEntity(
                sessionDate = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date()),
                startTime = System.currentTimeMillis(),
                createdByUserId = _currentUser.value?.userId ?: ""
            )
            val id = repository.startSession(session)
            onSuccess(id)
        }
    }

    fun addVehicle(sessionId: Long, vehicleNumber: String, birdsPerLoad: Int, onSuccess: (Long) -> Unit) {
        viewModelScope.launch {
            val vehicle = VehicleEntity(
                loadingSessionId = sessionId,
                vehicleTitle = "", // repository handles title generation
                vehicleNumber = vehicleNumber,
                birdsPerLoad = birdsPerLoad,
                createdAt = System.currentTimeMillis()
            )
            val id = repository.addVehicle(vehicle)
            onSuccess(id)
        }
    }

    fun addWeight(vehicleId: Long, weight: Double, birdsPerLoad: Int) {
        viewModelScope.launch {
            val entries = repository.getWeightEntries(vehicleId)
            val entry = WeightEntryEntity(
                vehicleId = vehicleId,
                serialNo = entries.size + 1,
                weightKg = weight,
                averageWeight = weight / birdsPerLoad,
                createdAt = System.currentTimeMillis()
            )
            repository.addWeightEntry(entry)
        }
    }

    fun updateWeight(entry: WeightEntryEntity, newWeight: Double, birdsPerLoad: Int) {
        viewModelScope.launch {
            repository.updateWeightEntry(entry.copy(
                weightKg = newWeight,
                averageWeight = newWeight / birdsPerLoad
            ))
        }
    }

    fun deleteWeight(entry: WeightEntryEntity) {
        viewModelScope.launch {
            repository.deleteWeightEntry(entry)
            // Re-index serial numbers
            val entries = repository.getWeightEntries(entry.vehicleId)
            entries.forEachIndexed { index, e ->
                repository.updateWeightEntry(e.copy(serialNo = index + 1))
            }
        }
    }

    fun finishLoading(sessionId: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.finalizeSession(sessionId)
            val session = repository.getSession(sessionId)
            val vehicles = repository.getVehicles(sessionId)
            val vehicleDataList = vehicles.map { vehicle ->
                Pair(vehicle, repository.getWeightEntries(vehicle.id))
            }
            if (session != null) {
                val file = PdfGenerator.generateSessionReport(getApplication(), _currentUser.value, session, vehicleDataList)
                if (file != null) {
                    _message.value = UiMessage("PDF Generated Successfully", file)
                } else {
                    _message.value = UiMessage("Failed to generate PDF")
                }
            }
            onSuccess()
        }
    }

    fun generateMultiSessionReport(sessionIds: List<Long>, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val sessions = repository.getSessionsByIds(sessionIds)
            val allData = sessions.map { session ->
                val vehicles = repository.getVehicles(session.id)
                val vehicleData = vehicles.map { v ->
                    Pair(v, repository.getWeightEntries(v.id))
                }
                session to vehicleData
            }
            val file = PdfGenerator.generateCombinedReport(getApplication(), _currentUser.value, allData)
            if (file != null) {
                _message.value = UiMessage("Combined PDF Generated Successfully", file)
            } else {
                _message.value = UiMessage("Failed to generate PDF")
            }
            onSuccess()
        }
    }

    fun generateDateRangeReport(from: Long, to: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val sessions = repository.getSessionsInRange(from, to)
            if (sessions.isEmpty()) {
                _message.value = UiMessage("No sessions found in this range")
                onSuccess()
                return@launch
            }
            val allData = sessions.map { session ->
                val vehicles = repository.getVehicles(session.id)
                val vehicleData = vehicles.map { v ->
                    Pair(v, repository.getWeightEntries(v.id))
                }
                session to vehicleData
            }
            val file = PdfGenerator.generateCombinedReport(getApplication(), _currentUser.value, allData)
            if (file != null) {
                _message.value = UiMessage("Range PDF Generated Successfully", file)
            } else {
                _message.value = UiMessage("Failed to generate PDF")
            }
            onSuccess()
        }
    }

    fun sharePdf(file: File) {
        val context = getApplication<Application>()
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Share Report")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    fun openPdf(file: File) {
        val context = getApplication<Application>()
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            _message.value = UiMessage("No PDF viewer found")
        }
    }

    fun deleteSession(sessionId: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val session = repository.getSession(sessionId)
            if (session != null) {
                repository.deleteSession(session)
            }
            onSuccess()
        }
    }

    fun observeVehicles(sessionId: Long) = repository.observeVehicles(sessionId)
    fun observeVehicle(id: Long) = repository.observeVehicle(id)
    fun observeSession(id: Long) = repository.observeSession(id)
    fun observeWeightEntries(vehicleId: Long) = repository.observeWeightEntries(vehicleId)

    fun clearMessage() {
        _message.value = null
    }
}
