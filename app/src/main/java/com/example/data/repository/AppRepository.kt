package com.example.data.repository

import com.example.data.local.AppDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.first
import org.json.JSONArray

class AppRepository(private val appDao: AppDao) {

    val dentists: Flow<List<DentistProfile>> = appDao.getAllDentists()
    val companies: Flow<List<Company>> = appDao.getAllCompanies()
    val feedPosts: Flow<List<FeedPost>> = appDao.getAllFeedPosts()
    val meetings: Flow<List<Meeting>> = appDao.getAllMeetings()
    val plans: Flow<List<SubscriptionPlan>> = appDao.getAllPlans()
    val clients: Flow<List<ClientUser>> = appDao.getAllClients()

    suspend fun getDentistById(id: Int): DentistProfile? = appDao.getDentistById(id)

    suspend fun insertDentist(dentist: DentistProfile) = appDao.insertDentist(dentist)

    suspend fun insertCompany(company: Company): Long = appDao.insertCompany(company)

    suspend fun insertClient(client: ClientUser): Long = appDao.insertClient(client)

    suspend fun updateCompany(company: Company) = appDao.updateCompany(company)

    suspend fun insertFeedPost(post: FeedPost) = appDao.insertFeedPost(post)

    suspend fun updateFeedPost(post: FeedPost) = appDao.updateFeedPost(post)

    suspend fun likeFeedPost(post: FeedPost) {
        val nextLiked = !post.isLiked
        val nextLikes = if (nextLiked) post.likes + 1 else post.likes - 1
        appDao.updateFeedPost(post.copy(isLiked = nextLiked, likes = nextLikes))
    }

    fun getChatMessagesFlow(userA: Int, userB: Int): Flow<List<ChatMessage>> =
        appDao.getChatMessagesFlow(userA, userB)

    suspend fun sendChatMessage(senderId: Int, receiverId: Int, content: String, companyId: Int) {
        val msg = ChatMessage(
            senderId = senderId,
            receiverId = receiverId,
            content = content,
            timestamp = System.currentTimeMillis(),
            isEncrypted = true,
            isRead = false,
            companyId = companyId
        )
        appDao.insertChatMessage(msg)
    }

    suspend fun scheduleMeeting(
        title: String,
        hostId: Int,
        guestId: Int,
        guestName: String,
        guestSpecialty: String,
        guestAvatar: String,
        dateTimeText: String,
        dateTimeMillis: Long,
        location: String,
        companyId: Int
    ) {
        val meeting = Meeting(
            title = title,
            hostId = hostId,
            guestId = guestId,
            guestName = guestName,
            guestSpecialty = guestSpecialty,
            guestAvatar = guestAvatar,
            dateTimeText = dateTimeText,
            dateTimeMillis = dateTimeMillis,
            location = location,
            status = "Pendiente",
            companyId = companyId
        )
        appDao.insertMeeting(meeting)
    }

    suspend fun updateMeetingStatus(meetingId: Int, status: String) {
        appDao.updateMeetingStatus(meetingId, status)
    }

    suspend fun updatePlanPrice(planId: String, price: Double) {
        appDao.updatePlanPrice(planId, price)
    }

    suspend fun seedInitialDataIfEmpty() {
        val existingPlans = appDao.getAllPlans().firstOrNull() ?: emptyList()
        if (existingPlans.isNotEmpty()) return

        // 1. Seed Plans
        val plan1Features = "[\\\"Muro corporativo básico\\\", \\\"Gestión de mini-plantel (hasta 3 colab.)\\\", \\\"Citas internas básicas\\\", \\\"Panel SaaS\\\"]"
        val plan2Features = "[\\\"Muro corporativo prioritario\\\", \\\"Gestión de colab. ilimitados (SaaS)\\\", \\\"Chat corporativo encriptado E2E\\\", \\\"Doblado de seguridad DentiShield\\\", \\\"Soporte SaaS 24/7\\\"]"
        val plan3Features = "[\\\"Multi-sucursales SaaS\\\", \\\"Reportes auditables de actividad\\\", \\\"Control avanzado de honorarios y suscripción\\\", \\\"Políticas estrictas de privacidad con firmas digitales\\\"]"

        val defaultPlans = listOf(
            SubscriptionPlan("basico", "SaaS Básico Clínicas", 39.0, plan1Features),
            SubscriptionPlan("premium", "SaaS Profesional Pro", 79.0, plan2Features),
            SubscriptionPlan("corporativo", "SaaS Multi-Clínica Unlimited", 249.0, plan3Features)
        )
        appDao.insertPlans(defaultPlans)

        // 2. Seed Companies (Empresas)
        val defaultCompanies = listOf(
            Company(1, "Clínica Odontológica DentalPlus", "Av. Del Libertador 1500, Buenos Aires", "+54 11 4821-2299", "admin@dentalplus.com", "clinic_logo_1", "Corporativo", "Verificada", "1234"),
            Company(2, "Sonrisas y Estética Ortodoncia", "Calle Corrientes 2400, Buenos Aires", "+54 11 4983-3344", "info@sonrisasyestetica.com", "clinic_logo_2", "Básico", "Pendiente", "1234"),
            Company(3, "Centro Maxilofacial Metropolitano", "Av. Santa Fe 3200, Buenos Aires", "+54 11 4112-9988", "contacto@maxilo.com", "clinic_logo_3", "Premium", "Verificada", "1234")
        )
        appDao.insertCompanies(defaultCompanies)

        // 3. Seed Dentists (Employees)
        val defaultDentists = listOf(
            DentistProfile(
                id = 1,
                name = "Dr. Carlos Mendoza",
                specialty = "Ortodoncia",
                distanceKm = 1.2,
                city = "Buenos Aires",
                isVerified = true,
                licenseNumber = "MN-39201",
                rating = 4.9,
                companyId = 1,
                clinicRole = "Director Clínico",
                phone = "+54 11 9882-1234",
                biography = "Especialista galardonado en ortodoncia estética e invisible mediante alineadores. Apasionado por la tecnología 3D aplicada a la odontología.",
                avatar = "dr_male_1",
                email = "carlos@dentalplus.com",
                password = "1234"
            ),
            DentistProfile(
                id = 2,
                name = "Dra. Sofía Silva",
                specialty = "Implantología",
                distanceKm = 2.4,
                city = "Buenos Aires",
                isVerified = true,
                licenseNumber = "MN-48201",
                rating = 4.8,
                companyId = 1,
                clinicRole = "Especialista Senior",
                phone = "+54 11 4832-9012",
                biography = "Doctora en Rehabilitación Oral e Implantes de carga inmediata. Columnista en revistas del sector y conferencista internacional.",
                avatar = "dra_female_1",
                email = "sofia@dentalplus.com",
                password = "1234"
            ),
            DentistProfile(
                id = 3,
                name = "Dr. Javier Rojas",
                specialty = "Cirugía Maxilofacial",
                distanceKm = 4.7,
                city = "Buenos Aires",
                isVerified = true,
                licenseNumber = "MN-51203",
                rating = 4.7,
                companyId = 3,
                clinicRole = "Director Clínico",
                phone = "+54 11 4102-1209",
                biography = "Especialista en cirugía correctiva mandibular, patologías de la ATM e injertos óseos de alta complejidad.",
                avatar = "dr_male_2",
                email = "javier@maxilo.com",
                password = "1234"
            ),
            DentistProfile(
                id = 4,
                name = "Dra. Valeria Ponce",
                specialty = "Odontopediatría",
                distanceKm = 8.5,
                city = "Buenos Aires",
                isVerified = false,
                licenseNumber = "MN-60412",
                rating = 4.3,
                companyId = 2,
                clinicRole = "Residente Principal",
                phone = "+54 11 4771-3456",
                biography = "Comprometida en brindar a los niños una experiencia dental divertida, indolora y educativa. Tratamiento amigable.",
                avatar = "dra_female_2",
                email = "valeria@sonrisas.com",
                password = "1234"
            ),
            DentistProfile(
                id = 5,
                name = "Dr. Alejandro Gómez",
                specialty = "Endodoncia",
                distanceKm = 12.0,
                city = "La Plata",
                isVerified = true,
                licenseNumber = "MN-49215",
                rating = 4.6,
                companyId = 1,
                clinicRole = "Socio Consultor",
                phone = "+54 221 489-1122",
                biography = "Tratamientos pulpares indoloros con magnificación óptica microscópica y limas rotatorias de última generación.",
                avatar = "dr_male_3",
                email = "alejandro@dentalplus.com",
                password = "1234"
            )
        )
        appDao.insertDentists(defaultDentists)

        // 4. Seed Feed Posts with corporate separation
        val defaultPosts = listOf(
            FeedPost(
                1,
                "Dr. Carlos Mendoza",
                "Ortodoncista • DentalPlus",
                "dr_male_1",
                "COMUNICADO DE DIRECCIÓN: Iniciamos el proceso de auditoría semestral del SaaS clínico para todo el personal. Por favor, revisen que sus reportes de actividades estén actualizados en el portal antes del viernes.",
                "General",
                isSponsored = false,
                likes = 12,
                isLiked = false,
                commentsCount = 2,
                timestampSecs = System.currentTimeMillis() / 1000 - 3600,
                companyId = 1
            ),
            FeedPost(
                2,
                "Lanzamiento NSK Biomax",
                "Proveedor Corporativo • Sponsored",
                "clinic_logo_3",
                "Soporte exclusivo para clínicas afiliadas: Adquiera las nuevas turbinas clínicas esterilizables y reciba un 20% de descuento en el lote anual de insumos y mantenimiento de autoclaves.",
                "Implantología",
                isSponsored = true,
                likes = 15,
                isLiked = false,
                commentsCount = 5,
                timestampSecs = System.currentTimeMillis() / 1000 - 10800,
                companyId = null // Global corporate promotion
            ),
            FeedPost(
                3,
                "Dra. Sofía Silva",
                "Implantóloga • DentalPlus",
                "dra_female_1",
                "AVISO INTERNO: Recordamos al equipo de cirugía que la calibración de las tomografías CBCT corporativas fue completada exitosamente. El equipo de DentalPlus ya puede operar con normalidad.",
                "General",
                isSponsored = false,
                likes = 8,
                isLiked = false,
                commentsCount = 1,
                timestampSecs = System.currentTimeMillis() / 1000 - 86400,
                companyId = 1
            )
        )
        appDao.insertFeedPosts(defaultPosts)

        // 5. Seed Chat Messages between Dr. Carlos Mendoza (id = 1) and Dra. Sofía Silva (id = 2) in Company 1
        val defaultMessages = listOf(
            ChatMessage(1, 1, 2, "Hola Dra. Sofía, ¿pudo revisar el reporte de auditoría de DentalPlus del mes pasado para guardarlo en el SaaS?", System.currentTimeMillis() - 7200000, true, true, 1),
            ChatMessage(2, 2, 1, "Hola Dr. Carlos. Sí, ya lo subí al panel administrativo de la empresa y está listo para la firma del director.", System.currentTimeMillis() - 3600000, true, true, 1),
            ChatMessage(3, 1, 2, "Excelente, muchas gracias. Así mantenemos la documentación isolada y en orden de forma segura.", System.currentTimeMillis() - 1800000, true, false, 1)
        )
        for (msg in defaultMessages) {
            appDao.insertChatMessage(msg)
        }

        // 6. Seed default meetings (Isolated inside companyId = 1)
        val defaultMeetings = listOf(
            Meeting(
                id = 1,
                title = "Sesión de Trabajo: Conciliación de Cuentas DentalPlus",
                hostId = 2,
                guestId = 1,
                guestName = "Dr. Carlos Mendoza",
                guestSpecialty = "Ortodoncia",
                guestAvatar = "dr_male_1",
                dateTimeText = "Mañana, 16:30 hs",
                dateTimeMillis = System.currentTimeMillis() + 86400000,
                location = "Sala de Juntas Principal",
                status = "Aceptada",
                companyId = 1
            ),
            Meeting(
                id = 2,
                title = "Auditoría Interna de Normas de Esterilización",
                hostId = 1,
                guestId = 2,
                guestName = "Dra. Sofía Silva",
                guestSpecialty = "Implantología",
                guestAvatar = "dra_female_1",
                dateTimeText = "Próximo Lunes, 10:00 hs",
                dateTimeMillis = System.currentTimeMillis() + (86400000 * 3),
                location = "Área de Quirófanos",
                status = "Pendiente",
                companyId = 1
            )
        )
        for (meet in defaultMeetings) {
            appDao.insertMeeting(meet)
        }

        // Seeding default Venezuelan clients
        val existingClients = appDao.getAllClients().firstOrNull() ?: emptyList()
        if (existingClients.isEmpty()) {
            val defaultClients = listOf(
                ClientUser(
                    id = 1,
                    name = "Luis",
                    lastName = "Pérez",
                    documentId = "V-18765432",
                    birthDate = "1995-05-12",
                    address = "Av. Francisco de Miranda, Chacao",
                    phone = "0412-5551234",
                    email = "luis@gmail.com",
                    password = "1234",
                    estado = "Miranda",
                    ciudad = "Chacao"
                ),
                ClientUser(
                    id = 2,
                    name = "María",
                    lastName = "Rodríguez",
                    documentId = "V-24321098",
                    birthDate = "1998-09-22",
                    address = "Av. Principal de Las Mercedes, Caracas",
                    phone = "0414-9994567",
                    email = "maria@gmail.com",
                    password = "1234",
                    estado = "Distrito Capital",
                    ciudad = "Caracas"
                )
            )
            for (c in defaultClients) {
                appDao.insertClient(c)
            }
        }
    }
}
