# iDo ToDo

一個基於 Kotlin、Jetpack Compose 與 Room 建構的 Android 待辦應用，採用 Android 14 風格的 Material 3 設計。

語言： [English](./README.md) | [简体中文](./README.zh-CN.md) | **繁體中文**

## 專案亮點
- Material 3 + 動態取色的現代化介面
- 完整任務流程：新增、編輯、搜尋、篩選、完成、刪除
- 內建統計頁，支援完成趨勢展示
- 多語言介面（英文 / 簡體中文 / 繁體中文）
- 主題模式：跟隨系統 / 淺色 / 深色

## 功能
- 任務新增、編輯、刪除
- 任務完成/待完成切換，支援一鍵清除已完成
- 任務篩選：全部、待完成、已完成
- 依標題或備註搜尋
- 優先級：低、中、高
- 截止日期支援
- 統計頁：
  - 累計建立任務數
  - 累計完成任務數
  - 完成率
  - 依日期完成任務柱狀圖
- Room 本地持久化

## 技術棧
- Android SDK 34（targetSdk 34）
- Kotlin
- Jetpack Compose + Material 3
- Room
- Coroutines + StateFlow

## 專案結構
- `app/src/main/java/com/ido/todo`：應用程式原始碼
- `app/src/main/res`：資源、主題、啟動圖示、多語言文案

## 快速開始
1. 開啟 Android Studio。
2. 選擇 `Open` 並開啟專案根目錄。
3. 等待 Gradle 同步。
4. 在模擬器或實機上執行。

## 建置
```bash
./gradlew :app:assembleDebug
```

## 貢獻
歡迎提交 Issue 與 Pull Request。

## 授權
本專案採用 **GNU General Public License v2.0**。
詳情請見 [LICENSE](./LICENSE)。
