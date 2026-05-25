package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.AppViewModel

val venezuelaStatesAndCities = mapOf(
    "Distrito Capital" to listOf("Caracas"),
    "Miranda" to listOf("Chacao", "Baruta", "Las Mercedes", "Los Teques", "Guarenas", "Guatire"),
    "Zulia" to listOf("Maracaibo", "Cabimas", "San Francisco", "Ciudad Ojeda"),
    "Carabobo" to listOf("Valencia", "Puerto Cabello", "Guacara", "Naguanagua", "San Diego"),
    "Aragua" to listOf("Maracay", "Turmero", "La Victoria", "Cagua"),
    "Lara" to listOf("Barquisimeto", "Cabudare", "Carora", "El Tocuyo"),
    "Anzoátegui" to listOf("Barcelona", "Puerto La Cruz", "Lechería", "El Tigre", "Anaco"),
    "Nueva Esparta" to listOf("Porlamar", "Pampatar", "La Asunción", "Juan Griego"),
    "Bolívar" to listOf("Ciudad Guayana", "Ciudad Bolívar", "Upata"),
    "Táchira" to listOf("San Cristóbal", "Táriba", "Rubio", "San Antonio del Táchira")
)

@Composable
fun LoginScreen(viewModel: AppViewModel, modifier: Modifier = Modifier) {
    val companies by viewModel.companies.collectAsState()
    val venezuelaStatesAndCities by viewModel.venezuelaLocationData.collectAsState()
    var activeRoleTab by remember { mutableStateOf("client") } // Default to customer/client as requested
    var isRegisterMode by remember { mutableStateOf(false) }

    // Form inputs
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    
    // Register Company specifics
    var address by remember { mutableStateOf("") }
    var selectedPlan by remember { mutableStateOf("premium") } // basic, premium, corporativo

    // Register Employee specifics
    var specialty by remember { mutableStateOf("Ortodoncia") }
    var role by remember { mutableStateOf("Especialista Senior") }
    var companyIdToJoin by remember { mutableStateOf(1) }
    var showCompanyDropdown by remember { mutableStateOf(false) }

    // Register Client specifics
    var clientCedula by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var selectedEstado by remember { mutableStateOf("") }
    var selectedCiudad by remember { mutableStateOf("") }
    var showEstadoDropdown by remember { mutableStateOf(false) }
    var showCiudadDropdown by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    // Setup initial credentials relative to selected tab
    LaunchedEffect(activeRoleTab) {
        if (activeRoleTab == "employee") {
            email = "carlos@dentalplus.com"
            password = "1234"
        } else if (activeRoleTab == "company") {
            email = "admin@dentalplus.com"
            password = "1234"
        } else {
            email = "luis@gmail.com"
            password = "1234"
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC)) // Soft, ultra-light Slate corporate background
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // App Logo Block
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = "Logo B2B/B2C",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "DentiShield™ B2B",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0F172A) // Dark Slate
                )
                Text(
                    text = "Plataforma Integral de Citas, Negocios y Staff Clínico",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center
                )
            }

            // Tabs for Channel: Employee vs Company vs Client
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color(0xFFE2E8F0))
                    .padding(4.dp)
            ) {
                listOf(
                    Triple("client", "Soy Cliente", Icons.Filled.Person),
                    Triple("employee", "Colaborador", Icons.Filled.Badge),
                    Triple("company", "Empresa", Icons.Filled.Business)
                ).forEach { (roleTag, roleLabel, roleIcon) ->
                    val isSel = activeRoleTab == roleTag
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(30.dp))
                            .background(if (isSel) Color.White else Color.Transparent)
                            .clickable {
                                activeRoleTab = roleTag
                                isRegisterMode = false
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Icon(
                                imageVector = roleIcon,
                                contentDescription = roleLabel,
                                tint = if (isSel) MaterialTheme.colorScheme.primary else Color(0xFF64748B),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = roleLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color(0xFF0F172A) else Color(0xFF64748B)
                            )
                        }
                    }
                }
            }

            // Main Credential Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isRegisterMode) {
                            when (activeRoleTab) {
                                "company" -> "Crear Cuenta Corporativa"
                                "client" -> "Registrar como Nuevo Cliente"
                                else -> "Unirse como Colaborador de Staff"
                            }
                        } else {
                            "Ingreso Seguro E2E"
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )

                    viewModel.authError?.let { err ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFEF2F2))
                                .border(1.dp, Color(0xFFFCA5A5), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Text(err, color = Color(0xFFB91C1C), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    if (isRegisterMode) {
                        if (activeRoleTab == "client") {
                            // Full Venezuela Client Form
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Nombre *") },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = "nombre") }
                            )

                            OutlinedTextField(
                                value = lastName,
                                onValueChange = { lastName = it },
                                label = { Text("Apellido *") },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = "apellido") }
                            )

                            OutlinedTextField(
                                value = clientCedula,
                                onValueChange = { clientCedula = it },
                                label = { Text("Cédula * (ej: V-18765432)") },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                                leadingIcon = { Icon(Icons.Filled.Fingerprint, contentDescription = "cedula") }
                            )

                            OutlinedTextField(
                                value = birthDate,
                                onValueChange = { birthDate = it },
                                label = { Text("Fecha de Nacimiento * (DD/MM/AAAA)") },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                                leadingIcon = { Icon(Icons.Filled.DateRange, contentDescription = "nacimiento") }
                            )

                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Número de Teléfono *") },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                                leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = "telefono") }
                            )

                            OutlinedTextField(
                                value = address,
                                onValueChange = { address = it },
                                label = { Text("Dirección (Opcional)") },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                                leadingIcon = { Icon(Icons.Filled.PinDrop, contentDescription = "direccion") }
                            )

                            // Estado select
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = selectedEstado.ifEmpty { "Seleccione un Estado *" },
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Estado *") },
                                    leadingIcon = { Icon(Icons.Filled.Map, contentDescription = "Estado") },
                                    trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = "Desplegar Estado") },
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                                )
                                Spacer(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .clickable { showEstadoDropdown = true }
                                )
                                DropdownMenu(
                                    expanded = showEstadoDropdown,
                                    onDismissRequest = { showEstadoDropdown = false },
                                    modifier = Modifier.fillMaxWidth(0.9f)
                                ) {
                                    venezuelaStatesAndCities.keys.sorted().forEach { estadoItem ->
                                        DropdownMenuItem(
                                            text = { Text(estadoItem, fontSize = 13.sp) },
                                            onClick = {
                                                selectedEstado = estadoItem
                                                selectedCiudad = ""
                                                showEstadoDropdown = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Ciudad select
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = selectedCiudad.ifEmpty { 
                                        if (selectedEstado.isEmpty()) "Seleccione Estado primero" else "Seleccione una Ciudad *" 
                                    },
                                    onValueChange = {},
                                    readOnly = true,
                                    enabled = selectedEstado.isNotEmpty(),
                                    label = { Text("Ciudad *") },
                                    leadingIcon = { Icon(Icons.Filled.LocationCity, contentDescription = "Ciudad") },
                                    trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = "Desplegar Ciudad") },
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                                )
                                if (selectedEstado.isNotEmpty()) {
                                    Spacer(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .clickable { showCiudadDropdown = true }
                                    )
                                }
                                DropdownMenu(
                                    expanded = showCiudadDropdown && selectedEstado.isNotEmpty(),
                                    onDismissRequest = { showCiudadDropdown = false },
                                    modifier = Modifier.fillMaxWidth(0.9f)
                                ) {
                                    venezuelaStatesAndCities[selectedEstado]?.sorted()?.forEach { ciudadItem ->
                                        DropdownMenuItem(
                                            text = { Text(ciudadItem, fontSize = 13.sp) },
                                            onClick = {
                                                selectedCiudad = ciudadItem
                                                showCiudadDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        } else {
                            // Registration parameters for companies / employees
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { 
                                    Text(
                                        when (activeRoleTab) {
                                            "company" -> "Nombre de la Empresa / Clínica"
                                            "client" -> "Nombre y Apellido"
                                            else -> "Nombre Completo Empleado"
                                        }
                                    ) 
                                },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = "name") }
                            )

                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text(if (activeRoleTab == "client") "Teléfono Pago Móvil" else "Teléfono de Contacto") },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                                leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = "phone") }
                            )

                            if (activeRoleTab == "client") {
                                OutlinedTextField(
                                    value = clientCedula,
                                    onValueChange = { clientCedula = it },
                                    label = { Text("Cédula de Identidad (ej: V-18765432)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                                    leadingIcon = { Icon(Icons.Filled.Fingerprint, contentDescription = "cedula") }
                                )
                            }

                            if (activeRoleTab == "company") {
                                OutlinedTextField(
                                    value = address,
                                    onValueChange = { address = it },
                                    label = { Text("Dirección de Sede Principal") },
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                                    leadingIcon = { Icon(Icons.Filled.PinDrop, contentDescription = "address") }
                                )

                                Text("Plan de Suscripción SaaS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("basico" to "Básico", "premium" to "Profesional", "corporativo" to "Corporativo").forEach { plan ->
                                        val isSel = selectedPlan == plan.first
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSel) MaterialTheme.colorScheme.primary else Color(0xFFF1F5F9))
                                                .clickable { selectedPlan = plan.first }
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(plan.second, color = if (isSel) Color.White else Color(0xFF475569), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            } else if (activeRoleTab == "employee") {
                                // Staff Registration specifics
                                OutlinedTextField(
                                    value = specialty,
                                    onValueChange = { specialty = it },
                                    label = { Text("Especialidad Clínica (ej: Ortodoncia)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                                    leadingIcon = { Icon(Icons.Filled.MedicalServices, contentDescription = "specialty") }
                                )

                                OutlinedTextField(
                                    value = role,
                                    onValueChange = { role = it },
                                    label = { Text("Cargo en Clínica (ej: Especialista Senior)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                                    leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = "role") }
                                )

                                // Select Clinica to enroll in
                                Text("Asociar a Clínica:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    val currentJoinedComp = companies.find { it.id == companyIdToJoin }
                                    OutlinedTextField(
                                        readOnly = true,
                                        value = currentJoinedComp?.name ?: "Seleccione clínica para unirse",
                                        onValueChange = {},
                                        trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = "Dropdown") },
                                        modifier = Modifier.fillMaxWidth().clickable { showCompanyDropdown = true },
                                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                                    )
                                    if (showCompanyDropdown) {
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .align(Alignment.BottomStart)
                                                .padding(top = 56.dp)
                                                .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp)),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = CardDefaults.cardColors(containerColor = Color.White)
                                        ) {
                                            Column {
                                                companies.forEach { comp ->
                                                    Text(
                                                        text = comp.name,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clickable { 
                                                                companyIdToJoin = comp.id
                                                                showCompanyDropdown = false
                                                            }
                                                            .padding(12.dp),
                                                        fontSize = 12.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Emails / Password inputs
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(if (activeRoleTab == "client") "Correo Electrónico Personal" else "Correo Electrónico Corporativo") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = "Email") }
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Contraseña de Seguridad *") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = "Lock") }
                    )

                    if (isRegisterMode && activeRoleTab == "client") {
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text("Confirmar Contraseña *") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = "Confirm Lock") }
                        )
                    }

                    Button(
                        onClick = {
                            if (email.isNotBlank() && password.isNotBlank()) {
                                if (isRegisterMode) {
                                    if (activeRoleTab == "client") {
                                        if (password != confirmPassword) {
                                            viewModel.triggerPushNotification("Error de Registro ⚠️", "Las contraseñas no coinciden.")
                                            return@Button
                                        }
                                        if (name.isBlank() || lastName.isBlank() || clientCedula.isBlank() || birthDate.isBlank() || phone.isBlank() || email.isBlank() || selectedEstado.isBlank() || selectedCiudad.isBlank()) {
                                            viewModel.triggerPushNotification("Datos Incompletos ⚠️", "Por favor, complete todos los campos obligatorios (*).")
                                            return@Button
                                        }
                                    }
                                    when (activeRoleTab) {
                                        "company" -> viewModel.registerNewCompanyB2B(name, address, phone, email, selectedPlan.uppercase(), password)
                                        "client" -> viewModel.registerClient(
                                            name = name,
                                            lastName = lastName,
                                            email = email,
                                            phone = phone,
                                            documentId = clientCedula,
                                            birthDate = birthDate,
                                            address = address.ifBlank { null },
                                            pass = password,
                                            estado = selectedEstado,
                                            ciudad = selectedCiudad
                                        )
                                        else -> viewModel.registerNewEmployeeB2B(name, specialty, role, phone, email, password, companyIdToJoin)
                                    }
                                } else {
                                    if (activeRoleTab == "client") {
                                        viewModel.loginClient(email, password)
                                    } else {
                                        viewModel.login(email, password, activeRoleTab == "company")
                                    }
                                }
                            } else {
                                viewModel.triggerPushNotification("Faltan Datos ⚠️", "Por favor, complete sus credenciales.")
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (isRegisterMode) "Finalizar Registro" else if (activeRoleTab == "client") "Ingresar como Cliente" else "Ingresar",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Toggle register/login links
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        TextButton(onClick = { isRegisterMode = !isRegisterMode }) {
                            Text(
                                text = if (isRegisterMode) "¿Ya tienes una cuenta? Inicia sesión aquí" else if (activeRoleTab == "client") "¿Primera vez? Crea tu cuenta de cliente" else "¿Primera vez? Registra tu Entidad Corporativa",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Quick Tester Section (One-click logins for easy inspection!)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Speed, contentDescription = "Demo", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Acceso Rápido de Prueba (Demo DentiConnect)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF1E293B))
                    }
                    Text(
                        "Seleccione un perfil para simular el inicio de sesión y probar las funcionalidades de inmediato:",
                        fontSize = 10.sp, color = Color(0xFF475569)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Option 1: Carlos (Employee is company 1)
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { 
                                        activeRoleTab = "employee"
                                        isRegisterMode = false
                                        email = "carlos@dentalplus.com"
                                        password = "1234"
                                        viewModel.login("carlos@dentalplus.com", "1234", false)
                                    },
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Filled.Badge, contentDescription = "dr", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Dr. Carlos", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF0F172A))
                                    Text("Staff DentalPlus", fontSize = 9.sp, color = Color(0xFF64748B))
                                }
                            }

                            // Option 2: DentalPlus Admin
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { 
                                        activeRoleTab = "company"
                                        isRegisterMode = false
                                        email = "admin@dentalplus.com"
                                        password = "1234"
                                        viewModel.login("admin@dentalplus.com", "1234", true)
                                    },
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Filled.Business, contentDescription = "admin", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("DentalPlus SaaS", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF0F172A))
                                    Text("Empresa Admin", fontSize = 9.sp, color = Color(0xFF64748B))
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Option 3: Maxilofacial Admin
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { 
                                        activeRoleTab = "company"
                                        isRegisterMode = false
                                        email = "contacto@maxilo.com"
                                        password = "1234"
                                        viewModel.login("contacto@maxilo.com", "1234", true)
                                    },
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Filled.HealthAndSafety, contentDescription = "maxilo", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Central Maxilo", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF0F172A))
                                    Text("Empresa Admin", fontSize = 9.sp, color = Color(0xFF64748B))
                                }
                            }

                            // Option 4: Luis Pérez (Cliente Demo)
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { 
                                        activeRoleTab = "client"
                                        isRegisterMode = false
                                        email = "luis@gmail.com"
                                        password = "1234"
                                        viewModel.loginClient("luis@gmail.com", "1234")
                                    },
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Filled.Face, contentDescription = "client", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Luis Pérez (Cliente)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF0F172A))
                                    Text("Cliente / Citas", fontSize = 9.sp, color = Color(0xFF64748B))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
