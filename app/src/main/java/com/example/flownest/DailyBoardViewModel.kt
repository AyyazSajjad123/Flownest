package com.flownest.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flownest.app.core.model.Checkin
import com.flownest.app.core.model.CheckinStatus
import com.flownest.app.core.model.Flow as ModelFlow
import com.flownest.app.core.model.Step as ModelStep
import com.flownest.app.core.util.DateUtils
import com.flownest.app.domain.repository.CheckinRepository
import com.flownest.app.domain.repository.FlowRepository
import com.flownest.app.domain.repository.TodayRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow as KFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BoardItem(
    val id: String,
    val title: String,
    val steps: List<ModelStep>,
    val streak: Int,
    val todayDone: Boolean
)

@HiltViewModel
class DailyBoardViewModel @Inject constructor(
    private val flows: FlowRepository,
    private val checkins: CheckinRepository,
    private val today: TodayRepository
) : ViewModel() {

    val uiState = today.today(windowMinutes = 120)
        .flatMapLatest { todays: List<ModelFlow> ->
            combine(
                stepsMap(todays),
                streaks(todays),
                todayDoneMap(todays)
            ) { stepsMap, streakMap, doneMap ->
                todays.map { f ->
                    BoardItem(
                        id = f.id,
                        title = f.title,
                        steps = stepsMap[f.id] ?: emptyList(),
                        streak = streakMap[f.id] ?: 0,
                        todayDone = doneMap[f.id] ?: false
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private fun stepsMap(todays: List<ModelFlow>): KFlow<Map<String, List<ModelStep>>> {
        val streams: List<KFlow<List<ModelStep>>> = todays.map { f -> flows.stepsFor(f.id) }
        return if (streams.isEmpty()) flowOf(emptyMap()) else
            combine(streams) { arrays ->
                buildMap {
                    todays.forEachIndexed { i, f -> put(f.id, arrays[i]) }
                }
            }
    }

    private fun streaks(todays: List<ModelFlow>): KFlow<Map<String, Int>> {
        val streams: List<KFlow<Int>> = todays.map { f -> checkins.streak(f.id) }
        return if (streams.isEmpty()) flowOf(emptyMap()) else
            combine(streams) { arr ->
                buildMap {
                    todays.forEachIndexed { i, f -> put(f.id, arr[i]) }
                }
            }
    }

    private fun todayDoneMap(todays: List<ModelFlow>): KFlow<Map<String, Boolean>> {
        val streams: List<KFlow<List<Checkin>>> =
            todays.map { f -> checkins.recentForFlow(f.id, 1) }
        return if (streams.isEmpty()) flowOf(emptyMap()) else
            combine(streams) { arr ->
                val d = DateUtils.todayString()
                buildMap {
                    todays.forEachIndexed { i, f ->
                        val list = arr[i]
                        put(f.id, list.any { it.localDate == d && it.status == CheckinStatus.Done })
                    }
                }
            }
    }

    fun checkinFirstStep(flowId: String, stepId: String) = viewModelScope.launch {
        checkins.record(
            Checkin(
                flowId = flowId,
                stepId = stepId,
                localDate = DateUtils.todayString(),
                status = CheckinStatus.Done
            )
        )
    }
}
