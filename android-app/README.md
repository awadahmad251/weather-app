# Weather App - Android Application

A comprehensive Android weather application built with Java that demonstrates modern Android development practices and core Android SDK features.

## 📱 Application Overview

This app allows users to track weather conditions for multiple cities, featuring a clean Material Design interface with theme support, user authentication, and persistent data storage.

## ✨ Features Implemented

### 1. Theme Management (Section 1)
- **Three distinct themes**: Light, Dark, and Ocean Blue
- **Dynamic theme switching** at runtime without app restart
- Themes defined in `themes.xml` with custom color palettes
- `ThemeManager` utility class handles theme application across all activities

### 2. User Authentication & State Management (Section 2)
- **Login screen** with username/password validation
- **Guest mode** for quick access
- User session persistence using `SharedPreferences`
- Login state maintained across app restarts
- Logout functionality from main menu

### 3. Web Services & API Integration (Section 3)
- **OpenWeatherMap REST API** integration
- Asynchronous HTTP requests using **Volley** library
- JSON parsing with `org.json` package
- Error handling for network failures and invalid responses
- Pull-to-refresh for data updates

### 4. Local Data Persistence - SQLite (Section 4)
- **SQLite database** for storing weather data locally
- `DatabaseHelper` class with singleton pattern
- Full CRUD operations (Create, Read, Update, Delete)
- Automatic data sync between API and local storage
- Offline support using cached data

### 5. Adapter Implementation (Section 5)
- **Custom RecyclerView Adapter** (`WeatherAdapter`)
- ViewHolder pattern for efficient view recycling
- Click listeners for item interactions
- Long-press context menu support
- Weather icon selection based on conditions

### 6. Menu Implementation & Navigation (Section 6)
- **Options Menu** (toolbar): Refresh, Settings, Change Theme, Logout
- **Context Menu**: Long-press on weather items for quick actions
- **Popup Menu**: Additional options per weather card
- Intent-based navigation between activities
- Data passing via Intent extras

### 7. WebView Integration (Section 7)
- **In-app browser** for viewing detailed weather information
- JavaScript enabled for interactive content
- Progress indicator during page load
- Navigation to weather forecast and radar pages

### 8. Input Controls & UI Interaction (Section 8)
- **EditText**: City name input with validation
- **Spinner**: Theme selection dropdown in settings
- **Switch**: Toggle notifications on/off
- **Buttons**: Login, add city, clear data actions
- **FloatingActionButton**: Quick city addition
- **SwipeRefreshLayout**: Pull-to-refresh gesture

### 9. Activity Lifecycle & State Management (Section 9)
- Proper lifecycle method implementations
- State preservation during configuration changes
- `onSaveInstanceState` / `onRestoreInstanceState` usage
- Logging of lifecycle events for debugging
- Activity recreation handling

## 📂 Project Structure

```
app/
├── src/main/
│   ├── java/com/weather/app/
│   │   ├── LoginActivity.java         # User authentication
│   │   ├── MainActivity.java          # City list with weather
│   │   ├── WeatherDetailActivity.java # Detailed weather view
│   │   ├── WebViewActivity.java       # In-app browser
│   │   ├── SettingsActivity.java      # App settings
│   │   ├── WeatherData.java           # Data model
│   │   ├── WeatherAdapter.java        # RecyclerView adapter
│   │   ├── WeatherApiService.java     # API integration
│   │   ├── DatabaseHelper.java        # SQLite operations
│   │   ├── PreferenceManager.java     # SharedPreferences helper
│   │   └── ThemeManager.java          # Theme utilities
│   └── res/
│       ├── layout/                    # XML layouts
│       ├── menu/                      # Menu definitions
│       ├── values/                    # Strings, colors, themes
│       └── drawable/                  # Vector icons
└── build.gradle                       # Dependencies
```

## 🧭 Navigation Flow

```
LoginActivity (Launcher)
    │
    ├── [Login/Guest] → MainActivity
    │                       │
    │                       ├── [Item Click] → WeatherDetailActivity
    │                       │                       │
    │                       │                       └── [View More] → WebViewActivity
    │                       │
    │                       ├── [Menu: Settings] → SettingsActivity
    │                       │
    │                       └── [Menu: Logout] → LoginActivity
    │
    └── (Already logged in) → MainActivity
```

## 🛠️ Technologies Used

- **Language**: Java
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
- **HTTP Client**: Volley
- **UI Components**: Material Components, RecyclerView, CardView
- **Database**: SQLite
- **Preferences**: SharedPreferences
- **Build System**: Gradle

## 🔑 API Information

The app uses the **OpenWeatherMap API** for weather data:
- Endpoint: `https://api.openweathermap.org/data/2.5/weather`
- Data includes: temperature, humidity, wind speed, pressure, conditions

## 📦 Dependencies

```gradle
implementation 'com.android.volley:volley:1.2.1'
implementation 'androidx.recyclerview:recyclerview:1.3.2'
implementation 'androidx.cardview:cardview:1.0.0'
implementation 'androidx.swiperefreshlayout:swiperefreshlayout:1.1.0'
implementation 'com.google.android.material:material:1.11.0'
```

## 🚀 Building the App

1. Ensure Java 17 is installed
2. Set `JAVA_HOME` to Java 17 path
3. Run: `./gradlew assembleDebug`
4. APK location: `app/build/outputs/apk/debug/app-debug.apk`

## 📋 Assignment Requirements Coverage

| Section | Requirement | Implementation |
|---------|-------------|----------------|
| 1 | Theme Management | ✅ 3 themes with runtime switching |
| 2 | User State/Auth | ✅ Login, guest mode, SharedPreferences |
| 3 | Web Services/API | ✅ Volley + OpenWeatherMap API |
| 4 | Local Persistence | ✅ SQLite with full CRUD |
| 5 | Adapter | ✅ Custom RecyclerView adapter |
| 6 | Menus & Navigation | ✅ Options, Context, Popup menus |
| 7 | WebView | ✅ In-app browser for weather info |
| 8 | Input Controls | ✅ EditText, Spinner, Switch, Buttons |
| 9 | Lifecycle | ✅ State preservation, lifecycle logging |

## 👤 Author

Weather App Android Implementation

## 📄 License

This project is for educational purposes.
