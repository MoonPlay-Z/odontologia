package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AppNotification(
    val id: Long,
    val title: String,
    val description: String,
    val timeString: String,
    val timestamp: Long = System.currentTimeMillis()
)



data class PagoMovilReceipt(
    val id: Long,
    val clientName: String,
    val recipient: String, // Company name or Dentist name
    val phone: String,
    val documentId: String, // Cédula/RIF
    val bankName: String,
    val amountBs: Double,
    val reference: String,
    val dateString: String
)

data class ClientAppointment(
    val id: Long,
    val clientId: Int,
    val clientName: String,
    val targetType: String, // "dentist" or "company"
    val targetId: Int,
    val targetName: String,
    val targetDetail: String, // specialty or address
    val dateText: String,
    val timeText: String,
    val reasonDesc: String,
    val paymentStatus: String = "Pendiente (Usar Pago Móvil)", // "Pendiente", "Pagado"
    val paymentReceipt: PagoMovilReceipt? = null
)

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository

    // --- Authentication & Session States ---
    val loggedInUserType = MutableStateFlow<String?>(null) // "company", "employee", "client" or null (Login Screen)
    val loggedInCompanyId = MutableStateFlow<Int?>(null)
    val loggedInEmployeeId = MutableStateFlow<Int?>(null)
    val loggedInClient = MutableStateFlow<ClientUser?>(null)



    val favoriteDentists = MutableStateFlow<Set<Int>>(emptySet())
    val favoriteCompanies = MutableStateFlow<Set<Int>>(emptySet())

    val clientAppointments = MutableStateFlow<List<ClientAppointment>>(
        listOf(
            ClientAppointment(
                id = 1L,
                clientId = 1,
                clientName = "Luis Pérez",
                targetType = "dentist",
                targetId = 1,
                targetName = "Dr. Carlos Mendoza",
                targetDetail = "Ortodoncia (DentalPlus)",
                dateText = "2026-05-30",
                timeText = "10:30 AM",
                reasonDesc = "Control ordinario de brackets"
            )
        )
    )

    val pagoMovilReceipts = MutableStateFlow<List<PagoMovilReceipt>>(emptyList())

    // --- Dynamic Venezuela State & City flow ---
    val venezuelaLocationData = MutableStateFlow<Map<String, List<String>>>(
        mapOf(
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
    )

    private fun fetchVenezuelaLocations() {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val client = okhttp3.OkHttpClient()
                val request = okhttp3.Request.Builder()
                    .url("https://raw.githubusercontent.com/zokeber/venezuela-json/master/venezuela.json")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful && response.body != null) {
                        val responseBody = response.body!!.string()
                        if (responseBody.isNotEmpty()) {
                            val parsedMap = parseVenezuelaJson(responseBody)
                            if (parsedMap.isNotEmpty()) {
                                venezuelaLocationData.value = parsedMap
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun parseVenezuelaJson(jsonStr: String): Map<String, List<String>> {
        val resultMap = mutableMapOf<String, List<String>>()
        try {
            val jsonArray = org.json.JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val stateObj = jsonArray.getJSONObject(i)
                val stateName = stateObj.optString("estado")
                if (stateName.isNotEmpty()) {
                    val cities = mutableListOf<String>()
                    
                    val citiesArray = stateObj.optJSONArray("ciudades")
                    if (citiesArray != null) {
                        for (j in 0 until citiesArray.length()) {
                            val cityVal = citiesArray.opt(j)
                            if (cityVal is String) {
                                if (cityVal.isNotEmpty() && !cities.contains(cityVal)) {
                                    cities.add(cityVal)
                                }
                            } else if (cityVal is org.json.JSONObject) {
                                val cityName = cityVal.optString("ciudad")
                                if (cityName.isNotEmpty() && !cities.contains(cityName)) {
                                    cities.add(cityName)
                                }
                            }
                        }
                    }
                    
                    val municipiosArray = stateObj.optJSONArray("municipios")
                    if (municipiosArray != null) {
                        for (j in 0 until municipiosArray.length()) {
                            val muniObj = municipiosArray.optJSONObject(j)
                            if (muniObj != null) {
                                val muniName = muniObj.optString("municipio")
                                if (muniName.isNotEmpty() && !cities.contains(muniName)) {
                                    cities.add(muniName)
                                }
                                val subCiudades = muniObj.optJSONArray("ciudades")
                                if (subCiudades != null) {
                                    for (k in 0 until subCiudades.length()) {
                                        val c = subCiudades.optString(k)
                                        if (c.isNotEmpty() && !cities.contains(c)) {
                                            cities.add(c)
                                        }
                                    }
                                }
                            } else {
                                val muniStr = municipiosArray.optString(j)
                                if (muniStr.isNotEmpty() && !cities.contains(muniStr)) {
                                    cities.add(muniStr)
                                }
                            }
                        }
                    }
                    
                    if (cities.isEmpty()) {
                        cities.add(stateName)
                    }
                    resultMap[stateName] = cities.sorted()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return resultMap
    }

    // State flows to read values synchronously when required
    val dentists: StateFlow<List<DentistProfile>>
    val companies: StateFlow<List<Company>>
    val registeredClients: StateFlow<List<ClientUser>>

    var authError by mutableStateOf<String?>(null)
        private set

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(database.appDao())
        
        dentists = repository.dentists.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        companies = repository.companies.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
        registeredClients = repository.clients.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

        // Seed initial structured data
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }

        // Fetch Venezuela states and cities dynamically from the JSON API
        fetchVenezuelaLocations()
    }

    // --- Dynamic User Getters ---
    val currentUserId: Int
        get() = loggedInEmployeeId.value ?: -1

    val currentUserProfile: DentistProfile?
        get() {
            val empId = loggedInEmployeeId.value ?: return null
            return dentists.value.find { it.id == empId }
        }

    // --- Search & Filters for Dentist profiles ---
    val searchQuery = MutableStateFlow("")
    val selectedSpecialty = MutableStateFlow("Todas") // "Todas", "Ortodoncia" etc.
    val maxDistanceKm = MutableStateFlow(50.0) 
    val verifiedOnly = MutableStateFlow(false)

    // Combined filtered dentists (Strict B2B Company Isolation)
    val filteredDentists: StateFlow<List<DentistProfile>> = combine(
        dentists,
        searchQuery,
        selectedSpecialty,
        verifiedOnly
    ) { list, query, specialty, verified ->
        val compId = loggedInCompanyId.value
        val empId = loggedInEmployeeId.value
        list.filter { dentist ->
            // B2B ISOLATION: Employees only see other employees of the EXACT SAME company!
            val matchCompany = dentist.companyId == compId
            
            val matchQuery = dentist.name.contains(query, ignoreCase = true) ||
                    dentist.city.contains(query, ignoreCase = true)
            val matchSpecialty = specialty == "Todas" || dentist.specialty.equals(specialty, ignoreCase = true)
            val matchVerified = !verified || dentist.isVerified
            
            // Exclude currently logged-in dentist
            matchCompany && matchQuery && matchSpecialty && matchVerified && dentist.id != empId
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Feed Filter (Branch segment filtration) ---
    val selectedFeedSegment = MutableStateFlow("Todas") 
    
    val filteredFeedPosts: StateFlow<List<FeedPost>> = combine(
        repository.feedPosts,
        selectedFeedSegment
    ) { posts, segment ->
        val compId = loggedInCompanyId.value
        posts.filter { post ->
            val matchSegment = segment == "Todas" || post.industrySegment.equals(segment, ignoreCase = true)
            // B2B ISOLATION: Show posts marked with user's company OR global sponsored vendor offers
            val matchCompany = post.companyId == compId || post.companyId == null
            matchSegment && matchCompany
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // B2B ISOLATION: Filter meetings strictly by the user's logged company ID
    val meetings: StateFlow<List<Meeting>> = combine(
        repository.meetings,
        loggedInCompanyId
    ) { list, compId ->
        list.filter { it.companyId == compId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val plans: StateFlow<List<SubscriptionPlan>> = repository.plans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // --- Secure Chat State ---
    val activeChatPartner = MutableStateFlow<DentistProfile?>(null)
    
    val chatMessages: StateFlow<List<ChatMessage>> = activeChatPartner
        .flatMapLatest { partner ->
            if (partner == null) {
                flowOf(emptyList())
            } else {
                repository.getChatMessagesFlow(currentUserId, partner.id)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // --- SaaS Telemetry Active Clinic selection ---
    // In B2B mode, this selection is locked to the logged-in user's company!
    val selectedClinicId: StateFlow<Int> = loggedInCompanyId
        .map { it ?: 1 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)
    
    val selectedClinic: StateFlow<Company?> = combine(
        companies,
        selectedClinicId
    ) { companyList, id ->
        companyList.find { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Employees of active isolated company
    val clinicEmployees: StateFlow<List<DentistProfile>> = combine(
        dentists,
        selectedClinicId
    ) { dentistList, clinicId ->
        dentistList.filter { it.companyId == clinicId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // --- Interactive Push Notification Channel ---
    private val _notificationsList = MutableStateFlow<List<AppNotification>>(
        listOf(
            AppNotification(1L, "Inicio del SaaS BentiConnect ✅", "Tu acceso corporativo B2B seguro está activo. Datos totalmente aislados.", "Hace 10 mins")
        )
    )
    val notificationsList: StateFlow<List<AppNotification>> = _notificationsList.asStateFlow()

    // Temporary reactive slide-down heads-up banner state
    val activeBannerNotification = MutableStateFlow<AppNotification?>(null)


    // --- B2B Login & Session Controls ---
    fun login(email: String, password: String, asCompany: Boolean) {
        viewModelScope.launch {
            authError = null
            if (asCompany) {
                val company = companies.value.find { 
                    it.email.equals(email, ignoreCase = true) && it.password == password 
                }
                if (company != null) {
                    loggedInCompanyId.value = company.id
                    loggedInUserType.value = "company"
                    loggedInEmployeeId.value = -1
                    triggerPushNotification(
                        "Autenticado (Empresa) 🏢",
                        "Acceso autorizado como administrador de ${company.name}."
                    )
                } else {
                    authError = "Credenciales incorrectas. Pruebe: admin@dentalplus.com / 1234"
                }
            } else {
                val employee = dentists.value.find {
                    it.email.equals(email, ignoreCase = true) && it.password == password
                }
                if (employee != null) {
                    loggedInEmployeeId.value = employee.id
                    loggedInCompanyId.value = employee.companyId
                    loggedInUserType.value = "employee"
                    triggerPushNotification(
                        "Autenticado (Empleado) 🦷",
                        "Bienvenido ${employee.name} a la intranet corporativa."
                    )
                } else {
                    authError = "Credenciales incorrectas. Pruebe: carlos@dentalplus.com / 1234"
                }
            }
        }
    }

    fun logout() {
        loggedInUserType.value = null
        loggedInCompanyId.value = null
        loggedInEmployeeId.value = null
        loggedInClient.value = null
        activeChatPartner.value = null
        authError = null
        triggerPushNotification(
            "Cierre de Sesión Seguro 🔐",
            "Has salido del entorno privado. Sesión encriptada finalizada."
        )
    }

    fun loginClient(email: String, pass: String) {
        viewModelScope.launch {
            authError = null
            val user = registeredClients.value.find { it.email.equals(email, ignoreCase = true) && it.password == pass }
            if (user != null) {
                loggedInClient.value = user
                loggedInUserType.value = "client"
                triggerPushNotification(
                    "Cliente Autenticado ✅",
                    "Bienvenido al área de pacientes, ${user.name}."
                )
            } else {
                authError = "Credenciales incorrectas. Pruebe: luis@gmail.com / 1234"
            }
        }
    }

    fun registerClient(
        name: String,
        lastName: String,
        email: String,
        phone: String,
        documentId: String,
        birthDate: String,
        address: String?,
        pass: String,
        estado: String,
        ciudad: String
    ) {
        viewModelScope.launch {
            authError = null
            if (name.isBlank() || lastName.isBlank() || email.isBlank() || phone.isBlank() || documentId.isBlank() || birthDate.isBlank() || pass.isBlank() || estado.isBlank() || ciudad.isBlank()) {
                authError = "Por favor complete todos los campos obligatorios (*)."
                return@launch
            }
            val exists = registeredClients.value.any { it.email.equals(email, ignoreCase = true) }
            if (exists) {
                authError = "El correo ya se encuentra registrado."
                return@launch
            }
            val newUser = ClientUser(
                id = 0,
                name = name,
                lastName = lastName,
                email = email,
                phone = phone,
                documentId = documentId,
                birthDate = birthDate,
                address = address,
                password = pass,
                estado = estado,
                ciudad = ciudad
            )
            val newId = repository.insertClient(newUser)
            val registeredFullUser = newUser.copy(id = newId.toInt())
            loggedInClient.value = registeredFullUser
            loggedInUserType.value = "client"
            triggerPushNotification(
                "Cliente Registrado ✅",
                "¡Bienvenido, $name $lastName! Tu cuenta de cliente ha sido creada y guardada en la base de datos Room."
            )
        }
    }

    fun toggleFavoriteDentist(dentistId: Int) {
        val current = favoriteDentists.value.toMutableSet()
        if (current.contains(dentistId)) {
            current.remove(dentistId)
        } else {
            current.add(dentistId)
        }
        favoriteDentists.value = current
        triggerPushNotification(
            "Favoritos Actualizados ⭐",
            "Has actualizado tu lista de odontólogos favoritos."
        )
    }

    fun toggleFavoriteCompany(companyId: Int) {
        val current = favoriteCompanies.value.toMutableSet()
        if (current.contains(companyId)) {
            current.remove(companyId)
        } else {
            current.add(companyId)
        }
        favoriteCompanies.value = current
        triggerPushNotification(
            "Favoritos Actualizados ⭐",
            "Has actualizado tu lista de clínicas favoritas."
        )
    }

    fun bookClientAppointment(targetType: String, targetId: Int, targetName: String, targetDetail: String, dateText: String, timeText: String, reasonDesc: String) {
        val clientId = loggedInClient.value?.id ?: 1
        val clientName = loggedInClient.value?.let { "${it.name} ${it.lastName}" } ?: "Cliente"
        val newAppt = ClientAppointment(
            id = System.currentTimeMillis(),
            clientId = clientId,
            clientName = clientName,
            targetType = targetType,
            targetId = targetId,
            targetName = targetName,
            targetDetail = targetDetail,
            dateText = dateText,
            timeText = timeText,
            reasonDesc = if (reasonDesc.isBlank()) "Consulta General" else reasonDesc
        )
        clientAppointments.value = clientAppointments.value + newAppt
        triggerPushNotification(
            "Cita Solicitada 📅",
            "Has solicitado una cita con $targetName para el $dateText a las $timeText."
        )
    }

    fun registerPagoMovil(appointmentId: Long, bankName: String, phone: String, docId: String, amountUsd: Double, reference: String) {
        val clientName = loggedInClient.value?.let { "${it.name} ${it.lastName}" } ?: "Cliente"
        val bsRate = 36.5
        val amountBs = amountUsd * bsRate
        
        val receipt = PagoMovilReceipt(
            id = System.currentTimeMillis(),
            clientName = clientName,
            recipient = "DentiConnect B2B S.A.S.",
            phone = phone,
            documentId = docId,
            bankName = bankName,
            amountBs = amountBs,
            reference = reference,
            dateString = "Hoy, " + java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
        )
        
        val updatedAppts = clientAppointments.value.map { appt ->
            if (appt.id == appointmentId) {
                appt.copy(paymentStatus = "Pagado con Pago Móvil (Ref #$reference) ✅", paymentReceipt = receipt)
            } else {
                appt
            }
        }
        clientAppointments.value = updatedAppts
        pagoMovilReceipts.value = pagoMovilReceipts.value + receipt
        triggerPushNotification(
            "Pago Móvil Registrado 📱",
            "Referencia #$reference por Bs. ${String.format("%.2f", amountBs)} registrada con éxito."
        )
    }

    fun registerNewCompanyB2B(name: String, address: String, phone: String, email: String, plan: String, pass: String) {
        viewModelScope.launch {
            val company = Company(
                name = name,
                address = address,
                phone = phone,
                email = email,
                logo = "clinic_logo_default",
                subscriptionTier = plan,
                status = "Verificada",
                password = pass
            )
            val newCompanyId = repository.insertCompany(company)
            loggedInCompanyId.value = newCompanyId.toInt()
            loggedInUserType.value = "company"
            loggedInEmployeeId.value = -1
            
            triggerPushNotification(
                "SaaS Corporativo Creado 🏢",
                "Felicidades. Has registrado tu empresa '$name' con plan SaaS $plan."
            )
        }
    }

    fun registerNewEmployeeB2B(name: String, specialty: String, role: String, phone: String, email: String, pass: String, companyId: Int) {
        viewModelScope.launch {
            val employee = DentistProfile(
                name = name,
                specialty = specialty,
                distanceKm = 0.0,
                city = "Buenos Aires",
                isVerified = true,
                licenseNumber = "MN-${(10000..99999).random()}", 
                rating = 5.0,
                companyId = companyId,
                clinicRole = role,
                phone = phone,
                biography = "Colaborador clínico incorporado formalmente a los canales administrativos de la empresa.",
                avatar = "dra_female_2",
                email = email,
                password = pass
            )
            repository.insertDentist(employee)
            
            // Auto login as this new employee
            val updatedList = repository.dentists.first()
            val savedEmployee = updatedList.find { it.email.equals(email, ignoreCase = true) }
            if (savedEmployee != null) {
                loggedInEmployeeId.value = savedEmployee.id
                loggedInCompanyId.value = companyId
                loggedInUserType.value = "employee"
            }
            triggerPushNotification(
                "Empleado Registrado 🦷",
                "¡Bienvenido, $name! Tu perfil ha sido enlazado a la intranet de tu clínica."
            )
        }
    }


    // --- Price Configuration Actions (Admin Controls) ---
    fun updatePlanPriceValue(planId: String, newPrice: Double) {
        viewModelScope.launch {
            repository.updatePlanPrice(planId, newPrice)
            triggerPushNotification(
                "Tarifas SaaS Actualizadas 💰",
                "La tarifa del plan '${planId.uppercase()}' se reajustó a $${newPrice} USD."
            )
        }
    }


    // --- Company Registration (Delegates to registerNewCompanyB2B) ---
    fun registerNewClinic(name: String, address: String, phone: String, email: String, plan: String) {
        registerNewCompanyB2B(name, address, phone, email, plan, "1234")
    }

    // --- Chat Interactions ---
    fun sendDirectMessage(content: String) {
        val partner = activeChatPartner.value ?: return
        val sender = currentUserId
        val sCompanyId = loggedInCompanyId.value ?: return
        if (content.isBlank()) return
        
        viewModelScope.launch {
            repository.sendChatMessage(sender, partner.id, content, sCompanyId)
            
            // Autoreply simulation
            if (content.contains("hola", ignoreCase = true) || content.contains("reporte", ignoreCase = true)) {
                kotlinx.coroutines.delay(1200)
                repository.sendChatMessage(
                    senderId = partner.id,
                    receiverId = sender,
                    content = "Entendido colega. He verificado el panel SaaS correspondiente a nuestra empresa. La información está resguardada.",
                    companyId = sCompanyId
                )
                triggerPushNotification(
                    "Mensaje de Colega 💬",
                    "Nuevo mensaje cifrado de ${partner.name}."
                )
            }
        }
    }

    // --- Feed Post Actions ---
    fun writeFeedPost(content: String, segment: String, isSponsored: Boolean = false) {
        if (content.isBlank()) return
        val authorName = currentUserProfile?.name ?: "Administración"
        val authorTitle = currentUserProfile?.let { "${it.specialty} • ${it.clinicRole}" } ?: "Empresa Admin"
        val avatar = currentUserProfile?.avatar ?: "clinic_logo_default"
        val compId = loggedInCompanyId.value

        viewModelScope.launch {
            val newPost = FeedPost(
                authorName = authorName,
                authorTitle = authorTitle,
                authorAvatar = avatar,
                content = content,
                industrySegment = segment,
                isSponsored = isSponsored,
                likes = 0,
                commentsCount = 0,
                timestampSecs = System.currentTimeMillis() / 1000,
                companyId = compId
            )
            repository.insertFeedPost(newPost)
            triggerPushNotification(
                "Comunicado Publicado 📣",
                "Tu mensaje fue fijado en los canales internos de la empresa."
            )
        }
    }

    fun likePost(post: FeedPost) {
        viewModelScope.launch {
            repository.likeFeedPost(post)
        }
    }

    // --- Meeting Scheduling Calendar ---
    fun scheduleNetworkingMeeting(title: String, dentist: DentistProfile, dateText: String, location: String) {
        val sender = currentUserId
        val compId = loggedInCompanyId.value ?: 1
        viewModelScope.launch {
            repository.scheduleMeeting(
                title = title,
                hostId = sender,
                guestId = dentist.id,
                guestName = dentist.name,
                guestSpecialty = dentist.specialty,
                guestAvatar = dentist.avatar,
                dateTimeText = dateText,
                dateTimeMillis = System.currentTimeMillis() + 86400000,
                location = location,
                companyId = compId
            )
            triggerPushNotification(
                "Cita de Trabajo Agendada 📅",
                "Has convocado a ${dentist.name} para: $dateText."
            )
        }
    }

    fun respondToMeeting(meetingId: Int, approve: Boolean) {
        viewModelScope.launch {
            val status = if (approve) "Aceptada" else "Rechazada"
            repository.updateMeetingStatus(meetingId, status)
            triggerPushNotification(
                "Cita de Trabajo Actualizada 📅",
                "Se registró la reunión interna como '$status'."
            )
        }
    }

    // --- System Push Notification Simulator ---
    fun triggerPushNotification(title: String, description: String) {
        val id = System.currentTimeMillis()
        val newAlert = AppNotification(id, title, description, "Ahora")
        
        val current = _notificationsList.value.toMutableList()
        current.add(0, newAlert)
        _notificationsList.value = current

        activeBannerNotification.value = newAlert
    }

    fun clearActiveAlertBanner() {
        activeBannerNotification.value = null
    }

    // --- Mock Subscription Premium Checkout ---
    var cardName by mutableStateOf("")
    var cardNumber by mutableStateOf("")
    var cardExpiry by mutableStateOf("")
    var cardCvc by mutableStateOf("")
    var selectedTierToBuy by mutableStateOf<SubscriptionPlan?>(null)
    var isCheckingOut by mutableStateOf(false)
    var isCheckoutSuccess by mutableStateOf(false)

    fun executeSecureSubscription(plan: SubscriptionPlan) {
        viewModelScope.launch {
            isCheckingOut = true
            kotlinx.coroutines.delay(1800)
            isCheckingOut = false
            isCheckoutSuccess = true
            
            triggerPushNotification(
                "Suscripción SaaS Activada 💳",
                "Se autorizó la modalidad premium. Cargo de $${plan.price} USD procesado encriptado."
            )
        }
    }

    fun resetCheckoutStates() {
        cardName = ""
        cardNumber = ""
        cardExpiry = ""
        cardCvc = ""
        selectedTierToBuy = null
        isCheckoutSuccess = false
        isCheckingOut = false
    }
}
