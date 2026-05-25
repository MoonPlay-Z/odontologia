package com.example.data.local

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    // --- Dentist Profiles ---
    @Query("SELECT * FROM dentists ORDER BY rating DESC")
    fun getAllDentists(): Flow<List<DentistProfile>>

    @Query("SELECT * FROM dentists WHERE companyId = :companyId")
    fun getDentistsByCompany(companyId: Int): Flow<List<DentistProfile>>

    @Query("SELECT * FROM dentists WHERE id = :id LIMIT 1")
    suspend fun getDentistById(id: Int): DentistProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDentist(dentist: DentistProfile)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDentists(dentists: List<DentistProfile>)

    @Query("DELETE FROM dentists")
    suspend fun clearDentists()


    // --- Companies / Clinics ---
    @Query("SELECT * FROM companies ORDER BY name ASC")
    fun getAllCompanies(): Flow<List<Company>>

    @Query("SELECT * FROM companies WHERE id = :id LIMIT 1")
    suspend fun getCompanyById(id: Int): Company?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompany(company: Company): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompanies(companies: List<Company>)

    @Update
    suspend fun updateCompany(company: Company)

    @Query("DELETE FROM companies")
    suspend fun clearCompanies()


    // --- Feed Posts (Promotions, Social) ---
    @Query("SELECT * FROM feed_posts ORDER BY timestampSecs DESC")
    fun getAllFeedPosts(): Flow<List<FeedPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedPost(post: FeedPost)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedPosts(posts: List<FeedPost>)

    @Update
    suspend fun updateFeedPost(post: FeedPost)


    // --- Secure Chat Messages ---
    @Query("SELECT * FROM chat_messages WHERE (senderId = :userA AND receiverId = :userB) OR (senderId = :userB AND receiverId = :userA) ORDER BY timestamp ASC")
    fun getChatMessagesFlow(userA: Int, userB: Int): Flow<List<ChatMessage>>

    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllChatMessages(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessage)


    // --- Networking Meetings / Appts ---
    @Query("SELECT * FROM meetings ORDER BY dateTimeMillis ASC")
    fun getAllMeetings(): Flow<List<Meeting>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeeting(meeting: Meeting)

    @Query("UPDATE meetings SET status = :status WHERE id = :id")
    suspend fun updateMeetingStatus(id: Int, status: String)


    // --- Subscription Plans & Price Controls ---
    @Query("SELECT * FROM subscription_plans")
    fun getAllPlans(): Flow<List<SubscriptionPlan>>

    @Query("SELECT * FROM subscription_plans WHERE id = :id LIMIT 1")
    suspend fun getPlanById(id: String): SubscriptionPlan?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: SubscriptionPlan)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlans(plans: List<SubscriptionPlan>)

    @Query("UPDATE subscription_plans SET price = :price WHERE id = :id")
    suspend fun updatePlanPrice(id: String, price: Double)

    // --- Registered Clients (Venezuela Area) ---
    @Query("SELECT * FROM clients ORDER BY id ASC")
    fun getAllClients(): Flow<List<ClientUser>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClient(client: ClientUser): Long

    @Query("DELETE FROM clients")
    suspend fun clearClients()
}
