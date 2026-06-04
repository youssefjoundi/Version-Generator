package ma.pcard.versiongenerator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ma.pcard.versiongenerator.data.GitHubService
import ma.pcard.versiongenerator.viewmodel.ReleaseViewModel

@Composable
fun CreateReleaseScreen(
    viewModel: ReleaseViewModel,
    major: String,
    minor: String,
    build: String,
    folderPath: String,
    assembleType: String,
    onBack: () -> Unit
) {
    LaunchedEffect(Unit) {
        // Initialize the ViewModel with the provided version components
        viewModel.init(major, minor, build)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(Modifier.width(8.dp))
            Text("Create GitHub Release", style = MaterialTheme.typography.headlineMedium)
        }

        Text("Target Repository: ${GitHubService.OWNER}/${GitHubService.REPO}", style = MaterialTheme.typography.bodyLarge)
        
        OutlinedTextField(
            value = viewModel.tag,
            onValueChange = { viewModel.tag = it },
            label = { Text("Tag (e.g., v1.0.0)") },
            placeholder = { Text("Enter release tag") },
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = viewModel.title, 
            onValueChange = { viewModel.title = it }, 
            label = { Text("Release Title") }, 
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = viewModel.notes,
            onValueChange = { viewModel.notes = it },
            label = { Text("Release Notes") },
            modifier = Modifier.fillMaxWidth().height(750.dp),
            minLines = 5
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { viewModel.createRelease(folderPath, assembleType) },
            enabled = !viewModel.isReleasing && viewModel.tag.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (viewModel.isReleasing) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                Spacer(Modifier.width(8.dp))
                Text("Creating...")
            } else {
                Text("Create Release & Upload APK")
            }
        }

        if (viewModel.status.isNotEmpty()) {
            val isError = viewModel.status.startsWith("Error")
            Text(
                text = viewModel.status,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        }
    }
}
