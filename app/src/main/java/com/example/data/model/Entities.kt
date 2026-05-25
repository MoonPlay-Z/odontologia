package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dentists")
data class DentistProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val specialty: String,
    val distanceKm: Double,
    val city: String,
    val isVerified: Boolean,
    val licenseNumber: String,
    val rating: Double,
    val companyId: Int?, // Corresponds to Company.id
    val clinicRole: String?, // "Director Clínico", "Especialista Senior", "Residente"
    val phone: String,
    val biography: String,
    val avatar: String,
    val email: String = "",       // Added for B2B employee login
    val password: String = "1234"  // Added for B2B employee login
)

@Entity(tableName = "companies")
data class Company(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val address: String,
    val phone: String,
    val email: String,
    val logo: String,
    val subscriptionTier: String, // "Básico", "Premium", "Corporativo"
    val status: String, // "Verificada", "Pendiente"
    val password: String = "1234" // Added for SaaS Company login
)

@Entity(tableName = "feed_posts")
data class FeedPost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val authorName: String,
    val authorTitle: String,
    val authorAvatar: String,
    val content: String,
    val industrySegment: String, // "General", "Ortodoncia", "Implantología", "Cirugía Maxilofacial"
    val isSponsored: Boolean,
    val likes: Int,
    val isLiked: Boolean = false,
    val commentsCount: Int,
    val timestampSecs: Long,
    val companyId: Int? = null // Added for company-scoped internal announcements
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderId: Int,
    val receiverId: Int,
    val content: String,
    val timestamp: Long,
    val isEncrypted: Boolean = true,
    val isRead: Boolean = false,
    val companyId: Int? = null // Ensured E2E isolation
)

@Entity(tableName = "meetings")
data class Meeting(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val hostId: Int,
    val guestId: Int,
    val guestName: String,
    val guestSpecialty: String,
    val guestAvatar: String,
    val dateTimeText: String,
    val dateTimeMillis: Long,
    val location: String,
    val status: String, // "Pendiente", "Aceptada", "Cancelada"
    val companyId: Int = 1 // Added to isolate workplace scheduling per company
)

@Entity(tableName = "subscription_plans")
data class SubscriptionPlan(
    @PrimaryKey val id: String, // "basico", "premium", "corporativo"
    val name: String,
    val price: Double,
    val featuresJson: String // Serialized features list
)

@Entity(tableName = "clients")
data class ClientUser(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val lastName: String,
    val documentId: String,
    val birthDate: String,
    val address: String?,
    val phone: String,
    val email: String,
    val password: String = "1234",
    val estado: String,
    val ciudad: String
)

