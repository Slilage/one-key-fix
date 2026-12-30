# 一键修复

一个小工具，仅适配 Mzmix2024

连接车辆后可读取并切换仪表显示状态，写入后会回读确认，磁贴会同步显示检测到的实际状态。也可添加控制栏磁贴「一键25km/h」方便控制，磁贴是开关，连接与否点按都能开和关，点按不跳转 App，后台自动扫描配对并同步到车辆，进度显示在磁贴副标题里，磁贴与 App 开关双向同步，App 开磁贴开，App 关磁贴关；同步失败时保留开关状态，打开 App 后自动继续同步
不保存密钥，每次连接都需重新配对（按车辆按键确认）。需要通知权限保持磁贴后台同步服务存活，同步进度显示在磁贴副标题里

## 双版本

本项目提供 Android 和 iOS 双版本

- `Mzmix-DisplayFix-v1.0.6.apk` 为 Android 版 v1.0.6 正式版，白色液态玻璃优雅动效、底层重构、连接提速，已实机测试
- `Mzmix-DisplayFix-iOS-v1.0.6.ipa` 为 iOS 版 v1.0.6 正式版，与安卓一模一样（白色液态玻璃、弹簧开关、数字滚动、逐字入场、开屏旋转、高刷；扫到即连、直连、配对 100ms、跳过预读；开关待同步；无同意弹窗；iOS 无磁贴），已实机测试，未签名，需自行签名安装，源码在 `ios/` 目录

Android 与 iOS 版 v1.0.6 均已实机测试

## 声明

本项目仅供个人使用与学习交流，不用于任何商业用途，也不出售、不收费

本项目基于 [EVWD1337/NinebotDebug](https://github.com/EVWD1337/NinebotDebug) 的开源源码修改，使用到了 EVWD1337 的源码，遵循原项目 MIT License，特此标注并感谢原作者

本项目为个人学习性质的修改，与九号公司（Ninebot / 纳恩博）无关，未获得九号公司的授权或认可，不代表九号公司的立场。Ninebot、九号等商标、品牌名称及相关固件的知识产权归九号公司及其各自权利人所有，本项目无意侵犯任何第三方的知识产权。如权利人认为本项目存在侵权问题，请联系作者，作者将及时删除或整改

使用本项目产生的任何后果由使用者自行承担，包括但不限于车辆损坏、刷写失败、数据丢失及人身/财产损失，作者不承担任何责任。操作前请谨慎确认车型与状态

## 构建

需要 JDK 17 与 Android SDK（platform android-34、build-tools）

```bash
export JAVA_HOME=/path/to/jdk17
export ANDROID_SDK=/path/to/android-sdk
./build.sh
```

产物为未签名 APK，请使用自己的签名密钥自行签名安装。仓库不包含任何签名密钥

iOS 版在 macOS 上构建：

```bash
cd ios
./build-macos.sh
```

产物为未签名 `Mzmix-DisplayFix-iOS-v1.0.6.ipa`，请自行签名安装。推送 `ios/` 目录变更到 main 时，GitHub Actions 工作流 `Build iOS` 会自动构建并上传 IPA 产物，也可在 Actions 页面手动触发。推送 Android 源码变更到 main 时，工作流 `Build Android` 会自动构建未签名 APK 产物，也可在 Actions 页面手动触发
