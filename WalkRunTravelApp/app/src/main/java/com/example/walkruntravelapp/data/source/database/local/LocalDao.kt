package com.example.walkruntravelapp.data.source.database.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.example.walkruntravelapp.data.local.entity.ChatEntity
import com.example.walkruntravelapp.data.local.entity.DonePlanEntity
import com.example.walkruntravelapp.data.local.entity.MovementTypeEntity
import com.example.walkruntravelapp.data.local.entity.PlanEntity
import com.example.walkruntravelapp.data.local.entity.ProfileEntity
import com.example.walkruntravelapp.data.local.entity.RouteEntity
import com.example.walkruntravelapp.data.local.entity.RouteTypeEntity

import com.example.walkruntravelapp.data.source.database.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalDao {

    // ═══════════════════════════════════════════════════════════
    // CHATS
    // ═══════════════════════════════════════════════════════════

    /** Вставка сообщения в таблицу Chats */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChat(chat: ChatEntity): Long

    /** Взятие всех сообщений из Chats (лучше фильтровать по user_id) */
    @Query("SELECT * FROM chats ORDER BY sent_at ASC")
    fun getAllChats(): Flow<List<ChatEntity>>

    // ═══════════════════════════════════════════════════════════
    // PROFILES
    // ═══════════════════════════════════════════════════════════

    /** Взятие профиля из Profiles (по id пользователя) */
    @Query("SELECT * FROM profiles WHERE id = :userId LIMIT 1")
    fun getProfile(userId: String): Flow<ProfileEntity?>

    /** Обновление пользователя (upsert — вставка или обновление) */
    @Insert
    suspend fun upsertProfile(profile: ProfileEntity)

    // ═══════════════════════════════════════════════════════════
    // DONEPLAN
    // ═══════════════════════════════════════════════════════════

    /** Взятие всех данных из DonePlan */
    @Query("SELECT * FROM doneplan ORDER BY finished_at DESC")
    fun getAllDonePlans(): Flow<List<DonePlanEntity>>

    /** Вставка данных в таблицу DonePlan */
    @Insert
    suspend fun insertDonePlan(item: DonePlanEntity)

    // ═══════════════════════════════════════════════════════════
    // PLAN
    // ═══════════════════════════════════════════════════════════

    /** Взятие всех данных из Plan */
    @Query("SELECT * FROM plan ORDER BY day ASC")
    fun getAllPlans(): Flow<List<PlanEntity>>

    // ═══════════════════════════════════════════════════════════
    // ROUTES
    // ═══════════════════════════════════════════════════════════

    /** Вставка пути в таблицу Routes */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoute(route: RouteEntity): Long //ЧЁ???

    // ═══════════════════════════════════════════════════════════
    // Справочники (MovementTypes, RouteTypes)
    // ═══════════════════════════════════════════════════════════

    /** Взятие всех данных из MovementTypes */
    @Query("SELECT * FROM movementtypes ORDER BY name ASC")
    fun getAllMovementTypes(): Flow<List<MovementTypeEntity>>

    /** Взятие всех данных из RouteTypes */
    @Query("SELECT * FROM routetypes ORDER BY name ASC")
    fun getAllRouteTypes(): Flow<List<RouteTypeEntity>>
}