package com.kb.workmanagerapp.workers

import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf

class SimpleWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): androidx.work.ListenableWorker.Result {
        val inputData = inputData.getString("input_key") ?: "No input"
        Log.d("SimpleWorker", "Doing work with input: $inputData")
        
        // Simulate some work
        Thread.sleep(3000)
        
        val outputData = workDataOf("output_key" to "Finished work for $inputData")
        return androidx.work.ListenableWorker.Result.success(outputData)
    }
}
