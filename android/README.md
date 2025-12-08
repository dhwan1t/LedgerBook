# Udhaar Ledger Assistant - Android App

A complete Android application for managing customer ledgers, inspired by Khatabook. Built with Kotlin, Jetpack Compose, Room Database, and Material 3.

## Features

✅ **Contact Management**
- Add, edit, and archive customers
- Store customer photos
- Track customer status

✅ **Transaction Recording**
- Record borrow transactions (money given)
- Record deposit transactions (money received)
- Automatic balance calculation
- Add notes to transactions
- Attach photo proofs

✅ **Photo Capture**
- CameraX integration
- Take photos for customer profiles
- Attach photos to transactions

✅ **Speech-to-Text**
- Voice input for quick data entry
- Android Speech Recognizer integration

✅ **PDF Reports**
- Generate ledger reports
- Export transaction history
- Professional PDF formatting

✅ **Offline Support**
- Full offline functionality
- Local Room database
- No internet required

## Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM + Repository Pattern
- **Database**: Room (SQLite)
- **Dependency Injection**: Hilt
- **Navigation**: Navigation Compose
- **Camera**: CameraX
- **Material Design**: Material 3
- **Minimum SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)

## Project Structure

```
android/
├── app/
│   ├── src/main/
│   │   ├── java/com/ledgerbook/udhaar/
│   │   │   ├── data/
│   │   │   │   ├── entity/          # Room entities
│   │   │   │   ├── dao/             # Data Access Objects
│   │   │   │   ├── repository/      # Repository layer
│   │   │   │   ├── AppDatabase.kt
│   │   │   │   └── Converters.kt
│   │   │   ├── di/                  # Hilt modules
│   │   │   ├── navigation/          # Navigation setup
│   │   │   ├── ui/
│   │   │   │   ├── components/      # Reusable components
│   │   │   │   ├── screens/         # All screens
│   │   │   │   └── theme/           # Material theme
│   │   │   ├── util/                # Utilities
│   │   │   ├── viewmodel/           # ViewModels
│   │   │   ├── MainActivity.kt
│   │   │   └── UdhaarApplication.kt
│   │   ├── res/                     # Resources
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## Database Schema

### Entities

**Contact**
- id (PK)
- name
- phone
- photoUri
- createdAt
- status (ACTIVE/ARCHIVED)

**Transaction**
- id (PK)
- contactId (FK)
- type (BORROW/DEPOSIT)
- amount
- timestamp
- note

**Proof**
- id (PK)
- transactionId (FK)
- photoUri
- status (PENDING/CONFIRMED/REJECTED)

**AuditLog**
- id (PK)
- action
- timestamp
- details

## Build Instructions

### Prerequisites

1. **Android Studio** (Hedgehog 2023.1.1 or later)
2. **JDK 17** or later
3. **Android SDK** with API level 34

### Steps to Build

1. **Open the project**
   ```bash
   cd /Users/himishavyas/Documents/Code Files/LedgerBook/android
   ```
   Open this directory in Android Studio

2. **Sync Gradle**
   - Android Studio will automatically prompt to sync Gradle
   - Wait for the sync to complete

3. **Build the project**
   - Menu: `Build > Make Project`
   - Or use keyboard shortcut: `Cmd+F9` (Mac) / `Ctrl+F9` (Windows)

4. **Run on emulator or device**
   - Menu: `Run > Run 'app'`
   - Or use keyboard shortcut: `Ctrl+R` (Mac) / `Shift+F10` (Windows)

### Command Line Build

```bash
cd android
./gradlew assembleDebug
```

The APK will be generated at:
```
android/app/build/outputs/apk/debug/app-debug.apk
```

## Running the App

### On Android Emulator

1. Create an AVD (Android Virtual Device) in Android Studio
2. Select API level 24 or higher
3. Click Run button in Android Studio

### On Physical Device

1. Enable Developer Options on your Android device
2. Enable USB Debugging
3. Connect device via USB
4. Select your device in Android Studio
5. Click Run

## Permissions

The app requires the following permissions:

- **CAMERA** - For taking photos of customers and transaction proofs
- **RECORD_AUDIO** - For speech-to-text functionality
- **READ_MEDIA_IMAGES** - For accessing saved photos (Android 13+)
- **WRITE_EXTERNAL_STORAGE** - For saving PDFs (Android 9 and below)

All permissions are requested at runtime when needed.

## UI Screens

1. **Splash Screen** - App initialization
2. **Home Screen** - Main dashboard with summary and customer list
3. **Add Customer** - Form to add new customers
4. **Customer Profile** - View customer details and transactions
5. **Add Transaction** - Record borrow/deposit transactions
6. **Camera** - Capture photos using CameraX
7. **Speech** - Voice input for data entry
8. **Reports** - Generate and view PDF reports
9. **Bottom Navigation** - Home, Parties, Bills, Items, More

## Key Features Implementation

### Home Screen UI (Exact Specification)

- ✅ Blue header bar with "My Business"
- ✅ Horizontal tabs (Customers | Suppliers)
- ✅ Summary boxes (You will give | You will get)
- ✅ PDF button for reports
- ✅ Large photo card with camera icon
- ✅ Circular mic button for speech input
- ✅ Input row with "+ Add Customer" button
- ✅ Bottom navigation (5 tabs)

### Balance Calculation

- Borrow transactions (money given) increase the balance
- Deposit transactions (money received) decrease the balance
- Positive balance = Customer owes you
- Negative balance = You owe customer

## Troubleshooting

### Gradle Sync Issues

```bash
./gradlew clean
./gradlew build --refresh-dependencies
```

### CameraX Issues

- Ensure camera permissions are granted
- Test on physical device (emulator camera may have issues)

### Room Database Issues

- Database is created automatically on first launch
- To reset database, uninstall and reinstall the app

## Future Enhancements

- [ ] Cloud backup and sync
- [ ] Multi-language support
- [ ] Advanced PDF customization
- [ ] SMS/WhatsApp integration
- [ ] Business analytics and insights
- [ ] Multiple business support

## License

This project is part of the Udhaar Ledger Assistant system.

## Support

For issues or questions, please refer to the main project documentation.
