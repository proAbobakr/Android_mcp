# Android MCP Client

A fully-featured Android application that acts as a **Model Context Protocol (MCP)** client, allowing you to connect to any MCP server and dynamically display various types of data.

## Features

### 🔌 Universal MCP Server Connectivity
- Connect to any MCP server via HTTP/HTTPS
- Full MCP protocol support (version 2024-11-05)
- Automatic server initialization and capability detection

### 📊 Dynamic Content Rendering
The app supports displaying multiple content types dynamically:

- **Text Content**: Plain text, formatted text, headings
- **Images**: URL-based images with captions
- **Videos**: Video content display with metadata
- **Lists**: Ordered and unordered lists
- **Charts**: Line charts, bar charts, pie charts, scatter plots
- **Tables**: Data tables with headers and rows
- **Code**: Syntax-highlighted code blocks
- **Links**: Clickable links with descriptions
- **Error Messages**: Formatted error displays

### 🛠️ MCP Features
- **Tools**: Browse and execute available MCP tools
- **Resources**: Access and read MCP resources
- **Real-time Results**: View tool execution results in real-time
- **Error Handling**: Comprehensive error display and handling

## Architecture

The app is built using modern Android development practices:

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM (Model-View-ViewModel)
- **Networking**: OkHttp
- **JSON Parsing**: Gson
- **Image Loading**: Coil
- **Charts**: MPAndroidChart
- **Video**: Media3 ExoPlayer

## Project Structure

```
app/
├── src/main/java/com/mcpclient/
│   ├── MainActivity.kt              # Main entry point
│   ├── models/
│   │   ├── MCPModels.kt            # MCP protocol models
│   │   └── ContentModels.kt        # Content type models
│   ├── network/
│   │   └── MCPClient.kt            # MCP client implementation
│   ├── data/
│   │   └── ContentParser.kt        # Content parsing utilities
│   └── ui/
│       ├── MCPViewModel.kt         # State management
│       ├── MCPScreen.kt            # Main UI screens
│       ├── ContentRenderer.kt      # Content display components
│       └── theme/                  # App theming
```

## Building the App

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17 or later
- Android SDK with API level 34
- Gradle 8.2+

### Build Steps

1. **Clone the repository**:
   ```bash
   git clone <repository-url>
   cd Android_mcp
   ```

2. **Open in Android Studio**:
   - Open Android Studio
   - Select "Open an Existing Project"
   - Navigate to the cloned directory

3. **Sync Gradle**:
   - Android Studio will automatically sync Gradle
   - Wait for dependencies to download

4. **Build the project**:
   ```bash
   ./gradlew build
   ```

5. **Run on device/emulator**:
   - Connect an Android device or start an emulator
   - Click "Run" in Android Studio or use:
   ```bash
   ./gradlew installDebug
   ```

## Usage

### Connecting to an MCP Server

1. **Launch the app** on your Android device
2. **Enter the server URL** in the connection screen (e.g., `http://localhost:3000`)
3. **Tap "Connect"** to establish connection
4. Once connected, you'll see the server information

### Browsing Tools

1. Navigate to the **"Tools"** tab
2. Browse available tools provided by the server
3. Tap any tool to execute it
4. View results in the **"Results"** tab

### Accessing Resources

1. Navigate to the **"Resources"** tab
2. Browse available resources
3. Tap any resource to read its content
4. View the content in the **"Results"** tab

### Viewing Results

1. Navigate to the **"Results"** tab
2. See all tool executions and resource reads
3. Content is dynamically rendered based on type
4. Use **"Clear All"** to clear the results

## Content Type Examples

### Text
```json
{
  "type": "text",
  "text": "Hello from MCP server!"
}
```

### Image
```json
{
  "type": "image",
  "url": "https://example.com/image.png",
  "caption": "Sample image"
}
```

### Chart
```json
{
  "type": "chart",
  "chartType": "bar",
  "title": "Monthly Sales",
  "labels": ["Jan", "Feb", "Mar"],
  "datasets": [{
    "label": "Sales",
    "values": [100, 150, 200],
    "color": "#FF6384"
  }]
}
```

### Table
```json
{
  "type": "table",
  "title": "User Data",
  "headers": ["Name", "Age", "City"],
  "rows": [
    ["Alice", "30", "NYC"],
    ["Bob", "25", "SF"]
  ]
}
```

### List
```json
{
  "type": "list",
  "title": "Todo Items",
  "items": ["Task 1", "Task 2", "Task 3"],
  "ordered": false
}
```

## MCP Protocol Support

This client implements the MCP protocol specification (2024-11-05) with support for:

- **Initialize/Initialized**: Server handshake and capability negotiation
- **Tools**: `tools/list` and `tools/call`
- **Resources**: `resources/list` and `resources/read`
- **Error Handling**: Standard JSON-RPC error responses

## Configuration

### Server URL
The default server URL is `http://localhost:3000`. You can change this in the connection screen.

For testing with a local MCP server on your development machine:
- Use `http://10.0.2.2:3000` for Android emulator
- Use your computer's local IP for physical devices (e.g., `http://192.168.1.100:3000`)

### Network Security
The app allows cleartext traffic for development. For production, ensure your MCP server uses HTTPS.

## Dependencies

Key dependencies used in this project:

```kotlin
// Core Android
androidx.core:core-ktx:1.12.0
androidx.lifecycle:lifecycle-runtime-ktx:2.6.2
androidx.activity:activity-compose:1.8.1

// Jetpack Compose
androidx.compose:compose-bom:2023.10.01
androidx.compose.material3:material3

// Networking
com.squareup.okhttp3:okhttp:4.12.0
com.google.code.gson:gson:2.10.1

// Image & Video
io.coil-kt:coil-compose:2.5.0
androidx.media3:media3-exoplayer:1.2.0

// Charts
com.github.PhilJay:MPAndroidChart:v3.1.0
```

## Troubleshooting

### Connection Issues
- Ensure the MCP server is running and accessible
- Check firewall settings
- Verify the server URL is correct
- For emulator, use `10.0.2.2` instead of `localhost`

### Build Issues
- Clean the project: `./gradlew clean`
- Invalidate caches in Android Studio
- Ensure you have the correct JDK version (17)

### Content Not Displaying
- Check the MCP server's response format
- Verify content types match the expected format
- Check logcat for parsing errors

## Contributing

Contributions are welcome! Please feel free to submit pull requests or open issues.

## License

This project is open source and available under the MIT License.

## MCP Resources

- [MCP Specification](https://spec.modelcontextprotocol.io/)
- [MCP Servers](https://github.com/modelcontextprotocol/servers)
- [MCP Documentation](https://modelcontextprotocol.io/)

## Support

For issues or questions:
1. Check the troubleshooting section
2. Review the MCP specification
3. Open an issue on GitHub
