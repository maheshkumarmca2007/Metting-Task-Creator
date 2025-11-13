# Meeting MOM Application

A JavaFX application that processes meeting videos, audio files, or transcripts to automatically generate:
- Minutes of Meeting (MOM)
- Action items and tasks
- User stories for development teams

## Features

- 📹 **Multi-format Input**: Support for video, audio, and text transcripts
- 🤖 **AI-Powered**: Integrates with AI models (OpenAI, Claude, Azure, localhost) for intelligent content extraction
- 🎙️ **Audio/Video Transcription**: Automatically converts media files to text using OpenAI Whisper
- 📝 **MOM Generation**: Automatically creates structured meeting minutes
- ✅ **Task Extraction**: Identifies and organizes action items with priorities
- 📖 **User Story Creation**: Generates agile user stories from meeting discussions
- ⚙️ **Configurable API Keys**: Built-in settings dialog for managing API credentials
- 🔗 **JIRA Integration**: Optional integration to push tasks directly to JIRA (UI ready)
- 💾 **Export Options**: Save as JSON, PDF, or text formats

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- AI API key (OpenAI, Anthropic Claude, or Azure OpenAI)

## Setup

1. **Set Java 17** (if not already in PATH):
   ```powershell
   $env:JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot"
   $env:Path="$env:JAVA_HOME\bin;$env:Path"
   ```

2. **Configure AI API** (Optional - can be done via UI):
   - Edit `src/main/resources/application.properties`, OR
   - Use the built-in Settings dialog after launching the app
   - Supports: OpenAI, Anthropic Claude, Azure OpenAI, or localhost endpoints

3. **Build the project**:
   ```bash
   mvn clean install
   ```

4. **Run the application**:
   ```bash
   mvn javafx:run
   ```

## Project Structure

```
meeting-mom-app/
├── src/
│   ├── main/
│   │   ├── java/com/meetingmom/
│   │   │   ├── MeetingMomApp.java          # Main application entry
│   │   │   ├── controller/                  # JavaFX controllers
│   │   │   │   └── MainController.java
│   │   │   ├── model/                       # Domain models
│   │   │   │   ├── Meeting.java
│   │   │   │   ├── Task.java
│   │   │   │   └── UserStory.java
│   │   │   ├── service/                     # Business logic
│   │   │   │   ├── AIService.java
│   │   │   │   ├── TranscriptService.java
│   │   │   │   ├── MOMService.java
│   │   │   │   └── ExportService.java
│   │   │   └── util/                        # Utilities
│   │   │       └── ConfigManager.java
│   │   └── resources/
│   │       ├── fxml/                        # UI layouts
│   │       │   └── main-view.fxml
│   │       ├── css/                         # Stylesheets
│   │       │   └── styles.css
│   │       └── application.properties       # Configuration
│   └── test/                                # Unit tests
├── pom.xml                                  # Maven configuration
└── README.md
```

## Usage

### Quick Start

1. **Launch the application**
   ```bash
   java -jar target/meeting-mom-app-1.0.0.jar
   ```

2. **Configure API Keys** (first time):
   - Go to `Settings → Configure API Keys...`
   - Select your AI provider (OpenAI, Anthropic, Azure, or localhost)
   - Enter your API key and other required information
   - Click "Save"

3. **Process a Meeting**:
   - **Option A - Text Transcript**:
     - Select "Text Transcript" radio button
     - Paste transcript or load from file
   - **Option B - Audio/Video**:
     - Select "Audio File" or "Video File" radio button
     - Click "Choose File" and select your media file
     - Supported formats: MP3, MP4, WAV, M4A, WebM, MOV, AVI
   - Enter a meeting title
   - Click "Process Meeting"

4. **Review Results**:
   - View Minutes of Meeting in the MOM tab
   - Check extracted tasks in the Tasks tab
   - Review generated user stories in the User Stories tab

### Test Files

Sample files are available in the `test/` directory:
- `sample-transcript.txt` - Example meeting transcript
- `test-meeting.wav` - Generated test audio file
- See `test/README.md` for detailed testing instructions

## AI Integration

The application supports multiple AI providers:

### OpenAI
- **Models**: GPT-4, GPT-4-turbo, GPT-3.5-turbo
- **Required**: API key from https://platform.openai.com/
- **Transcription**: Supports Whisper for audio/video files

### Anthropic Claude
- **Models**: Claude 3.5 Sonnet, Claude 3 Opus
- **Required**: API key from https://console.anthropic.com/
- **Note**: Text processing only (no transcription)

### Azure OpenAI
- **Models**: Your deployed models
- **Required**: API key, endpoint URL, deployment name
- **Note**: Transcription support depends on your deployment

### Localhost
- **Models**: Any OpenAI-compatible local endpoint
- **Default**: http://localhost:4000/v1/chat/completions
- **Use Case**: GitHub Copilot models, Ollama, LM Studio, etc.

Configuration can be done via:
1. **UI Settings Dialog** (Recommended): Settings → Configure API Keys...
2. **Config File**: `~/.meetingmom/config.properties`
3. **Application Properties**: `src/main/resources/application.properties`

## Building Executable JAR

```bash
mvn clean package
java -jar target/meeting-mom-app-1.0.0.jar
```

## Development

- **IDE**: VS Code with Java Extension Pack
- **Build Tool**: Maven
- **UI Framework**: JavaFX 21
- **Java Version**: 17+

## License

MIT License

## Contributing

Contributions welcome! Please open an issue or submit a pull request.
