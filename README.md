# 相机震动检测应用

这是一个Android应用，用于监控系统中相机的使用情况。当任何应用启动相机时，手机会震动三下进行提醒。

# logcat显示Ignoring incoming vibration because camera is being used.
由于这个问题，当相机使用时，无法使用振动功能。这个app从根本上不能用了。。。
感觉像是vivo特色？

## 功能特点

- 🎥 **智能监控**：监听系统级相机可用性变化，无需访问相机内容
- 📳 **震动提醒**：检测到相机启动时震动三下（80ms震动-60ms间隔-80ms震动-60ms间隔-80ms震动）
- 🔄 **长期运行**：通过前台服务实现持续监控
- 🚀 **Android 14兼容**：完全兼容Android 14的前台服务限制
- 🎛️ **简单控制**：一键启动/停止监控服务
- 🔧 **测试功能**：内置震动测试功能

## 技术实现

### 核心原理
使用 `CameraManager.registerAvailabilityCallback()` 监听系统相机可用性变化：
- 当相机变为 `unavailable` 时表示有应用开始使用相机
- 当相机变为 `available` 时表示相机被释放
- 系统会在**任何应用**使用相机时触发回调

### Android 14 兼容性
- 使用 `foregroundServiceType="specialUse"` 符合Android 14前台服务类型要求
- 正确处理 `POST_NOTIFICATIONS` 权限（Android 13+）
- 遵循前台服务启动限制

### 权限要求
- `VIBRATE`：震动权限
- `FOREGROUND_SERVICE`：前台服务权限
- `FOREGROUND_SERVICE_SPECIAL_USE`：Android 14特殊用途前台服务权限
- `POST_NOTIFICATIONS`：通知权限（Android 13+，运行时请求）

## 使用方法

1. **安装应用**：在Android设备上安装APK
2. **启动监控**：打开应用，点击"开始监控"按钮
3. **授权通知**：首次使用时授权通知权限（可选但推荐）
4. **后台运行**：应用会在后台持续监控，通知栏显示运行状态
5. **震动提醒**：当任何应用使用相机时，手机会震动三下
6. **停止监控**：点击"停止监控"按钮或通知栏的停止按钮

## 项目结构

```
app/src/main/
├── java/com/example/vibrationdetection/
│   ├── MainActivity.kt              # 主界面活动
│   ├── CameraWatch.kt              # 相机监听核心类
│   └── CameraMonitorService.kt     # 前台服务
├── res/
│   ├── layout/activity_main.xml    # 主界面布局
│   ├── values/                     # 资源文件
│   └── drawable/                   # 图标和背景
└── AndroidManifest.xml            # 应用清单
```

## 技术特点

- **轻量级**：不需要CAMERA权限，仅监听可用性
- **低功耗**：使用系统回调，无需轮询
- **去抖动**：智能处理多摄像头设备的重复回调
- **稳定性**：前台服务确保长期运行
- **兼容性**：支持Android 5.0+，优化支持到Android 14

## 注意事项

- 该应用无法识别具体是哪个应用在使用相机
- 需要保持应用进程存活才能监控（通过前台服务实现）
- 首次启动可能需要用户授权通知权限
- 在某些定制系统上可能需要手动加入自启动白名单

## 开发环境

- Android Studio 2023.3.1+
- Kotlin 1.9.0
- Android Gradle Plugin 8.5.0
- 目标SDK：Android 14 (API 34)
- 最小SDK：Android 5.0 (API 21)

## 构建说明

1. 克隆项目到本地
2. 使用Android Studio打开项目
3. 等待Gradle同步完成
4. 连接Android设备或启动模拟器
5. 点击运行按钮构建并安装应用

## 版本历史

### v1.0.0
- 初始版本发布
- 实现基础相机监控和震动提醒功能
- 支持Android 14前台服务规范
