# Smart Indicator System

An Android application that provides voice-controlled smart indicator functionality through Bluetooth connectivity.

## Features

- **Splash Screen**: Animated welcome screen with logo and branding
- **Authentication**: Multiple sign-in options including Google and user authentication
- **Voice Control**: Speech recognition for command input
- **Bluetooth Integration**: Connects to HC05 Bluetooth module for device control
- **Wake Word Detection**: Uses Porcupine for hands-free voice activation
- **Command Processing**: Processes voice commands and sends signals to connected devices

## Activities

### MainActivity
- Splash screen with 5-second timer
- Displays animated logo and app name
- Automatically transitions to authentication screen

### MainActivity2
- Welcome screen for Smart Indicator System
- Provides sign-in options:
  - Google authentication
  - User authentication
  - Get Started button
  - Additional sign-up option

### MainActivity3
- Manual voice command interface
- Features:
  - "Start" button to initiate speech recognition
  - "Connect" button for Bluetooth pairing
  - "Disconnect" button to end Bluetooth connection
  - Displays detected commands

### MainActivity4
- Automatic voice command interface
- Uses wake word detection for hands-free operation
- Automatically sends commands to connected device
- Supports multiple wake words for different actions

## Technical Details

- **Platform**: Android
- **Language**: Java
- **Bluetooth Module**: HC05
- **Voice Recognition**: Android Speech API
- **Wake Word Engine**: Picovoice Porcupine
- **Permissions Required**:
  - Bluetooth
  - Bluetooth Admin
  - Record Audio

## Dependencies

- AndroidX libraries
- Picovoice Porcupine for wake word detection
- Bluetooth connectivity libraries

## Build Instructions

1. Clone the repository
2. Open in Android Studio
3. Build and run on Android device with Bluetooth support

## Usage

1. Launch the app
2. Complete authentication
3. Connect to Bluetooth device
4. Use voice commands or wake words to control the indicator system

## Note

This app is designed to work with a compatible Bluetooth-enabled indicator device connected via HC05 module.