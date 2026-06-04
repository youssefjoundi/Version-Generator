package ma.pcard.versiongenerator.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.awt.Desktop
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

class ConfigViewModel : ViewModel() {
    var folderPath by mutableStateOf("")
    var keystorePath by mutableStateOf("")
    var storePass by mutableStateOf("Lamyae_1234")
    var alias by mutableStateOf("key0")
    var keyPass by mutableStateOf("Lamyae_1234")
    var appNameP by mutableStateOf("CMIPos_AUTO_N86")
    var appIDP by mutableStateOf("com.xgd.N5APPN86")
    var major by mutableStateOf("18")
    var minor by mutableStateOf("08")
    var build by mutableStateOf("1")
    var profileProd by mutableStateOf(true)
    var loggerEmv by mutableStateOf(false)
    var loggerCore by mutableStateOf(false)
    var assembleType by mutableStateOf("debug") // debug or release

    var output by mutableStateOf("")
    var isRunning by mutableStateOf(false)
    var isSuccess by mutableStateOf(false)

    fun runGradleCommand() {
        viewModelScope.launch {
            isRunning = true
            isSuccess = false
            output = "Starting clean and assemble...\n"
            
            try {
                withContext(Dispatchers.IO) {
                    val processBuilder = ProcessBuilder()
                    val command = mutableListOf<String>()
                    
                    // Windows gradlew.bat
                    command.add("cmd.exe")
                    command.add("/c")
                    command.add("gradlew.bat")
                    command.add("clean")
                    command.add("-Pkeystore=${keystorePath}")
                    command.add("-PstorePass=${storePass}")
                    command.add("-Palias=${alias}")
                    command.add("-PkeyPass=${keyPass}")
                    command.add("-PappNameP=${appNameP}")
                    command.add("-PappIDP=${appIDP}")
                    command.add("-Pmajor=${major}")
                    command.add("-Pminor=${minor}")
                    command.add("-Pbuild=${build}")
                    command.add("-PprofileProd=${profileProd}")
                    command.add("-PLOGGER_EMV=${loggerEmv}")
                    command.add("-PLOGGER_CORE=${loggerCore}")
                    
                    val task = if (assembleType == "debug") ":n5demo:assembleDebug" else ":n5demo:assembleRelease"
                    command.add(task)

                    processBuilder.command(command)
                    processBuilder.directory(java.io.File(folderPath))
                    processBuilder.redirectErrorStream(true)

                    val process = processBuilder.start()
                    val reader = BufferedReader(InputStreamReader(process.inputStream))
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        withContext(Dispatchers.Main) {
                            output += line + "\n"
                        }
                    }
                    val exitCode = process.waitFor()
                    withContext(Dispatchers.Main) {
                        output += "\nProcess finished with exit code $exitCode"
                        if (exitCode == 0) {
                            isSuccess = true
                        }
                    }
                }
            } catch (e: Exception) {
                output += "\nError: ${e.message}"
                e.printStackTrace()
            } finally {
                isRunning = false
            }
        }
    }

    fun locateApk() {
        val apkFolder = File(folderPath, "n5demo/build/outputs/apk/$assembleType")
        if (apkFolder.exists()) {
            try {
                Desktop.getDesktop().open(apkFolder)
            } catch (e: Exception) {
                output += "\nError opening folder: ${e.message}"
            }
        } else {
            output += "\nError: APK folder not found at ${apkFolder.absolutePath}"
        }
    }
}
