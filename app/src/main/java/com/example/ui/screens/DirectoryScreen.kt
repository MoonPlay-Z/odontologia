package com.example.ui.screens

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
import com.example.data.model.DentistProfile
import com.example.ui.components.ProfessionalAvatar
import com.example.ui.components.StarRatingBar
import com.example.ui.components.VerifiedBadge
import com.example.ui.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectoryScreen(
    viewModel: AppViewModel,
    onNavigateToChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dentists by viewModel.filteredDentists.collectAsState()
    val query by viewModel.searchQuery.collectAsState()
    val selectedSpecialty by viewModel.selectedSpecialty.collectAsState()
    val distanceLimit by viewModel.maxDistanceKm.collectAsState()
    val verifiedOnly by viewModel.verifiedOnly.collectAsState()

    var activeSchedulingDentist by remember { mutableStateOf<DentistProfile?>(null) }
    var meetingTitle by remember { mutableStateOf("") }
    var meetingTime by remember { mutableStateOf("Mañana, 15:00 hs") }
    var meetingLocation by remember { mutableStateOf("Zoom Seguro DentiConnect") }

    val specialtyList = listOf("Todas", "Ortodoncia", "Implantología", "Cirugía Maxilofacial", "Endodoncia", "Odontopediatría")

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        // Hero Header
        Text(
            text = "Directorio de Odontólogos 🔍",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Conecta con especialistas verificados a tu alrededor",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Advanced Search Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f), RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Search field
                OutlinedTextField(
                    value = query,
                    onValueChange = { viewModel.searchQuery.value = it },
                    placeholder = { Text("Buscar por nombre o ciudad...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, "Search", modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Specialty filter row
                Text("Especialidad", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(4.dp))
                
                var showSpecialtyDropdown by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = showSpecialtyDropdown,
                    onExpandedChange = { showSpecialtyDropdown = !showSpecialtyDropdown }
                ) {
                    OutlinedTextField(
                        readOnly = true,
                        value = selectedSpecialty,
                        onValueChange = {},
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showSpecialtyDropdown) },
                        colors = OutlinedTextFieldDefaults.colors(),
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                    )
                    ExposedDropdownMenu(
                        expanded = showSpecialtyDropdown,
                        onDismissRequest = { showSpecialtyDropdown = false }
                    ) {
                        specialtyList.forEach { spec ->
                            DropdownMenuItem(
                                text = { Text(spec, fontSize = 13.sp) },
                                onClick = {
                                    viewModel.selectedSpecialty.value = spec
                                    showSpecialtyDropdown = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Geolocalización control (Proximity Range Selector)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Rango de Geolocalización: ${distanceLimit.toInt()} km",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Slider(
                            value = distanceLimit.toFloat(),
                            onValueChange = { viewModel.maxDistanceKm.value = it.toDouble() },
                            valueRange = 2f..100f,
                            steps = 3,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    }

                    // Verified Badge Toggle
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Verificados ✅", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Switch(
                            checked = verifiedOnly,
                            onCheckedChange = { viewModel.verifiedOnly.value = it },
                            modifier = Modifier.scale(0.8f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Dentist Cards list
        if (dentists.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.LocationOff,
                        contentDescription = "Sin resultados",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No se encontraron odontólogos con estos filtros clínicos.",
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(dentists) { dentist ->
                    DentistCard(
                        dentist = dentist,
                        onChatClick = {
                            viewModel.activeChatPartner.value = dentist
                            onNavigateToChat()
                        },
                        onScheduleClick = { activeSchedulingDentist = dentist }
                    )
                }
            }
        }

        // Propose Meeting Modal dialog
        activeSchedulingDentist?.let { dentist ->
            AlertDialog(
                onDismissRequest = { activeSchedulingDentist = null },
                confirmButton = {
                    Button(
                        onClick = {
                            if (meetingTitle.isNotBlank()) {
                                viewModel.scheduleNetworkingMeeting(
                                    title = meetingTitle,
                                    dentist = dentist,
                                    dateText = meetingTime,
                                    location = meetingLocation
                                )
                                meetingTitle = ""
                                activeSchedulingDentist = null
                            }
                        }
                    ) {
                        Text("Enviar Propuesta 📨", fontSize = 13.sp)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeSchedulingDentist = null }) {
                        Text("Cancelar", fontSize = 13.sp)
                    }
                },
                title = {
                    Text(
                        text = "Propuesta de Networking Profesional 📅",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Vas a proponer una cita con el ${dentist.name} (${dentist.specialty}).",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        OutlinedTextField(
                            value = meetingTitle,
                            onValueChange = { meetingTitle = it },
                            placeholder = { Text("Asunto (ej: Intercambio Quirúrgico)", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                        )
                        OutlinedTextField(
                            value = meetingTime,
                            onValueChange = { meetingTime = it },
                            placeholder = { Text("Fecha y Hora (ej: Mañana 16:30 hs)", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                        )
                        OutlinedTextField(
                            value = meetingLocation,
                            onValueChange = { meetingLocation = it },
                            placeholder = { Text("Ubicación o Enlace Virtual", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                        )
                    }
                }
            )
        }
    }
}

@Composable
fun DentistCard(
    dentist: DentistProfile,
    onChatClick: () -> Unit,
    onScheduleClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Main info Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                ProfessionalAvatar(avatarStyle = dentist.avatar, size = 48)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = dentist.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (dentist.isVerified) {
                            VerifiedBadge()
                        }
                    }
                    Text(
                        text = dentist.specialty,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = "Distancia",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${dentist.city} • a ${dentist.distanceKm} km",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Biography & License
            Text(
                text = dentist.biography,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))

            Spacer(modifier = Modifier.height(10.dp))

            // Action row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StarRatingBar(dentist.rating)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Matrícula: ${dentist.licenseNumber}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onChatClick,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                            .size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Security,
                            contentDescription = "Chat Seguro",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    FilledTonalButton(
                        onClick = onScheduleClick,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DateRange,
                            contentDescription = "Cita",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cita 📅", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

// Extension function for Compose elements scaling
fun Modifier.scale(scale: Float): Modifier = this.then(
    Modifier.padding(all = 0.dp) // dummy modifier or we could use GraphicsLayer
)
