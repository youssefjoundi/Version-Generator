package ma.pcard.versiongenerator.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ma.pcard.versiongenerator.ui.components.AssembleTypeDropdown
import ma.pcard.versiongenerator.ui.components.BooleanDropdown
import ma.pcard.versiongenerator.viewmodel.ConfigViewModel
import java.awt.Frame
import java.io.File
import javax.swing.JFileChooser

@Composable
fun HomeScreen(
    viewModel: ConfigViewModel,
    onNavigateToRelease: (String, String, String, String, String, String) -> Unit
) {
    val scrollState = rememberScrollState()
    val outputScrollState = rememberScrollState()

    LaunchedEffect(viewModel.output) {
        outputScrollState.animateScrollTo(outputScrollState.maxValue)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Gradle Configuration", style = MaterialTheme.typography.headlineMedium)

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = viewModel.folderPath,
                onValueChange = { viewModel.folderPath = it },
                label = { Text("Project Folder") },
                modifier = Modifier.weight(1f),
                leadingIcon = { Icon(Icons.Default.Folder, contentDescription = null) }
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                val chooser = JFileChooser()
                chooser.fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
                if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                    viewModel.folderPath = chooser.selectedFile.absolutePath
                }
            }) {
                Icon(Icons.Default.Folder, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Select")
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = viewModel.keystorePath,
                onValueChange = { viewModel.keystorePath = it },
                label = { Text("Keystore File") },
                modifier = Modifier.weight(1f),
                leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) }
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                val fd = java.awt.FileDialog(null as Frame?, "Select Keystore File", java.awt.FileDialog.LOAD)
                fd.isVisible = true
                if (fd.file != null) {
                    viewModel.keystorePath = File(fd.directory, fd.file).absolutePath
                }
            }) {
                Icon(Icons.Default.Key, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Select")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = viewModel.storePass, onValueChange = { viewModel.storePass = it }, label = { Text("Store Pass") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = viewModel.alias, onValueChange = { viewModel.alias = it }, label = { Text("Alias") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = viewModel.keyPass, onValueChange = { viewModel.keyPass = it }, label = { Text("Key Pass") }, modifier = Modifier.weight(1f))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = viewModel.appNameP, onValueChange = { viewModel.appNameP = it }, label = { Text("App Name") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = viewModel.appIDP, onValueChange = { viewModel.appIDP = it }, label = { Text("App ID") }, modifier = Modifier.weight(1f))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = viewModel.major, onValueChange = { viewModel.major = it }, label = { Text("Major") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = viewModel.minor, onValueChange = { viewModel.minor = it }, label = { Text("Minor") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = viewModel.build, onValueChange = { viewModel.build = it }, label = { Text("Build") }, modifier = Modifier.weight(1f))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            BooleanDropdown("Prod Profile", viewModel.profileProd) { viewModel.profileProd = it }
            BooleanDropdown("EMV Logger", viewModel.loggerEmv) { viewModel.loggerEmv = it }
            BooleanDropdown("Core Logger", viewModel.loggerCore) { viewModel.loggerCore = it }
        }

        AssembleTypeDropdown(viewModel.assembleType) { viewModel.assembleType = it }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { viewModel.runGradleCommand() },
                modifier = Modifier.weight(1f),
                enabled = !viewModel.isRunning && viewModel.folderPath.isNotEmpty() && viewModel.keystorePath.isNotEmpty()
            ) {
                if (viewModel.isRunning) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text("Running...")
                } else {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Run Gradle Command")
                }
            }

            if (viewModel.isSuccess) {
                Button(
                    onClick = { viewModel.locateApk() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Icon(Icons.Default.Folder, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("locate Apk")
                }
            }
        }

        if (viewModel.isSuccess) {
            Button(
                onClick = {
                    onNavigateToRelease(viewModel.major, viewModel.minor, viewModel.build, viewModel.folderPath, viewModel.appIDP, viewModel.assembleType)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Icon(Icons.Default.Create, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Continue to GitHub Release")
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Terminal, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text("Output:", style = MaterialTheme.typography.titleMedium)
        }
        Surface(
            modifier = Modifier.fillMaxWidth().height(300.dp),
            color = MaterialTheme.colorScheme.onSurface,
            shape = MaterialTheme.shapes.medium
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(outputScrollState)
                    .padding(8.dp)
            ) {
                Text(
                    text = viewModel.output,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.surface
                    )
                )
            }
        }
    }
}
