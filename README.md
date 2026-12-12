# Smart Document Scanner

A starter Android app using Google's ML Kit Document Scanner API.

## Features in this starter
- Launches Google's document scanning UI
- Supports gallery import
- Allows up to 20 pages
- Returns a PDF and opens Android's share sheet

## Build
Requires JDK 17 and Gradle 8.9:
```bash
gradle assembleDebug
gradle bundleRelease
```

The GitHub Actions workflow builds both a debug APK and a release AAB.
Important: the release AAB produced here is not signed for Play upload yet. Configure a secure upload signing key and GitHub Actions secrets before publishing. Do not commit keystore files or passwords to the repository.

Package ID: `com.smartsuite.docscanner`
