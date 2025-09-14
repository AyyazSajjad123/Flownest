package com.flownest.app.core.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/* ========= Enums ========= */
enum class AnchorType { Time }
enum class FlowMode { Long, Short }
enum class CheckinStatus { Done, Skipped }

/* ========= Entities ========= */
@Entity(tableName = "flows")
data class Flow(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val purpose: String? = null,
    val anchorType: AnchorType = AnchorType.Time,
    /** HH:mm or null */
    val anchorValue: String? = null,
    val mode: FlowMode = FlowMode.Long,
    val isActive: Boolean = true,
    /** millis for sorting fallback */
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "steps")
data class Step(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val flowId: String,
    val ord: Int,
    val title: String
)

@Entity(tableName = "checkins")
data class Checkin(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val flowId: String,
    val stepId: String,
    /** yyyy-MM-dd (local) */
    val localDate: String,
    val status: CheckinStatus = CheckinStatus.Done
)

@Entity(tableName = "user_prefs")
data class UserPrefsKV(
    @PrimaryKey val key: String,
    val value: String
)
