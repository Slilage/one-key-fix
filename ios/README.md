# 一键修复 iOS 版

与 Android 版功能一致，仅适配 Mzmix2024

连接车辆后可读取并切换仪表显示状态，写入后会回读确认

- 版本 v1.0.1，iOS 15 起，arm64
- 产物为未签名 IPA，请自行签名安装，仓库不包含任何签名证书
- 本项目未经实机测试，使用中出了问题作者不负责，后果由使用者自行承担

## 构建

macOS（真实 iphoneos SDK，GitHub Actions 工作流用的就是这条）：

```bash
cd ios
./build-macos.sh
```

Linux（无 Xcode / Apple SDK，用自写声明与链接桩）：

```bash
cd ios
./build.sh
```

产物均为 `Mzmix-DisplayFix-iOS.ipa`
