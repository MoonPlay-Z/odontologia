package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ProfessionalAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.ClientAppointment
import com.example.ui.viewmodel.PagoMovilReceipt

// ==========================================
// 1. CLIENT FEED (PUBLICIDAD Y COMUNICADOS)
// ==========================================
@Composable
fun ClientFeedScreen(viewModel: AppViewModel, modifier: Modifier = Modifier) {
    val feedPosts by viewModel.filteredFeedPosts.collectAsState()
    
    // Customized creative banners for mock advertising (Ver Publicidad)
    val adPromotions = listOf(
        PublicityAd(
            title = "¡Súper Sábados de Blanqueamiento 3D!",
            desc = "Obtén un 30% de descuento directo asistiendo con tu grupo familiar. Tecnología láser DentiShield.",
            sponsor = "Clínica DentalPlus",
            bgColor = Color(0xFF0F172A),
            accentColor = Color(0xFF0EA5E9)
        ),
        PublicityAd(
            title = "Alineadores Invisibles PRO",
            desc = "Sonríe de forma segura y sin brackets. Promoción de consulta diagnóstica digital gratuita este mes.",
            sponsor = "Sonrisas y Estética Ortodoncia",
            bgColor = Color(0xFF042F1A),
            accentColor = Color(0xFF10B981)
        )
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Promo Slider Heading
        item {
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Text(
                    text = "Promociones y Publicidad",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = "Aprovecha los descuentos exclusivos para nuestros pacientes",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
            }
        }

        // Ads Section
        items(adPromotions) { ad ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = ad.bgColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(ad.accentColor.copy(alpha = 0.2f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "PATROCINADO • PUBLICIDAD",
                                color = ad.accentColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = ad.sponsor,
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = ad.title,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = ad.desc,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    
                    Button(
                        onClick = {
                            viewModel.triggerPushNotification(
                                "Promoción Consultada 📲",
                                "Te has postulado con éxito a '${ad.title}'. Guarda este token publicitario."
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ad.accentColor,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Reclamar Cupón", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // General Social/Clinical Posts Segment
        item {
            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Consejos de Salud y Noticias",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )
        }

        val publicPosts = feedPosts.filter { it.companyId == null }
        if (publicPosts.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay comunicados generales listados.", color = Color.Gray, fontSize = 12.sp)
                }
            }
        } else {
            items(publicPosts) { post ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ProfessionalAvatar(avatarStyle = post.authorAvatar, size = 36)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(post.authorName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                                Text(post.authorTitle, fontSize = 11.sp, color = Color(0xFF64748B))
                            }
                        }
                        
                        Text(post.content, fontSize = 13.sp, lineHeight = 18.sp, color = Color(0xFF334155))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { viewModel.likePost(post) }) {
                                    Icon(
                                        imageVector = if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Like",
                                        tint = if (post.isLiked) Color.Red else Color.Gray,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text("${post.likes} me gusta", fontSize = 11.sp, color = Color.Gray)
                            }
                            
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFF1F5F9))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(post.industrySegment, fontSize = 10.sp, color = Color(0xFF475569), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

data class PublicityAd(
    val title: String,
    val desc: String,
    val sponsor: String,
    val bgColor: Color,
    val accentColor: Color
)


// =======================================================
// 2. CLIENT CLINIC/STAFF DIRECTORY & APPOINTMENT BOOKING
// =======================================================
@Composable
fun ClientDirectoryScreen(viewModel: AppViewModel, modifier: Modifier = Modifier) {
    val dentists by viewModel.dentists.collectAsState()
    val companies by viewModel.companies.collectAsState()
    
    val favDentists by viewModel.favoriteDentists.collectAsState()
    val favCompanies by viewModel.favoriteCompanies.collectAsState()

    var activeTabSub by remember { mutableStateOf("dentists") } // "dentists" vs "companies"
    
    // Booking sheet / dialog states
    var bookingTargetType by remember { mutableStateOf<String?>(null) } // "dentist" or "company"
    var bookingTargetId by remember { mutableStateOf<Int?>(null) }
    var bookingTargetName by remember { mutableStateOf("") }
    var bookingTargetDetail by remember { mutableStateOf("") }

    var bookingDate by remember { mutableStateOf("2026-06-01") }
    var bookingTime by remember { mutableStateOf("10:00 AM") }
    var bookingReason by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Text(
                text = "Clínicas y Odontólogos",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF0F172A)
            )
            Text(
                text = "Explora, guarda tus favoritos y solicita consultas en segundos",
                fontSize = 12.sp,
                color = Color(0xFF64748B)
            )
        }

        // Sub tab selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFE2E8F0))
                .padding(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (activeTabSub == "dentists") Color.White else Color.Transparent)
                    .clickable { activeTabSub = "dentists" }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.MedicalServices,
                        contentDescription = "doctores",
                        tint = if (activeTabSub == "dentists") MaterialTheme.colorScheme.primary else Color(0xFF64748B),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Odontólogos Especializados", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (activeTabSub == "dentists") Color(0xFF0F172A) else Color(0xFF64748B))
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (activeTabSub == "companies") Color.White else Color.Transparent)
                    .clickable { activeTabSub = "companies" }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Business,
                        contentDescription = "clinicas",
                        tint = if (activeTabSub == "companies") MaterialTheme.colorScheme.primary else Color(0xFF64748B),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clínicas Dentales", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (activeTabSub == "companies") Color(0xFF0F172A) else Color(0xFF64748B))
                }
            }
        }

        // Search Roster List (Ver/Pedir citas a empleados favoritos o empresas)
        Box(modifier = Modifier.weight(1f)) {
            if (activeTabSub == "dentists") {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(dentists) { dentist ->
                        val isFav = favDentists.contains(dentist.id)
                        val associatedClinicName = companies.find { it.id == dentist.companyId }?.name ?: "Independiente"
                        
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        ProfessionalAvatar(avatarStyle = dentist.avatar, size = 44)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(dentist.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0F172A))
                                                if (dentist.isVerified) {
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Icon(Icons.Filled.Verified, contentDescription = "Verificado", tint = Color(0xFF10B981), modifier = Modifier.size(14.dp))
                                                }
                                            }
                                            Text(dentist.specialty, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                                            Text(associatedClinicName, fontSize = 10.sp, color = Color(0xFF64748B))
                                        }
                                    }

                                    // Fav Heart Icon
                                    IconButton(
                                        onClick = { viewModel.toggleFavoriteDentist(dentist.id) }
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                            contentDescription = "Favorito",
                                            tint = if (isFav) Color(0xFFF59E0B) else Color.Gray,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Text(dentist.biography, fontSize = 11.sp, color = Color(0xFF475569), maxLines = 2, lineHeight = 15.sp)
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Star, contentDescription = "rating", tint = Color(0xFFF59E0B), modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text("${dentist.rating} • ${dentist.licenseNumber}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                                    }

                                    Button(
                                        onClick = {
                                            bookingTargetType = "dentist"
                                            bookingTargetId = dentist.id
                                            bookingTargetName = dentist.name
                                            bookingTargetDetail = dentist.specialty + " (" + associatedClinicName + ")"
                                            bookingReason = ""
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Filled.CalendarMonth, contentDescription = "Pedir Cita", modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Pedir Cita", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(companies) { company ->
                        val isFav = favCompanies.contains(company.id)
                        
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.LocalHospital, contentDescription = "clinica", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(company.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0F172A))
                                            Text(company.phone, fontSize = 11.sp, color = Color(0xFF64748B))
                                        }
                                    }

                                    IconButton(
                                        onClick = { viewModel.toggleFavoriteCompany(company.id) }
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                            contentDescription = "Favorito",
                                            tint = if (isFav) Color(0xFFF59E0B) else Color.Gray,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Filled.PinDrop, contentDescription = "address", tint = Color(0xFF64748B), modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(company.address, fontSize = 11.sp, color = Color(0xFF475569))
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFE0F2FE))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("Sede Oficial " + company.subscriptionTier, color = Color(0xFF0369A1), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = {
                                            bookingTargetType = "company"
                                            bookingTargetId = company.id
                                            bookingTargetName = company.name
                                            bookingTargetDetail = company.address
                                            bookingReason = ""
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Filled.CalendarMonth, contentDescription = "Pedir Cita", modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Pedir Cita", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // BOOKING DIALOG FORM
        if (bookingTargetType != null) {
            AlertDialog(
                onDismissRequest = { bookingTargetType = null },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.bookClientAppointment(
                                targetType = bookingTargetType!!,
                                targetId = bookingTargetId!!,
                                targetName = bookingTargetName,
                                targetDetail = bookingTargetDetail,
                                dateText = bookingDate,
                                timeText = bookingTime,
                                reasonDesc = bookingReason
                            )
                            bookingTargetType = null
                        }
                    ) {
                        Text("Confirmar Cita")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { bookingTargetType = null }) {
                        Text("Cancelar")
                    }
                },
                title = {
                    Column {
                        Text("Solicitar Consulta", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Dirigido a: $bookingTargetName", fontSize = 12.sp, color = Color(0xFF64748B))
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = bookingDate,
                            onValueChange = { bookingDate = it },
                            label = { Text("Fecha de Consulta (YYYY-MM-DD)") },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                            leadingIcon = { Icon(Icons.Filled.CalendarToday, contentDescription = "date") }
                        )

                        OutlinedTextField(
                            value = bookingTime,
                            onValueChange = { bookingTime = it },
                            label = { Text("Hora de Consulta (ej: 10:00 AM)") },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                            leadingIcon = { Icon(Icons.Filled.AccessTime, contentDescription = "time") }
                        )

                        OutlinedTextField(
                            value = bookingReason,
                            onValueChange = { bookingReason = it },
                            label = { Text("Motivo de Consulta / Síntomas") },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                            leadingIcon = { Icon(Icons.Filled.Healing, contentDescription = "reason") },
                            minLines = 2
                        )
                    }
                }
            )
        }
    }
}


// ==============================================================
// 3. SECCION DE APPREG & PAGOS MEDIANTES PAGOMOVIL VENEZUELA
// ==============================================================
@Composable
fun ClientPaymentsScreen(viewModel: AppViewModel, modifier: Modifier = Modifier) {
    val appointments by viewModel.clientAppointments.collectAsState()
    val receipts by viewModel.pagoMovilReceipts.collectAsState()
    val clientUser by viewModel.loggedInClient.collectAsState()

    // Venezuelan banks list
    val bankOptions = listOf(
        "0102 - Banco de Venezuela",
        "0105 - Mercantil",
        "0108 - Provincial",
        "0134 - Banesco",
        "0163 - Bancamiga",
        "0172 - Bancaribe",
        "0191 - BNC (Banco Nacional de Crédito)"
    )

    // Form attributes inside dynamic payment window
    var showPaymentFormId by remember { mutableStateOf<Long?>(null) }
    var selectedBank by remember { mutableStateOf(bankOptions[3]) } // Banesco default
    var payerPhone by remember { mutableStateOf(clientUser?.phone ?: "0412-5551234") }
    var payerDocumentId by remember { mutableStateOf(clientUser?.documentId ?: "V-18765432") }
    var usdAmount by remember { mutableStateOf(40.0) } // Fixed mockup conversion consultation value
    var transactionReference by remember { mutableStateOf("") }
    var showBankDropdown by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Control de Citas y Pago Móvil",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = "Sincroniza y paga tus consultas con conciliación bancaria instantánea",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
            }
        }

        // Exchange Rate Banner info (Venezuela context)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                border = BorderStroke(1.dp, Color(0xFFBBF7D0))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.AccountBalance, contentDescription = "BCV", tint = Color(0xFF16A34A), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Tasa Oficial Referencial BCV", fontSize = 11.sp, color = Color(0xFF15803D), fontWeight = FontWeight.Bold)
                        Text("Tasa: 36.50 Bs/USD. Pago Móvil liquidado inmediatamente en Bolívares.", fontSize = 10.sp, color = Color(0xFF14532D))
                    }
                }
            }
        }

        // Active Appointments List
        item {
            Text("Tus Consultas Solicitadas", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E293B))
        }

        if (appointments.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No registras citas solicitadas actualmente.", color = Color.Gray, fontSize = 12.sp)
                    }
                }
            }
        } else {
            items(appointments) { appt ->
                val isPFormOpen = showPaymentFormId == appt.id
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(appt.targetName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0F172A))
                                Text(appt.targetDetail, fontSize = 11.sp, color = Color(0xFF64748B))
                            }
                            
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (appt.paymentStatus.contains("Pagado")) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (appt.paymentStatus.contains("Pagado")) "Pagado ✅" else "Pediente Pago Móvil",
                                    color = if (appt.paymentStatus.contains("Pagado")) Color(0xFF16A34A) else Color(0xFFD97706),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Appointment calendar data row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CalendarMonth, contentDescription = "date", tint = Color(0xFF475569), modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(appt.dateText, fontSize = 11.sp, color = Color(0xFF475569))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.AccessTime, contentDescription = "time", tint = Color(0xFF475569), modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(appt.timeText, fontSize = 11.sp, color = Color(0xFF475569))
                            }
                        }

                        Text("Motivo: " + appt.reasonDesc, fontSize = 11.sp, color = Color(0xFF334155))

                        if (appt.paymentStatus.contains("Pagado") && appt.paymentReceipt != null) {
                            // Paid Receipt Summary info
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF1F5F9))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text("Comprobante Pago Móvil Conciliado:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                                Text("Banco Origen: ${appt.paymentReceipt.bankName}", fontSize = 9.sp, color = Color(0xFF64748B))
                                Text("Comprobante BCV / Ref: #${appt.paymentReceipt.reference}", fontSize = 9.sp, color = Color(0xFF64748B))
                                Text("Monto Transferido: Bs. " + String.format("%.2f", appt.paymentReceipt.amountBs), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                            }
                        } else {
                            // Action buttons
                            IconButtonPagoMovil(
                                isOpen = isPFormOpen,
                                onClick = {
                                    if (isPFormOpen) {
                                        showPaymentFormId = null
                                    } else {
                                        showPaymentFormId = appt.id
                                        transactionReference = ""
                                    }
                                }
                            )

                            // PAGO MOVIL GATEWAY INPUT PANEL
                            AnimatedVisibility(
                                visible = isPFormOpen,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                                        .background(Color(0xFFFAFAFA))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        "Información de Destino Pago Móvil:",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A)
                                    )
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFE0F2FE))
                                            .padding(8.dp)
                                    ) {
                                        Text("• Banco: 0134 - BANESCO", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0369A1))
                                        Text("• Celular: 0412-5559090", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0369A1))
                                        Text("• RIF Jurídico: J-30492821-0", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0369A1))
                                    }

                                    // CALCULATOR INFO
                                    val calcBs = usdAmount * 36.5
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Monto a facturar (USD):", fontSize = 11.sp, color = Color(0xFF475569))
                                        Text("$40.00 USD", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Total en Bolívares (Tasa 36.5):", fontSize = 11.sp, color = Color(0xFF475569))
                                        Text("Bs. " + String.format("%.2f", calcBs), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF16A34A))
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Datos de la Operación", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))

                                    // Bank selector dropdown
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        OutlinedTextField(
                                            value = selectedBank,
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text("Banco Remitente") },
                                            modifier = Modifier.fillMaxWidth(),
                                            trailingIcon = {
                                                IconButton(onClick = { showBankDropdown = !showBankDropdown }) {
                                                    Icon(Icons.Filled.ArrowDropDown, contentDescription = "Dropdown")
                                                }
                                            },
                                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                                        )

                                        if (showBankDropdown) {
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                                                    .padding(top = 56.dp),
                                                shape = RoundedCornerShape(8.dp),
                                                colors = CardDefaults.cardColors(containerColor = Color.White)
                                            ) {
                                                Column {
                                                    bankOptions.forEach { b ->
                                                        Text(
                                                            text = b,
                                                            fontSize = 11.sp,
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clickable {
                                                                    selectedBank = b
                                                                    showBankDropdown = false
                                                                }
                                                                .padding(10.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = payerPhone,
                                        onValueChange = { payerPhone = it },
                                        label = { Text("Celular Registrado en Pago Móvil") },
                                        modifier = Modifier.fillMaxWidth(),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                                    )

                                    OutlinedTextField(
                                        value = payerDocumentId,
                                        onValueChange = { payerDocumentId = it },
                                        label = { Text("Cédula de Identidad del Titular") },
                                        modifier = Modifier.fillMaxWidth(),
                                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                                    )

                                    OutlinedTextField(
                                        value = transactionReference,
                                        onValueChange = { transactionReference = it },
                                        label = { Text("Código de Referencia (Últimos 6 dígitos)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                                    )

                                    Button(
                                        onClick = {
                                            if (transactionReference.length >= 4) {
                                                viewModel.registerPagoMovil(
                                                    appointmentId = appt.id,
                                                    bankName = selectedBank,
                                                    phone = payerPhone,
                                                    docId = payerDocumentId,
                                                    amountUsd = usdAmount,
                                                    reference = transactionReference
                                                )
                                                showPaymentFormId = null
                                            } else {
                                                viewModel.triggerPushNotification(
                                                    "Referencia Inválida ❌",
                                                    "Por favor ingrese el número referencial del comprobante."
                                                )
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Filled.NotificationAdd, contentDescription = "Registrar Pago")
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Registrar Pago Móvil", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pago Movil Historic Receipts
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Text("Histórico de Transacciones", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E293B))
        }

        if (receipts.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Box(modifier = Modifier.padding(20.dp), contentAlignment = Alignment.Center) {
                        Text("No registras pagos procesados aún.", color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }
        } else {
            items(receipts) { rec ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFDCFCE7)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = "Ok", tint = Color(0xFF15803D), modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Ref: #${rec.reference}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF0F172A))
                                Text(rec.bankName.take(18) + "...", fontSize = 10.sp, color = Color(0xFF64748B))
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("Bs. " + String.format("%.2f", rec.amountBs), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = Color(0xFF16A34A))
                            Text(rec.dateString, fontSize = 9.sp, color = Color(0xFF64748B))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IconButtonPagoMovil(isOpen: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isOpen) Color(0xFFEF4444) else MaterialTheme.colorScheme.primary
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        Icon(
            imageVector = if (isOpen) Icons.Filled.Close else Icons.Filled.PhoneAndroid,
            contentDescription = "Pago Movil",
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = if (isOpen) "Cerrar Panel de Pago" else "Pagar con Pago Móvil 📲",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
