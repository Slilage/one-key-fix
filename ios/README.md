# 一键修复 iOS v1.0.6（未签名）

与安卓白色动效版 v1.0.6 一模一样：白色液态玻璃卡、弹簧开关
（旋钮液态拉伸、待同步呼吸）、数字滚动 25↔∞、标题逐字入场、分块弹簧
入场、按钮按压微交互、同步进度流光、2 秒开屏 form 标记旋转 720°。
高刷：CADisableMinimumFrameDurationOnPhone，动效走系统 vsync。
静止时零常驻动画、零重绘。

连接提速与安卓一致：扫到即连（同步时记住的车辆优先，手动扫描收集
1.2 秒可选多车）、记住车辆 UUID/广播名直连跳过扫描（4 秒超时回退
扫描）、配对认证帧间隔 510→100ms、有待同步目标时跳过预读直接
写入+回读确认。开关随时可点，未连接先记录待同步，连接后自动同步。
不保存配对密钥，每次连接重新配对（按车辆按键确认），无同意/确认弹窗。

仅适配 MzMIX2024：BLE 广播名 ^0WDA[A-Z0-9]{10}$（排除 NBNavi），
Encryption2 握手/配对，DisplayCap F7 v2 读取、开关切换与回读确认。
无刷固件/灯效/其他车型/设置/更新/云控。iOS 无控制中心磁贴，
安卓磁贴提示在 iOS 改为开关待同步说明，其余界面文案一致。

- Bundle ID: com.yeh.mzmix2024.displayfix，版本 1.0.6 (26)，iOS 15.0+，
  arm64，未签名，需自行签名安装（巨魔/全功能签名均可）
- 源码 src/main.m（Objective-C + CoreBluetooth + QuartzCore，手动内存管理）
- 本机 Linux 无 Xcode/Apple SDK：自写最小声明 + .tbd 链接桩，
  clang + ld.lld 编译；重新构建 ./build.sh
- 产物 ~/workspace/your_files/firmware/Mzmix-DisplayFix-iOS-v1.0.6.ipa
- 已实机测试
