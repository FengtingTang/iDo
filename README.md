# iDo ToDo

Android ToDo app built with Kotlin, Jetpack Compose, and Room, designed with modern Android 14 Material 3 patterns.

Language: **English** | [简体中文](./README.zh-CN.md) | [繁體中文](./README.zh-TW.md)

## Highlights
- Task CRUD: create, edit, delete
- Mark complete / active
- Filter: all, active, completed
- Search by title or note
- Priority levels: low, medium, high
- Due date picker
- Clear all completed tasks
- Multi-language UI: English, Simplified Chinese, Traditional Chinese
- Theme mode: system, light, dark
- Stats screen:
  - Total created tasks
  - Total completed tasks
  - Completion rate
  - Daily completion bar chart
- Local persistence with Room

## Tech Stack
- Android SDK 34 (targetSdk 34)
- Kotlin
- Jetpack Compose + Material 3
- Room
- Coroutines + StateFlow

## Project Structure
- `app/src/main/java/com/ido/todo`: app source code
- `app/src/main/res`: resources, themes, launcher icons, localized strings

## Getting Started
1. Open Android Studio.
2. Choose `Open` and select this project root.
3. Wait for Gradle sync.
4. Run on emulator or physical device.

## Build
```bash
./gradlew :app:assembleDebug
```

## Roadmap
- Notification reminders
- Tags / categories
- Cloud sync
- Data export / import

## Contributing
Issues and pull requests are welcome.

## License
You can choose a license before publishing (for example: MIT).
