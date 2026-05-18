package com.example.grameenlight

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.*
import com.example.grameenlight.data.Complaint
import com.example.grameenlight.data.Pole
import com.example.grameenlight.data.PoleStatus
import com.example.grameenlight.data.RepairStatus
import com.example.grameenlight.ui.theme.GrameenLightTheme
import com.example.grameenlight.viewmodel.LightViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GrameenLightTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: LightViewModel = viewModel()) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    var loggedInUser by remember { mutableStateOf("User") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        val showBottomBar = currentRoute != "login" && currentRoute != "about"

        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar {
                        NavigationBarItem(
                            selected = currentRoute == "map",
                            onClick = {
                                navController.navigate("map") {
                                    popUpTo("map") { inclusive = true }
                                }
                            },
                            icon = { Icon(Icons.Default.Map, contentDescription = "Pole Map") },
                            label = { Text("Pole Map") }
                        )
                        NavigationBarItem(
                            selected = currentRoute == "tracker",
                            onClick = { navController.navigate("tracker") },
                            icon = { Icon(Icons.AutoMirrored.Filled.Assignment, contentDescription = "Repair Tracker") },
                            label = { Text("Tracker") }
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "login",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable("login") { 
                    LoginScreen(onLoginSuccess = { userEmail ->
                        loggedInUser = if (userEmail.contains("@")) userEmail.split("@")[0] else userEmail
                        if (loggedInUser.isBlank()) loggedInUser = "User"
                        navController.navigate("map") {
                            popUpTo("login") { inclusive = true }
                        }
                    })
                }
                composable("map") { PoleMapScreen(viewModel, navController, loggedInUser) }
                composable("tracker") { RepairTrackerScreen(viewModel) }
                composable("about") { AboutScreen(onBack = { navController.popBackStack() }) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(onLoginSuccess: (String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    
    var selectedState by remember { mutableStateOf("Andhra Pradesh") }
    var selectedDistrict by remember { mutableStateOf("Guntur") }
    var selectedTaluk by remember { mutableStateOf("Guntur") }
    var selectedGramaPanchayath by remember { mutableStateOf("Guntur") }

    val districts = listOf("Guntur", "Vijayawada", "Visakhapatnam", "Nellore")
    val taluks = listOf("Guntur", "Tenali", "Narasaraopet", "Bapatla")
    val panchayaths = listOf("Guntur", "Panchayath 2", "Panchayath 3")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        item {
            Spacer(modifier = Modifier.height(48.dp))
            Icon(
                Icons.Default.Bolt,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Grameen Smart Light",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Rural Infrastructure Management",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            LocationDropdown("State", selectedState, listOf("Andhra Pradesh", "Karnataka")) { selectedState = it }
            LocationDropdown("District", selectedDistrict, districts) { selectedDistrict = it }
            LocationDropdown("Taluk", selectedTaluk, taluks) { selectedTaluk = it }
            LocationDropdown("Grama Panchayath", selectedGramaPanchayath, panchayaths) { selectedGramaPanchayath = it }

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { onLoginSuccess(email) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Login with Email", fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f))
                Text(
                    text = " OR ",
                    modifier = Modifier.padding(horizontal = 8.dp),
                    color = Color.Gray,
                    fontSize = 12.sp
                )
                HorizontalDivider(modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = { onLoginSuccess("Google User") },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color.LightGray)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.AccountCircle,
                        contentDescription = "Google Icon",
                        modifier = Modifier.size(20.dp),
                        tint = Color.Unspecified
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Sign in with Google", color = Color.Black)
                }
            }
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationDropdown(
    label: String,
    selectedOption: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        OutlinedTextField(
            readOnly = true,
            value = selectedOption,
            onValueChange = { },
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { selectionOption ->
                DropdownMenuItem(
                    text = { Text(text = selectionOption) },
                    onClick = {
                        onOptionSelected(selectionOption)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun PoleMapScreen(viewModel: LightViewModel, navController: NavController, userName: String) {
    val poles by viewModel.allPoles.collectAsState()
    var selectedPole by remember { mutableStateOf<Pole?>(null) }
    var showDetailDialog by remember { mutableStateOf(false) }

    val workingCount = poles.count { it.status == PoleStatus.WORKING }
    val fusedCount = poles.count { it.status == PoleStatus.FUSED }
    val dayOnCount = poles.count { it.status == PoleStatus.BURNING_IN_DAY }
    val totalCount = poles.size

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Grameen-Light", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(24.dp))
                Text(userName, modifier = Modifier.padding(start = 4.dp), fontSize = 16.sp)
                Spacer(Modifier.width(20.dp))
                Icon(Icons.Default.DarkMode, contentDescription = null, modifier = Modifier.size(24.dp))
                Text("Night", modifier = Modifier.padding(start = 4.dp), fontSize = 16.sp)
            }
        }

        Spacer(Modifier.height(8.dp))

        // Location Breadcrumb
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.Red, modifier = Modifier.size(18.dp))
            Text(
                "Guntur | Guntur | Guntur | Andhra Pradesh",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        Spacer(Modifier.height(20.dp))

        // Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Pole Map", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 16.sp, modifier = Modifier.clickable { })
            Text("Repair Tracker", color = Color.Gray, fontSize = 16.sp, modifier = Modifier.clickable { navController.navigate("tracker") })
            Text("Energy", color = Color.Gray, fontSize = 16.sp, modifier = Modifier.clickable { })
            Text("About", color = Color.Gray, fontSize = 16.sp, modifier = Modifier.clickable { navController.navigate("about") })
        }

        HorizontalDivider(Modifier.padding(vertical = 12.dp))

        // Stats Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                StatItem(workingCount.toString(), "Working", Color(0xFF4CAF50))
                StatItem(fusedCount.toString(), "Fused", Color(0xFFF44336))
                StatItem(dayOnCount.toString(), "Day-On", Color(0xFFFFEB3B))
                StatItem(totalCount.toString(), "Total", Color.LightGray)
            }
        }

        Spacer(Modifier.height(20.dp))

        // Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LegendItem("Working", Color(0xFF4CAF50))
            LegendItem("Fused", Color(0xFFF44336))
            LegendItem("On in Day", Color(0xFFFFEB3B))
            LegendItem("Unknown", Color.LightGray)
        }

        Spacer(Modifier.height(20.dp))
        Text("Tap any pole dot to file a report", fontSize = 14.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, color = Color.Gray)
        Spacer(Modifier.height(12.dp))

        // Grid of Poles
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            items(poles) { pole ->
                val statusColor = when (pole.status) {
                    PoleStatus.WORKING -> Color(0xFF4CAF50)
                    PoleStatus.FUSED -> Color(0xFFF44336)
                    PoleStatus.BURNING_IN_DAY -> Color(0xFFFFEB3B)
                    PoleStatus.LOW_BATTERY -> Color(0xFFFF9800)
                    PoleStatus.SENSOR_FAULT -> Color(0xFF9C27B0)
                }

                Column(
                    modifier = Modifier
                        .clickable {
                            selectedPole = pole
                            showDetailDialog = true
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(statusColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if(pole.motionDetected) Icons.AutoMirrored.Filled.DirectionsRun else Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = if (pole.status == PoleStatus.BURNING_IN_DAY) Color.Black else Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Pole ${pole.id}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showDetailDialog && selectedPole != null) {
        AlertDialog(
            onDismissRequest = { showDetailDialog = false },
            title = { Text("Pole Node: ${selectedPole?.id}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DetailRow(Icons.Default.BatteryChargingFull, "Battery", "${selectedPole?.batteryPercentage}%")
                    DetailRow(Icons.Default.WbSunny, "Light Level", "${selectedPole?.luxLevel?.toInt()} lx")
                    DetailRow(Icons.Default.Thermostat, "Node Temp", "${selectedPole?.internalTemp}°C")
                    HorizontalDivider()
                    Text("Report Status Update:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showDetailDialog = false }) { Text("Cancel") }
            },
            dismissButton = {
                Column(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    StatusButton("Report Working", Color(0xFF4CAF50)) {
                        viewModel.reportStatus(selectedPole!!.id, PoleStatus.WORKING)
                        showDetailDialog = false
                    }
                    StatusButton("Report Fused", Color(0xFFF44336)) {
                        viewModel.reportStatus(selectedPole!!.id, PoleStatus.FUSED)
                        showDetailDialog = false
                    }
                    StatusButton("Report Day-On", Color(0xFFFFEB3B)) {
                        viewModel.reportStatus(selectedPole!!.id, PoleStatus.BURNING_IN_DAY)
                        showDetailDialog = false
                    }
                }
            }
        )
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("About Grameen Light", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Social-Impact Initiative",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Grameen Light is a social-impact initiative aimed at addressing the lack of reliable electricity in rural communities by providing affordable, solar-powered LED lighting solutions. The project focuses on empowering households, students, and small businesses that currently depend on unsafe kerosene lamps.\n\nBy combining renewable energy technology with community-based micro-financing, Grameen Light ensures accessibility and sustainability. Its portable and rechargeable units extend working hours, improve education by enabling nighttime study, and reduce health risks from toxic fumes.\n\nBeyond technology, the project emphasizes training and local entrepreneurship, creating a self-sustaining ecosystem where communities manage and maintain their own energy solutions. In essence, Grameen Light is not just about illumination—it is about enabling opportunity, safety, and progress in underserved regions.",
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Justify
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Empowering Communities through Sustainable Energy.",
            fontSize = 14.sp,
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
            color = Color.Gray,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun StatItem(count: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(count, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
        Text(label, fontSize = 14.sp, color = Color.Gray)
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(12.dp).background(color, CircleShape))
        Text(label, fontSize = 14.sp, modifier = Modifier.padding(start = 6.dp))
    }
}

@Composable
fun DetailRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(8.dp))
        Text("$label: ", fontSize = 14.sp)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun StatusButton(label: String, color: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = if(color == Color(0xFFFFEB3B)) Color.Black else Color.White)
    ) {
        Text(label, fontSize = 14.sp)
    }
}

@Composable
fun RepairTrackerScreen(viewModel: LightViewModel) {
    val complaints by viewModel.allComplaints.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Repair Tracker", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Predictive Maintenance Logs", fontSize = 12.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(16.dp))
        
        if (complaints.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No repair logs found.")
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(complaints) { complaint ->
                    SmartComplaintItem(complaint)
                }
            }
        }
    }
}

@Composable
fun SmartComplaintItem(complaint: Complaint) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Ticket: ${complaint.complaintId}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Node: ${complaint.poleId}", fontSize = 12.sp)
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = when(complaint.repairStatus) {
                        RepairStatus.PENDING -> Color(0xFFFFA500)
                        RepairStatus.ASSIGNED -> Color(0xFF2196F3)
                        RepairStatus.FIXED -> Color(0xFF4CAF50)
                    }
                ) {
                    Text(
                        complaint.repairStatus.name, 
                        color = Color.White, 
                        fontSize = 10.sp, 
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.05f), RoundedCornerShape(4.dp))
                    .padding(8.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF9C27B0))
                        Spacer(Modifier.width(4.dp))
                        Text("AI Prediction:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Text(
                        text = complaint.aiDiagnostic ?: "Analyzing pattern...",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
