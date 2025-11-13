# Meeting MOM Application - Distribution Package

## What's Included

- `meeting-mom-app-1.0.0.jar` - Executable JAR with all dependencies
- `run.bat` - Windows launcher script
- `application.properties` - Configuration file (in resources folder)

## Requirements

- **Java 17 or higher** - [Download from Adoptium](https://adoptium.net/)
- **Localhost API on port 4000** (if using localhost provider)

## Quick Start

### Windows
1. Double-click `run.bat`

### Any Platform
```bash
java -jar meeting-mom-app-1.0.0.jar
```

## Configuration

The application uses `application.properties` inside the JAR. To override:

### Option 1: Create external application.properties
Create a file named `application.properties` in the same directory as the JAR:
```properties
ai.provider=localhost
ai.localhost.endpoint=http://localhost:4000/v1/chat/completions
ai.localhost.model=gpt-4
```

### Option 2: Use OpenAI API
```properties
ai.provider=openai
ai.openai.api-key=YOUR_API_KEY_HERE
ai.openai.model=gpt-4o
```

### Option 3: Use Anthropic Claude
```properties
ai.provider=anthropic
ai.anthropic.api-key=YOUR_API_KEY_HERE
ai.anthropic.model=claude-3-5-sonnet-20241022
```

## Features

✅ Process meeting transcripts  
✅ Generate Minutes of Meeting (MOM)  
✅ Extract action items and tasks  
✅ Create user stories in Agile format  
✅ Support for multiple AI providers  

## Usage

1. Launch the application
2. Enter meeting title
3. Paste or load transcript
4. Click "Process Meeting"
5. Review generated MOM, tasks, and user stories

## Troubleshooting

**"Java not found" error:**
- Install Java 17 or higher from https://adoptium.net/
- Make sure Java is in your PATH

**"Connection refused" error:**
- Check if localhost:4000 is running (for localhost provider)
- Or configure OpenAI/Claude API key in application.properties

**Timeout errors:**
- The application waits up to 60 seconds for AI responses
- Check your internet connection
- Verify API endpoint is accessible

## Support

For issues or questions, refer to the README.md in the source repository.
