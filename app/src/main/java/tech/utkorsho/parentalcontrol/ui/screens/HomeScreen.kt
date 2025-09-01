package tech.utkorsho.parentalcontrol.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import tech.utkorsho.parentalcontrol.message.AppControlCommand

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: CommandViewModel = viewModel()) {
    val commands by vm.commands.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Parental Control") }) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                "Child device is connected to gRPC backend",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(12.dp))
            Text("Commands received:", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            if (commands.isEmpty()) {
                Text("No commands yet...", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn {
                    items(commands) { cmd -> CommandItem(cmd) }
                }
            }
        }
    }
}

@Composable
fun CommandItem(cmd: AppControlCommand) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (cmd.allowed) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("App: ${cmd.appName}", style = MaterialTheme.typography.bodyLarge)
            Text(
                if (cmd.allowed) "Status: Allowed" else "Status: Blocked",
                style = MaterialTheme.typography.bodyMedium
            )
            Text("At: ${cmd.timestamp}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
