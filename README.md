# iDo ToDo

A clean Android ToDo app built with Kotlin, Jetpack Compose, and Room, following modern Android 14 Material 3 design principles.

Language: **English** | [简体中文](./README.zh-CN.md) | [繁體中文](./README.zh-TW.md)

## Why iDo
- Modern UI with Material 3 + dynamic color
- Full task workflow: create, edit, search, filter, complete, delete
- Built-in stats page with completion trends
- Multilingual interface (EN / zh-CN / zh-TW)
- Theme modes: system, light, dark

## Features
- Task CRUD
- Completion toggle and clear-completed actions
- Filters: all / active / completed
- Search by title or note
- Priority: low / medium / high
- Due date support
- Statistics page:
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
- `app/src/main/java/com/ido/todo`: source code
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

## Contributing
Issues and pull requests are welcome.

## License
This project is licensed under **GNU General Public License v2.0**.
See [LICENSE](./LICENSE) for details.
