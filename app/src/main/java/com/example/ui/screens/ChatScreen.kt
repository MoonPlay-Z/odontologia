package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.VerifiedUser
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
import com.example.ui.components.ProfessionalAvatar
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldBgLight
import com.example.ui.viewmodel.AppViewModel

@Composable
fun ChatScreen(
    viewModel: AppViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val partner by viewModel.activeChatPartner.collectAsState()
    val messages by viewModel.chatMessages.collectAsState()
    
    var textMessage by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize()) {
        // Chat Header TopAppBar
        Surface(
            tonalElevation = 4.dp,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                }

                partner?.let { dentist ->
                    ProfessionalAvatar(avatarStyle = dentist.avatar, size = 38)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = dentist.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            if (dentist.isVerified) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("✅", fontSize = 10.sp)
                            }
                        }
                        Text(
                            text = dentist.specialty + " • En línea",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "E2E Secure",
                        tint = EmeraldActive,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Encryption Indicator Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(EmeraldBgLight)
                .padding(vertical = 6.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = "Shield",
                    tint = EmeraldActive,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Chat protegido por criptografía militar E2E DentiShield™",
                    fontSize = 10.sp,
                    color = EmeraldActive,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Messages list or placeholder
        if (partner == null) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.Lock, "Lock", modifier = Modifier.size(48.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Selecciona un colega del Directorio para conversar de forma segura", color = Color.Gray, textAlign = TextAlign.Center)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages) { msg ->
                    val isMyMsg = msg.senderId == viewModel.currentUserId
                    
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isMyMsg) Alignment.End else Alignment.Start
                    ) {
                        Surface(
                            shape = if (isMyMsg) {
                                RoundedCornerShape(12.dp, 12.dp, 0.dp, 12.dp)
                            } else {
                                RoundedCornerShape(12.dp, 12.dp, 12.dp, 0.dp)
                            },
                            color = if (isMyMsg) MaterialTheme.colorScheme.primary 
                                    else MaterialTheme.colorScheme.surfaceVariant,
                            tonalElevation = 1.dp
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    text = msg.content,
                                    fontSize = 13.sp,
                                    color = if (isMyMsg) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        
                        // Metadata secure badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "E2E",
                                tint = Color.Gray.copy(alpha = 0.5f),
                                modifier = Modifier.size(9.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "Cifrado E2E",
                                fontSize = 8.sp,
                                color = Color.Gray.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

            // Chat input bar
            Surface(
                tonalElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = textMessage,
                        onValueChange = { textMessage = it },
                        placeholder = { Text("Escribe una consulta clínica segura...", fontSize = 13.sp) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FloatingActionButton(
                        onClick = {
                            if (textMessage.isNotBlank()) {
                                viewModel.sendDirectMessage(textMessage)
                                textMessage = ""
                            }
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.size(44.dp),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Send,
                            contentDescription = "Send",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
