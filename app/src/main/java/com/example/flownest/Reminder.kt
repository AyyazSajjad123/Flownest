package com.flownest.featurereminders

interface ReminderScheduler {
    fun schedule(flowId: String)
    fun cancel(flowId: String)
}

class ReminderSchedulerImpl : ReminderScheduler {
    override fun schedule(flowId: String) { /* Phase 3 */ }
    override fun cancel(flowId: String) { /* Phase 3 */ }
}
