# KtorScope

**KtorScope** is a Kotlin Multiplatform library for inspecting and debugging Ktor HTTP client requests. It provides a comprehensive solution for monitoring, logging, and analyzing network calls in your Android and iOS applications.

## Features

- 🎯 **HTTP Request/Response Inspection**: View detailed information about all HTTP requests and responses
- 📱 **Multiplatform Support**: Works seamlessly on Android and iOS
- 🔍 **Real-time Monitoring**: Monitor network activity in real-time
- 💾 **Persistent Storage**: Store and review historical HTTP logs using Room database
- 🎨 **Beautiful UI**: Modern Compose Multiplatform UI with search, filtering, and detailed view
- 🔄 **Floating Action Button**: Draggable FAB that opens the inspection screen in a bottom sheet
- 📋 **Copy to Clipboard**: Copy cURL commands, request/response bodies, and URLs
- 🎨 **JSON Syntax Highlighting**: Colorful JSON display for better readability
- 🔔 **Notifications**: Get notified about HTTP calls (optional)
- ⚡ **App Shortcuts**: Quick access via app shortcuts (optional)

## Screenshots

### Android

<table>
  <tr>
    <td align="center">
      <img src="screenshot-android/Screenshot_20260108_194542.png" alt="Android - Main Screen" width="300"/>
      <p><em>Main Screen with Floating Action Button</em></p>
    </td>
    <td align="center">
      <img src="screenshot-android/Screenshot_20260108_194555.png" alt="Android - Logs List" width="300"/>
      <p><em>HTTP Logs List View</em></p>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="screenshot-android/Screenshot_20260108_194602.png" alt="Android - Log Details Request" width="300"/>
      <p><em>Request Details View</em></p>
    </td>
    <td align="center">
      <img src="screenshot-android/Screenshot_20260108_194608.png" alt="Android - Log Details Response" width="300"/>
      <p><em>Response Details View</em></p>
    </td>
  </tr>
</table>

**Screen Recording:**

[📹 Watch Android Demo Video](screenshot-android/Screen_recording_20260108_195517.webm)

### iOS

<table>
  <tr>
    <td align="center">
      <img src="screenshot-ios/ios_1.png" alt="iOS - Main Screen" width="300"/>
      <p><em>Main Screen with Floating Action Button</em></p>
    </td>
    <td align="center">
      <img src="screenshot-ios/ios_2.png" alt="iOS - Logs List" width="300"/>
      <p><em>HTTP Logs List View</em></p>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="screenshot-ios/ios_3.png" alt="iOS - Log Details Request" width="300"/>
      <p><em>Request Details View</em></p>
    </td>
    <td align="center">
      <img src="screenshot-ios/ios_4.png" alt="iOS - Log Details Response" width="300"/>
      <p><em>Response Details View</em></p>
    </td>
  </tr>
</table>

## Installation

Add the dependency to your `build.gradle.kts`:

### Version Catalog (Recommended)

If you're using Gradle Version Catalog, add to your `gradle/libs.versions.toml`:

```toml
[versions]
ktorScope = "0.0.4"

[libraries]
ktor-scope = { module = "io.github.iamatulkumar:ktorscope-kmp", version.ref = "ktorScope" }
```

Then use it in your `build.gradle.kts`:

```kotlin
dependencies {
    implementation(libs.ktor.scope)
}
```

### Direct Dependency

For Kotlin Multiplatform projects:

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("io.github.iamatulkumar:ktorscope-kmp:0.0.4")
        }
    }
}
```

For Android-only projects:

```kotlin
dependencies {
    implementation("io.github.iamatulkumar:ktorscope-kmp:0.0.4")
}
```

## Quick Start

### 1. Configure KtorScope

#### Android

Create a custom `Application` class and initialize KtorScope:

```kotlin
import android.app.Application
import io.ktorscope.inspect.config.KtorScopeConfig
import io.ktorscope.inspect.config.KtorScopeConfigStrategy
import io.ktorscope.inspect.impl.GlobalKtorScope

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        GlobalKtorScope.configure(
            strategy = KtorScopeConfigStrategy.Actual(
                config = KtorScopeConfig(this),
                maxPersistenceEntry = 1000   // Maximum number of logs to store
            )
        )
    }
}
```

Register your Application class in `AndroidManifest.xml`:

```xml
<application
    android:name=".MyApplication"
    ...>
    ...
</application>
```

#### iOS

Initialize KtorScope in your `MainViewController`:

```kotlin
import androidx.compose.ui.window.ComposeUIViewController
import io.ktorscope.inspect.impl.GlobalKtorScope
import io.ktorscope.inspect.config.KtorScopeConfig
import io.ktorscope.inspect.config.KtorScopeConfigStrategy

fun MainViewController() = ComposeUIViewController(
    configure = {
        GlobalKtorScope.configure(
            strategy = KtorScopeConfigStrategy.Actual(
                config = KtorScopeConfig(),
                maxPersistenceEntry = 50     // Maximum number of logs to store
            )
        )
    }
) {
    YourApp()
}
```

### 2. Install the KtorScope Plugin

Install the `KtorScopePlugin` in your Ktor HttpClient:

```kotlin
import io.ktorscope.model.plugin.KtorScopePlugin
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine

fun httpClient(engine: HttpClientEngine) = HttpClient(engine) {
    install(KtorScopePlugin())
    
    // Your other plugins...
}
```

### 3. Add the Floating Action Button

Add the `KtorScopeFloatingButton` composable to your main screen:

```kotlin
import io.ktorscope.inspect.ui.KtorScopeFloatingButton
import androidx.compose.material3.MaterialTheme

@Composable
fun App() {
    MaterialTheme {
        YourContent()
        
        // Add the floating action button
        KtorScopeFloatingButton(enabled = true)
    }
}
```

The FAB will appear as a draggable button that opens the KtorScope inspection screen in a bottom sheet when clicked.

## Configuration Options

### KtorScopeConfigStrategy.Actual

The `Actual` strategy provides full functionality:

- `config: KtorScopeConfig` - Configuration object (Android requires Context, iOS doesn't)
- `maxPersistenceEntry: Int` - Maximum number of HTTP logs to store in the database

### KtorScopeConfigStrategy.NoOperation

Use this strategy to disable KtorScope in production builds:

```kotlin
GlobalKtorScope.configure(
    strategy = KtorScopeConfigStrategy.NoOperation
)
```

## Usage

### Making HTTP Requests

Simply use your configured HttpClient as usual. KtorScope will automatically log all requests and responses:

```kotlin
val client = httpClient(createEngine())
val response: YourDataClass = client.get("https://api.example.com/data").body()
```

### Viewing Logs

1. **Via Floating Action Button**: Click the draggable FAB to open the inspection screen

### Features in the Inspection Screen

- **Search**: Use the search bar to filter logs by URL, method, or status code
- **View Details**: Tap on any log entry to see:
  - Request headers and body
  - Response headers and body
  - Status code and timing information
  - Copy cURL command
  - Copy request/response bodies
  - Copy URL
- **Delete All**: Clear all stored logs from the database
- **Colorful JSON**: Request and response bodies are displayed with syntax highlighting

## Requirements

- **Minimum Android SDK**: 24 (Android 7.0)
- **Minimum iOS Version**: 13.0
- **Kotlin**: 1.9.0+
- **Compose Multiplatform**: Compatible with latest version
- **Ktor Client**: 2.0.0+

## Permissions

### Android

Add the following permissions to your `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

### iOS

No additional permissions are required.

## Troubleshooting

### Android: KtorScope not logging requests

1. Ensure you've installed the `KtorScopePlugin` in your HttpClient configuration
2. Verify that `GlobalKtorScope.configure()` is called in your Application's `onCreate()`
3. Check that your Application class is registered in `AndroidManifest.xml`

### iOS: KtorScope not logging requests

1. Ensure you've installed the `KtorScopePlugin` in your HttpClient configuration
2. Verify that `GlobalKtorScope.configure()` is called in your `MainViewController`
3. Make sure you're using the correct HttpClient engine for iOS

### Floating Action Button not appearing

1. Ensure `KtorScopeFloatingButton(enabled = true)` is added to your composable
2. Check that `KtorScopeFloatingButton` is placed inside a MaterialTheme
3. Verify that the composable is actually being rendered (not behind other UI elements)

## Sample Project

This repository includes a sample application (`composeApp`) demonstrating how to integrate and use KtorScope. Refer to the sample code for detailed implementation examples.

## License

```
Copyright 2024

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## Support

For issues, questions, or suggestions, please open an issue on the [GitHub repository](https://github.com/iamatulkumar/KtorScope).
