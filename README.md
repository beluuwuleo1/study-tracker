# Study Tracker

A native Android home-screen widget for turning study tasks into XP. Black background, white text.

## Features
- Real Android AppWidget: tap tasks directly on your launcher.
- +20 XP for each completed daily task.
- Lifetime XP is permanent and never resets.
- Weekly, monthly and yearly XP totals are calculated from daily history.
- Set independent weekly, monthly and yearly XP goals in the widget's configuration screen.
- Daily task checklist resets by date; historical XP remains saved locally.
- No account, internet connection or analytics required.

## Build
Requirements: JDK 17, Android SDK, Gradle 8.9.

```bash
gradle assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## GitHub Actions and Releases
- Run **Actions → Android APK → Run workflow** to build APK artifacts.
- Push a tag such as `v1.0.0` to build and publish a GitHub Release containing debug and release APKs.

```bash
git tag v1.0.0
git push origin v1.0.0
```

## Install and add the widget
1. Install the APK on your Android phone.
2. Long-press an empty area on your home screen.
3. Open **Widgets**, find **Study Tracker**, and drag it onto the home screen.
4. Set your weekly, monthly and yearly goals when prompted.

## XP rules
Each of the five daily tasks awards 20 XP once per calendar day. Completing a task twice does not award duplicate XP. Lifetime XP is cumulative. Weekly, monthly and yearly totals are computed from the stored daily XP entries for the current calendar period.

## Data and privacy
All progress and goals are stored locally in the app's private SharedPreferences. Uninstalling the app or clearing its data removes that local history. There is no cloud sync in this version.
