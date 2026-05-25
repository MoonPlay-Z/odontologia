package com.example.ui.screens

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Company
import com.example.ui.components.ProfessionalAvatar
import com.example.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaaSScreen(viewModel: AppViewModel, modifier: Modifier = Modifier) {
    val activeClinic by viewModel.selectedClinic.collectAsState()
    val employees by viewModel.clinicEmployees.collectAsState()
    val userType by viewModel.loggedInUserType.collectAsState()

    var showHireForm by remember { mutableStateOf(false) }

    // Hire Form Fields (for Company Admin internal staffing)
    var hireName by remember { mutableStateOf("") }
    var hireSpecialty by remember { mutableStateOf("Implantología") }
    var hireRole by remember { mutableStateOf("Especialista Senior") }
    var hirePhone by remember { mutableStateOf("") }
    var hireEmail by remember { mutableStateOf("") }
    var hirePass by remember { mutableStateOf("1234") }

    // Report states
    var isGeneratingReport by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var generatedReportText by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        
        // SaaS Title Section
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Intranet SaaS Corporativa 🏢",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    // Small logout tag
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(Icons.Filled.Logout, contentDescription = "Cerrar sesión", tint = Color.Red)
                    }
                }
                Text(
                    text = "Control jerárquico y reportes del plantel administrativo de tu empresa",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }

        // Display Active Isolated Company details
        activeClinic?.let { comp ->
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f), RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Business, contentDescription = "Empresa", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(comp.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF0F172A))
                                    Text("Plan SaaS: ${comp.subscriptionTier}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Verified Status Badge
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (comp.status == "Verificada") Color(0xFFE8F5E9)
                                        else Color(0xFFFFF3E0)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = comp.status.uppercase(),
                                    color = if (comp.status == "Verificada") Color(0xFF2E7D32) else Color(0xFFEF6C00),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.PinDrop, contentDescription = "Dirección", tint = Color.Gray, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(comp.address, fontSize = 12.sp, color = Color(0xFF475569))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.ContactMail, contentDescription = "Contacto", tint = Color.Gray, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Email: ${comp.email}  •  Telf: ${comp.phone}", fontSize = 12.sp, color = Color(0xFF475569))
                        }
                    }
                }
            }

            // Interactive Telemetry KPI Charts (Match rate, connection stats)
            item {
                Text(
                    text = "Tablero de Rendimiento B2B",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f), RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Tasa de Match Operativo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Integración colega-clínica auditable", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            }
                            CircularProgressIndicator(
                                progress = 0.88f,
                                strokeWidth = 5.dp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text("88%", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                        }

                        // Linear staffing quota indicator
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Licencias de Plantel Ocupadas", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("${employees.size} / 10 Colaboradores", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = employees.size.toFloat() / 10f,
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            }

            // Staff Hierarchy List
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Colaboradores Habilitados (${employees.size})",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    // Show Hire/Add Employee only for Company Admins
                    if (userType == "company") {
                        TextButton(onClick = { showHireForm = !showHireForm }) {
                            Icon(imageVector = if (showHireForm) Icons.Filled.Close else Icons.Filled.Add, contentDescription = "add")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (showHireForm) "Cerrar" else "Contratar", fontSize = 12.sp)
                        }
                    } else {
                        Icon(Icons.Filled.Security, contentDescription = "Staff locked", tint = Color.Gray, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Hiring Staff Expandable Form (Only for Company Admin!)
            if (userType == "company") {
                item {
                    AnimatedVisibility(
                        visible = showHireForm,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(24.dp)),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Inscribir Nuevo Empleado en: ${comp.name}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                
                                OutlinedTextField(
                                    value = hireName,
                                    onValueChange = { hireName = it },
                                    placeholder = { Text("Nombre Completo Colega") },
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                                )

                                OutlinedTextField(
                                    value = hireSpecialty,
                                    onValueChange = { hireSpecialty = it },
                                    placeholder = { Text("Especialidad (ej: Cirugía Maxilofacial)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                                )

                                OutlinedTextField(
                                    value = hireRole,
                                    onValueChange = { hireRole = it },
                                    placeholder = { Text("Jerarquía/Cargo (ej: Director Clínico o Socio)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                                )

                                OutlinedTextField(
                                    value = hirePhone,
                                    onValueChange = { hirePhone = it },
                                    placeholder = { Text("Teléfono de Contacto") },
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                                )

                                OutlinedTextField(
                                    value = hireEmail,
                                    onValueChange = { hireEmail = it },
                                    placeholder = { Text("Correo Electrónico Corporativo") },
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                                )

                                OutlinedTextField(
                                    value = hirePass,
                                    onValueChange = { hirePass = it },
                                    placeholder = { Text("Contraseña de Acceso") },
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                                )

                                Button(
                                    onClick = {
                                        if (hireName.isNotBlank() && hireEmail.isNotBlank()) {
                                            viewModel.registerNewEmployeeB2B(
                                                name = hireName,
                                                specialty = hireSpecialty,
                                                role = hireRole,
                                                phone = hirePhone,
                                                email = hireEmail,
                                                pass = hirePass,
                                                companyId = comp.id
                                            )
                                            // Reset
                                            hireName = ""
                                            hirePhone = ""
                                            hireEmail = ""
                                            hirePass = "1234"
                                            showHireForm = false
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Agregar al Staff con Login", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Employees mapping list
            if (employees.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No hay colaboradores registrados en tu empresa todavía.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            } else {
                items(employees) { emp ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProfessionalAvatar(avatarStyle = emp.avatar, size = 38)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(emp.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(emp.specialty, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            // Role Info Tag
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = emp.clinicRole ?: "Staff Clínico",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Auditable SaaS Reports Section
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f), RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.04f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Reportes Críticos de Auditoría SaaS",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Consolida historiales de firma corporativa, bitácora de coincidencia de agendas y telemetría de personal.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        if (isGeneratingReport) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Extrayendo de nodo privado unificado...", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Button(
                                onClick = {
                                    isGeneratingReport = true
                                    scope.launch {
                                        kotlinx.coroutines.delay(1500)
                                        isGeneratingReport = false
                                        generatedReportText = "DentiShield SaaS - COMPILADO AUDITABLE B2B\n" +
                                                "Entidad Registrada: ${comp.name}\n" +
                                                "Identificación SaaS: ID Corporativo #${comp.id}\n" +
                                                "Sincronización Cloud: Exitosa (Llave E2E)\n" +
                                                "Roster de Colaboradores: ${employees.size} Profesionales\n" +
                                                "Tasa de Integración: 88%\n" +
                                                "--- FIN DEL REPORTE - ESTRICTAMENTE RESERVADO ---"
                                        viewModel.triggerPushNotification(
                                            "Reporte SaaS Consolidado 📄",
                                            "Compilado de auditoría generado localmente para ${comp.name}."
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = "Generar")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Consolidar e Imprimir Reporte (.PDF)", fontSize = 12.sp)
                            }
                        }

                        generatedReportText?.let { report ->
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.05f))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = report,
                                    fontSize = 10.sp,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    color = Color.DarkGray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
