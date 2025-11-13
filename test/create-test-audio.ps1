# Test Meeting Transcript Generator
# Creates a simple audio file for testing the Meeting MOM Generator application

# Create a test audio file using Windows Speech API
Add-Type -AssemblyName System.Speech
$synthesizer = New-Object System.Speech.Synthesis.SpeechSynthesizer

# Set output to WAV file
$testFile = "test-meeting.wav"
$synthesizer.SetOutputToWaveFile($testFile)

Write-Host "Generating test audio file..." -ForegroundColor Green

# Generate meeting speech
$synthesizer.Speak("This is a test meeting recording.")
$synthesizer.Speak("Participant One: We need to discuss the project timeline for the new feature release.")
$synthesizer.Speak("Participant Two: I agree. Let's review the key milestones.")
$synthesizer.Speak("Participant One: The first milestone is scheduled for next month. We should assign tasks to team members.")
$synthesizer.Speak("Participant Two: Good idea. We also need to update our documentation.")
$synthesizer.Speak("Participant One: Action items: Create project timeline, assign tasks, and update documentation.")
$synthesizer.Speak("Participant Two: Let's schedule a follow-up meeting for next week.")
$synthesizer.Speak("Meeting concluded. Thank you everyone.")

$synthesizer.Dispose()
Write-Host "Test audio file created: $testFile" -ForegroundColor Green
Write-Host "You can now use this file in the Meeting MOM Generator application." -ForegroundColor Cyan
