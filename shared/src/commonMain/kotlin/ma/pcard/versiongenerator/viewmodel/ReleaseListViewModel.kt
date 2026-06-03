package ma.pcard.versiongenerator.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ma.pcard.versiongenerator.data.GitHubService
import ma.pcard.versiongenerator.model.GitHubRelease

class ReleaseListViewModel : ViewModel() {
    var releases by mutableStateOf<List<GitHubRelease>>(emptyList())
    var isLoading by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)
    var searchQuery by mutableStateOf("")

    val filteredReleases: List<GitHubRelease>
        get() = if (searchQuery.isEmpty()) {
            releases
        } else {
            releases.filter { 
                it.tagName.contains(searchQuery, ignoreCase = true) || 
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.body.contains(searchQuery, ignoreCase = true)
            }
        }

    fun fetchReleases() {
        viewModelScope.launch {
            isLoading = true
            error = null
            try {
                releases = GitHubService.getReleases()
            } catch (e: Exception) {
                error = e.message
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }
}
