package com.example.poultryapp.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.poultryapp.data.LoadingSessionEntity
import com.example.poultryapp.data.WeightEntryEntity
import com.example.poultryapp.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.*

// --- Reusable Components ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumTopAppBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val gradient = Brush.horizontalGradient(
        colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)
    )
    TopAppBar(
        title = { Text(title, color = Color.White, fontWeight = FontWeight.Bold) },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        modifier = Modifier.background(gradient)
    )
}

@Composable
fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(8.dp))
        Text(text = "$label: ", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun SummaryCard(
    title: String,
    icon: ImageVector,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

// --- Screens ---

@Composable
fun RegisterScreen(onRegister: (String, String, String, String, String) -> Unit, onBack: () -> Unit) {
    var farmName by remember { mutableStateOf("") }
    var userId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var resetPin by remember { mutableStateOf("") }

    FormPage("Register Farm", onBack) {
        OutlinedTextField(value = farmName, onValueChange = { farmName = it }, label = { Text("Farm Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        OutlinedTextField(value = userId, onValueChange = { userId = it }, label = { Text("User ID") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), shape = RoundedCornerShape(12.dp))
        OutlinedTextField(value = confirmPassword, onValueChange = { confirmPassword = it }, label = { Text("Confirm Password") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), shape = RoundedCornerShape(12.dp))
        OutlinedTextField(value = resetPin, onValueChange = { resetPin = it }, label = { Text("Reset PIN (4 digits)") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(12.dp))
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { onRegister(farmName, userId, password, confirmPassword, resetPin) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) { Text("Register", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun LoginScreen(onLogin: (String, String) -> Unit, onNavigateToRegister: () -> Unit, onNavigateToReset: () -> Unit, hasUser: Boolean) {
    var userId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    FormPage("Sign In", null) {
        Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(100.dp).padding(bottom = 24.dp), tint = MaterialTheme.colorScheme.primary)
        OutlinedTextField(value = userId, onValueChange = { userId = it }, label = { Text("User ID") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), shape = RoundedCornerShape(12.dp))
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { onLogin(userId, password) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) { Text("Login", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
        
        if (!hasUser) {
            TextButton(onClick = onNavigateToRegister, modifier = Modifier.padding(top = 8.dp)) { Text("No account? Register Farm") }
        }
        TextButton(onClick = onNavigateToReset) { Text("Forgot Password?") }
    }
}

@Composable
fun ResetPasswordScreen(onReset: (String, String, String, String) -> Unit, onBack: () -> Unit) {
    var userId by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }

    FormPage("Reset Password", onBack) {
        OutlinedTextField(value = userId, onValueChange = { userId = it }, label = { Text("User ID") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        OutlinedTextField(value = pin, onValueChange = { pin = it }, label = { Text("Reset PIN") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(12.dp))
        OutlinedTextField(value = newPassword, onValueChange = { newPassword = it }, label = { Text("New Password") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), shape = RoundedCornerShape(12.dp))
        OutlinedTextField(value = confirmNewPassword, onValueChange = { confirmNewPassword = it }, label = { Text("Confirm New Password") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), shape = RoundedCornerShape(12.dp))
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { onReset(userId, pin, newPassword, confirmNewPassword) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) { Text("Reset Password", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(onStartSession: () -> Unit, onHistory: () -> Unit, onReports: () -> Unit, onLogout: () -> Unit) {
    Scaffold(
        topBar = {
            PremiumTopAppBar(
                title = "Poultry Loading",
                actions = { IconButton(onClick = onLogout) { Icon(Icons.Default.ExitToApp, "Logout", tint = Color.White) } }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(24.dp).fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Button(
                onClick = onStartSession,
                modifier = Modifier.fillMaxWidth().height(80.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(12.dp))
                Text("Start New Session", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(24.dp))
            OutlinedButton(
                onClick = onHistory,
                modifier = Modifier.fillMaxWidth().height(80.dp),
                shape = RoundedCornerShape(16.dp),
                border = ButtonDefaults.outlinedButtonBorder(true).copy(width = 2.dp)
            ) {
                Icon(Icons.Default.History, null, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(12.dp))
                Text("Session History", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(24.dp))
            OutlinedButton(
                onClick = onReports,
                modifier = Modifier.fillMaxWidth().height(80.dp),
                shape = RoundedCornerShape(16.dp),
                border = ButtonDefaults.outlinedButtonBorder(true).copy(width = 2.dp)
            ) {
                Icon(Icons.Default.PictureAsPdf, null, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(12.dp))
                Text("Reports", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun StartSessionScreen(onStart: () -> Unit, onBack: () -> Unit) {
    val date = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
    val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())

    FormPage("New Session", onBack) {
        SummaryCard("Session Details", Icons.Default.Info, MaterialTheme.colorScheme.primaryContainer) {
            InfoRow(Icons.Default.DateRange, "Date", date)
            InfoRow(Icons.Default.Timer, "Time", time)
        }
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) { Text("Start Loading", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionScreen(
    sessionId: Long,
    viewModel: AppViewModel,
    onAddVehicle: () -> Unit,
    onOpenVehicle: (Long) -> Unit,
    onDone: () -> Unit,
    onBack: () -> Unit
) {
    val session by viewModel.observeSession(sessionId).collectAsState(initial = null)
    val vehicles by viewModel.observeVehicles(sessionId).collectAsState(initial = emptyList())
    var showExitDialog by remember { mutableStateOf(false) }

    BackHandler {
        showExitDialog = true
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Exit Session?") },
            text = { Text("Do you want to save this session as a draft or discard it entirely?") },
            confirmButton = {
                Button(onClick = {
                    showExitDialog = false
                    onBack()
                }) { Text("Save & Exit") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        viewModel.deleteSession(sessionId) {
                            showExitDialog = false
                            onBack()
                        }
                    }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { 
                        Text("Discard") 
                    }
                    TextButton(onClick = { showExitDialog = false }) { Text("Cancel") }
                }
            }
        )
    }

    Scaffold(
        topBar = { PremiumTopAppBar("Loading Session", onBack = { showExitDialog = true }) }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            session?.let { s ->
                SummaryCard("Current Session", Icons.Default.Assessment, MaterialTheme.colorScheme.secondaryContainer) {
                    InfoRow(Icons.Default.CalendarToday, "Date", s.sessionDate)
                    InfoRow(Icons.Default.Schedule, "Started", SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(s.startTime)))
                }
            }
            
            Spacer(Modifier.height(16.dp))
            Text("Vehicles List", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            
            LazyColumn(Modifier.weight(1f).padding(vertical = 8.dp)) {
                items(vehicles) { vehicle ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onOpenVehicle(vehicle.id) },
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        ListItem(
                            headlineContent = { Text("${vehicle.vehicleTitle} - ${vehicle.vehicleNumber}", fontWeight = FontWeight.Bold) },
                            supportingContent = {
                                Column {
                                    Text("Birds/Load: ${vehicle.birdsPerLoad} | Entries: ${vehicle.totalEntries}")
                                    Text("Total Birds: ${vehicle.totalBirds} | Weight: ${String.format("%.2f", vehicle.totalWeight)} kg")
                                }
                            },
                            trailingContent = { Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.primary) }
                        )
                    }
                }
            }
            
            Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onAddVehicle,
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Add Vehicle", fontWeight = FontWeight.Bold) }
                
                Button(
                    onClick = { viewModel.finishLoading(sessionId, onDone) },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) { Text("Finish & Export", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
fun StartVehicleScreen(onStart: (String, Int) -> Unit, onBack: () -> Unit) {
    var vehicleNumber by remember { mutableStateOf("") }
    var birdsPerLoad by remember { mutableStateOf("") }

    FormPage("Add Vehicle", onBack) {
        OutlinedTextField(value = vehicleNumber, onValueChange = { vehicleNumber = it }, label = { Text("Vehicle Number (e.g. AB 1234)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        OutlinedTextField(value = birdsPerLoad, onValueChange = { birdsPerLoad = it }, label = { Text("Birds Per Load (Fixed)") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(12.dp))
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = { onStart(vehicleNumber, birdsPerLoad.toIntOrNull() ?: 0) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) { Text("Start Entering Weights", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleEntryScreen(
    vehicleId: Long,
    viewModel: AppViewModel,
    onBack: () -> Unit
) {
    val vehicle by viewModel.observeVehicle(vehicleId).collectAsState(initial = null)
    val entries by viewModel.observeWeightEntries(vehicleId).collectAsState(initial = emptyList())
    var weightInput by remember { mutableStateOf("") }
    var editingEntry by remember { mutableStateOf<WeightEntryEntity?>(null) }

    Scaffold(
        topBar = { PremiumTopAppBar(vehicle?.let { "${it.vehicleTitle} Entries" } ?: "Vehicle Entry", onBack) }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            vehicle?.let { v ->
                SummaryCard("Vehicle Summary", Icons.Default.LocalShipping, MaterialTheme.colorScheme.surfaceVariant) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            InfoRow(Icons.Default.Numbers, "No", v.vehicleNumber)
                            InfoRow(Icons.Default.Pets, "Birds/Load", v.birdsPerLoad.toString())
                        }
                        Column {
                            InfoRow(Icons.Default.Layers, "Entries", v.totalEntries.toString())
                            InfoRow(Icons.Default.Calculate, "Total Birds", v.totalBirds.toString())
                        }
                    }
                }
            }
            
            Spacer(Modifier.height(16.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text(if (editingEntry == null) "Enter Weight (kg)" else "Edit Weight (kg)") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.width(12.dp))
                Button(
                    onClick = {
                        weightInput.toDoubleOrNull()?.let { weight ->
                            if (editingEntry == null) {
                                viewModel.addWeight(vehicleId, weight, vehicle?.birdsPerLoad ?: 1)
                            } else {
                                viewModel.updateWeight(editingEntry!!, weight, vehicle?.birdsPerLoad ?: 1)
                                editingEntry = null
                            }
                            weightInput = ""
                        }
                    },
                    modifier = Modifier.height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) { Text(if (editingEntry == null) "ADD" else "UPDATE") }
                
                if (editingEntry != null) {
                    IconButton(onClick = { 
                        editingEntry = null
                        weightInput = ""
                    }) {
                        Icon(Icons.Default.Close, "Cancel Edit")
                    }
                }
            }
            
            Spacer(Modifier.height(16.dp))
            Text("Weight Entries", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            
            LazyColumn(Modifier.weight(1f).padding(vertical = 8.dp)) {
                items(entries) { entry ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        ListItem(
                            headlineContent = { Text("${entry.serialNo}. ${entry.weightKg} kg", fontWeight = FontWeight.Bold) },
                            supportingContent = { Text("Avg: ${String.format("%.2f", entry.averageWeight)} kg/bird") },
                            trailingContent = {
                                Row {
                                    IconButton(onClick = { 
                                        editingEntry = entry
                                        weightInput = entry.weightKg.toString()
                                    }) { 
                                        Icon(Icons.Default.Edit, "Edit", tint = MaterialTheme.colorScheme.primary) 
                                    }
                                    IconButton(onClick = { viewModel.deleteWeight(entry) }) { 
                                        Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error) 
                                    }
                                }
                            }
                        )
                    }
                }
            }
            
            SummaryCard("Live Totals", Icons.Default.Functions, MaterialTheme.colorScheme.primaryContainer) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Total Weight", style = MaterialTheme.typography.labelMedium)
                        Text("${String.format("%.2f", vehicle?.totalWeight ?: 0.0)} kg", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Overall Avg", style = MaterialTheme.typography.labelMedium)
                        Text("${String.format("%.2f", vehicle?.overallAverage ?: 0.0)} kg", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth().height(56.dp).padding(top = 8.dp), shape = RoundedCornerShape(12.dp)) { 
                Text("Save & Back", fontWeight = FontWeight.Bold) 
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(viewModel: AppViewModel, onOpenSession: (Long, String) -> Unit, onBack: () -> Unit) {
    val sessions by viewModel.sessions.collectAsState()
    var selectedSessionIds by remember { mutableStateOf(setOf<Long>()) }
    val isSelectionMode = selectedSessionIds.isNotEmpty()

    Scaffold(
        topBar = {
            if (isSelectionMode) {
                TopAppBar(
                    title = { Text("${selectedSessionIds.size} Selected", color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = { selectedSessionIds = emptySet() }) {
                            Icon(Icons.Default.Close, "Cancel Selection", tint = Color.White)
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            viewModel.generateMultiSessionReport(selectedSessionIds.toList()) {
                                selectedSessionIds = emptySet()
                            }
                        }) {
                            Icon(Icons.Default.PictureAsPdf, "Combine PDF", tint = Color.White)
                        }
                        IconButton(onClick = {
                            if (selectedSessionIds.size == sessions.size) {
                                selectedSessionIds = emptySet()
                            } else {
                                selectedSessionIds = sessions.map { it.id }.toSet()
                            }
                        }) {
                            Icon(if (selectedSessionIds.size == sessions.size) Icons.Default.Deselect else Icons.Default.SelectAll, "Select All", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
                )
            } else {
                PremiumTopAppBar("Session History", onBack)
            }
        }
    ) { padding ->
        if (sessions.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No sessions found", style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
            }
        } else {
            LazyColumn(Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
                items(sessions) { session ->
                    val isSelected = selectedSessionIds.contains(session.id)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable {
                                if (isSelectionMode) {
                                    selectedSessionIds = if (isSelected) selectedSessionIds - session.id else selectedSessionIds + session.id
                                } else {
                                    onOpenSession(session.id, session.status)
                                }
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        ListItem(
                            headlineContent = { 
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Session: ${session.sessionDate}", fontWeight = FontWeight.Bold)
                                    if (session.status == "IN_PROGRESS") {
                                        Spacer(Modifier.width(8.dp))
                                        Surface(
                                            color = MaterialTheme.colorScheme.errorContainer,
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                "DRAFT",
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                    }
                                }
                            },
                            supportingContent = { Text("Vehicles: ${session.totalVehicles} | Birds: ${session.totalBirds} | Weight: ${String.format("%.2f", session.totalWeight)} kg") },
                            trailingContent = {
                                if (isSelectionMode) {
                                    Checkbox(checked = isSelected, onCheckedChange = {
                                        selectedSessionIds = if (isSelected) selectedSessionIds - session.id else selectedSessionIds + session.id
                                    })
                                } else {
                                    Icon(Icons.Default.ChevronRight, null)
                                }
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit
) {
    val sessions by viewModel.sessions.collectAsState()
    var selectedSessionIds by remember { mutableStateOf(setOf<Long>()) }
    var showDatePicker by remember { mutableStateOf(false) }
    
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = { PremiumTopAppBar("Reporting", onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            Text("Multi-Session Combined Report", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Select sessions to combine into one report:", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            
            LazyColumn(Modifier.weight(1f).padding(vertical = 12.dp)) {
                items(sessions) { session ->
                    val isSelected = selectedSessionIds.contains(session.id)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                selectedSessionIds = if (isSelected) selectedSessionIds - session.id else selectedSessionIds + session.id
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        ListItem(
                            headlineContent = { Text("Date: ${session.sessionDate}", fontWeight = FontWeight.Bold) },
                            supportingContent = { Text("Vehicles: ${session.totalVehicles} | Birds: ${session.totalBirds}") },
                            trailingContent = {
                                Checkbox(checked = isSelected, onCheckedChange = {
                                    selectedSessionIds = if (isSelected) selectedSessionIds - session.id else selectedSessionIds + session.id
                                })
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                        )
                    }
                }
            }
            
            Button(
                onClick = {
                    if (selectedSessionIds.isNotEmpty()) {
                        viewModel.generateMultiSessionReport(selectedSessionIds.toList()) {
                            selectedSessionIds = emptySet()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = selectedSessionIds.isNotEmpty()
            ) {
                Icon(Icons.Default.PictureAsPdf, null)
                Spacer(Modifier.width(8.dp))
                Text("Generate Combined Report")
            }
            
            Spacer(Modifier.height(16.dp))
            
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.DateRange, null)
                Spacer(Modifier.width(8.dp))
                Text("Select Date Range")
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val start = datePickerState.selectedStartDateMillis
                    val end = datePickerState.selectedEndDateMillis
                    if (start != null && end != null) {
                        viewModel.generateDateRangeReport(start, end) {
                            showDatePicker = false
                        }
                    }
                }) { Text("Generate") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DateRangePicker(state = datePickerState, modifier = Modifier.weight(1f))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionSummaryScreen(sessionId: Long, viewModel: AppViewModel, onBack: () -> Unit) {
    val session by viewModel.observeSession(sessionId).collectAsState(initial = null)
    val vehicles by viewModel.observeVehicles(sessionId).collectAsState(initial = emptyList())

    Scaffold(
        topBar = { PremiumTopAppBar("Session Summary", onBack) }
    ) { padding ->
        LazyColumn(Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            session?.let { s ->
                item {
                    SummaryCard("Session Info", Icons.Default.Info, MaterialTheme.colorScheme.secondaryContainer) {
                        InfoRow(Icons.Default.Event, "Date", s.sessionDate)
                        InfoRow(Icons.Default.AccessTime, "Duration", "${SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(s.startTime))} - ${s.endTime?.let { SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(it)) } ?: "Running"}")
                    }
                }
            }
            
            item { 
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Vehicles Summary", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
                    Button(
                    onClick = {
                        session?.let { s ->
                            viewModel.finishLoading(s.id) {} 
                        }
                    }) {
                        Icon(Icons.Default.Share, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("PDF")
                    }
                }
            }
            
            items(vehicles) { vehicle ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${vehicle.vehicleTitle} (${vehicle.vehicleNumber})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text("${String.format("%.2f", vehicle.totalWeight)} kg", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        HorizontalDivider(Modifier.padding(vertical = 8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Birds/Load: ${vehicle.birdsPerLoad}", style = MaterialTheme.typography.bodySmall)
                                Text("Total Birds: ${vehicle.totalBirds}", style = MaterialTheme.typography.bodySmall)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Total Entries: ${vehicle.totalEntries}", style = MaterialTheme.typography.bodySmall)
                                Text("Avg: ${String.format("%.2f", vehicle.overallAverage)} kg/bird", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            
            item {
                Spacer(Modifier.height(24.dp))
                SummaryCard("FINAL SESSION TOTALS", Icons.Default.Summarize, MaterialTheme.colorScheme.primary) {
                    Column {
                        FinalTotalRow("Total Vehicles", "${session?.totalVehicles ?: 0}")
                        FinalTotalRow("Total Birds", "${session?.totalBirds ?: 0}")
                        FinalTotalRow("Total Weight", "${String.format("%.2f", session?.totalWeight ?: 0.0)} kg")
                    }
                }
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) { Text("Back to Dashboard", fontWeight = FontWeight.Bold) }
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun FinalTotalRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.White, style = MaterialTheme.typography.titleMedium)
        Text(value, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormPage(title: String, onBack: (() -> Unit)?, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(
        topBar = { PremiumTopAppBar(title, onBack) }
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(24.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
    }
}
