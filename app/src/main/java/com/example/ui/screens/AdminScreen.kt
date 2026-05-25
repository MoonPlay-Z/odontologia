package com.example.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SubscriptionPlan
import com.example.ui.viewmodel.AppViewModel
import org.json.JSONArray

@Composable
fun AdminScreen(viewModel: AppViewModel, modifier: Modifier = Modifier) {
    val plans by viewModel.plans.collectAsState()
    
    // Admin context toggler
    var isAdminMode by remember { mutableStateOf(false) }

    // Admin price modifiers
    var editingPlan by remember { mutableStateOf<SubscriptionPlan?>(null) }
    var priceInput by remember { mutableStateOf("") }

    // User selected plan to purchase
    val selectedTierToBuy = viewModel.selectedTierToBuy
    val isCheckingOut = viewModel.isCheckingOut
    val isCheckoutSuccess = viewModel.isCheckoutSuccess

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Main Screen Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1.5f)) {
                    Text(
                        text = "Planes y Suscripción 💳",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Configura tus accesos SaaS o administra tasas globales",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                FilledIconToggleButton(
                    checked = isAdminMode,
                    onCheckedChange = { isAdminMode = it },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = if (isAdminMode) Icons.Filled.AdminPanelSettings else Icons.Filled.Lock,
                        contentDescription = "Admin Mode"
                    )
                }
            }
        }

        // Mode notice banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (isAdminMode) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f)
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                    )
                    .padding(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isAdminMode) Icons.Filled.AdminPanelSettings else Icons.Filled.CheckCircle,
                        contentDescription = "Badge Mode",
                        tint = if (isAdminMode) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAdminMode) "Modo Administrador Activo 🔑 - Tienes permiso para modificar los precios de la base de datos."
                               else "Estás visualizando las opciones como Miembro Odontólogo Verificado.",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isAdminMode) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // plans display cards loop
        item {
            Text(
                text = if (isAdminMode) "Editar Tarifas de Suscripción" else "Elige tu nivel de acceso",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (plans.isEmpty()) {
            item {
                Text("Cargando planes del microservicio...", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            items(plans) { plan ->
                PlanCard(
                    plan = plan,
                    isAdminMode = isAdminMode,
                    onBuyClick = { viewModel.selectedTierToBuy = plan },
                    onEditPriceClick = {
                        editingPlan = plan
                        priceInput = plan.price.toString()
                    }
                )
            }
        }

        // System Admin dynamic price modifier console drawer
        item {
            AnimatedVisibility(
                visible = isAdminMode && editingPlan != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                editingPlan?.let { plan ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f), RoundedCornerShape(24.dp)),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                "Modificar Precio del Plan: ${plan.name}",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = priceInput,
                                    onValueChange = { priceInput = it },
                                    label = { Text("Precio en USD ($)", fontSize = 11.sp) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Button(
                                    onClick = {
                                        val newPrice = priceInput.toDoubleOrNull()
                                        if (newPrice != null) {
                                            viewModel.updatePlanPriceValue(plan.id, newPrice)
                                            editingPlan = null
                                        }
                                    },
                                    modifier = Modifier.height(52.dp)
                                ) {
                                    Text("Guardar", fontSize = 12.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            TextButton(
                                onClick = { editingPlan = null },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Cancelar Modificación", fontSize = 11.sp, color = Color.Red)
                            }
                        }
                    }
                }
            }
        }

        // Checkout secure gateway modal
        item {
            AnimatedVisibility(
                visible = selectedTierToBuy != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                selectedTierToBuy?.let { plan ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF2E7D32).copy(alpha = 0.35f), RoundedCornerShape(24.dp)),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.VerifiedUser, "Secure SSL", tint = Color(0xFF2E7D32))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Checkout Seguro DentiConnect (PCI-DSS) 🔒", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF2E7D32))
                                    Text("Pasarela encriptada SSL de 256 bits", fontSize = 10.sp, color = Color.Gray)
                                }
                            }

                            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

                            Text(
                                text = "Suscripción elegida: ${plan.name}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Ciclo de Facturación:", fontSize = 11.sp, color = Color.Gray)
                                Text("Mensual (Auto-Renovable)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total a abonar inmediatamente:", fontSize = 11.sp, color = Color.Gray)
                                Text("$${plan.price} USD", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            if (isCheckoutSuccess) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFE8F5E9))
                                        .padding(12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Filled.CheckCircle, "Success", tint = Color(0xFF2E7D32), modifier = Modifier.size(36.dp))
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("¡Suscripción Procesada de Forma Segura!", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32), fontSize = 12.sp)
                                        Text("Tu cuenta ya cuenta con acceso Premium inmediato.", fontSize = 10.sp, color = Color(0xFF2E7D32))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        TextButton(onClick = { viewModel.resetCheckoutStates() }) {
                                            Text("Cerrar Ventana", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            } else {
                                // Payment inputs
                                OutlinedTextField(
                                    value = viewModel.cardName,
                                    onValueChange = { viewModel.cardName = it },
                                    label = { Text("Nombre del Titular de la Tarjeta", fontSize = 11.sp) },
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                                )

                                OutlinedTextField(
                                    value = viewModel.cardNumber,
                                    onValueChange = { viewModel.cardNumber = it },
                                    label = { Text("Número de Tarjeta (16 dígitos)", fontSize = 11.sp) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    placeholder = { Text("4556 1234 5678 9012", fontSize = 12.sp) },
                                    modifier = Modifier.fillMaxWidth(),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = viewModel.cardExpiry,
                                        onValueChange = { viewModel.cardExpiry = it },
                                        label = { Text("Vence (MM/AA)", fontSize = 11.sp) },
                                        placeholder = { Text("12/28", fontSize = 12.sp) },
                                        modifier = Modifier.weight(1.5f),
                                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                                    )
                                    OutlinedTextField(
                                        value = viewModel.cardCvc,
                                        onValueChange = { viewModel.cardCvc = it },
                                        label = { Text("CVV/CVC", fontSize = 11.sp) },
                                        placeholder = { Text("123", fontSize = 12.sp) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        visualTransformation = PasswordVisualTransformation(),
                                        modifier = Modifier.weight(1f),
                                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                if (isCheckingOut) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Cifrando datos y conectando con pasarela...", fontSize = 11.sp)
                                    }
                                } else {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { viewModel.resetCheckoutStates() },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Volver", fontSize = 12.sp)
                                        }
                                        Button(
                                            onClick = {
                                                if (viewModel.cardName.isNotBlank() && viewModel.cardNumber.isNotBlank()) {
                                                    viewModel.executeSecureSubscription(plan)
                                                }
                                            },
                                            modifier = Modifier.weight(1.5f)
                                        ) {
                                            Text("Abonar $${plan.price} USD 💳", fontSize = 12.sp)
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

@Composable
fun PlanCard(
    plan: SubscriptionPlan,
    isAdminMode: Boolean,
    onBuyClick: () -> Unit,
    onEditPriceClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (plan.id == "premium") MaterialTheme.colorScheme.primary 
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.8f),
                shape = RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = plan.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (plan.id == "premium") {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                "RECOMENDADO RECIÉN VERIFICADO",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$${plan.price} USD",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(text = "mes", fontSize = 10.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Parse feature JSON list nicely to show bullet points
            val featuresList = try {
                val array = JSONArray(plan.featuresJson)
                val list = mutableListOf<String>()
                for (i in 0 until array.length()) {
                    list.add(array.getString(i))
                }
                list
            } catch (e: Exception) {
                listOf("Funciones SaaS premium completas")
            }

            featuresList.forEach { feat ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Feature",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = feat, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

            Spacer(modifier = Modifier.height(10.dp))

            // Action row
            if (isAdminMode) {
                Button(
                    onClick = onEditPriceClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit Price", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Modificar Tarifa en Base de Datos", fontSize = 12.sp)
                }
            } else {
                Button(
                    onClick = onBuyClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Adquirir Acceso Seguro", fontSize = 12.sp)
                }
            }
        }
    }
}
