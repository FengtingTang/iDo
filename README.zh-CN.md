# iDo ToDo

一个基于 Kotlin、Jetpack Compose 和 Room 构建的 Android 待办应用，采用 Android 14 风格的 Material 3 设计。

语言： [English](./README.md) | **简体中文** | [繁體中文](./README.zh-TW.md)

## 项目亮点
- Material 3 + 动态取色的现代化界面
- 完整任务流：新增、编辑、搜索、筛选、完成、删除
- 内置统计页，支持完成趋势展示
- 多语言界面（英文 / 简体中文 / 繁体中文）
- 主题模式：跟随系统 / 浅色 / 深色

## 功能
- 任务增删改
- 任务完成/待完成切换，支持一键清除已完成
- 任务筛选：全部、待完成、已完成
- 按标题或备注搜索
- 优先级：低、中、高
- 截止日期支持
- 统计页：
  - 累计创建任务数
  - 累计完成任务数
  - 完成率
  - 按日期完成任务柱状图
- Room 本地持久化

## 技术栈
- Android SDK 34（targetSdk 34）
- Kotlin
- Jetpack Compose + Material 3
- Room
- Coroutines + StateFlow

## 项目结构
- `app/src/main/java/com/ido/todo`：应用源码
- `app/src/main/res`：资源、主题、启动图标、多语言文案

## 快速开始
1. 打开 Android Studio。
2. 选择 `Open` 并打开项目根目录。
3. 等待 Gradle 同步。
4. 在模拟器或真机上运行。

## 构建
```bash
./gradlew :app:assembleDebug
```

## 贡献
欢迎提交 Issue 和 Pull Request。

## 许可证
本项目采用 **GNU General Public License v2.0**。
详情见 [LICENSE](./LICENSE)。
