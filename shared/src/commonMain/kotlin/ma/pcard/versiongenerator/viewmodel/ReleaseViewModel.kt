package ma.pcard.versiongenerator.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ma.pcard.versiongenerator.data.GitHubService
import java.io.File

class ReleaseViewModel : ViewModel() {
    var tag by mutableStateOf("")
    var title by mutableStateOf("")
    var notes by mutableStateOf("")
    var status by mutableStateOf("")
    var isReleasing by mutableStateOf(false)

    fun init(major: String, minor: String, build: String) {
        if (tag.isEmpty()) {
            tag = "$major.$minor.$build"
            title = "Release $tag"
            notes = "Release notes for version $tag"
        }
    }

    fun createRelease(folderPath: String, assembleType: String) {
        viewModelScope.launch {
            isReleasing = true
            status = "Creating release..."
            try {
                val releaseInfo = GitHubService.createRelease(tag, title, notes)
                val uploadUrl = releaseInfo.first
                
                status = "Uploading APK..."
                val apkFolder = if (assembleType == "debug") "n5demo/build/outputs/apk/debug" else "n5demo/build/outputs/apk/release"
                val apkDir = File(folderPath, apkFolder)
                val apkFile = apkDir.listFiles()?.find { it.extension == "apk" }
                
                if (apkFile != null) {
                    GitHubService.uploadAsset(uploadUrl, apkFile)
                    status = "Release created and APK uploaded successfully!"
                } else {
                    status = "Release created, but APK not found in $apkFolder"
                }
            } catch (e: Exception) {
                status = "Error: ${e.message}"
                e.printStackTrace()
            } finally {
                isReleasing = false
            }
        }
    }
}
