# 🏏 Kabaddi Arena - Performance Tracking App

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://www.android.com/)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-blue.svg)](https://kotlinlang.org/)
[![Room](https://img.shields.io/badge/Database-Room-orange.svg)](https://developer.android.com/training/data-storage/room)
[![MVVM](https://img.shields.io/badge/Architecture-MVVM-purple.svg)](https://developer.android.com/topic/architecture)

A comprehensive Android application for Kabaddi players to track their match performance, analyze statistics, and improve their game with AI-powered insights.

## 📱 Features

### Core Features
- **🎯 Live Match Tracking** - Real-time event logging during matches
- **📊 Performance Analytics** - Detailed statistics and success percentages
- **🗺️ Heatmap Visualization** - Visual representation of court positions
- **🤖 AI Performance Coach** - Personalized feedback and improvement suggestions
- **📹 Video Clips** - Save and link best match moments
- **📈 Match History** - Track progress over multiple matches
- **🔄 Undo Functionality** - Remove entire raids with one click

### Match Tracking
- **Raiding Events:**
  - Touch Points (with court position marking)
  - Bonus Points
  - Empty Raids
  - Got Out (failed raids)
  
- **Defense Events:**
  - Tackle Success (+1 point)
  - Super Tackle (+3 points)
  - Defender Got Out

### Statistics Tracked
- Total Points
- Raid Success Percentage
- Tackle Success Percentage
- Touch Points
- Bonus Points
- Super Tackles
- Total Raids
- Total Tackles

## 🏗️ Architecture

### Tech Stack
- **Language:** Kotlin
- **Architecture:** MVVM (Model-View-ViewModel)
- **Database:** Room (SQLite)
- **UI:** XML Layouts with Material Design
- **Navigation:** Navigation Component
- **Async:** Kotlin Coroutines
- **Dependency Injection:** Manual DI

### Project Structure
```
app/
├── src/main/
│   ├── java/com/kabaddi/arena/
│   │   ├── data/
│   │   │   ├── dao/           # Database Access Objects
│   │   │   ├── database/      # Room Database
│   │   │   ├── entity/        # Data Models
│   │   │   └── MatchRepository.kt
│   │   ├── viewmodel/         # ViewModels
│   │   ├── ui/                # UI Components
│   │   ├── MainActivity.kt
│   │   ├── MatchSetupFragment.kt
│   │   ├── LiveLoggerFragment.kt
│   │   ├── PerformanceCardFragment.kt
│   │   ├── HeatmapFragment.kt
│   │   ├── AICoachFragment.kt
│   │   ├── MatchHistoryFragment.kt
│   │   ├── KabaddiCourtView.kt
│   │   └── TouchableCourtView.kt
│   └── res/
│       ├── layout/            # XML Layouts
│       ├── navigation/        # Navigation Graph
│       ├── values/            # Colors, Strings, Themes
│       └── drawable/          # Icons and Graphics
```

## 🎨 Design

### Color Scheme
- **Primary:** Industrial Yellow (#FFD600)
- **Background:** Industrial Black (#121212)
- **Success:** Green (#4CAF50)
- **Error:** Red (#F44336)
- **Accent:** Blue (#2196F3)

### UI Components
- Material Design 3
- Custom Court Views
- Interactive Heatmaps
- Responsive Layouts

## 🚀 Getting Started

### Prerequisites
- Android Studio Arctic Fox or later
- JDK 21
- Android SDK 34
- Gradle 8.5+

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/kabaddi-arena.git
   cd kabaddi-arena
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an Existing Project"
   - Navigate to the cloned directory
   - Click "OK"

3. **Build the project**
   ```bash
   ./gradlew build
   ```

4. **Run on device/emulator**
   - Connect Android device or start emulator
   - Click "Run" button in Android Studio
   - Or use: `./gradlew installDebug`

## 📖 Usage

### 1. Create a Match
- Enter player name
- Enter opponent team name
- Select match date
- Click "START MATCH"

### 2. Track Events
- Select mode: RAIDING or DEFENDING
- Log events as they happen:
  - Touch points (mark position on court)
  - Bonus points
  - Tackles
  - Super tackles
- Click "RAID COMPLETE" or "DEFENCE COMPLETE"

### 3. View Performance
- See real-time statistics on scoreboard
- End match to view Performance Card
- Access AI Coach for personalized feedback
- View Heatmap for position analysis

### 4. Save Best Moments
- Click "📹 SAVE BEST CLIP"
- Select video from gallery or add YouTube link
- Play saved clips anytime

## 🤖 AI Performance Coach

The AI Coach analyzes your performance and provides:
- **Role Detection:** Automatically identifies if you're a Raider, Defender, or All-Rounder
- **Performance Rating:** ⭐⭐⭐⭐⭐ (Elite to Beginner)
- **Strengths Analysis:** What you're doing well
- **Weaknesses Identification:** Areas needing improvement
- **Personalized Suggestions:** Specific tips to improve your game

### Rating System
- ⭐⭐⭐⭐⭐ Elite (90%+ success)
- ⭐⭐⭐⭐ Advanced (75-89%)
- ⭐⭐⭐ Intermediate (60-74%)
- ⭐⭐ Developing (45-59%)
- ⭐ Beginner (<45%)

## 📊 Database Schema

### Match Entity
```kotlin
@Entity(tableName = "matches")
data class Match(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val playerName: String,
    val opponentTeam: String,
    val matchDate: String,
    val totalRaids: Int = 0,
    val successfulRaids: Int = 0,
    val totalTackles: Int = 0,
    val successfulTackles: Int = 0,
    val touchPoints: Int = 0,
    val bonusPoints: Int = 0,
    val superTackles: Int = 0,
    val videoLink: String = ""
)
```

### MatchEvent Entity
```kotlin
@Entity(tableName = "match_events")
data class MatchEvent(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val matchId: Int,
    val eventType: String,
    val timestamp: Long = System.currentTimeMillis(),
    val zoneX: Float = 0f,
    val zoneY: Float = 0f,
    val raidId: Long = 0L
)
```

## 🎯 Key Features Explained

### Court Position Tracking
- Each event (touch point, bonus, tackle) requires position marking
- Interactive court view for accurate position selection
- Positions stored as normalized coordinates (0.0 to 1.0)
- Used for heatmap visualization

### Undo Entire Raid
- Undo removes all events from the last raid
- Events grouped by `raidId`
- All stats (points, raids, tackles) revert together
- One-click undo for convenience

### Heatmap Visualization
- Color-coded event dots:
  - 🟢 Green: Raid Success
  - 🔴 Red: Raid Fail (Got Out)
  - 🔵 Blue: Tackle Success
  - 🟡 Yellow: Bonus Point
  - 🟠 Orange: Touch Point
- Visual analysis of performance zones
- Identify strong and weak areas on court

## 📱 Screenshots

*(Add screenshots here after deployment)*

## 🔧 Configuration

### Gradle Configuration
```kotlin
android {
    compileSdk = 34
    
    defaultConfig {
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
    
    buildFeatures {
        viewBinding = true
    }
}
```

### Dependencies
- Room Database: 2.6.1
- Navigation Component: 2.7.6
- Kotlin Coroutines: 1.7.3
- Material Design: 1.11.0
- Lifecycle Components: 2.7.0

## 🧪 Testing

### Run Unit Tests
```bash
./gradlew test
```

### Run Instrumented Tests
```bash
./gradlew connectedAndroidTest
```

## 📦 Building APK

### Debug APK
```bash
./gradlew assembleDebug
```
Output: `app/build/outputs/apk/debug/app-debug.apk`

### Release APK
```bash
./gradlew assembleRelease
```
Output: `app/build/outputs/apk/release/app-release.apk`

## 🚀 Deployment

### Google Play Store
1. Create signed release APK
2. Create Play Console account ($25)
3. Upload APK/AAB
4. Fill app details
5. Submit for review

### Direct Distribution
1. Build debug/release APK
2. Share via WhatsApp, email, or Drive
3. Users enable "Install from Unknown Sources"
4. Install APK

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👨‍💻 Author

**Your Name**
- GitHub: [@yourusername](https://github.com/yourusername)
- Email: your.email@example.com

## 🙏 Acknowledgments

- Material Design by Google
- Android Jetpack Libraries
- Kotlin Programming Language
- Room Persistence Library

## 📚 Documentation

Additional documentation available in the [docs](docs/) folder:
- [AI Coach Feature](docs/AI_COACH_FEATURE.md)
- [Court Position Tracking](docs/COURT_POSITION_TRACKING.md)
- [Heatmap Explanation](docs/HEATMAP_EXPLANATION.md)
- [Video Clip Feature](docs/VIDEO_CLIP_FEATURE.md)
- [Quick Start Guide](docs/QUICK_START.md)
- [How to Save Video Clips](docs/HOW_TO_SAVE_VIDEO_CLIPS.md)

## 🐛 Known Issues

None at the moment. Please report issues on GitHub.

## 🔮 Future Enhancements

- [ ] Cloud sync with Firebase
- [ ] Multi-player team tracking
- [ ] Advanced analytics dashboard
- [ ] Export reports as PDF
- [ ] Social media sharing
- [ ] Tournament mode
- [ ] Coach dashboard (web version)
- [ ] Multiple video clips per match
- [ ] Video trimming and editing

## 📞 Support

For support, email your.email@example.com or open an issue on GitHub.

---

**Made with ❤️ for Kabaddi players**
