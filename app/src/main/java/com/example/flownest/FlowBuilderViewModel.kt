package com.flownest.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flownest.app.core.model.*
import com.flownest.app.domain.repository.FlowRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BuilderState(
    val title: String = "My flow",
    val purpose: String = "",
    val anchorHHmm: String = "07:00",
    val mode: FlowMode = FlowMode.Long,
    val steps: List<String> = listOf("Step 1", "Step 2"),
    val titleError: String? = null,
    val anchorError: String? = null,
    val stepsErrorIndex: Int? = null,
    val saved: Boolean = false
)

@HiltViewModel
class FlowBuilderViewModel @Inject constructor(
    private val repo: FlowRepository
) : ViewModel() {

    private val _state = MutableStateFlow(BuilderState())
    val state = _state.asStateFlow()

    fun updateTitle(s: String) {
        _state.value = _state.value.copy(
            title = s,
            titleError = if (s.isBlank()) "Title required" else null
        )
    }
    fun updatePurpose(s: String) { _state.value = _state.value.copy(purpose = s) }
    fun updateAnchor(s: String) {
        _state.value = _state.value.copy(
            anchorHHmm = s,
            anchorError = if (isValidTime(s)) null else "Use 24-hour HH:mm (e.g., 07:00)"
        )
    }
    fun toggleMode() {
        _state.value = _state.value.copy(
            mode = if (_state.value.mode == FlowMode.Long) FlowMode.Short else FlowMode.Long
        )
    }
    fun addStep() {
        _state.value = _state.value.copy(steps = _state.value.steps + "New step")
    }
    fun removeStep(index: Int) {
        val list = _state.value.steps.toMutableList()
        if (index in list.indices && list.size > 1) {
            list.removeAt(index)
            _state.value = _state.value.copy(
                steps = list,
                stepsErrorIndex = null
            )
        }
    }
    fun editStep(i: Int, v: String) {
        val list = _state.value.steps.toMutableList()
        if (i in list.indices) {
            list[i] = v
            _state.value = _state.value.copy(
                steps = list,
                stepsErrorIndex = if (v.isBlank()) i else null
            )
        }
    }

    private fun isValidTime(s: String): Boolean =
        Regex("^([01]\\d|2[0-3]):[0-5]\\d$").matches(s)

    private fun validate(): Boolean {
        val cur = _state.value
        var titleErr: String? = null
        var anchorErr: String? = null
        var stepErrIndex: Int? = null
        if (cur.title.isBlank()) titleErr = "Title required"
        if (!isValidTime(cur.anchorHHmm)) anchorErr = "Use 24-hour HH:mm"
        val firstBlank = cur.steps.indexOfFirst { it.isBlank() }
        if (firstBlank >= 0) stepErrIndex = firstBlank
        if (cur.steps.isEmpty()) stepErrIndex = 0
        _state.value = cur.copy(
            titleError = titleErr,
            anchorError = anchorErr,
            stepsErrorIndex = stepErrIndex
        )
        return titleErr == null && anchorErr == null && stepErrIndex == null
    }

    fun save() = viewModelScope.launch {
        if (!validate()) return@launch
        val s = _state.value
        val flow = Flow(
            title = s.title.trim(),
            purpose = s.purpose.ifBlank { null },
            anchorType = AnchorType.Time,
            anchorValue = s.anchorHHmm,
            mode = s.mode,
            isActive = true
        )
        val steps = s.steps.mapIndexed { idx, title ->
            Step(flowId = flow.id, ord = idx + 1, title = title.trim())
        }
        repo.upsertFlow(flow, steps)
        _state.value = _state.value.copy(saved = true)
    }
}
