# Meeting MOM Application

A JavaFX application that processes meeting videos, audio files, or transcripts to automatically generate:
- Minutes of Meeting (MOM)
- Action items and tasks
- User stories for development teams

## Features

- 📹 **Multi-format Input**: Support for video, audio, and text transcripts
- 🤖 **AI-Powered**: Integrates with AI models (OpenAI, Claude, etc.) for intelligent content extraction
- 📝 **MOM Generation**: Automatically creates structured meeting minutes
- ✅ **Task Extraction**: Identifies and organizes action items
- 📖 **User Story Creation**: Generates user stories from meeting discussions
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

2. **Configure AI API**:
   - Edit `src/main/resources/application.properties`
   - Replace `YOUR_OPENAI_API_KEY_HERE` with your actual API key
   - Or configure for Anthropic Claude or Azure OpenAI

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

1. **Launch the application**
2. **Select input type**: Video, Audio, or Transcript
3. **Upload file** or paste transcript text
4. **Click "Process"** to analyze with AI
5. **Review and edit** generated MOM, tasks, and stories
6. **Export** results in your preferred format

## AI Integration

The application supports multiple AI providers:
- **OpenAI GPT-4**: Set `ai.provider=openai` and `ai.openai.api-key=your-key`
- **Anthropic Claude**: Set `ai.provider=anthropic` and `ai.anthropic.api-key=your-key`
- **Azure OpenAI**: Set `ai.provider=azure` with appropriate Azure credentials

Configure in `application.properties`.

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
