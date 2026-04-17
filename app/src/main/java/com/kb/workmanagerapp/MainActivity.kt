package com.kb.workmanagerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.work.WorkInfo
import com.kb.workmanagerapp.mvi.WorkIntent
import com.kb.workmanagerapp.mvi.WorkViewModel
import com.kb.workmanagerapp.ui.theme.WorkManagerAppTheme

class MainActivity : ComponentActivity() {
    private val viewModel: WorkViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WorkManagerAppTheme {
                val state by viewModel.viewState.collectAsState()
                WorkManagerScreen(
                    state = state,
                    onIntent = viewModel::handleIntent
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkManagerScreen(
    state: com.kb.workmanagerapp.mvi.WorkViewState,
    onIntent: (WorkIntent) -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text("WorkManager MVI") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Text(text = "Controls", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            
            @OptIn(ExperimentalLayoutApi::class)
            androidx.compose.foundation.layout.FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = { onIntent(WorkIntent.StartOneTimeWork) }) { Text("OneTime") }
                Button(onClick = { onIntent(WorkIntent.StartPeriodicWork) }) { Text("Periodic") }
                Button(onClick = { onIntent(WorkIntent.StartDelayedWork) }) { Text("Delayed") }
                Button(onClick = { onIntent(WorkIntent.StartConstrainedWork) }) { Text("Constrained") }
                Button(onClick = { onIntent(WorkIntent.StartChainedWork) }) { Text("Chained") }
                Button(onClick = { onIntent(WorkIntent.StartUniqueWork) }) { Text("Unique") }
                Button(
                    onClick = { onIntent(WorkIntent.CancelAllWork) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Cancel All") }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Work Status", style = MaterialTheme.typography.titleMedium)
            
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.workInfos) { info ->
                    WorkInfoCard(info)
                }
            }
        }
    }
}

@Composable
fun WorkInfoCard(info: WorkInfo) {
    Card(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = "ID: ${info.id}", style = MaterialTheme.typography.bodySmall)
            Text(text = "State: ${info.state}", style = MaterialTheme.typography.bodyLarge)
            Text(text = "Tags: ${info.tags.joinToString()}", style = MaterialTheme.typography.bodySmall)
            
            val output = info.outputData.getString("output_key")
            if (output != null) {
                Text(text = "Output: $output", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
