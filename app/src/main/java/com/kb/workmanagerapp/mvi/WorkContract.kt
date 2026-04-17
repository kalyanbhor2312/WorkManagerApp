package com.kb.workmanagerapp.mvi

import androidx.work.WorkInfo

data class WorkViewState(
    val workInfos: List<WorkInfo> = emptyList(),
    val lastOutput: String? = null
)

sealed class WorkIntent {
    object StartOneTimeWork : WorkIntent()
    object StartPeriodicWork : WorkIntent()
    object StartDelayedWork : WorkIntent()
    object StartConstrainedWork : WorkIntent()
    object StartChainedWork : WorkIntent()
    object StartUniqueWork : WorkIntent()
    object CancelAllWork : WorkIntent()
}
