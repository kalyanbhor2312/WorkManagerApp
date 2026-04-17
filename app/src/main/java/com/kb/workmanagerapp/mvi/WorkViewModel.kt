package com.kb.workmanagerapp.mvi

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import com.kb.workmanagerapp.workers.SimpleWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class WorkViewModel(application: Application) : AndroidViewModel(application) {

    private val workManager = WorkManager.getInstance(application)

    private val _viewState = MutableStateFlow(WorkViewState())
    val viewState: StateFlow<WorkViewState> = _viewState.asStateFlow()

    init {
        observeWork()
    }

    private fun observeWork() {
        viewModelScope.launch {
            workManager.getWorkInfosByTagLiveData("work_tag").asFlow().collect { infos ->
                _viewState.update { it.copy(workInfos = infos) }
            }
        }
    }

    fun handleIntent(intent: WorkIntent) {
        when (intent) {
            is WorkIntent.StartOneTimeWork -> startOneTimeWork()
            is WorkIntent.StartPeriodicWork -> startPeriodicWork()
            is WorkIntent.StartDelayedWork -> startDelayedWork()
            is WorkIntent.StartConstrainedWork -> startConstrainedWork()
            is WorkIntent.StartChainedWork -> startChainedWork()
            is WorkIntent.StartUniqueWork -> startUniqueWork()
            is WorkIntent.CancelAllWork -> cancelAllWork()
        }
    }

    private fun startOneTimeWork() {
        val request = OneTimeWorkRequestBuilder<SimpleWorker>()
            .addTag("work_tag")
            .setInputData(workDataOf("input_key" to "OneTimeWork"))
            .build()
        workManager.enqueue(request)
    }

    private fun startPeriodicWork() {
        val request = PeriodicWorkRequestBuilder<SimpleWorker>(15, TimeUnit.MINUTES)
            .addTag("work_tag")
            .setInputData(workDataOf("input_key" to "PeriodicWork"))
            .build()
        workManager.enqueue(request)
    }

    private fun startDelayedWork() {
        val request = OneTimeWorkRequestBuilder<SimpleWorker>()
            .addTag("work_tag")
            .setInitialDelay(10, TimeUnit.SECONDS)
            .setInputData(workDataOf("input_key" to "DelayedWork"))
            .build()
        workManager.enqueue(request)
    }

    private fun startConstrainedWork() {
        val constraints = Constraints.Builder()
            .setRequiresCharging(true)
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<SimpleWorker>()
            .addTag("work_tag")
            .setConstraints(constraints)
            .setInputData(workDataOf("input_key" to "ConstrainedWork"))
            .build()
        workManager.enqueue(request)
    }

    private fun startChainedWork() {
        val request1 = OneTimeWorkRequestBuilder<SimpleWorker>()
            .addTag("work_tag")
            .setInputData(workDataOf("input_key" to "Chain-1"))
            .build()
        val request2 = OneTimeWorkRequestBuilder<SimpleWorker>()
            .addTag("work_tag")
            .setInputData(workDataOf("input_key" to "Chain-2"))
            .build()
        
        workManager.beginWith(request1)
            .then(request2)
            .enqueue()
    }

    private fun startUniqueWork() {
        val request = OneTimeWorkRequestBuilder<SimpleWorker>()
            .addTag("work_tag")
            .setInputData(workDataOf("input_key" to "UniqueWork"))
            .build()
        workManager.enqueueUniqueWork(
            "unique_work_name",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    private fun cancelAllWork() {
        workManager.cancelAllWorkByTag("work_tag")
    }

    // Extension to convert LiveData to Flow
    private fun <T> androidx.lifecycle.LiveData<T>.asFlow(): kotlinx.coroutines.flow.Flow<T> = kotlinx.coroutines.flow.flow {
        val channel = kotlinx.coroutines.channels.Channel<T>(kotlinx.coroutines.channels.Channel.CONFLATED)
        val observer = androidx.lifecycle.Observer<T> {
            channel.trySend(it)
        }
        with(kotlinx.coroutines.Dispatchers.Main.immediate) {
            observeForever(observer)
        }
        try {
            for (value in channel) {
                emit(value)
            }
        } finally {
            with(kotlinx.coroutines.Dispatchers.Main.immediate) {
                removeObserver(observer)
            }
        }
    }
}
