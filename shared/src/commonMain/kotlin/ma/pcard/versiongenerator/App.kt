package ma.pcard.versiongenerator

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import ma.pcard.versiongenerator.ui.screens.CreateReleaseScreen
import ma.pcard.versiongenerator.ui.screens.HomeScreen
import ma.pcard.versiongenerator.ui.screens.ReleaseListScreen
import ma.pcard.versiongenerator.viewmodel.ConfigViewModel
import ma.pcard.versiongenerator.viewmodel.ReleaseListViewModel
import ma.pcard.versiongenerator.viewmodel.ReleaseViewModel

enum class NavItem {
    HOME, RELEASES, CREATE_RELEASE
}

@Composable
fun App() {
    MaterialTheme {
        var currentScreen by remember { mutableStateOf(NavItem.HOME) }
        
        // Navigation arguments for CREATE_RELEASE
        var releaseArgs by remember { mutableStateOf<ReleaseArgs?>(null) }

        val configViewModel: ConfigViewModel = viewModel { ConfigViewModel() }
        val releaseListViewModel: ReleaseListViewModel = viewModel { ReleaseListViewModel() }
        val releaseViewModel: ReleaseViewModel = viewModel { ReleaseViewModel() }

        Scaffold(
            bottomBar = {
                if (currentScreen != NavItem.CREATE_RELEASE) {
                    NavigationBar {
                        NavigationBarItem(
                            selected = currentScreen == NavItem.HOME,
                            onClick = { currentScreen = NavItem.HOME },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                            label = { Text("Home") }
                        )
                        NavigationBarItem(
                            selected = currentScreen == NavItem.RELEASES,
                            onClick = { currentScreen = NavItem.RELEASES },
                            icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Releases") },
                            label = { Text("Releases") }
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                when (currentScreen) {
                    NavItem.HOME -> HomeScreen(
                        viewModel = configViewModel,
                        onNavigateToRelease = { major, minor, build, folder, appID, assembleType ->
                            releaseArgs = ReleaseArgs(major, minor, build, folder, appID, assembleType)
                            currentScreen = NavItem.CREATE_RELEASE
                        }
                    )
                    NavItem.RELEASES -> ReleaseListScreen(
                        viewModel = releaseListViewModel
                    )
                    NavItem.CREATE_RELEASE -> {
                        releaseArgs?.let { args ->
                            CreateReleaseScreen(
                                viewModel = releaseViewModel,
                                major = args.major,
                                minor = args.minor,
                                build = args.build,
                                folderPath = args.folderPath,
                                assembleType = args.assembleType,
                                onBack = { currentScreen = NavItem.HOME }
                            )
                        }
                    }
                }
            }
        }
    }
}

data class ReleaseArgs(
    val major: String,
    val minor: String,
    val build: String,
    val folderPath: String,
    val appIDP: String,
    val assembleType: String
)