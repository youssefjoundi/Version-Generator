# Version Generator

A professional Compose Multiplatform desktop application designed to automate Gradle builds and streamline GitHub release management for Android/KMP projects.

## 🚀 Features

- **Gradle Build Automation**: Configure and execute complex Gradle commands via a user-friendly interface.
- **Terminal Integration**: Real-time log streaming from Gradle execution directly into a built-in dark-themed terminal.
- **GitHub Release Management**:
    - Automatic tag generation based on `major.minor.build`.
    - Integrated APK asset upload.
    - Release history browsing with search and filtering.
- **MVVM Architecture**: Clean separation of concerns for robust and maintainable code.
- **Material 3 UI**: Modern, responsive design with high-quality Material Icons.

## 🛠 Prerequisites

- **Java JDK 17** or higher.
- **Gradle** installed and configured in your environment.
- **GitHub Personal Access Token (PAT)**: Used for creating releases and uploading assets.
- **Project Configuration**: Create a `config.properties` file in the root directory with the following fields:
    ```properties
    github.token=your_github_pat
    github.owner=repository_owner
    github.repo=repository_name
    ```
    *(Note: This file is excluded from version control via `.gitignore` for security).*

## 🏁 Getting Started

### Running the Application

To start the desktop application, run the following command from the project root:

```powershell
.\gradlew.bat :desktopApp:run
```

## 📖 How to Use

### 1. Home Screen (Gradle Configuration)
- **Project Folder**: Select the root directory of the project you want to build.
- **Keystore Selection**: Choose your `.jks` file and provide the necessary credentials (Store Pass, Alias, Key Pass).
- **App Details**: Enter the App Name and App ID.
- **Version Management**: Set the `Major`, `Minor`, and `Build` numbers.
- **Build Flags**: Toggle production profiles and logging (EMV/Core) using dropdowns.
- **Assemble Type**: Choose between `debug` and `release` builds.
- **Execute**: Click "Run Gradle Command" to start the build. Monitor the output in the terminal area below.
- **Next Step**: Once the build succeeds, a "Continue to GitHub Release" button will appear.

### 2. Create Release Screen
- **Auto-Fill**: The screen automatically generates the tag in `major.minor.build` format.
- **Release Details**: Provide a Title and detailed Release Notes.
- **Upload**: Click "Create Release & Upload APK". The app will automatically find the generated APK in your project folder and upload it to GitHub.

### 3. Release List Screen
- **View History**: Browse all previous releases for the configured repository.
- **Search**: Quickly find specific releases using the search bar.
- **Assets**: View metadata for attached assets (like APK sizes).

## 📂 Project Structure

- `shared/src/commonMain/kotlin`: Core logic, ViewModels, and UI components.
    - `data/`: API services (GitHub integration).
    - `model/`: Data classes for releases and configurations.
    - `ui/`: Compose screens and reusable components.
    - `viewmodel/`: Business logic and state management.
- `desktopApp/`: JVM-specific entry point and configuration.

## ⚙️ Technical Details

- **Framework**: Compose Multiplatform
- **Language**: Kotlin
- **Networking**: `HttpURLConnection` for lightweight API calls.
- **Architecture**: MVVM (Model-View-ViewModel)
- **Icons**: Material Design 3

---
Developed with ❤️ by Junie.