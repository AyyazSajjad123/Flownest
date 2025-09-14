package com.flownest.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flownest.app.core.model.AnchorType
import com.flownest.app.core.model.Flow
import com.flownest.app.core.model.FlowMode
import com.flownest.app.core.model.Step
import com.flownest.app.domain.repository.FlowRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * ایپ لانچ پر ایک بار چلے گا: اگر DB خالی ہے تو ایک ڈیمو Flow + Steps ڈال دے۔
 */
@HiltViewModel
class SeedViewModel @Inject constructor(
    private val flows: FlowRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            val existing = flows.activeFlows().first()
            if (existing.isNotEmpty()) return@launch

            val demo = Flow(
                title = "Morning Flow",
                purpose = "Start the day right",
                anchorType = AnchorType.Time,
                anchorValue = "07:00",
                mode = FlowMode.Long,   // Long = Today بورڈ پر ہمیشہ نظر آئے (ونڈو سے باہر بھی)
                isActive = true
            )
            val steps = listOf(
                Step(flowId = demo.id, ord = 1, title = "Drink 1 glass of water"),
                Step(flowId = demo.id, ord = 2, title = "Stretch 2 minutes"),
                Step(flowId = demo.id, ord = 3, title = "Read 2 pages")
            )
            flows.upsertFlow(demo, steps)

            // دوسرا چھوٹا فلو (optional)
            val eve = Flow(
                title = "Evening Flow",
                purpose = "Wind down",
                anchorType = AnchorType.Time,
                anchorValue = "19:00",
                mode = FlowMode.Long,
                isActive = true
            )
            val eveSteps = listOf(
                Step(flowId = eve.id, ord = 1, title = "Walk 5 minutes"),
                Step(flowId = eve.id, ord = 2, title = "Plan tomorrow")
            )
            flows.upsertFlow(eve, eveSteps)
        }
    }
}
