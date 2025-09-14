package com.flownest.app.domain.usecase

import com.flownest.app.domain.repository.CheckinRepository
import com.flownest.app.domain.repository.FlowRepository
import com.flownest.app.domain.repository.TodayRepository

import com.flownest.app.core.model.Flow as ModelFlow
import com.flownest.app.core.model.Step as ModelStep
import com.flownest.app.core.model.Checkin as ModelCheckin

import kotlinx.coroutines.flow.Flow as KFlow

/** Create or update a Flow with its Steps */
class CreateFlow(private val repo: FlowRepository) {
    suspend operator fun invoke(flow: ModelFlow, steps: List<ModelStep>) =
        repo.upsertFlow(flow, steps)
}

/** Get Today’s flows based on anchor window (default 120 minutes) */
class GenerateTodayFlows(private val repo: TodayRepository) {
    operator fun invoke(windowMinutes: Int = 120): KFlow<List<ModelFlow>> =
        repo.today(windowMinutes)
}

/** Record a check-in for a step on the local day */
class RecordCheckin(private val repo: CheckinRepository) {
    suspend operator fun invoke(checkin: ModelCheckin) =
        repo.record(checkin)
}

/** Optional helpers — use if you need them in UI/ViewModels */

class GetActiveFlows(private val repo: FlowRepository) {
    operator fun invoke(): KFlow<List<ModelFlow>> = repo.activeFlows()
}

class GetStepsForFlow(private val repo: FlowRepository) {
    operator fun invoke(flowId: String): KFlow<List<ModelStep>> = repo.stepsFor(flowId)
}
