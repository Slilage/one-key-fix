import os
base = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'stubs')
os.makedirs(base, exist_ok=True)
libs = {
 'libobjc.tbd': ('/usr/lib/libobjc.A.dylib',
   ['_objc_msgSend','_objc_msgSendSuper2','_objc_alloc','_objc_alloc_init','_objc_retain',
    '_objc_release','_objc_autorelease','__objc_empty_cache']),
 'libSystem.tbd': ('/usr/lib/libSystem.B.dylib',
   ['__Block_object_assign','__Block_object_dispose','__NSConcreteStackBlock',
    '___stack_chk_fail','___stack_chk_guard','_arc4random_buf','_memcpy','_memset',
    '_memcmp','_strlen']),
 'CoreFoundation.tbd': ('/System/Library/Frameworks/CoreFoundation.framework/CoreFoundation',
   ['___CFConstantStringClassReference']),
 'Foundation.tbd': ('/System/Library/Frameworks/Foundation.framework/Foundation',
   ['_OBJC_CLASS_$_NSObject','_OBJC_METACLASS_$_NSObject','_OBJC_CLASS_$_NSString',
    '_OBJC_CLASS_$_NSData','_OBJC_CLASS_$_NSMutableData','_OBJC_CLASS_$_NSMutableArray',
    '_OBJC_CLASS_$_NSMutableDictionary','_OBJC_CLASS_$_NSNumber','_OBJC_CLASS_$_NSUUID','_OBJC_CLASS_$_NSArray','_OBJC_CLASS_$_NSUserDefaults',
    '_OBJC_CLASS_$_NSTimer','_OBJC_CLASS_$_NSAutoreleasePool']),
 'UIKit.tbd': ('/System/Library/Frameworks/UIKit.framework/UIKit',
   ['_UIApplicationMain','_OBJC_CLASS_$_UIView','_OBJC_METACLASS_$_UIView','_OBJC_METACLASS_$_UIButton','_OBJC_CLASS_$_UIViewController',
    '_OBJC_METACLASS_$_UIViewController','_OBJC_CLASS_$_UILabel','_OBJC_CLASS_$_UIButton',
    '_OBJC_CLASS_$_UISwitch','_OBJC_CLASS_$_UIColor','_OBJC_CLASS_$_UIFont',
    '_OBJC_CLASS_$_UIScreen','_OBJC_CLASS_$_UIWindow','_OBJC_CLASS_$_UIScrollView',
    '_OBJC_CLASS_$_UIAlertController','_OBJC_CLASS_$_UIAlertAction','_OBJC_CLASS_$_UIBezierPath']),
 'QuartzCore.tbd': ('/System/Library/Frameworks/QuartzCore.framework/QuartzCore',
   ['_OBJC_CLASS_$_CAShapeLayer','_OBJC_CLASS_$_CABasicAnimation',
    '_OBJC_CLASS_$_CAMediaTimingFunction']),
 'CoreBluetooth.tbd': ('/System/Library/Frameworks/CoreBluetooth.framework/CoreBluetooth',
   ['_CBAdvertisementDataLocalNameKey','_OBJC_CLASS_$_CBCentralManager']),
}
for fname,(install,syms) in libs.items():
    symlist = ', '.join("'%s'"%s for s in syms)
    txt = ("--- !tapi-tbd\n"
           "tbd-version: 4\n"
           "targets: [ arm64-ios ]\n"
           "install-name: '%s'\n"
           "current-version: 1\n"
           "compatibility-version: 1\n"
           "exports:\n"
           "  - targets: [ arm64-ios ]\n"
           "    symbols: [ %s ]\n"
           "...\n") % (install, symlist)
    open(os.path.join(base,fname),'w').write(txt)
    print(fname, len(syms))
