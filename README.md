# Mindful Budget — Android Lockscreen & Home Screen Widget

A lightweight, offline-first Android app and **Jetpack Glance** widget built in Kotlin + Jetpack Compose that shows your **Daily Safe-to-Spend**, **Monthly Budget Remaining**, and **Total Debt Remaining** right on your lockscreen or home screen.

## Build the APK on Your Phone (No PC or Android Studio Needed)
This project includes a ready-to-run **GitHub Actions** workflow (`.github/workflows/build-apk.yml`) that compiles the `.apk` in the cloud for free:

1. Unzip `MindfulBudgetWidget_Android.zip` on your phone (using Samsung **My Files**).
2. Open [github.com](https://github.com) in your phone browser, sign in, and tap **New repository** (e.g. `mindful-budget-widget`, Private or Public).
3. Tap **uploading an existing file** and upload the contents inside the `MindfulBudgetWidget/` folder (make sure `.github/workflows/build-apk.yml` is included), then tap **Commit changes**.
4. Open the **Actions** tab in your repo → tap **Build Android APK** (it starts automatically on push, or tap **Run workflow**).
5. After ~2 minutes, open the completed workflow run → scroll to **Artifacts** → tap **MindfulBudgetWidget-APK** to download the zip containing `app-debug.apk`.
6. Extract and tap `app-debug.apk` in Samsung **My Files** to install it (allow "Install unknown apps" for My Files if prompted).

## Put the Widget on Your Samsung Lockscreen
1. Install **Good Lock** from the Samsung Galaxy Store and install the **LockStar** module.
2. Open **LockStar**, enable it for your Lock Screen (and Cover Screen on Galaxy Z Fold), and tap the lockscreen preview.
3. Tap **Add Widget** → select **Mindful Budget**.
4. Place it below your clock and tap **Save**.

## Features
- **Live Lockscreen & Home Screen Widget** (`widgetCategory="home_screen|keyguard"`)
- **One-Tap Discreet Mode** directly on the widget (toggles between exact amounts and masked `₱ ••••`)
- **Instant Sync**: Logging an expense or debt payment in the app immediately refreshes the widget
- **Offline & Private**: All figures stay on-device via Jetpack DataStore Preferences (defaults to ₱ PHP)
