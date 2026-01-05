# Weather App - Android (Java)

This is the Android mobile version of the Weather React App, converted to native Java.

## 📱 Features

- Search for weather by city name
- Display current temperature in Celsius
- Show weather description (Sunny, Cloudy, Rain, etc.)
- Display "Feels Like" temperature
- Show humidity percentage
- Display wind speed in MPH
- Beautiful sunset gradient background

## 🛠️ Technology Stack

- **Language:** Java
- **Min SDK:** 24 (Android 7.0)
- **Target SDK:** 34 (Android 14)
- **HTTP Client:** Volley
- **JSON Parsing:** org.json (built-in)
- **API:** OpenWeatherMap API

## 📁 Project Structure

```
android-app/
├── app/
│   ├── src/main/
│   │   ├── java/com/weather/app/
│   │   │   └── MainActivity.java          # Main activity with weather logic
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   └── activity_main.xml      # Main UI layout
│   │   │   ├── drawable/
│   │   │   │   ├── search_background.xml   # Search bar styling
│   │   │   │   ├── bottom_container_background.xml  # Bottom card styling
│   │   │   │   └── sunset_background.xml   # Gradient background
│   │   │   ├── values/
│   │   │   │   ├── colors.xml
│   │   │   │   ├── strings.xml
│   │   │   │   └── themes.xml
│   │   │   └── xml/
│   │   │       ├── backup_rules.xml
│   │   │       └── data_extraction_rules.xml
│   │   └── AndroidManifest.xml
│   ├── build.gradle
│   └── proguard-rules.pro
├── build.gradle
├── settings.gradle
└── gradle.properties
```

## 🚀 How to Build and Run

### Option 1: Using Android Studio (Recommended)

1. **Install Android Studio** from https://developer.android.com/studio

2. **Open the project:**
   - Launch Android Studio
   - Click "Open" and select the `android-app` folder

3. **Sync Gradle:**
   - Android Studio will automatically sync Gradle dependencies
   - Wait for the sync to complete

4. **Run on Device/Emulator:**
   - Connect your Android phone via USB (enable USB debugging)
   - Or create an Android Emulator in AVD Manager
   - Click the green "Run" button (▶️)

### Option 2: Using Command Line

```bash
# Navigate to the android-app directory
cd android-app

# Build the APK
./gradlew assembleDebug

# The APK will be at: app/build/outputs/apk/debug/app-debug.apk
```

## 📲 Installing the APK

1. Transfer the APK file to your Android phone
2. Enable "Install from Unknown Sources" in Settings
3. Open the APK file and tap "Install"

## 🔧 Configuration

The API key is already configured in `MainActivity.java`:
```java
private static final String API_KEY = "9bdd701fc9c97f288504adabeefb86fb";
```

## 📸 App Preview

The app features:
- A search bar at the top to enter city names
- Large temperature display
- Weather condition description
- Bottom card showing:
  - Feels Like temperature
  - Humidity percentage
  - Wind Speed

## 🎨 Design

The design matches the original React web app:
- Sunset gradient background
- Semi-transparent overlay
- Rounded search input
- Glassmorphism-style bottom card
- White text for visibility

## ⚠️ Requirements

- Android 7.0 (API 24) or higher
- Internet connection for weather data

## 📝 Notes for Your Professor

This Android app is a complete conversion of the React web application to native Java:

| React Web App | Android Java App |
|---------------|------------------|
| `axios` for HTTP | `Volley` library |
| `useState` hooks | Instance variables |
| JSX components | XML layouts |
| CSS styling | Drawable XML + themes |
| `onKeyPress` event | `OnEditorActionListener` |

The core functionality remains identical:
1. User enters a city name
2. App calls OpenWeatherMap API
3. Temperature is converted from Kelvin to Celsius
4. Weather data is displayed in a clean UI

---

**Created:** January 2026  
**Original:** React + Vite Web App  
**Converted to:** Native Android (Java)
