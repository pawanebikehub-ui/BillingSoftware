# Android Billing, Invoice & Google Drive Auto-Backup App

An offline-first Android billing and invoice app built with **Kotlin**, **Jetpack Compose**, **Room**, **WorkManager**, and **Google Drive API (`appDataFolder`)**, configured with a **GitHub Actions** workflow to build a debug APK automatically.

## Features
- Store items/values and create customer bills/invoices in Room DB.
- Generate printable/shareable A4 PDF invoices (`PdfDocument`).
- Schedule daily background auto-backups to Google Drive (`appDataFolder`) via `WorkManager`.
- GitHub Actions workflow (`.github/workflows/android-build.yml`) builds `app-debug.apk` on push or manual `workflow_dispatch`.

## Important Note Before Running on GitHub Actions
1. **Gradle Wrapper JAR:** This archive includes a fallback `gradlew` script, **or** you can generate a standard `gradle/wrapper/gradle-wrapper.jar` locally in Android Studio (`gradle wrapper`) so GitHub Actions uses the exact pinned Gradle wrapper.
2. **Google Drive OAuth Setup:** To enable live Google Drive uploads:
   - Create a project in Google Cloud Console and enable the **Google Drive API**.
   - Create an Android OAuth 2.0 Client ID matching `com.example.billingapp` and your signing key SHA-1.
   - Wire your `GoogleSignInAccount` / credential provider into `DriveAuthHelper.kt`.
