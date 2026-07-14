package com.employeetracker.ui.screens.staff

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.employeetracker.data.model.PunchType
import com.employeetracker.ui.components.*
import com.employeetracker.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffHomeScreen(
    viewModel: StaffHomeViewModel = hiltViewModel(),
    onNavigateToHistory: () -> Unit,
    onLogout: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        viewModel.updateLocationPermission(fineLocationGranted || coarseLocationGranted)
    }

    LaunchedEffect(Unit) {
        if (!uiState.locationPermissionGranted) {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Employee Tracker") },
                actions = {
                    IconButton(onClick = {
                        viewModel.logout()
                        onLogout()
                    }) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.AccessTime, contentDescription = "Punch") },
                    label = { Text("Punch") },
                    selected = true,
                    onClick = { }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.History, contentDescription = "History") },
                    label = { Text("History") },
                    selected = false,
                    onClick = onNavigateToHistory
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Welcome Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Welcome,",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Text(
                        text = uiState.user?.name ?: "Employee",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "ID: ${uiState.user?.employeeId ?: "N/A"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Location Status
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Location Status",
                            style = MaterialTheme.typography.titleMedium
                        )
                        IconButton(
                            onClick = { viewModel.refreshLocation() },
                            enabled = uiState.locationPermissionGranted
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh Location")
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))

                    if (!uiState.locationPermissionGranted) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                Icons.Default.LocationOff,
                                contentDescription = "No Location",
                                modifier = Modifier.size(48.dp),
                                tint = Error
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Location permission required",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Error
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            ) {
                                Text("Grant Permission")
                            }
                        }
                    } else {
                        LocationStatusIndicator(
                            isWithinRange = uiState.locationState.isWithinRange,
                            distance = uiState.locationState.distanceFromOffice
                        )
                        
                        if (uiState.locationState.distanceFromOffice >= 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Distance: ${String.format("%.1f", uiState.locationState.distanceFromOffice)} meters",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Punch Button
            val canPunchIn = !uiState.hasPunchedIn && uiState.locationState.isWithinRange && uiState.locationPermissionGranted
            val canPunchOut = uiState.hasPunchedIn && !uiState.hasPunchedOut && uiState.locationState.isWithinRange && uiState.locationPermissionGranted

            Box(
                modifier = Modifier
                    .size(220.dp)
                    .background(
                        color = if (canPunchIn) PunchInColor.copy(alpha = 0.1f)
                        else if (canPunchOut) PunchOutColor.copy(alpha = 0.1f)
                        else Color.Gray.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(110.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.hasPunchedOut) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Done",
                            modifier = Modifier.size(64.dp),
                            tint = Success
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Done for today!",
                            style = MaterialTheme.typography.titleMedium,
                            color = Success
                        )
                    }
                } else if (uiState.hasPunchedIn) {
                    PunchButton(
                        text = "PUNCH OUT",
                        onClick = { viewModel.punchOut() },
                        enabled = canPunchOut && !uiState.isPunching,
                        color = PunchOutColor
                    )
                } else {
                    PunchButton(
                        text = "PUNCH IN",
                        onClick = { viewModel.punchIn() },
                        enabled = canPunchIn && !uiState.isPunching,
                        color = PunchInColor
                    )
                }

                if (uiState.isPunching) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                color = Color.Black.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(110.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Today's Status
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Today's Attendance",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (uiState.todayPunches.isEmpty()) {
                        Text(
                            text = "No punch records yet",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        uiState.todayPunches.forEach { punch ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (punch.punchType == PunchType.PUNCH_IN) 
                                            Icons.Default.Login else Icons.Default.Logout,
                                        contentDescription = punch.punchType.name,
                                        tint = if (punch.punchType == PunchType.PUNCH_IN) Success else Error
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (punch.punchType == PunchType.PUNCH_IN) "Punch In" else "Punch Out",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Text(
                                    text = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                                        .format(Date(punch.timestamp)),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
