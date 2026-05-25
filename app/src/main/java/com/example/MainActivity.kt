package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.BackHandler
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                DentiConnectApp()
            }
        }
    }
}

@Composable
fun DentiConnectApp() {
    val viewModel: AppViewModel = viewModel()
    
    // Manage active tab
    var currentTab by remember { mutableStateOf("feeds") } // "feeds", "directory", "calendar", "saas", "admin", "chat"
    var lastActiveTab by remember { mutableStateOf("feeds") }

    // Dynamic banner tracking
    val activeBanner by viewModel.activeBannerNotification.collectAsState()
    
    // Notification overlay list toggle drawer
    var showNotifLogs by remember { mutableStateOf(false) }
    val notifications by viewModel.notificationsList.collectAsState()

    val loggedInUserType by viewModel.loggedInUserType.collectAsState()

    // Custom back routing ensures user doesn't exit activity accidentally on back gesture
    BackHandler(enabled = loggedInUserType != null && ((currentTab != "feeds" && currentTab != "client_feed") || showNotifLogs)) {
        if (showNotifLogs) {
            showNotifLogs = false
        } else if (currentTab == "chat") {
            currentTab = lastActiveTab
        } else {
            currentTab = if (loggedInUserType == "client") "client_feed" else "feeds"
        }
    }

    // Redirect tabs if they are disallowed for the active role
    LaunchedEffect(loggedInUserType) {
        if (loggedInUserType == "company" && currentTab == "calendar") {
            currentTab = "saas"
        } else if (loggedInUserType == "employee" && currentTab == "admin") {
            currentTab = "feeds"
        } else if (loggedInUserType == "client") {
            currentTab = "client_feed"
        }
    }

    // Slide-down reactive timer logic to clear alerts after 4.5 seconds
    LaunchedEffect(activeBanner) {
        if (activeBanner != null) {
            kotlinx.coroutines.delay(4500)
            viewModel.clearActiveAlertBanner()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (loggedInUserType == null) {
            LoginScreen(viewModel = viewModel)
        } else {
            Scaffold(
                bottomBar = {
                    // Hide bottom nav bar if inside full screen chat container
                    if (currentTab != "chat") {
                        NavigationBar(
                            tonalElevation = 4.dp,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            if (loggedInUserType == "client") {
                                // 1. Publicidad & Promos
                                NavigationBarItem(
                                    selected = currentTab == "client_feed",
                                    onClick = { currentTab = "client_feed" },
                                    icon = { Icon(Icons.Filled.Campaign, contentDescription = "Publicidad") },
                                    label = { Text("Publicidad", fontSize = 10.sp) }
                                )

                                // 2. Directorio Clínico
                                NavigationBarItem(
                                    selected = currentTab == "client_directory",
                                    onClick = { currentTab = "client_directory" },
                                    icon = { Icon(Icons.Filled.Search, contentDescription = "Clínicas") },
                                    label = { Text("Clínicas/Doctores", fontSize = 10.sp) }
                                )

                                // 3. Pago Móvil / Citas
                                NavigationBarItem(
                                    selected = currentTab == "client_payments",
                                    onClick = { currentTab = "client_payments" },
                                    icon = { Icon(Icons.Filled.AccountBalanceWallet, contentDescription = "Pago Móvil") },
                                    label = { Text("Pago Móvil", fontSize = 10.sp) }
                                )
                            } else {
                                // Home Tab (Always visible, B2B adapted labels)
                                NavigationBarItem(
                                    selected = currentTab == "feeds",
                                    onClick = { currentTab = "feeds" },
                                    icon = { Icon(Icons.Filled.DynamicFeed, contentDescription = "Feed") },
                                    label = { Text(if (loggedInUserType == "company") "Comunicados" else "Inicio", fontSize = 10.sp) }
                                )

                                // Roster/Colleagues view
                                NavigationBarItem(
                                    selected = currentTab == "directory",
                                    onClick = { currentTab = "directory" },
                                    icon = { Icon(Icons.Filled.People, contentDescription = "Personal") },
                                    label = { Text(if (loggedInUserType == "company") "Mi Staff" else "Coworkers", fontSize = 10.sp) }
                                )

                                // Agenda / Calendar (Only for employees, to coordinate meetings)
                                if (loggedInUserType == "employee") {
                                    NavigationBarItem(
                                        selected = currentTab == "calendar",
                                        onClick = { currentTab = "calendar" },
                                        icon = { Icon(Icons.Filled.CalendarMonth, contentDescription = "Agenda") },
                                        label = { Text("Mi Agenda", fontSize = 10.sp) }
                                    )
                                }

                                // SaaS Telemetry Info
                                NavigationBarItem(
                                    selected = currentTab == "saas",
                                    onClick = { currentTab = "saas" },
                                    icon = { Icon(Icons.Filled.Business, contentDescription = "SaaS") },
                                    label = { Text("Mi Clínica", fontSize = 10.sp) }
                                )

                                // Subscriptions & price editor (Only for company admin control)
                                if (loggedInUserType == "company") {
                                    NavigationBarItem(
                                        selected = currentTab == "admin",
                                        onClick = { currentTab = "admin" },
                                        icon = { Icon(Icons.Filled.AccountBalanceWallet, contentDescription = "Suscripciones") },
                                        label = { Text("Planes SaaS", fontSize = 10.sp) }
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    // Render correct Screen
                    when (currentTab) {
                        "client_feed" -> ClientFeedScreen(viewModel = viewModel)
                        "client_directory" -> ClientDirectoryScreen(viewModel = viewModel)
                        "client_payments" -> ClientPaymentsScreen(viewModel = viewModel)
                        "feeds" -> FeedScreen(viewModel = viewModel)
                        "directory" -> DirectoryScreen(
                            viewModel = viewModel,
                            onNavigateToChat = {
                                lastActiveTab = "directory"
                                currentTab = "chat"
                            }
                        )
                        "calendar" -> CalendarScreen(viewModel = viewModel)
                        "saas" -> SaaSScreen(viewModel = viewModel)
                        "admin" -> AdminScreen(viewModel = viewModel)
                        "chat" -> ChatScreen(
                            viewModel = viewModel,
                            onBackClick = { currentTab = lastActiveTab }
                        )
                    }

                    // In-App Notification Bell Toggle FAB overlay
                    if (currentTab != "chat") {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(bottom = 16.dp, end = 16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                // 1. Simulación push button to trigger custom notifications instantly
                                SmallFloatingActionButton(
                                    onClick = {
                                        viewModel.triggerPushNotification(
                                            "Aviso de Resguardo SaaS 🛎️",
                                            "Canales B2B seguros. Los datos administrativos del personal de tu clínica están encriptados y protegidos."
                                        )
                                    },
                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                    contentColor = MaterialTheme.colorScheme.onTertiary
                                ) {
                                    Icon(Icons.Filled.NotificationsActive, contentDescription = "Simular Push", modifier = Modifier.size(18.dp))
                                }

                                // 2. Notifications History drawer switch
                                FloatingActionButton(
                                    onClick = { showNotifLogs = !showNotifLogs },
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Filled.Notifications, contentDescription = "Notificaciones", modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 1. Dropdown In-App Push Notification Banner (Slide down from top)
        AnimatedVisibility(
            visible = activeBanner != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(12.dp)
        ) {
            activeBanner?.let { banner ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f), RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.inverseSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Send,
                                contentDescription = "Push",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = banner.title,
                                color = MaterialTheme.colorScheme.inverseOnSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = banner.description,
                                color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        IconButton(onClick = { viewModel.clearActiveAlertBanner() }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Cerrar",
                                tint = MaterialTheme.colorScheme.inverseOnSurface
                            )
                        }
                    }
                }
            }
        }

        // 2. Animated Notifications Log Alert Drawer list overlay
        AnimatedVisibility(
            visible = showNotifLogs,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.4f))
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                // Dismiss empty background listener
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { showNotifLogs = false }
                )

                // Bottom Content Drawer Sheet
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.6f)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Historial de Notificaciones Push 🔔",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            IconButton(onClick = { showNotifLogs = false }) {
                                Icon(Icons.Filled.Close, contentDescription = "Cerrar")
                            }
                        }

                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                        Spacer(modifier = Modifier.height(10.dp))

                        if (notifications.isEmpty()) {
                            Box(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Aún no se han disparado alertas push en tu dispositivo.", color = Color.Gray)
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(notifications) { notif ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f))
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(notif.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                                Text(notif.timeString, fontSize = 10.sp, color = Color.Gray)
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(notif.description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
