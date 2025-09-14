package com.flownest.app.data.repo

import com.flownest.app.core.model.*
import com.flownest.app.core.model.CheckinStatus.Done
import com.flownest.app.data.db.CheckinDao
import com.flownest.app.data.db.FlowDao
import com.flownest.app.data.db.StepDao
import com.flownest.app.domain.repository.CheckinRepository
import com.flownest.app.domain.repository.FlowRepository
import com.flownest.app.domain.repository.TodayRepository
import kotlinx.coroutines.flow.Flow as KFlow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.abs

class FlowRepositoryImpl(
    private val flowDao: FlowDao,
    private val stepDao: StepDao
) : FlowRepository {

    override suspend fun upsertFlow(flow: Flow, steps: List<Step>) {
        flowDao.upsert(flow)
        stepDao.deleteFor(flow.id)
        stepDao.upsertAll(steps)
    }

    override fun activeFlows(): KFlow<List<Flow>> = flowDao.activeFlows()

    override fun stepsFor(flowId: String): KFlow<List<Step>> = stepDao.stepsFor(flowId)
}

class CheckinRepositoryImpl(
    private val checkinDao: CheckinDao
) : CheckinRepository {

    override suspend fun record(checkin: Checkin) {
        checkinDao.upsert(checkin)
    }

    override fun recentForFlow(flowId: String, limit: Int): KFlow<List<Checkin>> =
        checkinDao.lastForFlow(flowId, limit)

    override fun streak(flowId: String): KFlow<Int> =
        recentForFlow(flowId, 60).map { list ->
            var streak = 0
            var day = LocalDate.now()
            val doneDays = list.filter { it.status == Done }.map { it.localDate }.toSet()
            while (doneDays.contains(day.toString())) {
                streak++
                day = day.minusDays(1)
            }
            streak
        }
}

class TodayRepositoryImpl(
    private val flowDao: FlowDao
) : TodayRepository {

    override fun today(windowMinutes: Int): KFlow<List<Flow>> =
        flowDao.activeFlows().map { flows ->
            val nowMinutes = LocalTime.now().toSecondOfDay() / 60
            flows.filter { f ->
                when (f.anchorType) {
                    AnchorType.Time -> {
                        val t = f.anchorValue?.let {
                            try { LocalTime.parse(it) } catch (_: Exception) { null }
                        }
                        if (t == null) true else {
                            val mins = t.toSecondOfDay() / 60
                            val diff = abs(mins - nowMinutes)
                            diff <= windowMinutes || f.mode == FlowMode.Long
                        }
                    }
                }
            }.sortedWith(
                compareBy<Flow> { f ->
                    f.anchorValue?.let { s ->
                        try { LocalTime.parse(s) } catch (_: Exception) { LocalTime.MIDNIGHT }
                    } ?: LocalTime.MIDNIGHT
                }.thenBy { it.createdAt }
            )
        }
}
