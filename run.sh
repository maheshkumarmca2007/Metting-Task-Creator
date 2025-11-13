#!/bin/bash
# Meeting MOM Application Launcher for Linux/Mac

echo "Starting Meeting MOM Application..."

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "ERROR: Java is not installed"
    echo "Please install Java 17 or higher from: https://adoptium.net/"
    exit 1
fi

# Run the application
java -jar target/meeting-mom-app-1.0.0.jar
