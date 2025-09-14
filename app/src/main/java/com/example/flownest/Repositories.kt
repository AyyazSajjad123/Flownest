package com.flownest.app.domain.repository

import kotlinx.coroutines.flow.Flow as KFlow
import com.flownest.app.core.model.Flow as ModelFlow
import com.flownest.app.core.model.Step as ModelStep
import com.flownest.app.core.model.Checkin as ModelCheckin

interface FlowRepository {
    suspend fun upsertFlow(flow: ModelFlow, steps: List<ModelStep>)
    fun activeFlows(): KFlow<List<ModelFlow>>
    fun stepsFor(flowId: String): KFlow<List<ModelStep>>
}

interface CheckinRepository {
    suspend fun record(checkin: ModelCheckin)
    fun recentForFlow(flowId: String, limit: Int = 30): KFlow<List<ModelCheckin>>
    fun streak(flowId: String): KFlow<Int>
}

interface TodayRepository {
    fun today(windowMinutes: Int = 120): KFlow<List<ModelFlow>>
}
