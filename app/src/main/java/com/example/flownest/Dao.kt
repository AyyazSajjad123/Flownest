package com.flownest.app.data.db

import androidx.room.*
import com.flownest.app.core.model.*
import kotlinx.coroutines.flow.Flow as KFlow

@Dao
interface FlowDao {
    @Upsert
    suspend fun upsert(flow: Flow)

    @Query("""
        SELECT * FROM flows
        WHERE isActive = 1
        ORDER BY (anchorValue IS NULL) ASC, anchorValue ASC, createdAt ASC
    """)
    fun activeFlows(): KFlow<List<Flow>>

    @Query("SELECT * FROM flows WHERE id = :id LIMIT 1")
    suspend fun get(id: String): Flow?
}

@Dao
interface StepDao {
    @Upsert
    suspend fun upsertAll(steps: List<Step>)

    @Query("SELECT * FROM steps WHERE flowId = :flowId ORDER BY ord ASC")
    fun stepsFor(flowId: String): KFlow<List<Step>>

    @Query("DELETE FROM steps WHERE flowId = :flowId")
    suspend fun deleteFor(flowId: String)
}

@Dao
interface CheckinDao {
    @Upsert
    suspend fun upsert(checkin: Checkin)

    @Query("SELECT * FROM checkins WHERE flowId = :flowId AND localDate = :localDate")
    suspend fun byFlowAndDay(flowId: String, localDate: String): List<Checkin>

    @Query("SELECT * FROM checkins WHERE flowId = :flowId ORDER BY localDate DESC LIMIT :limit")
    fun lastForFlow(flowId: String, limit: Int = 30): KFlow<List<Checkin>>
}

@Dao
interface UserPrefsDao {
    @Upsert
    suspend fun put(prefs: UserPrefsKV)

    @Query("SELECT * FROM user_prefs WHERE `key` = :key LIMIT 1")
    suspend fun get(key: String): UserPrefsKV?
}
