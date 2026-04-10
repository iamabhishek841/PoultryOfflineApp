# Poultry Offline App

A comprehensive, professional offline Android application designed for poultry loading management, featuring multi-session tracking, real-time data persistence, and advanced PDF reporting.

## 🚀 Key Features

### 🔐 Secure Offline Access
- **Local Authentication**: Register and login entirely offline with Farm Name, User ID, Password, and a 4-digit Reset PIN.
- **Privacy First**: All data remains on the device; no cloud syncing required.

### 📝 Session & Vehicle Management
- **Hierarchical Tracking**: Organize data by **Sessions** (e.g., a day's work), which contain multiple **Vehicles**, each containing multiple **Weight Entries**.
- **Real-time Auto-Save**: Every weight entry is persisted immediately. If you exit the app, your work is saved as a **Draft**.
- **Resume Drafts**: Easily pick up where you left off from the Session History.
- **Smart Calculations**:
  - **Birds per Load**: Fixed count per vehicle for consistent averaging.
  - **Live Totals**: Automatic calculation of Total Weight, Total Birds, and Average Weight (kg/bird) at both vehicle and session levels.

### 📊 Advanced Reporting (PDF)
- **Instant Generation**: Generate professional PDF reports using the iText7 library.
- **Multi-Session Reports**: Select multiple sessions from history to generate a single, combined PDF report.
- **Date Range Filtering**: Generate reports for all sessions within a specific date range.
- **Share & Open**: Integrated Android `FileProvider` allows you to immediately open reports in a PDF viewer or share them via WhatsApp, Email, etc.
- **Safe Storage**: Reports are stored in the app's internal cache for security and reliability.

### 🛠️ Professional UI/UX
- **Modern Design**: Built with Jetpack Compose and Material 3.
- **Selection Mode**: Long-press in History to enter multi-select mode for batch reporting.
- **Draft Indicators**: Clearly identify unfinished sessions with "DRAFT" badges.
- **Safety Dialogs**: Prevention of accidental data loss when exiting active sessions.

## 🏗️ Tech Stack
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose (Material 3)
- **Database**: Room (Offline SQLite) with auto-migration support.
- **PDF Engine**: iText7 Core
- **Navigation**: Compose Navigation
- **Architecture**: MVVM (Model-View-ViewModel) with Repository pattern.

## 📋 Data Model
- **`UserEntity`**: Farm profile and credentials.
- **`LoadingSessionEntity`**: Overall session metadata (Date, Totals, Status: IN_PROGRESS/COMPLETED).
- **`VehicleEntity`**: Specific vehicle details linked to a session.
- **`WeightEntryEntity`**: Individual weight records linked to a vehicle.

## 🚦 Getting Started
1. **Clone/Open**: Open the project in the latest version of **Android Studio**.
2. **Sync**: Allow Gradle to download dependencies (iText7, Room, Compose).
3. **Build**: Run the `:app:assembleDebug` task or click the Play button.
4. **Register**: On the first launch, use the "Register Farm" link to create a local account.

## 🛡️ Requirements
- Android 7.0 (API 24) or higher.
- A PDF viewer app installed on the device to view generated reports.

---
*Developed for efficiency and reliability in offline environments.*
