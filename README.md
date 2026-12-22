# DrinkCat · 喝水喵（Android）

原生 Android 版喝水提醒，灵感来自桌面应用 [yzw-trt/drinkCat](https://github.com/yzw-trt/drinkCat)。使用 **Kotlin + Jetpack Compose（Material 3）**，界面文案为简体中文。

## 功能

- **今日饮水**：猫咪形象、环形进度、`+100/200/250/500 ml` 快速记录、撤销上一笔、今日记录列表
- **天气与智能建议**：优先使用设备定位和中文城市名，再按坐标获取天气并微调每日目标与提醒间隔；未授权定位时回退到 IP 定位，全部失败时使用按性别计算的基础建议
- **喝水提醒**：WorkManager 周期检查，超过间隔未记录时发送通知；当日达标后不再打扰。支持 Android 13+ 通知权限
- **目标达成**：每天首次达标弹出祝贺对话框，并发送可选通知
- **设置**：性别、手动每日目标 / 提醒间隔（`0` 表示沿用智能建议）、提醒开关、重置今日记录
- **本地持久化**：DataStore 保存记录、设置、天气建议缓存与当日庆祝状态

## 环境

- Android Studio Ladybug 或更新版本
- JDK 17+
- minSdk 26，targetSdk / compileSdk 35

## 构建

```bash
./gradlew assembleDebug
```

生成文件：`app/build/outputs/apk/debug/app-debug.apk`

## 截图测试

```bash
./gradlew recordPaparazziDebug
```

## 发布

推送 `v*` 标签后，GitHub Actions 会构建 APK 并上传到对应 Release。请在确认界面截图后再打标签发布。

## 建议量规则（与桌面版一致）

| 性别 | 基础目标 |
|------|----------|
| 男 | 2500 ml |
| 女 | 2200 ml |
| 未指定 | 2300 ml |

体感最高温高于 28℃ 时上调目标，低于 10℃ 时略降；提醒间隔按目标杯数估算，并限制在 45–120 分钟。
