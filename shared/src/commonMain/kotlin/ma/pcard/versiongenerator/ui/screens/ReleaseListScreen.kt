package ma.pcard.versiongenerator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ma.pcard.versiongenerator.model.GitHubRelease

@Composable
fun ReleaseListScreen(viewModel: ma.pcard.versiongenerator.viewmodel.ReleaseListViewModel) {
    LaunchedEffect(Unit) {
        viewModel.fetchReleases()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("GitHub Releases", style = MaterialTheme.typography.headlineMedium)
        
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = { viewModel.searchQuery = it },
                label = { Text("Search Releases") },
                modifier = Modifier.weight(1f),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
            )
            IconButton(onClick = { viewModel.fetchReleases() }) {
                Icon(Icons.Default.Refresh, contentDescription = "Refresh")
            }
        }

        if (viewModel.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (viewModel.error != null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Error: ${viewModel.error}", color = MaterialTheme.colorScheme.error)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(viewModel.filteredReleases) { release ->
                    ReleaseItem(release)
                }
            }
        }
    }
}

@Composable
fun ReleaseItem(release: GitHubRelease) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(release.name.ifBlank { release.tagName }, style = MaterialTheme.typography.titleLarge)
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = release.tagName,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(release.createdAt.substringBefore("T"), style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            Text(
                text = release.body,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3
            )
            
            if (release.assets.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text("Assets:", style = MaterialTheme.typography.labelLarge)
                release.assets.forEach { asset ->
                    Text("- ${asset.name} (${asset.size / 1024} KB)", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
