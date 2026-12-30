import plistlib, sys
info = {
 'CFBundleDevelopmentRegion': 'zh-Hans',
 'CFBundleDisplayName': '一键修复',
 'CFBundleExecutable': 'MzmixDisplayFix',
 'CFBundleIdentifier': 'com.yeh.mzmix2024.displayfix',
 'CFBundleInfoDictionaryVersion': '6.0',
 'CFBundleName': '一键修复',
 'CFBundlePackageType': 'APPL',
 'CFBundleShortVersionString': '1.0.6',
 'CFBundleVersion': '26',
 'CFBundleSupportedPlatforms': ['iPhoneOS'],
 'MinimumOSVersion': '15.0',
 'NSBluetoothAlwaysUsageDescription': '用于扫描并连接 Mzmix2024 车辆，读取和切换仪表一键 25 km/h 状态',
 'NSBluetoothPeripheralUsageDescription': '用于扫描并连接 Mzmix2024 车辆，读取和切换仪表一键 25 km/h 状态',
 'UIAppFonts': ['misans_regular.ttf', 'misans_medium.ttf', 'misans_bold.ttf'],
 'UILaunchScreen': {'UIColorName': ''},
 'CADisableMinimumFrameDurationOnPhone': True,
 'UIStatusBarStyle': 'UIStatusBarStyleDarkContent',
 'UIRequiresFullScreen': True,
 'UISupportedInterfaceOrientations': ['UIInterfaceOrientationPortrait'],
 'UISupportedInterfaceOrientations~ipad': ['UIInterfaceOrientationPortrait'],
 'UIDeviceFamily': [1, 2],
 'CFBundleIcons': {'CFBundlePrimaryIcon': {
     'CFBundleIconName': 'AppIcon',
     'CFBundleIconFiles': ['AppIcon20x20','AppIcon29x29','AppIcon40x40','AppIcon60x60']}},
 'CFBundleIcons~ipad': {'CFBundlePrimaryIcon': {
     'CFBundleIconName': 'AppIcon',
     'CFBundleIconFiles': ['AppIcon20x20','AppIcon29x29','AppIcon40x40','AppIcon76x76','AppIcon83.5x83.5']}},
}
with open(sys.argv[1], 'wb') as f:
    plistlib.dump(info, f, fmt=plistlib.FMT_BINARY)
print('plist written')
