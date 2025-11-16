# Google Drive Integration - Setup Guide

## Overview
I've successfully added Google Drive integration to the Voice Recorder app! Users can now:
- Sign in with their Google account
- Manually upload recordings to Google Drive
- Enable automatic backup of recordings
- Choose to backup only on WiFi

## What's Been Implemented

### 1. **Dependencies Added** ✓
- Google Play Services Auth (for Google Sign-In)
- Google API Client for Android
- Google Drive API

**Files Modified:**
- `gradle/libs.versions.toml` - Added version declarations
- `app/build.gradle.kts` - Added implementation dependencies

### 2. **Permissions Added** ✓
**File:** `app/src/main/AndroidManifest.xml`
- INTERNET
- ACCESS_NETWORK_STATE
- GET_ACCOUNTS

### 3. **Core Helper Class Created** ✓
**File:** `app/src/main/kotlin/org/fossify/voicerecorder/helpers/GoogleDriveHelper.kt`

Features:
- Google Sign-In authentication
- Google Drive service initialization
- Upload single recording to Drive
- Upload multiple recordings with progress tracking
- Auto-create "Voice Recordings" folder in Drive
- Sign out functionality

### 4. **Settings UI Added** ✓
**Files Modified:**
- `app/src/main/res/layout/activity_settings.xml` - Added Google Drive section
- `app/src/main/res/values/strings.xml` - Added all necessary strings
- `app/src/main/kotlin/org/fossify/voicerecorder/activities/SettingsActivity.kt`

Settings Screen Features:
- Google Drive account status display
- Sign In/Sign Out button
- Auto-backup toggle (only visible when signed in)
- WiFi-only backup toggle (only visible when auto-backup enabled)

### 5. **Configuration Storage** ✓
**Files Modified:**
- `app/src/main/kotlin/org/fossify/voicerecorder/helpers/Config.kt`
- `app/src/main/kotlin/org/fossify/voicerecorder/helpers/Constants.kt`

Settings Stored:
- `googleDriveAutoBackup` - Whether auto-backup is enabled
- `googleDriveBackupOnWifiOnly` - Whether to backup only on WiFi
- `googleDriveLoggedIn` - Login status
- `googleDriveUserEmail` - User's email address

### 6. **Manual Upload Feature** ✓
**Files Modified:**
- `app/src/main/res/menu/cab_recordings.xml` - Added "Upload to Google Drive" menu item
- `app/src/main/kotlin/org/fossify/voicerecorder/adapters/RecordingsAdapter.kt`

Features:
- Select one or multiple recordings
- Upload to Google Drive via context menu
- Progress dialog during upload
- Success/failure notifications
- Auto-creates "Voice Recordings" folder in Google Drive

## What Still Needs to Be Done

### **CRITICAL: Google Cloud Console Setup** ⚠️

Before the app will work, you MUST create a Google Cloud Console project and configure OAuth 2.0 credentials:

1. **Create a Google Cloud Project:**
   - Go to https://console.cloud.google.com/
   - Create a new project (or select existing)
   - Name it something like "Voice Recorder App"

2. **Enable Google Drive API:**
   - In the Cloud Console, go to "APIs & Services" → "Library"
   - Search for "Google Drive API"
   - Click "Enable"

3. **Create OAuth 2.0 Credentials:**
   - Go to "APIs & Services" → "Credentials"
   - Click "Create Credentials" → "OAuth client ID"
   - Select "Android" as the application type
   - Package name: `org.fossify.voicerecorder` (or your custom package if changed)
   - Get SHA-1 certificate fingerprint:
     ```bash
     cd C:\Users\es\source\Voice-Recorder
     keytool -list -v -keystore C:\Users\es\.android\debug.keystore -alias androiddebugkey -storepass android -keypass android
     ```
   - Copy the SHA-1 fingerprint and paste it in the credentials form
   - Click "Create"

4. **Configure OAuth Consent Screen:**
   - Go to "APIs & Services" → "OAuth consent screen"
   - Select "External" user type
   - Fill in the required fields:
     - App name: "Voice Recorder"
     - User support email: Your email
     - Developer contact: Your email
   - Add scopes:
     - `https://www.googleapis.com/auth/drive.file`
   - Save and continue

5. **Test Users (if using External/Testing):**
   - Add your Google account email as a test user
   - This allows you to test the app before publishing

### **Optional: Auto-Backup Implementation** (Not Yet Implemented)

If you want automatic backup functionality, you would need to add:

1. **Background Service:**
   - Create a new service that monitors new recordings
   - Upload recordings in the background when conditions are met:
     - User is signed in to Google Drive
     - Auto-backup is enabled
     - WiFi condition is met (if enabled)

2. **WorkManager Integration:**
   - Use Android WorkManager for reliable background uploads
   - Set constraints for WiFi/network requirements
   - Handle upload retries on failure

3. **Upload Tracking:**
   - Track which recordings have been uploaded
   - Avoid duplicate uploads
   - Add a database column or shared preference to mark uploaded recordings

## How to Build and Test

### Build the APK:
```bash
cd C:\Users\es\source\Voice-Recorder
gradlew assembleDebug
```

The APK will be generated at:
`app/build/outputs/apk/foss/debug/voicerecorder-14-foss-debug.apk`

### Test the Features:

1. **Sign In:**
   - Open the app
   - Go to Settings
   - Scroll to "Google Drive Backup" section
   - Tap on "Google Drive" (should show "Not signed in")
   - Sign in with your Google account

2. **Manual Upload:**
   - Go to Player tab
   - Long-press a recording to select it
   - Tap the menu (3 dots)
   - Select "Upload to Google Drive"
   - Wait for upload to complete
   - Check your Google Drive for a "Voice Recordings" folder

3. **Auto-Backup (when implemented):**
   - Sign in to Google Drive
   - Enable "Automatically backup recordings"
   - Optionally enable "Backup only on Wi-Fi"
   - Create a new recording
   - It should automatically upload to Google Drive

## Files Changed

Here's a complete list of all files that were modified or created:

**Configuration Files:**
- `gradle/libs.versions.toml`
- `app/build.gradle.kts`

**Android Manifest:**
- `app/src/main/AndroidManifest.xml`

**New Helper Class:**
- `app/src/main/kotlin/org/fossify/voicerecorder/helpers/GoogleDriveHelper.kt` (NEW)

**Settings & Configuration:**
- `app/src/main/kotlin/org/fossify/voicerecorder/helpers/Config.kt`
- `app/src/main/kotlin/org/fossify/voicerecorder/helpers/Constants.kt`

**UI - Settings:**
- `app/src/main/res/layout/activity_settings.xml`
- `app/src/main/kotlin/org/fossify/voicerecorder/activities/SettingsActivity.kt`

**UI - Recordings:**
- `app/src/main/res/menu/cab_recordings.xml`
- `app/src/main/kotlin/org/fossify/voicerecorder/adapters/RecordingsAdapter.kt`

**Strings:**
- `app/src/main/res/values/strings.xml`

## Next Steps

1. **Complete Google Cloud Console setup** (see above)
2. **Build and install the app** on your Android device
3. **Test the sign-in and upload functionality**
4. **(Optional) Implement auto-backup** if you want that feature
5. **Push changes to your GitHub fork:**
   ```bash
   cd C:\Users\es\source\Voice-Recorder
   git add .
   git commit -m "Add Google Drive integration

- Add Google Sign-In authentication
- Add manual upload to Google Drive
- Add Settings UI for Google Drive
- Add GoogleDriveHelper for upload functionality
- Prepare for auto-backup feature

📱 Generated with Claude Code"
   git push origin main
   ```

## Troubleshooting

**"Sign in failed" error:**
- Make sure you've completed the Google Cloud Console setup
- Verify your SHA-1 fingerprint is correct
- Check that the package name matches

**"Upload failed" error:**
- Check internet connection
- Verify Google Drive API is enabled
- Ensure the user has granted necessary permissions

**Auto-backup doesn't work:**
- Auto-backup is not yet implemented - it's in the "Optional" section above
- You'll need to implement the background service yourself or let me know if you want help with that

## Privacy & Security

The Google Drive integration is designed with privacy in mind:
- Uses OAuth 2.0 for secure authentication
- Only requests `drive.file` scope (access only to files created by the app)
- Files are uploaded to the user's personal Google Drive
- No server-side storage - everything is client-to-Drive
- User can sign out and revoke access anytime

---

**Created:** November 15, 2025
**Voice Recorder Version:** 1.5.0
**Project Location:** C:\Users\es\source\Voice-Recorder\
