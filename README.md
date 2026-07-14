# Employee Tracker - Android Application

A location-based employee attendance tracking system for Android with separate Admin and Staff portals.

## Features

### Admin Features
- **Dashboard**: Overview of today's attendance statistics
- **Staff Management**: Add/delete staff members
- **Attendance Records**: View all attendance records by date
- **Settings**: Configure office location and geofencing radius

### Staff Features
- **Punch In/Out**: Location-verified attendance marking
- **History**: View personal punch history by date
- **Location Verification**: Punch only when within office radius

## Technology Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose with Material Design 3
- **Architecture**: MVVM with Clean Architecture
- **Backend**: Firebase (Authentication + Firestore)
- **Location**: Google Play Services Location
- **DI**: Hilt

## Prerequisites

Before you begin, ensure you have:
1. **Android Studio** (Electric Eel or newer recommended)
2. **Java Development Kit** (JDK 17 or newer)
3. **Firebase Account** (free tier available)
4. **Google Maps API Key** (for maps functionality)

## Setup Instructions

### Step 1: Clone and Open the Project

1. Open Android Studio
2. Select "Open an Existing Project"
3. Navigate to and select the `EmployeeTracker` folder
4. Wait for Gradle sync to complete

### Step 2: Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click "Add Project" and follow the wizard
3. Once created, click "Add app" → "Android"
4. Enter your package name: `com.employeetracker`
5. Download the `google-services.json` file
6. Place `google-services.json` in the `app/` folder

### Step 3: Enable Firebase Services

In Firebase Console:

1. **Authentication**:
   - Go to Build → Authentication → Get Started
   - Enable "Email/Password" provider

2. **Firestore Database**:
   - Go to Build → Firestore Database → Create database
   - Start in "test mode" (for development)
   - Create the following collections:
     - `users` - for storing user profiles
     - `punch_records` - for attendance records
     - `office_location` - for office geofencing

### Step 4: Configure Google Maps API

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select existing
3. Enable "Maps SDK for Android"
4. Create an API key
5. In `AndroidManifest.xml`, replace `YOUR_GOOGLE_MAPS_API_KEY` with your API key

### Step 5: Create Initial Admin Account

Since there's no self-registration for admins:

1. Use Firebase Console → Authentication → Add user
2. Create a user with email/password
3. In Firestore `users` collection, create a document with:
   ```json
   {
     "email": "admin@example.com",
     "name": "Admin",
     "employeeId": "ADMIN001",
     "role": "ADMIN",
     "createdAt": <timestamp>,
     "isActive": true
   }
   ```

### Step 6: Build and Run

1. In Android Studio, select your device or emulator
2. Click the Run button (▶️) or use Shift+F10
3. The app will build and install

## Project Structure

```
EmployeeTracker/
├── app/
│   └── src/main/
│       ├── java/com/employeetracker/
│       │   ├── data/
│       │   │   ├── model/          # Data classes
│       │   │   └── repository/     # Data repositories
│       │   ├── di/                 # Hilt modules
│       │   ├── ui/
│       │   │   ├── theme/           # Material Design theme
│       │   │   ├── components/      # Reusable UI components
│       │   │   ├── navigation/      # Navigation graph
│       │   │   └── screens/        # Screen composables
│       │   │       ├── login/
│       │   │       ├── staff/
│       │   │       └── admin/
│       │   └── util/
│       └── res/                    # Android resources
├── build.gradle.kts               # Root build config
├── settings.gradle.kts            # Project settings
└── gradle.properties              # Gradle properties
```

## Firestore Database Schema

### Users Collection
```json
{
  "uid": "firebase-uid",
  "email": "user@example.com",
  "name": "John Doe",
  "employeeId": "EMP001",
  "role": "STAFF",  // "ADMIN" or "STAFF"
  "createdAt": 1699000000000,
  "isActive": true
}
```

### Punch Records Collection
```json
{
  "id": "unique-record-id",
  "userId": "firebase-uid",
  "userName": "John Doe",
  "employeeId": "EMP001",
  "punchType": "PUNCH_IN",  // "PUNCH_IN" or "PUNCH_OUT"
  "timestamp": 1699000000000,
  "latitude": 37.7749,
  "longitude": -122.4194,
  "distanceFromOffice": 45.5,
  "date": "2024-01-15"
}
```

### Office Location Collection
```json
{
  "latitude": 37.7749,
  "longitude": -122.4194,
  "radius": 100,
  "address": "123 Main St, San Francisco",
  "updatedAt": 1699000000000
}
```

## Usage Guide

### Admin Login
1. Launch the app
2. Select "Admin" tab
3. Enter admin credentials
4. Access dashboard, staff management, attendance records, and settings

### Staff Login
1. Launch the app
2. Select "Staff" tab
3. Enter staff credentials
4. Use "Punch" tab to mark attendance
5. Use "History" tab to view past records

### Setting Office Location (Admin)
1. Go to Settings
2. Use "Use Current Location" or enter coordinates manually
3. Adjust the geofencing radius using the slider
4. Click "Save Location"

## Troubleshooting

### Location Not Working
- Ensure location permissions are granted
- Check that GPS is enabled on the device
- Verify the office location is set correctly

### Cannot Login
- Check Firebase Authentication is enabled
- Verify email/password credentials
- Ensure user role matches login type (Admin/Staff)

### Build Errors
- Clean and rebuild project (Build → Clean Project, then Build → Rebuild Project)
- Check Gradle sync completed successfully
- Verify all dependencies are resolved

## License

This project is for educational purposes. Modify and use as needed.

## Support

For issues or questions, please create an issue in the repository.
