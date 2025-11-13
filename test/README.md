# Test Files

This directory contains sample files for testing the Meeting MOM Generator application.

## Available Test Files

### 1. `sample-transcript.txt`
A comprehensive meeting transcript with multiple participants, action items, and discussion points. Use this to test the text transcript input feature.

**How to use:**
- Open the application
- Select "Text Transcript" radio button
- Click "File → Load Transcript" or use the load button
- Select `sample-transcript.txt`
- Click "Process Meeting"

### 2. `test-meeting.wav`
A synthetic audio file created using Windows Text-to-Speech. This simulates a meeting recording.

**How to use:**
- Open the application
- Select "Audio File" radio button
- Click "File → Load Audio" or "Choose File" button
- Select `test-meeting.wav`
- Click "Process Meeting" (will transcribe and then process)

### 3. `create-test-audio.ps1`
PowerShell script to generate the test audio file. Run this if you need to regenerate the audio file or want to customize the content.

**How to run:**
```powershell
.\create-test-audio.ps1
```

## Expected Results

When processing these test files, you should see:
- **Minutes of Meeting (MOM)**: A structured summary of the discussion
- **Tasks**: 4-5 actionable items extracted from the meeting
- **User Stories**: 5-7 user stories formatted as "As a [role], I want [feature], so that [benefit]"

## Adding Your Own Test Files

### Text Transcripts
Any `.txt` file with meeting dialogue can be used. Include:
- Meeting title/topic
- Participant names
- Discussion points
- Action items or decisions

### Audio Files
Supported formats: `.mp3`, `.wav`, `.m4a`, `.webm`

### Video Files
Supported formats: `.mp4`, `.mov`, `.avi`, `.webm`

**Note:** Audio/video transcription requires:
- OpenAI API key configured with Whisper access, OR
- A localhost endpoint that supports OpenAI-compatible transcription API

If transcription is not available, the application will use a mock transcription for demonstration purposes.
