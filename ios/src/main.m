// 一键修复 iOS v1.0.6（未签名）
// 与安卓白色动效版 v1.0.6 一模一样：白色液态玻璃、弹簧开关、
// 数字滚动、逐字入场、优雅高级流畅高刷动效；连接提速（扫到即连、记住
// 车辆直连、配对间隔 100ms、有待同步目标跳过预读）；仅 MzMIX2024
// （广播名 ^0WDA[A-Z0-9]{10}$，排除 NBNavi）。不保存配对密钥，每次
// 连接重新配对；只记住车辆 UUID/广播名用于直连。无同意/确认弹窗。
// 本机 Linux 无 Xcode/Apple SDK：自写最小声明 + .tbd 链接桩，
// clang + ld.lld 编译。手动内存管理。
typedef unsigned long size_t;
typedef unsigned char uint8_t;
typedef unsigned short uint16_t;
typedef unsigned int uint32_t;
typedef unsigned long long uint64_t;
typedef _Bool bool;
#define true 1
#define false 0
#define NULL ((void *)0)

typedef signed char BOOL;
#define YES ((BOOL)1)
#define NO ((BOOL)0)
typedef struct objc_object *id;
typedef struct objc_class *Class;
typedef struct objc_selector *SEL;
#define nil ((id)0)
#define Nil ((Class)0)
typedef double CGFloat;
typedef long NSInteger;
typedef unsigned long NSUInteger;
typedef struct { CGFloat x, y; } CGPoint;
typedef struct { CGFloat width, height; } CGSize;
typedef struct { CGPoint origin; CGSize size; } CGRect;
typedef struct { NSUInteger location, length; } NSRange;
typedef struct { CGFloat a, b, c, d, tx, ty; } CGAffineTransform;
static inline CGRect CGRectMake(CGFloat x, CGFloat y, CGFloat w, CGFloat h) {
    CGRect r; r.origin.x = x; r.origin.y = y; r.size.width = w; r.size.height = h; return r;
}
static inline CGSize CGSizeMake(CGFloat w, CGFloat h) { CGSize s; s.width = w; s.height = h; return s; }
static inline NSRange NSMakeRange(NSUInteger l, NSUInteger n) { NSRange r; r.location = l; r.length = n; return r; }
static inline CGAffineTransform CGAffineTransformIdentity(void) {
    CGAffineTransform t; t.a = 1; t.b = 0; t.c = 0; t.d = 1; t.tx = 0; t.ty = 0; return t;
}
static inline CGAffineTransform CGAffineTransformMakeTranslation(CGFloat x, CGFloat y) {
    CGAffineTransform t = CGAffineTransformIdentity(); t.tx = x; t.ty = y; return t;
}
static inline CGAffineTransform CGAffineTransformMakeScale(CGFloat x, CGFloat y) {
    CGAffineTransform t = CGAffineTransformIdentity(); t.a = x; t.d = y; return t;
}
static inline CGAffineTransform CGAffineTransformMakeRotation(CGFloat angle) {
    extern double cos(double), sin(double);
    CGAffineTransform t; t.a = cos(angle); t.b = sin(angle);
    t.c = -sin(angle); t.d = cos(angle); t.tx = 0; t.ty = 0; return t;
}

extern void *memcpy(void *, const void *, size_t);
extern void *memset(void *, int, size_t);
extern int memcmp(const void *, const void *, size_t);
extern size_t strlen(const char *);
extern void arc4random_buf(void *, size_t);

@class NSString, NSData, NSNumber, NSArray, NSDictionary, NSError;

@interface NSObject {
    Class isa;
}
+ (id)alloc;
+ (Class)class;
- (id)init;
- (id)retain;
- (void)release;
- (id)autorelease;
- (BOOL)isEqual:(id)other;
- (NSUInteger)hash;
- (NSString *)description;
- (BOOL)respondsToSelector:(SEL)s;
- (BOOL)isKindOfClass:(Class)c;
- (id)performSelector:(SEL)s withObject:(id)o afterDelay:(double)d;
+ (void)cancelPreviousPerformRequestsWithTarget:(id)t selector:(SEL)s object:(id)o;
@end

@interface NSString : NSObject
+ (id)stringWithFormat:(NSString *)fmt, ...;
+ (id)stringWithUTF8String:(const char *)s;
- (NSUInteger)length;
- (const char *)UTF8String;
- (BOOL)hasPrefix:(NSString *)p;
- (BOOL)isEqualToString:(NSString *)s;
- (NSString *)substringFromIndex:(NSUInteger)i;
- (NSString *)substringWithRange:(NSRange)r;
- (NSString *)uppercaseString;
@end

@interface NSData : NSObject
+ (id)dataWithBytes:(const void *)b length:(NSUInteger)n;
- (const void *)bytes;
- (NSUInteger)length;
- (NSData *)subdataWithRange:(NSRange)r;
@end
@interface NSMutableData : NSData
+ (id)data;
+ (id)dataWithData:(NSData *)d;
- (void)appendData:(NSData *)d;
- (void)appendBytes:(const void *)b length:(NSUInteger)n;
- (void)setLength:(NSUInteger)n;
- (void *)mutableBytes;
@end
@interface NSNumber : NSObject
+ (id)numberWithBool:(BOOL)v;
+ (id)numberWithInt:(int)v;
+ (id)numberWithDouble:(double)v;
- (BOOL)boolValue;
- (int)intValue;
@end
@interface NSArray : NSObject
+ (id)arrayWithObject:(id)o;
- (NSUInteger)count;
- (id)objectAtIndex:(NSUInteger)i;
- (id)mutableCopy;
@end
@interface NSMutableArray : NSArray
+ (id)array;
- (void)addObject:(id)o;
- (void)removeAllObjects;
- (void)removeObjectAtIndex:(NSUInteger)i;
- (void)insertObject:(id)o atIndex:(NSUInteger)i;
@end
@interface NSDictionary : NSObject
- (id)objectForKey:(id)k;
- (NSArray *)allKeys;
@end
@interface NSMutableDictionary : NSDictionary
+ (id)dictionary;
- (void)setObject:(id)o forKey:(id)k;
@end
@interface NSUserDefaults : NSObject
+ (id)standardUserDefaults;
- (id)objectForKey:(NSString *)k;
- (void)setObject:(id)o forKey:(NSString *)k;
- (void)setBool:(BOOL)v forKey:(NSString *)k;
- (BOOL)boolForKey:(NSString *)k;
- (void)removeObjectForKey:(NSString *)k;
- (NSDictionary *)dictionaryRepresentation;
- (BOOL)synchronize;
@end
@interface NSUUID : NSObject
- (id)initWithUUIDString:(NSString *)s;
- (NSString *)UUIDString;
@end
@interface NSTimer : NSObject
+ (id)scheduledTimerWithTimeInterval:(double)t target:(id)tg selector:(SEL)s userInfo:(id)u repeats:(BOOL)r;
- (void)invalidate;
@end
@interface NSAutoreleasePool : NSObject
- (void)drain;
@end
@interface NSError : NSObject
- (NSString *)localizedDescription;
- (NSInteger)code;
@end

// ---- QuartzCore (minimal) ----
@interface CALayer : NSObject
- (void)setCornerRadius:(CGFloat)r;
- (void)setMasksToBounds:(BOOL)b;
- (void)setBorderWidth:(CGFloat)w;
- (void)setBorderColor:(id)c;
- (void)setBackgroundColor:(id)c;
- (void)setFrame:(CGRect)f;
- (void)addSublayer:(CALayer *)l;
- (void)addAnimation:(id)a forKey:(NSString *)k;
@end
@interface CAShapeLayer : CALayer
+ (id)layer;
- (void)setPath:(void *)p;
- (void)setStrokeColor:(id)c;
- (void)setFillColor:(id)c;
- (void)setLineWidth:(CGFloat)w;
- (void)setLineCap:(NSString *)c;
@end
@interface CAMediaTimingFunction : NSObject
+ (id)functionWithControlPoints:(float)c1x :(float)c1y :(float)c2x :(float)c2y;
@end
@interface CABasicAnimation : NSObject
+ (id)animationWithKeyPath:(NSString *)k;
- (void)setFromValue:(id)v;
- (void)setToValue:(id)v;
- (void)setDuration:(double)d;
- (void)setTimingFunction:(CAMediaTimingFunction *)f;
- (void)setFillMode:(NSString *)m;
- (void)setRemovedOnCompletion:(BOOL)b;
@end

// ---- UIKit (minimal) ----
@class UIColor, UIFont, UIView, UILabel, UIButton, UISwitch;
@interface UIResponder : NSObject
@end
@interface UIView : UIResponder
- (id)initWithFrame:(CGRect)f;
- (void)addSubview:(UIView *)v;
- (void)insertSubview:(UIView *)v atIndex:(NSInteger)i;
- (void)removeFromSuperview;
- (void)setBackgroundColor:(UIColor *)c;
- (void)setFrame:(CGRect)f;
- (CGRect)frame;
- (CGRect)bounds;
- (void)setCenter:(CGPoint)p;
- (CGPoint)center;
- (CALayer *)layer;
- (void)setAutoresizingMask:(NSUInteger)m;
- (void)setAlpha:(CGFloat)a;
- (void)setHidden:(BOOL)h;
- (void)setUserInteractionEnabled:(BOOL)b;
- (void)setClipsToBounds:(BOOL)b;
- (void)setTransform:(CGAffineTransform)t;
- (void)layoutSubviews;
- (void)setNeedsLayout;
+ (void)animateWithDuration:(double)d delay:(double)delay options:(NSUInteger)o
                 animations:(void (^)(void))a completion:(void (^)(BOOL))c;
+ (void)animateWithDuration:(double)d delay:(double)delay
     usingSpringWithDamping:(CGFloat)damping initialSpringVelocity:(CGFloat)v
                    options:(NSUInteger)o animations:(void (^)(void))a
                 completion:(void (^)(BOOL))c;
@end
@interface UIScrollView : UIView
- (void)setContentSize:(CGSize)s;
- (void)setShowsVerticalScrollIndicator:(BOOL)b;
@end
@interface UILabel : UIView
- (void)setText:(NSString *)t;
- (NSString *)text;
- (void)setFont:(UIFont *)f;
- (void)setTextColor:(UIColor *)c;
- (void)setNumberOfLines:(NSInteger)n;
- (void)setTextAlignment:(NSInteger)a;
- (void)sizeToFit;
@end
@interface UIButton : UIView
+ (id)buttonWithType:(NSInteger)t;
- (void)setTitle:(NSString *)t forState:(NSUInteger)s;
- (void)setTitleColor:(UIColor *)c forState:(NSUInteger)s;
- (UILabel *)titleLabel;
- (void)addTarget:(id)t action:(SEL)a forControlEvents:(NSUInteger)e;
- (void)setEnabled:(BOOL)b;
- (BOOL)isEnabled;
- (void)setContentHorizontalAlignment:(NSInteger)a;
@end
@interface UIColor : NSObject
+ (id)colorWithRed:(CGFloat)r green:(CGFloat)g blue:(CGFloat)b alpha:(CGFloat)a;
+ (id)whiteColor;
+ (id)clearColor;
- (id)CGColor;
@end
@interface UIFont : NSObject
+ (id)fontWithName:(NSString *)n size:(CGFloat)s;
+ (id)systemFontOfSize:(CGFloat)s;
+ (id)boldSystemFontOfSize:(CGFloat)s;
@end
@interface UIBezierPath : NSObject
+ (id)bezierPathWithArcCenter:(CGPoint)c radius:(CGFloat)r
                   startAngle:(CGFloat)s endAngle:(CGFloat)e clockwise:(BOOL)cw;
- (void *)CGPath;
@end
@interface UIScreen : NSObject
+ (id)mainScreen;
- (CGRect)bounds;
@end
@interface UIViewController : UIResponder
- (UIView *)view;
- (void)viewDidLoad;
- (void)presentViewController:(UIViewController *)vc animated:(BOOL)a completion:(id)c;
@end
@interface UIAlertAction : NSObject
+ (id)actionWithTitle:(NSString *)t style:(NSInteger)s handler:(id)h;
@end
@interface UIAlertController : UIViewController
+ (id)alertControllerWithTitle:(NSString *)t message:(NSString *)m preferredStyle:(NSInteger)s;
- (void)addAction:(UIAlertAction *)a;
@end
@interface UIWindow : UIView
- (void)setRootViewController:(UIViewController *)vc;
- (void)makeKeyAndVisible;
@end
@interface UIApplication : UIResponder
+ (id)sharedApplication;
@end
extern int UIApplicationMain(int argc, char **argv, NSString *principal, NSString *delegate);

// UIViewAnimationOptions
enum {
    AnimAllowUserInteraction = 2,
    AnimBeginFromCurrentState = 4,
    AnimRepeat = 8,
    AnimAutoreverse = 16,
    AnimCurveEaseInOut = 0,
    AnimCurveEaseIn = 65536,
    AnimCurveEaseOut = 131072,
    AnimCurveLinear = 196608
};
// UIControlEvents
enum {
    CtrlTouchDown = 1,
    CtrlTouchUpInside = 64,
    CtrlTouchUpOutside = 128,
    CtrlTouchCancel = 256
};

// ---- CoreBluetooth (minimal) ----
@class CBCentralManager, CBPeripheral, CBService, CBCharacteristic, CBUUID;
extern NSString *const CBAdvertisementDataLocalNameKey;
@interface CBUUID : NSObject
+ (id)UUIDWithString:(NSString *)s;
- (NSString *)UUIDString;
@end
@interface CBCharacteristic : NSObject
- (CBUUID *)UUID;
- (NSUInteger)properties;
- (NSData *)value;
@end
@interface CBService : NSObject
- (CBUUID *)UUID;
- (NSArray *)characteristics;
@end
@interface CBPeripheral : NSObject
- (NSString *)name;
- (NSUUID *)identifier;
- (void)setDelegate:(id)d;
- (void)discoverServices:(NSArray *)s;
- (NSArray *)services;
- (void)discoverCharacteristics:(NSArray *)c forService:(CBService *)s;
- (void)writeValue:(NSData *)d forCharacteristic:(CBCharacteristic *)c type:(NSInteger)t;
- (void)setNotifyValue:(BOOL)b forCharacteristic:(CBCharacteristic *)c;
- (NSInteger)state;
- (NSUInteger)maximumWriteValueLengthForType:(NSInteger)t;
@end
@interface CBCentralManager : NSObject
- (id)initWithDelegate:(id)d queue:(id)q;
- (void)scanForPeripheralsWithServices:(NSArray *)s options:(NSDictionary *)o;
- (void)stopScan;
- (void)connectPeripheral:(CBPeripheral *)p options:(NSDictionary *)o;
- (void)cancelPeripheralConnection:(CBPeripheral *)p;
- (NSArray *)retrievePeripheralsWithIdentifiers:(NSArray *)ids;
- (NSInteger)state;
@end


// ---- SHA-1 (public-domain style implementation) ----
typedef struct { uint32_t h[5]; uint64_t len; uint8_t buf[64]; size_t buflen; } SHA1Ctx;
static uint32_t rol32(uint32_t v, int n) { return (v << n) | (v >> (32 - n)); }
static void sha1Block(SHA1Ctx *c, const uint8_t *p) {
    uint32_t w[80];
    for (int i = 0; i < 16; i++)
        w[i] = ((uint32_t)p[i*4] << 24) | ((uint32_t)p[i*4+1] << 16) | ((uint32_t)p[i*4+2] << 8) | p[i*4+3];
    for (int i = 16; i < 80; i++) w[i] = rol32(w[i-3] ^ w[i-8] ^ w[i-14] ^ w[i-16], 1);
    uint32_t a=c->h[0],b=c->h[1],d=c->h[2],e=c->h[3],f=c->h[4];
    for (int i = 0; i < 80; i++) {
        uint32_t k, g;
        if (i < 20) { k = 0x5A827999; g = (b & d) | ((~b) & e); }
        else if (i < 40) { k = 0x6ED9EBA1; g = b ^ d ^ e; }
        else if (i < 60) { k = 0x8F1BBCDC; g = (b & d) | (b & e) | (d & e); }
        else { k = 0xCA62C1D6; g = b ^ d ^ e; }
        uint32_t tmp = rol32(a,5) + g + f + k + w[i];
        f = e; e = d; d = rol32(b,30); b = a; a = tmp;
    }
    c->h[0]+=a; c->h[1]+=b; c->h[2]+=d; c->h[3]+=e; c->h[4]+=f;
}
static void sha1(const uint8_t *data, size_t n, uint8_t out[20]) {
    SHA1Ctx c; c.h[0]=0x67452301; c.h[1]=0xEFCDAB89; c.h[2]=0x98BADCFE; c.h[3]=0x10325476; c.h[4]=0xC3D2E1F0;
    c.len = n; c.buflen = 0;
    while (n >= 64) { sha1Block(&c, data); data += 64; n -= 64; }
    memcpy(c.buf, data, n); c.buflen = n;
    uint64_t bits = c.len * 8;
    c.buf[c.buflen++] = 0x80;
    if (c.buflen > 56) { while (c.buflen < 64) c.buf[c.buflen++] = 0; sha1Block(&c, c.buf); c.buflen = 0; }
    while (c.buflen < 56) c.buf[c.buflen++] = 0;
    for (int i = 7; i >= 0; i--) c.buf[c.buflen++] = (uint8_t)(bits >> (i * 8));
    sha1Block(&c, c.buf);
    for (int i = 0; i < 5; i++) {
        out[i*4] = c.h[i] >> 24; out[i*4+1] = c.h[i] >> 16; out[i*4+2] = c.h[i] >> 8; out[i*4+3] = c.h[i];
    }
}

// ---- AES-128 encrypt block ----
static const uint8_t kSbox[256] = {
 0x63,0x7c,0x77,0x7b,0xf2,0x6b,0x6f,0xc5,0x30,0x01,0x67,0x2b,0xfe,0xd7,0xab,0x76,
 0xca,0x82,0xc9,0x7d,0xfa,0x59,0x47,0xf0,0xad,0xd4,0xa2,0xaf,0x9c,0xa4,0x72,0xc0,
 0xb7,0xfd,0x93,0x26,0x36,0x3f,0xf7,0xcc,0x34,0xa5,0xe5,0xf1,0x71,0xd8,0x31,0x15,
 0x04,0xc7,0x23,0xc3,0x18,0x96,0x05,0x9a,0x07,0x12,0x80,0xe2,0xeb,0x27,0xb2,0x75,
 0x09,0x83,0x2c,0x1a,0x1b,0x6e,0x5a,0xa0,0x52,0x3b,0xd6,0xb3,0x29,0xe3,0x2f,0x84,
 0x53,0xd1,0x00,0xed,0x20,0xfc,0xb1,0x5b,0x6a,0xcb,0xbe,0x39,0x4a,0x4c,0x58,0xcf,
 0xd0,0xef,0xaa,0xfb,0x43,0x4d,0x33,0x85,0x45,0xf9,0x02,0x7f,0x50,0x3c,0x9f,0xa8,
 0x51,0xa3,0x40,0x8f,0x92,0x9d,0x38,0xf5,0xbc,0xb6,0xda,0x21,0x10,0xff,0xf3,0xd2,
 0xcd,0x0c,0x13,0xec,0x5f,0x97,0x44,0x17,0xc4,0xa7,0x7e,0x3d,0x64,0x5d,0x19,0x73,
 0x60,0x81,0x4f,0xdc,0x22,0x2a,0x90,0x88,0x46,0xee,0xb8,0x14,0xde,0x5e,0x0b,0xdb,
 0xe0,0x32,0x3a,0x0a,0x49,0x06,0x24,0x5c,0xc2,0xd3,0xac,0x62,0x91,0x95,0xe4,0x79,
 0xe7,0xc8,0x37,0x6d,0x8d,0xd5,0x4e,0xa9,0x6c,0x56,0xf4,0xea,0x65,0x7a,0xae,0x08,
 0xba,0x78,0x25,0x2e,0x1c,0xa6,0xb4,0xc6,0xe8,0xdd,0x74,0x1f,0x4b,0xbd,0x8b,0x8a,
 0x70,0x3e,0xb5,0x66,0x48,0x03,0xf6,0x0e,0x61,0x35,0x57,0xb9,0x86,0xc1,0x1d,0x9e,
 0xe1,0xf8,0x98,0x11,0x69,0xd9,0x8e,0x94,0x9b,0x1e,0x87,0xe9,0xce,0x55,0x28,0xdf,
 0x8c,0xa1,0x89,0x0d,0xbf,0xe6,0x42,0x68,0x41,0x99,0x2d,0x0f,0xb0,0x54,0xbb,0x16 };
static const uint8_t kRcon[10] = {0x01,0x02,0x04,0x08,0x10,0x20,0x40,0x80,0x1b,0x36};
static uint8_t xtime(uint8_t x) { return (x << 1) ^ ((x & 0x80) ? 0x1b : 0); }
static void aesBlock(const uint8_t key[16], const uint8_t in[16], uint8_t out[16]) {
    uint8_t rk[176];
    memcpy(rk, key, 16);
    for (int i = 4; i < 44; i++) {
        uint8_t t[4]; memcpy(t, rk + (i-1)*4, 4);
        if (i % 4 == 0) {
            uint8_t r = t[0];
            t[0] = kSbox[t[1]] ^ kRcon[i/4 - 1]; t[1] = kSbox[t[2]]; t[2] = kSbox[t[3]]; t[3] = kSbox[r];
        }
        for (int j = 0; j < 4; j++) rk[i*4+j] = rk[(i-4)*4+j] ^ t[j];
    }
    uint8_t s[16];
    for (int i = 0; i < 16; i++) s[i] = in[i] ^ rk[i];
    for (int round = 1; round <= 10; round++) {
        for (int i = 0; i < 16; i++) s[i] = kSbox[s[i]];
        uint8_t t[16];
        for (int r = 0; r < 4; r++)
            for (int c = 0; c < 4; c++)
                t[c*4+r] = s[((c+r)%4)*4+r];
        memcpy(s, t, 16);
        if (round < 10) {
            for (int c = 0; c < 4; c++) {
                uint8_t *a = s + c*4;
                uint8_t a0=a[0],a1=a[1],a2=a[2],a3=a[3];
                a[0] = xtime(a0) ^ (xtime(a1)^a1) ^ a2 ^ a3;
                a[1] = a0 ^ xtime(a1) ^ (xtime(a2)^a2) ^ a3;
                a[2] = a0 ^ a1 ^ xtime(a2) ^ (xtime(a3)^a3);
                a[3] = (xtime(a0)^a0) ^ a1 ^ a2 ^ xtime(a3);
            }
        }
        for (int i = 0; i < 16; i++) s[i] ^= rk[round*16+i];
    }
    memcpy(out, s, 16);
}

// ---- Encryption2 (NinebotEncryption2.java) ----
static const uint8_t kApkConstant[16] = {
    0x97,0xCF,0xB8,0x02,0x84,0x41,0x43,0xDE,0x56,0x00,0x2B,0x3B,0x34,0x78,0x0A,0x5D };
typedef struct {
    uint8_t first16[16];
    uint8_t fallback[16];
    uint8_t initialMask[16];
    uint8_t sessionKey[16];
    uint8_t auth[16];
    BOOL hasSession;
} Enc2;
static void enc2Init(Enc2 *e, const char *name) {
    memset(e, 0, sizeof(*e));
    size_t n = name ? strlen(name) : 0;
    for (size_t i = 0; i < n && i < 16; i++)
        e->first16[i] = (uint8_t)name[i] <= 0x7F ? (uint8_t)name[i] : '?';
    if (n > 16) {
        for (int i = 0; i < 16; i++) {
            uint8_t ch = (uint8_t)name[n-16+i];
            e->fallback[i] = ch <= 0x7F ? ch : '?';
        }
    } else memcpy(e->fallback, e->first16, 16);
    uint8_t buf[32]; memcpy(buf, e->first16, 16); memcpy(buf+16, kApkConstant, 16);
    uint8_t digest[20]; sha1(buf, 32, digest);
    aesBlock(digest, kApkConstant, e->initialMask);
}
static void enc2Establish(Enc2 *e, const uint8_t password[16], const uint8_t auth[16]) {
    uint8_t buf[32]; memcpy(buf, password, 16); memcpy(buf+16, auth, 16);
    uint8_t digest[20]; sha1(buf, 32, digest);
    memcpy(e->sessionKey, digest, 16);
    memcpy(e->auth, auth, 16);
    e->hasSession = YES;
}
static void enc2EstablishPairing(Enc2 *e, const uint8_t auth[16]) {
    enc2Establish(e, e->fallback, auth);
}
// returns NSData (autoreleased) or nil
static NSData *enc2EncryptInitial(Enc2 *e, const uint8_t *plain, NSUInteger n) {
    if (n < 3 || plain[0] != 0x5A || plain[1] != 0xA5) return nil;
    NSMutableData *out = [NSMutableData data];
    [out appendBytes:plain length:3];
    int sum = 0;
    for (NSUInteger i = 3; i < n; i++) {
        uint8_t v = plain[i] ^ e->initialMask[(i-3) & 15];
        [out appendBytes:&v length:1];
        sum = (sum + plain[i]) & 0xFFFF;
    }
    int comp = (~sum) & 0xFFFF;
    uint8_t tail[6] = {0, 0, (uint8_t)comp, (uint8_t)(comp >> 8), 0, 0};
    [out appendBytes:tail length:6];
    return out;
}
static NSData *enc2DecryptInitial(Enc2 *e, const uint8_t *wire, NSUInteger n) {
    if (n < 9) return nil;
    NSMutableData *out = [NSMutableData dataWithBytes:wire length:n-6];
    uint8_t *b = [out mutableBytes];
    for (NSUInteger i = 3; i < n-6; i++) b[i] ^= e->initialMask[(i-3) & 15];
    return out;
}
static void enc2Nonce(Enc2 *e, int counter, uint8_t nonce[13]) {
    memset(nonce, 0, 13);
    nonce[2] = (uint8_t)(counter >> 8);
    nonce[3] = (uint8_t)counter;
    memcpy(nonce+4, e->auth, 8);
}
static void enc2CounterXor(Enc2 *e, int counter, const uint8_t *body, NSUInteger n, uint8_t *out) {
    uint8_t nonce[13]; enc2Nonce(e, counter, nonce);
    int blockIndex = 1;
    for (NSUInteger off = 0; off < n; off += 16, blockIndex++) {
        uint8_t block[16]; memset(block, 0, 16);
        block[0] = 1; memcpy(block+1, nonce, 13); block[15] = (uint8_t)blockIndex;
        uint8_t mask[16]; aesBlock(e->sessionKey, block, mask);
        NSUInteger cnt = n - off < 16 ? n - off : 16;
        for (NSUInteger i = 0; i < cnt; i++) out[off+i] = body[off+i] ^ mask[i];
    }
}
static void enc2Mac(Enc2 *e, int counter, const uint8_t *plain, NSUInteger n, uint8_t tag[4]) {
    uint8_t nonce[13]; enc2Nonce(e, counter, nonce);
    uint8_t block[16]; memset(block, 0, 16);
    block[0] = 0x59; memcpy(block+1, nonce, 13); block[15] = (uint8_t)(n - 3);
    uint8_t state[16]; aesBlock(e->sessionKey, block, state);
    uint8_t padded[16]; memset(padded, 0, 16); memcpy(padded, plain, 3);
    for (int i = 0; i < 16; i++) padded[i] ^= state[i];
    aesBlock(e->sessionKey, padded, state);
    for (NSUInteger off = 3; off < n; off += 16) {
        uint8_t bb[16]; memset(bb, 0, 16);
        NSUInteger len = n - off < 16 ? n - off : 16;
        memcpy(bb, plain+off, len);
        for (int i = 0; i < 16; i++) bb[i] ^= state[i];
        aesBlock(e->sessionKey, bb, state);
    }
    block[0] = 1; block[15] = 0;
    uint8_t mask[16]; aesBlock(e->sessionKey, block, mask);
    for (int i = 0; i < 4; i++) tag[i] = state[i] ^ mask[i];
}
static NSData *enc2EncryptFrame(Enc2 *e, int counter, const uint8_t *plain, NSUInteger n) {
    if (!e->hasSession || n < 3 || plain[0] != 0x5A || plain[1] != 0xA5) return nil;
    if (counter < 1 || counter > 0xFFFF) return nil;
    NSMutableData *out = [NSMutableData data];
    [out appendBytes:plain length:3];
    NSUInteger bodyLen = n - 3;
    NSMutableData *body = [NSMutableData dataWithBytes:plain+3 length:bodyLen];
    enc2CounterXor(e, counter, plain+3, bodyLen, [body mutableBytes]);
    [out appendData:body];
    uint8_t tag[4]; enc2Mac(e, counter, plain, n, tag);
    [out appendBytes:tag length:4];
    uint8_t ctr[2] = {(uint8_t)(counter >> 8), (uint8_t)counter};
    [out appendBytes:ctr length:2];
    return out;
}
// returns plain NSData, sets *counterOut *validOut; nil on malformed
static NSData *enc2DecryptFrame(Enc2 *e, const uint8_t *wire, NSUInteger n, int *counterOut, BOOL *validOut) {
    if (!e->hasSession || n < 9) return nil;
    int counter = (wire[n-2] << 8) | wire[n-1];
    NSUInteger bodyLen = n - 9;
    NSMutableData *plain = [NSMutableData dataWithBytes:wire length:3];
    NSMutableData *body = [NSMutableData dataWithBytes:wire+3 length:bodyLen];
    enc2CounterXor(e, counter, wire+3, bodyLen, [body mutableBytes]);
    [plain appendData:body];
    uint8_t tag[4]; enc2Mac(e, counter, [plain bytes], [plain length], tag);
    BOOL valid = memcmp(tag, wire + n - 6, 4) == 0;
    *counterOut = counter; *validOut = valid;
    return plain;
}

// ---- DisplayCap F7 v2 (DisplayCapProtocol.java) ----
static NSData *displayCapFrame(const uint8_t *payload, NSUInteger n) {
    NSMutableData *f = [NSMutableData data];
    uint8_t head[7] = {0x5A, 0xA5, (uint8_t)n, 0x3E, 1, 0x70, 0xF7};
    [f appendBytes:head length:7];
    if (n) [f appendBytes:payload length:n];
    return f;
}
static NSData *displayCapReadRequest(void) { return displayCapFrame(NULL, 0); }
static NSData *displayCapSetRequest(BOOL enabled) {
    uint8_t p[3] = {2, (uint8_t)(enabled ? 1 : 0), 0xA5};
    return displayCapFrame(p, 3);
}
static BOOL displayCapIsReply(const uint8_t *f, NSUInteger n) {
    return n == 10 && f[0] == 0x5A && f[1] == 0xA5 && f[2] == 3 && f[3] == 1
        && f[4] == 0x3E && f[5] == 0x71 && f[6] == 0xF7 && f[7] == 2
        && f[8] <= 1 && f[9] == 25;
}

// ---- App ----
enum { PEND_NONE = 0, PEND_PRECOMM, PEND_PAIR, PEND_AUTH, PEND_DISPLAY };
enum { AUTH_NONE = 0, AUTH_PAIR };


// ---- Theme: identical to Android Theme.java (light ground, black ink) ----
static UIColor *rgb(int r, int g, int b) {
    return [UIColor colorWithRed:r/255.0 green:g/255.0 blue:b/255.0 alpha:1.0];
}
static UIColor *rgba(int r, int g, int b, double a) {
    return [UIColor colorWithRed:r/255.0 green:g/255.0 blue:b/255.0 alpha:a];
}
static UIColor *colBG(void)    { return rgb(242, 244, 247); }
static UIColor *colInk(void)   { return rgb(17, 19, 24); }
static UIColor *colGrey(void)  { return rgb(104, 110, 122); }
static UIColor *colDim(void)   { return rgb(146, 152, 164); }
static UIColor *colLine(void)  { return rgb(219, 224, 232); }
static UIFont *fontNamed(NSString *name, CGFloat size, BOOL bold) {
    UIFont *f = [UIFont fontWithName:name size:size];
    if (f) return f;
    return bold ? [UIFont boldSystemFontOfSize:size] : [UIFont systemFontOfSize:size];
}
static UIFont *fontReg(CGFloat s)  { return fontNamed(@"MiSans", s, NO); }
static UIFont *fontBold(CGFloat s) { return fontNamed(@"MiSans-Bold", s, YES); }
static double deg2rad(double d) { return d * 3.141592653589793 / 180.0; }

// ---- Form mark: two broken concentric arcs + centre dot (FormMarkView) ----
@interface DFFormMark : UIView {
    CAShapeLayer *_outer;
    CAShapeLayer *_inner;
    UIView *_dot;
    UIColor *_color;
    CGFloat _alphaScale;
}
- (void)setMarkColor:(UIColor *)c alphaScale:(CGFloat)a;
@end
@implementation DFFormMark
- (id)initWithFrame:(CGRect)f {
    self = [super initWithFrame:f];
    if (!self) return nil;
    [self setUserInteractionEnabled:NO];
    [self setBackgroundColor:[UIColor clearColor]];
    _color = [colInk() retain];
    _alphaScale = 1.0;
    _outer = [[CAShapeLayer layer] retain];
    _inner = [[CAShapeLayer layer] retain];
    [_outer setFillColor:[[UIColor clearColor] CGColor]];
    [_inner setFillColor:[[UIColor clearColor] CGColor]];
    [_outer setLineCap:@"round"];
    [_inner setLineCap:@"round"];
    [[self layer] addSublayer:_outer];
    [[self layer] addSublayer:_inner];
    _dot = [[UIView alloc] initWithFrame:CGRectMake(0,0,4,4)];
    [self addSubview:_dot];
    return self;
}
- (void)setMarkColor:(UIColor *)c alphaScale:(CGFloat)a {
    [_color release]; _color = [c retain];
    _alphaScale = a;
    [self setNeedsLayout];
}
- (void)setNeedsLayout { [self layoutSubviews]; }
- (void)layoutSubviews {
    CGRect b = [self bounds];
    CGFloat size = b.size.width < b.size.height ? b.size.width : b.size.height;
    if (size <= 0) return;
    CGFloat cx = b.size.width / 2, cy = b.size.height / 2;
    CGFloat thick = size * 0.105;
    UIColor *c = _color;
    if (_alphaScale < 1.0) {
        // background arcs: ink at very low alpha (Android argb(9,...))
        c = rgba(17, 19, 24, _alphaScale);
    }
    [_outer setFrame:b];
    [_inner setFrame:b];
    [_outer setStrokeColor:[c CGColor]];
    [_inner setStrokeColor:[c CGColor]];
    [_outer setLineWidth:thick];
    [_inner setLineWidth:thick];
    CGFloat outerR = size / 2 - thick / 2;
    // Android drawArc start 55 sweep -272 (0deg = 3 o'clock, CW positive
    // in Android's y-down canvas; same convention in UIKit).
    UIBezierPath *op = [UIBezierPath bezierPathWithArcCenter:(CGPoint){cx, cy}
        radius:outerR startAngle:deg2rad(55) endAngle:deg2rad(55 - 272) clockwise:NO];
    [_outer setPath:[op CGPath]];
    CGFloat innerR = size * 0.305;
    UIBezierPath *ip = [UIBezierPath bezierPathWithArcCenter:(CGPoint){cx, cy}
        radius:innerR startAngle:deg2rad(-125) endAngle:deg2rad(-125 - 272) clockwise:NO];
    [_inner setPath:[ip CGPath]];
    CGFloat dotR = size * 0.072;
    [_dot setFrame:CGRectMake(cx - dotR, cy - dotR, dotR * 2, dotR * 2)];
    [_dot setBackgroundColor:c];
    [[_dot layer] setCornerRadius:dotR];
    [[_dot layer] setMasksToBounds:YES];
}
@end

// ---- Liquid Glass card (GlassPanel): near-white translucent body,
// specular top edge, thin refraction rim, static diagonal sheen.
// Nothing animates at rest: zero redraws between states. ----
@interface DFGlassCard : UIView {
    UIView *_sheen;
    UIView *_topEdge;
}
@end
@implementation DFGlassCard
- (id)initWithFrame:(CGRect)f {
    self = [super initWithFrame:f];
    if (!self) return nil;
    [self setBackgroundColor:rgba(255, 255, 255, 0.90)];
    [[self layer] setCornerRadius:30];
    [[self layer] setMasksToBounds:YES];
    [[self layer] setBorderWidth:1.2];
    [[self layer] setBorderColor:[rgb(214, 220, 230) CGColor]];
    _sheen = [[UIView alloc] initWithFrame:CGRectMake(0,0,10,10)];
    [_sheen setBackgroundColor:rgba(255, 255, 255, 0.38)];
    [_sheen setUserInteractionEnabled:NO];
    [self insertSubview:_sheen atIndex:0];
    _topEdge = [[UIView alloc] initWithFrame:CGRectMake(0,0,10,2)];
    [_topEdge setBackgroundColor:[UIColor whiteColor]];
    [_topEdge setUserInteractionEnabled:NO];
    [self addSubview:_topEdge];
    return self;
}
- (void)layoutSubviews {
    CGRect b = [self bounds];
    CGFloat w = b.size.width, h = b.size.height;
    // static diagonal sheen band around x = 0.72w
    CGFloat bandW = w * 0.52;
    [_sheen setFrame:CGRectMake(0, 0, bandW, h * 1.6)];
    [_sheen setCenter:(CGPoint){w * 0.72, h / 2}];
    [_sheen setTransform:CGAffineTransformMakeRotation(deg2rad(24))];
    [_topEdge setFrame:CGRectMake(30, 0.6, w - 60, 1.8)];
    [[_topEdge layer] setCornerRadius:0.9];
    [[_topEdge layer] setMasksToBounds:YES];
}
@end

// ---- NumberFlow: columns roll vertically 25 <-> infinity, staggered ----
@interface DFNumberFlow : UIView {
    NSString *_current;
    NSMutableArray *_labels; // current glyph labels
}
- (void)setValue:(NSString *)v animated:(BOOL)animated;
@end
@implementation DFNumberFlow
- (id)initWithFrame:(CGRect)f {
    self = [super initWithFrame:f];
    if (!self) return nil;
    [self setClipsToBounds:YES];
    [self setUserInteractionEnabled:NO];
    _current = [@"25" retain];
    _labels = [[NSMutableArray alloc] init];
    [self buildLabelsFor:_current y:0 alpha:1];
    return self;
}
- (CGFloat)charWidth:(NSString *)ch {
    if ([ch isEqualToString:@"∞"]) return 64 * 1.05;
    return 38;
}
- (NSMutableArray *)buildLabelsFor:(NSString *)value y:(CGFloat)y alpha:(CGFloat)alpha {
    NSMutableArray *out = [NSMutableArray array];
    CGFloat x = 0;
    CGFloat h = [self bounds].size.height;
    for (NSUInteger i = 0; i < [value length]; i++) {
        NSString *ch = [value substringWithRange:NSMakeRange(i, 1)];
        CGFloat w = [self charWidth:ch];
        UILabel *l = [[[UILabel alloc] initWithFrame:CGRectMake(x, y, w, h)] autorelease];
        [l setText:ch];
        // MiSans may lack the infinity glyph; system bold has it.
        [l setFont:[ch isEqualToString:@"∞"] ? [UIFont boldSystemFontOfSize:58] : fontBold(64)];
        [l setTextColor:colInk()];
        [l setAlpha:alpha];
        [self addSubview:l];
        [out addObject:l];
        x += w;
    }
    if (y == 0 && alpha == 1) {
        [_labels removeAllObjects];
        for (NSUInteger i = 0; i < [out count]; i++) [_labels addObject:[out objectAtIndex:i]];
    }
    return out;
}
- (void)setValue:(NSString *)v animated:(BOOL)animated {
    if ([v isEqualToString:_current]) return;
    NSMutableArray *old = [[_labels mutableCopy] autorelease];
    [_current release]; _current = [v retain];
    CGFloat h = [self bounds].size.height;
    if (!animated) {
        for (NSUInteger i = 0; i < [old count]; i++) [[old objectAtIndex:i] removeFromSuperview];
        [self buildLabelsFor:v y:0 alpha:1];
        return;
    }
    NSMutableArray *fresh = [self buildLabelsFor:v y:h * 0.9 alpha:0];
    [_labels removeAllObjects];
    for (NSUInteger i = 0; i < [fresh count]; i++) [_labels addObject:[fresh objectAtIndex:i]];
    // cubic-bezier(0.16,1,0.3,1) approximated by ease-out; 480ms, stagger
    for (NSUInteger i = 0; i < [fresh count]; i++) {
        UILabel *l = [fresh objectAtIndex:i];
        CGRect target = [l frame]; target.origin.y = 0;
        [UIView animateWithDuration:0.48 delay:i * 0.06
            options:AnimCurveEaseOut | AnimBeginFromCurrentState
            animations:^{ [l setFrame:target]; [l setAlpha:1]; } completion:nil];
    }
    for (NSUInteger i = 0; i < [old count]; i++) {
        UILabel *l = [old objectAtIndex:i];
        CGRect target = [l frame]; target.origin.y = -h * 0.9;
        [UIView animateWithDuration:0.48 delay:i * 0.06
            options:AnimCurveEaseOut | AnimBeginFromCurrentState
            animations:^{ [l setFrame:target]; [l setAlpha:0]; }
            completion:^(BOOL done) { [l removeFromSuperview]; }];
    }
}
@end

// ---- Thick spring toggle (ThickToggleView): 86x50, black outline,
// off = light track white knob, on = black track white knob,
// knob stretches with velocity, breathes while pending. ----
@interface DFToggle : UIButton {
    UIView *_track;
    UIView *_knob;
    BOOL _checked;
    BOOL _pending;
}
- (BOOL)isChecked;
- (void)setChecked:(BOOL)c animated:(BOOL)animated;
- (void)setPending:(BOOL)p;
@end
@implementation DFToggle
- (id)initWithFrame:(CGRect)f {
    self = [super initWithFrame:f];
    if (!self) return nil;
    _track = [[UIView alloc] initWithFrame:[self bounds]];
    [_track setUserInteractionEnabled:NO];
    [_track setBackgroundColor:rgb(228, 232, 238)];
    [[_track layer] setCornerRadius:f.size.height / 2];
    [[_track layer] setMasksToBounds:YES];
    [[_track layer] setBorderWidth:f.size.height * 0.085];
    [[_track layer] setBorderColor:[colInk() CGColor]];
    [self addSubview:_track];
    CGFloat knob = f.size.height - f.size.height * 0.085 * 2.6;
    _knob = [[UIView alloc] initWithFrame:CGRectMake(f.size.height * 0.085 * 1.3,
        (f.size.height - knob) / 2, knob, knob)];
    [_knob setUserInteractionEnabled:NO];
    [_knob setBackgroundColor:[UIColor whiteColor]];
    [[_knob layer] setCornerRadius:knob / 2];
    [[_knob layer] setMasksToBounds:YES];
    [self addSubview:_knob];
    return self;
}
- (BOOL)isChecked { return _checked; }
- (CGRect)knobFrameFor:(BOOL)on {
    CGRect b = [self bounds];
    CGFloat thick = b.size.height * 0.085;
    CGFloat knob = b.size.height - thick * 2.6;
    CGFloat x = on ? b.size.width - thick * 1.3 - knob : thick * 1.3;
    return CGRectMake(x, (b.size.height - knob) / 2, knob, knob);
}
- (void)setChecked:(BOOL)c animated:(BOOL)animated {
    if (_checked == c && animated) return;
    _checked = c;
    CGRect target = [self knobFrameFor:c];
    UIColor *trackColor = c ? colInk() : rgb(228, 232, 238);
    if (!animated) {
        [_knob setFrame:target];
        [_track setBackgroundColor:trackColor];
        return;
    }
    // liquid stretch, then spring settle (440ms, overshoot)
    [_knob setTransform:CGAffineTransformMakeScale(1.32, 0.90)];
    [UIView animateWithDuration:0.44 delay:0 usingSpringWithDamping:0.58
        initialSpringVelocity:0.6 options:AnimAllowUserInteraction | AnimBeginFromCurrentState
        animations:^{
            [_knob setFrame:target];
            [_knob setTransform:CGAffineTransformIdentity()];
            [_track setBackgroundColor:trackColor];
        } completion:nil];
}
- (void)setPending:(BOOL)p {
    if (_pending == p) return;
    _pending = p;
    if (p) {
        [UIView animateWithDuration:0.9 delay:0
            options:AnimCurveEaseInOut | AnimRepeat | AnimAutoreverse | AnimAllowUserInteraction
            animations:^{ [_knob setAlpha:0.45]; } completion:nil];
    } else {
        // stop the pulse: animate back to full alpha from current state
        [UIView animateWithDuration:0.2 delay:0
            options:AnimCurveEaseOut | AnimBeginFromCurrentState
            animations:^{ [_knob setAlpha:1]; } completion:nil];
    }
}
@end

// ---- Action row (Magic UI micro-interaction): press compresses,
// arrow nudges right, release springs back. ----
@interface DFActionRow : UIButton {
    UILabel *_arrow;
}
- (id)initWithFrame:(CGRect)f title:(NSString *)title;
@end
@implementation DFActionRow
- (id)initWithFrame:(CGRect)f title:(NSString *)title {
    self = [super initWithFrame:f];
    if (!self) return nil;
    UILabel *l = [[[UILabel alloc] initWithFrame:CGRectMake(0, 0, f.size.width - 40, f.size.height)] autorelease];
    [l setText:title];
    [l setFont:fontBold(19)];
    [l setTextColor:colInk()];
    [l setUserInteractionEnabled:NO];
    [self addSubview:l];
    _arrow = [[UILabel alloc] initWithFrame:CGRectMake(f.size.width - 34, 0, 34, f.size.height)];
    [_arrow setText:@"→"];
    [_arrow setFont:fontBold(22)];
    [_arrow setTextColor:colInk()];
    [_arrow setTextAlignment:2];
    [_arrow setUserInteractionEnabled:NO];
    [self addSubview:_arrow];
    [self addTarget:self action:@selector(pressDown) forControlEvents:CtrlTouchDown];
    [self addTarget:self action:@selector(pressUp) forControlEvents:CtrlTouchUpInside | CtrlTouchUpOutside | CtrlTouchCancel];
    return self;
}
- (void)pressDown {
    if (![self isEnabled]) return;
    [UIView animateWithDuration:0.16 delay:0 options:AnimCurveEaseOut
        animations:^{
            [self setTransform:CGAffineTransformMakeScale(0.985, 0.96)];
            [_arrow setTransform:CGAffineTransformMakeTranslation(6, 0)];
        } completion:nil];
}
- (void)pressUp {
    [UIView animateWithDuration:0.52 delay:0 usingSpringWithDamping:0.55
        initialSpringVelocity:0.4 options:AnimAllowUserInteraction
        animations:^{
            [self setTransform:CGAffineTransformIdentity()];
            [_arrow setTransform:CGAffineTransformIdentity()];
        } completion:nil];
}
@end



// ---- View controller + session (VehicleSession semantics) ----
@interface DFViewController : UIViewController {
    CBCentralManager *_central;
    CBPeripheral *_peripheral;
    CBCharacteristic *_tx;
    CBCharacteristic *_rx;
    NSString *_deviceName;
    NSString *_peripheralId;
    Enc2 _enc;
    int _counter;
    int _highestReceived;
    NSMutableData *_recvBuf;
    int _pendingKind;
    BOOL _pendingInitial;
    BOOL _ignoreMac;
    NSTimer *_pendingTimer;
    BOOL _authenticated;
    BOOL _busy;
    BOOL _scanning;
    BOOL _scanFinishScheduled;
    NSMutableArray *_hits;
    BOOL _hasIdentity;
    NSData *_authParam;
    NSData *_serialBytes;
    NSString *_serial;
    int _authMode;
    NSData *_pairSecret;
    int _pairAuthSent;
    BOOL _displayIsSet;
    BOOL _displayTarget;
    int _displayStage;
    BOOL _intentionalDisconnect;
    NSString *_disconnectReason;
    // desired / pending sync state (StateStore)
    BOOL _desiredKnown;
    BOOL _desired;
    BOOL _pendingSync;
    BOOL _syncing;
    BOOL _directAttempt;
    BOOL _directFallbackUsed;
    // UI
    UILabel *_statusView;
    UILabel *_deviceView;
    UILabel *_heroState;
    UILabel *_heroSub;
    DFNumberFlow *_numberFlow;
    DFToggle *_toggle;
    UIView *_progressLine;
    DFActionRow *_scanButton;
    DFActionRow *_pairButton;
    DFActionRow *_disconnectButton;
    NSMutableArray *_blocks;
    NSMutableArray *_titleChars;
    UIView *_splash;
    DFFormMark *_splashMark;
    CGFloat _contentW;
}
@end

@implementation DFViewController

- (UILabel *)label:(NSString *)text size:(CGFloat)size color:(UIColor *)color bold:(BOOL)bold {
    UILabel *l = [[[UILabel alloc] initWithFrame:CGRectMake(0,0,10,10)] autorelease];
    [l setText:text];
    [l setFont:bold ? fontBold(size) : fontReg(size)];
    [l setTextColor:color];
    [l setNumberOfLines:0];
    return l;
}
- (UIView *)rule:(CGFloat)x y:(CGFloat)y width:(CGFloat)w thickness:(CGFloat)t color:(UIColor *)c {
    UIView *v = [[[UIView alloc] initWithFrame:CGRectMake(x, y, w, t)] autorelease];
    [v setBackgroundColor:c];
    return v;
}
- (void)addBlock:(UIView *)v to:(UIView *)parent {
    [parent addSubview:v];
    [_blocks addObject:v];
}

- (void)viewDidLoad {
    [super viewDidLoad];
    _recvBuf = [[NSMutableData alloc] init];
    _hits = [[NSMutableArray alloc] init];
    _blocks = [[NSMutableArray alloc] init];
    _titleChars = [[NSMutableArray alloc] init];
    _counter = 2;
    _highestReceived = -1;
    _central = [[CBCentralManager alloc] initWithDelegate:self queue:nil];

    // wipe legacy saved pairing keys; load desired/pending state
    NSUserDefaults *defs = [NSUserDefaults standardUserDefaults];
    NSArray *oldKeys = [[defs dictionaryRepresentation] allKeys];
    for (NSUInteger i = 0; i < [oldKeys count]; i++) {
        NSString *k = [oldKeys objectAtIndex:i];
        if ([k hasPrefix:@"pairing_key_"]) [defs removeObjectForKey:k];
    }
    if ([defs objectForKey:@"desired_known"]) {
        _desiredKnown = [defs boolForKey:@"desired_known"];
        _desired = [defs boolForKey:@"desired"];
        _pendingSync = [defs boolForKey:@"pending"];
    } else if ([defs boolForKey:@"known"]) { // migrate v1.0.1 state
        _desiredKnown = YES;
        _desired = [defs boolForKey:@"enabled"];
    }
    [defs synchronize];

    UIView *root = [self view];
    [root setBackgroundColor:colBG()];
    CGRect bounds = [root bounds];
    CGFloat W = bounds.size.width;
    CGFloat H = bounds.size.height;
    _contentW = W > 640 ? 640 : W;
    CGFloat x0 = (W - _contentW) / 2;
    CGFloat pad = 28;
    CGFloat cw = _contentW - pad * 2;
    CGFloat x = x0 + pad;

    // static background form arcs (never animated: zero redraw at rest)
    CGFloat arcSize = W * 1.04;
    DFFormMark *bgArcs = [[[DFFormMark alloc] initWithFrame:
        CGRectMake(W * 0.92 - arcSize / 2, H * 0.16 - arcSize / 2, arcSize, arcSize)] autorelease];
    [bgArcs setMarkColor:colInk() alphaScale:9.0 / 255.0];
    [root addSubview:bgArcs];

    UIScrollView *scroll = [[[UIScrollView alloc] initWithFrame:bounds] autorelease];
    [scroll setAutoresizingMask:2 | 16];
    [scroll setShowsVerticalScrollIndicator:NO];
    [scroll setBackgroundColor:[UIColor clearColor]];
    [root addSubview:scroll];
    UIView *content = [[[UIView alloc] initWithFrame:CGRectMake(0, 0, W, 1080)] autorelease];
    [scroll addSubview:content];
    [scroll setContentSize:CGSizeMake(W, 1080)];

    CGFloat y = 58;
    // header
    UIView *header = [[[UIView alloc] initWithFrame:CGRectMake(x, y, cw, 36)] autorelease];
    UILabel *wordmark = [self label:@"M Z M I X   2 0 2 4" size:13 color:colGrey() bold:YES];
    [wordmark setFrame:CGRectMake(0, 8, cw - 44, 20)];
    [header addSubview:wordmark];
    DFFormMark *mark = [[[DFFormMark alloc] initWithFrame:CGRectMake(cw - 36, 0, 36, 36)] autorelease];
    [header addSubview:mark];
    [self addBlock:header to:content];
    y += 36;
    UIView *rule1 = [self rule:x y:y + 20 width:cw thickness:4 color:colInk()];
    [self addBlock:rule1 to:content];
    y += 24;

    // title, characters rise in one by one (React Bits)
    UIView *titleRow = [[[UIView alloc] initWithFrame:CGRectMake(x, y + 20, cw, 56)] autorelease];
    NSString *title = @"一键修复";
    CGFloat tx = 0;
    for (NSUInteger i = 0; i < [title length]; i++) {
        UILabel *ch = [self label:[title substringWithRange:NSMakeRange(i, 1)]
                             size:46 color:colInk() bold:YES];
        [ch setFrame:CGRectMake(tx, 0, 52, 56)];
        [titleRow addSubview:ch];
        [_titleChars addObject:ch];
        tx += 50;
    }
    [self addBlock:titleRow to:content];
    y += 20 + 56 + 4;
    UILabel *sub = [self label:@"取消 25 km/h 显示上限 · 车辆重启后关闭" size:15 color:colGrey() bold:NO];
    [sub setFrame:CGRectMake(x, y, cw, 22)];
    [self addBlock:sub to:content];
    y += 22;

    // Liquid Glass state card
    CGFloat cardH = 20 + 18 + 8 + 76 + 6 + 32 + 6 + 22 + 18 + 50 + 20;
    DFGlassCard *card = [[[DFGlassCard alloc] initWithFrame:CGRectMake(x, y + 26, cw, cardH)] autorelease];
    CGFloat cx = 22, cy = 20, ciw = cw - 44;
    UILabel *stateLabel = [self label:@"当 前 状 态" size:13 color:colGrey() bold:YES];
    [stateLabel setFrame:CGRectMake(cx, cy, ciw, 18)];
    [card addSubview:stateLabel];
    cy += 18 + 8;
    _numberFlow = [[DFNumberFlow alloc] initWithFrame:CGRectMake(cx, cy, 110, 76)];
    [card addSubview:_numberFlow];
    UILabel *unit = [self label:@"km/h" size:17 color:colGrey() bold:YES];
    [unit setFrame:CGRectMake(cx + 116, cy + 34, 70, 24)];
    [card addSubview:unit];
    cy += 76 + 6;
    _heroState = [[self label:@"状态未知" size:24 color:colInk() bold:YES] retain];
    [_heroState setFrame:CGRectMake(cx, cy, ciw, 32)];
    [card addSubview:_heroState];
    cy += 32 + 6;
    _heroSub = [[self label:@"连接车辆后自动读取当前状态" size:15 color:colGrey() bold:NO] retain];
    [_heroSub setFrame:CGRectMake(cx, cy, ciw, 22)];
    [card addSubview:_heroSub];
    cy += 22 + 18;
    UILabel *switchLabel = [self label:@"一键 25 km/h" size:21 color:colInk() bold:YES];
    [switchLabel setFrame:CGRectMake(cx, cy + 10, ciw - 100, 30)];
    [card addSubview:switchLabel];
    _toggle = [[DFToggle alloc] initWithFrame:CGRectMake(cx + ciw - 86, cy, 86, 50)];
    [_toggle addTarget:self action:@selector(toggleTapped) forControlEvents:CtrlTouchUpInside];
    [card addSubview:_toggle];
    [self addBlock:card to:content];
    y += 26 + cardH;

    // progress shimmer while syncing (Magic UI)
    _progressLine = [[UIView alloc] initWithFrame:CGRectMake(x + 22, y + 10, 72, 3)];
    [_progressLine setBackgroundColor:colInk()];
    [_progressLine setAlpha:0];
    [content addSubview:_progressLine];
    y += 13;

    UILabel *vehicleLabel = [self label:@"车 辆" size:13 color:colGrey() bold:YES];
    [vehicleLabel setFrame:CGRectMake(x, y + 20, cw, 18)];
    [self addBlock:vehicleLabel to:content];
    y += 20 + 18 + 6;
    _deviceView = [[self label:@"未连接车辆" size:21 color:colInk() bold:YES] retain];
    [_deviceView setFrame:CGRectMake(x, y, cw, 28)];
    [self addBlock:_deviceView to:content];
    y += 28 + 6;
    _statusView = [[self label:@"请扫描并连接 Mzmix2024" size:15 color:colGrey() bold:NO] retain];
    [_statusView setFrame:CGRectMake(x, y, cw, 22)];
    [self addBlock:_statusView to:content];
    y += 22 + 6;

    UIView *r = [self rule:x y:y + 16 width:cw thickness:2 color:colLine()];
    [self addBlock:r to:content];
    y += 18;
    _scanButton = [[DFActionRow alloc] initWithFrame:CGRectMake(x, y, cw, 56) title:@"扫描车辆"];
    [_scanButton addTarget:self action:@selector(scanTapped) forControlEvents:CtrlTouchUpInside];
    [self addBlock:_scanButton to:content];
    y += 56;
    r = [self rule:x y:y width:cw thickness:2 color:colLine()];
    [self addBlock:r to:content];
    y += 2;
    _pairButton = [[DFActionRow alloc] initWithFrame:CGRectMake(x, y, cw, 56) title:@"配对认证"];
    [_pairButton addTarget:self action:@selector(pairTapped) forControlEvents:CtrlTouchUpInside];
    [self addBlock:_pairButton to:content];
    y += 56;
    r = [self rule:x y:y width:cw thickness:2 color:colLine()];
    [self addBlock:r to:content];
    y += 2;
    _disconnectButton = [[DFActionRow alloc] initWithFrame:CGRectMake(x, y, cw, 56) title:@"断开连接"];
    [_disconnectButton addTarget:self action:@selector(disconnectTapped) forControlEvents:CtrlTouchUpInside];
    [self addBlock:_disconnectButton to:content];
    y += 56;
    r = [self rule:x y:y width:cw thickness:2 color:colLine()];
    [self addBlock:r to:content];
    y += 2;

    UILabel *hint1 = [self label:@"开关随时可点，未连接时先记录状态，连接车辆后自动同步到车辆"
                            size:13 color:colDim() bold:NO];
    [hint1 setFrame:CGRectMake(x, y + 18, cw, 40)];
    [self addBlock:hint1 to:content];
    y += 18 + 40;
    UILabel *hint2 = [self label:@"每次连接都需重新配对（按车辆按键确认），不保存密钥；配对会更新车辆连接密钥，另一 App 若无法认证，在那边重新配对即可"
                            size:13 color:colDim() bold:NO];
    [hint2 setFrame:CGRectMake(x, y + 8, cw, 62)];
    [self addBlock:hint2 to:content];
    y += 8 + 62 + 28;
    [content setFrame:CGRectMake(0, 0, W, y)];
    [scroll setContentSize:CGSizeMake(W, y > H ? y : H)];

    // entrance: blocks settle in with spring stagger; title chars rise.
    // Starts as the splash fades (1.65s), like Android.
    for (NSUInteger i = 0; i < [_blocks count]; i++) {
        UIView *v = [_blocks objectAtIndex:i];
        [v setAlpha:0];
        [v setTransform:CGAffineTransformMakeTranslation(0, 18)];
    }
    for (NSUInteger i = 0; i < [_titleChars count]; i++) {
        UILabel *ch = [_titleChars objectAtIndex:i];
        [ch setAlpha:0];
        [ch setTransform:CGAffineTransformMakeTranslation(0, 26)];
    }
    [self performSelector:@selector(playEntrance) withObject:nil afterDelay:1.65];

    // splash: form mark rotates 720deg ease-in-out 1.65s, fades 0.35s
    _splash = [[UIView alloc] initWithFrame:bounds];
    [_splash setBackgroundColor:colBG()];
    [_splash setAutoresizingMask:2 | 16];
    _splashMark = [[DFFormMark alloc] initWithFrame:
        CGRectMake((W - 184) / 2, (H - 184) / 2, 184, 184)];
    [_splash addSubview:_splashMark];
    [root addSubview:_splash];
    CABasicAnimation *spin = [CABasicAnimation animationWithKeyPath:@"transform.rotation.z"];
    [spin setFromValue:[NSNumber numberWithDouble:0]];
    [spin setToValue:[NSNumber numberWithDouble:4 * 3.141592653589793]];
    [spin setDuration:1.65];
    [spin setTimingFunction:[CAMediaTimingFunction functionWithControlPoints:0.65f :0.0f :0.35f :1.0f]];
    [spin setFillMode:@"forwards"];
    [spin setRemovedOnCompletion:NO];
    [[_splashMark layer] addAnimation:spin forKey:@"spin"];
    [_splashMark setTransform:CGAffineTransformMakeScale(0.92, 0.92)];
    [UIView animateWithDuration:1.65 delay:0 options:AnimCurveEaseInOut
        animations:^{ [_splashMark setTransform:CGAffineTransformIdentity()]; } completion:nil];
    [self performSelector:@selector(fadeSplash) withObject:nil afterDelay:1.65];

    [self renderStateAnimated:NO];
    [self refresh];
}
- (void)playEntrance {
    for (NSUInteger i = 0; i < [_blocks count]; i++) {
        UIView *v = [_blocks objectAtIndex:i];
        [UIView animateWithDuration:0.52 delay:0.04 + i * 0.035
            usingSpringWithDamping:0.82 initialSpringVelocity:0.3
            options:AnimAllowUserInteraction
            animations:^{ [v setAlpha:1]; [v setTransform:CGAffineTransformIdentity()]; }
            completion:nil];
    }
    for (NSUInteger i = 0; i < [_titleChars count]; i++) {
        UILabel *ch = [_titleChars objectAtIndex:i];
        [UIView animateWithDuration:0.48 delay:0.06 + i * 0.06
            options:AnimCurveEaseOut | AnimAllowUserInteraction
            animations:^{ [ch setAlpha:1]; [ch setTransform:CGAffineTransformIdentity()]; }
            completion:nil];
    }
}
- (void)fadeSplash {
    [UIView animateWithDuration:0.35 delay:0 options:AnimCurveEaseInOut
        animations:^{
            [_splash setAlpha:0];
            [_splashMark setTransform:CGAffineTransformMakeScale(1.05, 1.05)];
        }
        completion:^(BOOL done) { [_splash removeFromSuperview]; }];
}

- (void)status:(NSString *)s { [_statusView setText:s]; }
- (void)saveDesired {
    NSUserDefaults *defs = [NSUserDefaults standardUserDefaults];
    [defs setBool:_desiredKnown forKey:@"desired_known"];
    [defs setBool:_desired forKey:@"desired"];
    [defs setBool:_pendingSync forKey:@"pending"];
    [defs synchronize];
}
- (void)renderStateAnimated:(BOOL)animated {
    if (!_toggle) return;
    BOOL on = _desiredKnown && _desired;
    [_toggle setChecked:on animated:animated];
    [_toggle setPending:_pendingSync];
    [_numberFlow setValue:on ? @"∞" : @"25" animated:animated];
    NSString *next = !_desiredKnown ? @"状态未知"
        : (_desired ? @"已开启 · 无上限" : @"已关闭 · 25");
    if (![next isEqualToString:[_heroState text]]) {
        [_heroState setText:next];
        if (animated) {
            [_heroState setTransform:CGAffineTransformMakeScale(0.94, 0.94)];
            [UIView animateWithDuration:0.44 delay:0 usingSpringWithDamping:0.58
                initialSpringVelocity:0.5 options:AnimAllowUserInteraction
                animations:^{ [_heroState setTransform:CGAffineTransformIdentity()]; }
                completion:nil];
        }
    }
    [_heroSub setText:!_desiredKnown ? @"连接车辆后自动读取当前状态"
        : (_pendingSync ? @"开关状态已记录，等待同步到车辆" : @"已与车辆回读状态一致")];
    [self setProgress:_pendingSync];
}
- (void)setProgress:(BOOL)active {
    if (!active) {
        [UIView animateWithDuration:0.24 delay:0
            options:AnimCurveEaseInOut | AnimBeginFromCurrentState
            animations:^{ [_progressLine setAlpha:0]; } completion:nil];
        return;
    }
    CGRect f = [_progressLine frame];
    CGFloat startX = (_contentW > 0 ? ([[self view] bounds].size.width - _contentW) / 2 : 0) + 50;
    f.origin.x = startX;
    [_progressLine setFrame:f];
    [_progressLine setAlpha:0.25];
    CGFloat travel = _contentW - 180;
    if (travel < 120) travel = 120;
    [UIView animateWithDuration:1.1 delay:0
        options:AnimCurveEaseInOut | AnimRepeat | AnimAllowUserInteraction
        animations:^{
            CGRect t = [_progressLine frame];
            t.origin.x = startX + travel;
            [_progressLine setFrame:t];
            [_progressLine setAlpha:1];
        } completion:nil];
}
- (void)setAction:(DFActionRow *)b enabled:(BOOL)enabled {
    [b setEnabled:enabled];
    [b setAlpha:enabled ? 1.0 : 0.28];
}
- (void)refresh {
    BOOL connected = _peripheral != nil;
    [self setAction:_scanButton enabled:!_scanning && !_busy && !connected];
    [self setAction:_pairButton enabled:connected && !_authenticated && !_busy && _hasIdentity];
    [_toggle setEnabled:YES]; // switch is always tappable, connected or not
    [self setAction:_disconnectButton enabled:connected && !_busy];
    [self renderStateAnimated:YES];
}
- (void)finishSync:(BOOL)success {
    _syncing = NO;
    _directAttempt = NO;
    _directFallbackUsed = NO;
    [self refresh];
}


// ---- Toggle / sync entry points (VehicleSession.syncDesired) ----
- (void)toggleTapped {
    BOOL checked = _desiredKnown && _desired;
    _desired = !checked;
    _desiredKnown = YES;
    _pendingSync = YES;
    [self saveDesired];
    [self renderStateAnimated:YES];
    [self syncDesired];
}
- (void)syncDesired {
    if (_syncing) {
        [self status:@"已记录开关状态，当前操作结束后继续同步"];
        return;
    }
    _syncing = YES;
    if ([_central state] != 5) {
        [self status:@"蓝牙未开启，请开启蓝牙后重试"];
        [self finishSync:NO];
        return;
    }
    if (_authenticated) {
        if (!_busy) {
            if (_desiredKnown) [self applyToggle:_desired];
            else [self readState];
        }
        return;
    }
    if (_hasIdentity) {
        if (!_busy) [self doPair];
        return;
    }
    if (_scanning) return;
    if ([self tryDirectConnect]) return;
    [self startScan];
}
// Fastest path: reconnect straight to the last identified vehicle,
// skipping the scan. Only UUID/name remembered; pairing still fresh.
- (BOOL)tryDirectConnect {
    if (_directFallbackUsed) return NO;
    NSUserDefaults *defs = [NSUserDefaults standardUserDefaults];
    NSString *vid = [defs objectForKey:@"vehicle_id"];
    NSString *vname = [defs objectForKey:@"vehicle_name"];
    if (!vid || !vname) return NO;
    NSUUID *uuid = [[[NSUUID alloc] initWithUUIDString:vid] autorelease];
    if (!uuid) return NO;
    NSArray *found = [_central retrievePeripheralsWithIdentifiers:
        [NSArray arrayWithObject:uuid]];
    if (!found || [found count] == 0) return NO;
    _directAttempt = YES;
    [self status:@"正在直连上次车辆…"];
    NSMutableDictionary *hit = [NSMutableDictionary dictionary];
    [hit setObject:[found objectAtIndex:0] forKey:@"peripheral"];
    [hit setObject:vname forKey:@"name"];
    [hit setObject:vid forKey:@"id"];
    [hit setObject:[NSNumber numberWithInt:0] forKey:@"rssi"];
    [self connectHit:hit];
    [self performSelector:@selector(directConnectTimeout) withObject:nil afterDelay:4.0];
    return YES;
}
- (void)directConnectTimeout {
    if (!_directAttempt || _hasIdentity || _authenticated) return;
    _directAttempt = NO;
    _directFallbackUsed = YES;
    _intentionalDisconnect = YES;
    [_disconnectReason release]; _disconnectReason = [@"直连超时" retain];
    if (_peripheral) [_central cancelPeripheralConnection:_peripheral];
    [_peripheral release]; _peripheral = nil;
    _hasIdentity = NO;
    if (_syncing && !_scanning) [self startScan];
}

// ---- Scan / connect: scan-to-connect, never wait out the window ----
- (void)scanTapped {
    if (_syncing || _scanning || _busy || _peripheral) return;
    [self startScan];
}
- (void)startScan {
    if ([_central state] != 5) {
        [self status:@"请开启蓝牙后重试"];
        if (_syncing) [self finishSync:NO];
        return;
    }
    if (_scanning) return;
    [_hits removeAllObjects];
    _scanFinishScheduled = NO;
    _scanning = YES;
    [self refresh];
    [self status:@"扫描中，请让车辆仪表保持通电…"];
    [_central scanForPeripheralsWithServices:nil options:nil];
    [NSObject cancelPreviousPerformRequestsWithTarget:self selector:@selector(finishScan) object:nil];
    [self performSelector:@selector(finishScan) withObject:nil afterDelay:8.0];
}
- (void)stopScan {
    _scanning = NO;
    _scanFinishScheduled = NO;
    [NSObject cancelPreviousPerformRequestsWithTarget:self selector:@selector(finishScan) object:nil];
    [_central stopScan];
}
static BOOL isMzmixName(NSString *name) {
    if (!name) return NO;
    const char *s = [name UTF8String];
    if (!s) return NO;
    while (*s == ' ' || *s == '\t') s++;
    size_t n = strlen(s);
    while (n > 0 && (s[n-1] == ' ' || s[n-1] == '\t')) n--;
    if (n >= 6 && memcmp(s, "NBNavi", 6) == 0) return NO;
    if (n != 14) return NO;
    if (memcmp(s, "0WDA", 4) != 0) return NO;
    for (int i = 4; i < 14; i++) {
        char c = s[i];
        if (!((c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9'))) return NO;
    }
    return YES;
}
- (void)centralManagerDidUpdateState:(CBCentralManager *)central {
    if ([central state] == 5) {
        if (_pendingSync && !_syncing && !_peripheral) [self syncDesired];
        return;
    }
    if (_scanning) {
        [self stopScan];
        [self status:@"蓝牙不可用，请开启蓝牙后重试"];
        if (_syncing) [self finishSync:NO];
        [self refresh];
    }
}
- (void)centralManager:(CBCentralManager *)central didDiscoverPeripheral:(CBPeripheral *)peripheral
     advertisementData:(NSDictionary *)adv RSSI:(NSNumber *)rssi {
    NSString *name = [adv objectForKey:CBAdvertisementDataLocalNameKey];
    if (!name) name = [peripheral name];
    if (!isMzmixName(name)) return;
    NSString *pid = [[peripheral identifier] UUIDString];
    for (NSUInteger i = 0; i < [_hits count]; i++) {
        NSMutableDictionary *hit = [_hits objectAtIndex:i];
        if ([[hit objectForKey:@"id"] isEqualToString:pid]) {
            if ([rssi intValue] > [[hit objectForKey:@"rssi"] intValue])
                [hit setObject:rssi forKey:@"rssi"];
            return;
        }
    }
    NSMutableDictionary *hit = [NSMutableDictionary dictionary];
    [hit setObject:peripheral forKey:@"peripheral"];
    [hit setObject:name forKey:@"name"];
    [hit setObject:rssi forKey:@"rssi"];
    [hit setObject:pid forKey:@"id"];
    [_hits addObject:hit];
    [self onVehicleSeen:pid];
}
- (void)onVehicleSeen:(NSString *)pid {
    if (!_scanning) return;
    if (_syncing) {
        NSString *remembered = [[NSUserDefaults standardUserDefaults] objectForKey:@"vehicle_id"];
        if (remembered && ![remembered isEqualToString:pid]) {
            BOOL contains = NO;
            for (NSUInteger i = 0; i < [_hits count]; i++)
                if ([[[_hits objectAtIndex:i] objectForKey:@"id"] isEqualToString:remembered])
                    contains = YES;
            if (!contains) {
                // another vehicle answered first; brief chance for remembered
                if (!_scanFinishScheduled) {
                    _scanFinishScheduled = YES;
                    [NSObject cancelPreviousPerformRequestsWithTarget:self selector:@selector(finishScan) object:nil];
                    [self performSelector:@selector(finishScan) withObject:nil afterDelay:0.6];
                }
                return;
            }
        }
        for (NSUInteger i = 0; i < [_hits count]; i++) {
            NSDictionary *hit = [_hits objectAtIndex:i];
            if ([[hit objectForKey:@"id"] isEqualToString:pid]) {
                [self stopScan];
                [self connectHit:hit];
                return;
            }
        }
        return;
    }
    // manual scan collects briefly so several vehicles can be picked
    if (!_scanFinishScheduled) {
        _scanFinishScheduled = YES;
        [NSObject cancelPreviousPerformRequestsWithTarget:self selector:@selector(finishScan) object:nil];
        [self performSelector:@selector(finishScan) withObject:nil afterDelay:1.2];
    }
}
- (void)finishScan {
    if (!_scanning) return;
    [self stopScan];
    [self refresh];
    if ([_hits count] == 0) {
        [self status:_pendingSync ? @"未发现 Mzmix2024，开关状态已保留，待同步"
                                  : @"未发现 Mzmix2024，请靠近车辆后重试"];
        if (_syncing) [self finishSync:NO];
        return;
    }
    for (NSUInteger i = 0; i < [_hits count]; i++) {
        for (NSUInteger j = i + 1; j < [_hits count]; j++) {
            int ri = [[[_hits objectAtIndex:i] objectForKey:@"rssi"] intValue];
            int rj = [[[_hits objectAtIndex:j] objectForKey:@"rssi"] intValue];
            if (rj > ri) {
                id tmp = [[_hits objectAtIndex:i] retain];
                [_hits removeObjectAtIndex:i];
                [_hits insertObject:[_hits objectAtIndex:j-1] atIndex:i];
                [_hits removeObjectAtIndex:j];
                [_hits insertObject:tmp atIndex:j];
                [tmp release];
            }
        }
    }
    if ([_hits count] == 1 || _syncing) { [self connectHit:[_hits objectAtIndex:0]]; return; }
    UIAlertController *sheet = [UIAlertController alertControllerWithTitle:@"选择 Mzmix2024"
        message:nil preferredStyle:0];
    for (NSUInteger i = 0; i < [_hits count]; i++) {
        NSDictionary *hit = [_hits objectAtIndex:i];
        NSString *label = [NSString stringWithFormat:@"MzMix 2024 %@  %d dBm",
            [hit objectForKey:@"name"], [[hit objectForKey:@"rssi"] intValue]];
        UIAlertAction *act = [UIAlertAction actionWithTitle:label style:0
            handler:^(UIAlertAction *a) { [self connectHit:hit]; }];
        [sheet addAction:act];
    }
    [sheet addAction:[UIAlertAction actionWithTitle:@"取消" style:1 handler:nil]];
    [self presentViewController:sheet animated:YES completion:nil];
}
- (void)connectHit:(NSDictionary *)hit {
    _hasIdentity = NO;
    [_deviceName release]; _deviceName = [[hit objectForKey:@"name"] retain];
    [_peripheralId release]; _peripheralId = [[hit objectForKey:@"id"] retain];
    [_peripheral release]; _peripheral = [[hit objectForKey:@"peripheral"] retain];
    [_deviceView setText:@"MzMix 2024"];
    [self status:@"正在连接…"];
    [self refresh];
    [_peripheral setDelegate:self];
    [_central connectPeripheral:_peripheral options:nil];
}
- (void)centralManager:(CBCentralManager *)central didConnectPeripheral:(CBPeripheral *)peripheral {
    if (peripheral != _peripheral) return;
    [NSObject cancelPreviousPerformRequestsWithTarget:self selector:@selector(directConnectTimeout) object:nil];
    _directAttempt = NO;
    [self status:@"蓝牙通道已连接，正在识别车辆…"];
    [_peripheral discoverServices:nil];
}
- (void)centralManager:(CBCentralManager *)central didFailToConnectPeripheral:(CBPeripheral *)peripheral
                 error:(NSError *)error {
    if (peripheral != _peripheral) return;
    if (_directAttempt && !_directFallbackUsed) { [self directConnectTimeout]; return; }
    [self handleDisconnected:@"蓝牙连接失败，请重试"];
}
- (void)centralManager:(CBCentralManager *)central didDisconnectPeripheral:(CBPeripheral *)peripheral
                 error:(NSError *)error {
    if (peripheral != _peripheral) return;
    NSString *reason = _intentionalDisconnect && _disconnectReason
        ? _disconnectReason : @"车辆蓝牙已断开";
    _intentionalDisconnect = NO;
    [self handleDisconnected:reason];
}
- (void)handleDisconnected:(NSString *)reason {
    [self clearPending];
    [NSObject cancelPreviousPerformRequestsWithTarget:self selector:@selector(directConnectTimeout) object:nil];
    _authenticated = NO;
    _busy = NO;
    _hasIdentity = NO;
    _authMode = AUTH_NONE;
    _directAttempt = NO;
    [_tx release]; _tx = nil;
    [_rx release]; _rx = nil;
    [_peripheral release]; _peripheral = nil;
    [_recvBuf setLength:0];
    [_deviceView setText:@"未连接车辆"];
    [self status:reason];
    if (_syncing) _syncing = NO;
    [self refresh];
}
- (void)disconnectWithReason:(NSString *)reason {
    _intentionalDisconnect = YES;
    [_disconnectReason release]; _disconnectReason = [reason retain];
    if (_peripheral) {
        [_central cancelPeripheralConnection:_peripheral];
        if ([_peripheral state] == 0) {
            _intentionalDisconnect = NO;
            [self handleDisconnected:reason];
        }
    } else {
        _intentionalDisconnect = NO;
        [self handleDisconnected:reason];
    }
}
- (void)disconnectTapped { [self disconnectWithReason:@"已断开车辆连接"]; }
- (void)fail:(NSString *)message { [self disconnectWithReason:message]; }

// ---- GATT discovery ----
- (void)peripheral:(CBPeripheral *)peripheral didDiscoverServices:(NSError *)error {
    if (peripheral != _peripheral) return;
    if (error) { [self fail:@"服务发现失败"]; return; }
    CBService *nordic = nil, *vehicle = nil;
    NSArray *services = [peripheral services];
    for (NSUInteger i = 0; i < [services count]; i++) {
        CBService *s = [services objectAtIndex:i];
        NSString *u = [[[s UUID] UUIDString] uppercaseString];
        if ([u isEqualToString:@"6E400001-B5A3-F393-E0A9-E50E24DCCA9E"]) nordic = s;
        else if ([u isEqualToString:@"6E400001-0000-0000-006E-696E65626F74"]) vehicle = s;
    }
    CBService *chosen = nordic ? nordic : vehicle;
    if (!chosen) {
        [self fail:@"该设备没有预期的车辆 GATT 服务，可能是选错 BLE 设备，未发送握手"];
        return;
    }
    [peripheral discoverCharacteristics:nil forService:chosen];
}
- (void)peripheral:(CBPeripheral *)peripheral didDiscoverCharacteristicsForService:(CBService *)service
             error:(NSError *)error {
    if (peripheral != _peripheral) return;
    if (error) { [self fail:@"特征发现失败"]; return; }
    NSString *su = [[[service UUID] UUIDString] uppercaseString];
    BOOL isNordic = [su isEqualToString:@"6E400001-B5A3-F393-E0A9-E50E24DCCA9E"];
    NSString *txUuid = isNordic ? @"6E400002-B5A3-F393-E0A9-E50E24DCCA9E"
                                : @"6E400002-0000-0000-006E-696E65626F74";
    NSString *rxUuid = isNordic ? @"6E400003-B5A3-F393-E0A9-E50E24DCCA9E"
                                : @"6E400003-0000-0000-006E-696E65626F74";
    NSArray *chars = [service characteristics];
    for (NSUInteger i = 0; i < [chars count]; i++) {
        CBCharacteristic *c = [chars objectAtIndex:i];
        NSString *u = [[[c UUID] UUIDString] uppercaseString];
        if ([u isEqualToString:txUuid]) { [_tx release]; _tx = [c retain]; }
        else if ([u isEqualToString:rxUuid]) { [_rx release]; _rx = [c retain]; }
    }
    if (!_tx || !_rx) {
        [self fail:@"车辆 GATT 服务存在，但没有预期的写入/通知特征"];
        return;
    }
    [peripheral setNotifyValue:YES forCharacteristic:_rx];
}
- (void)peripheral:(CBPeripheral *)peripheral didUpdateNotificationStateForCharacteristic:(CBCharacteristic *)c
             error:(NSError *)error {
    if (peripheral != _peripheral || c != _rx) return;
    if (error) { [self fail:@"启用车辆通知失败"]; return; }
    [self startHandshake];
}

// ---- Pending request machinery ----
- (void)clearPending {
    _pendingKind = PEND_NONE;
    _pendingInitial = NO;
    _ignoreMac = NO;
    if (_pendingTimer) { [_pendingTimer invalidate]; [_pendingTimer release]; _pendingTimer = nil; }
}
- (BOOL)beginPending:(int)kind initial:(BOOL)initial timeout:(double)seconds {
    if (_pendingKind != PEND_NONE) return NO;
    _pendingKind = kind;
    _pendingInitial = initial;
    _ignoreMac = NO;
    [_pendingTimer release];
    _pendingTimer = [[NSTimer scheduledTimerWithTimeInterval:seconds target:self
        selector:@selector(pendingTimedOut:) userInfo:nil repeats:NO] retain];
    return YES;
}
- (void)pendingTimedOut:(NSTimer *)timer {
    int kind = _pendingKind;
    if (kind == PEND_NONE) return;
    [self clearPending];
    if (kind == PEND_DISPLAY) {
        _busy = NO;
        [self status:_pendingSync ? @"车辆响应超时，开关状态已保留，待同步" : @"车辆响应超时，请稍后重试"];
        if (_syncing) _syncing = NO;
        [self refresh];
    } else {
        [self fail:@"车辆响应超时，已断开连接"];
    }
}
- (int)nextCounter {
    int v = _counter++;
    return v > 0xFFFF ? -1 : v;
}
- (BOOL)writeWire:(NSData *)wire {
    if (!_peripheral || !_tx || !wire) return NO;
    NSInteger type = ([_tx properties] & 4) ? 1 : 0;
    if (type == 1) {
        NSUInteger maxLen = [_peripheral maximumWriteValueLengthForType:type];
        if (maxLen > 0 && [wire length] > maxLen) {
            NSUInteger off = 0;
            while (off < [wire length]) {
                NSUInteger n = [wire length] - off < maxLen ? [wire length] - off : maxLen;
                [_peripheral writeValue:[wire subdataWithRange:NSMakeRange(off, n)]
                      forCharacteristic:_tx type:type];
                off += n;
            }
            return YES;
        }
    }
    [_peripheral writeValue:wire forCharacteristic:_tx type:type];
    return YES;
}
- (BOOL)sendInitial:(const uint8_t *)plain length:(NSUInteger)n {
    return [self writeWire:enc2EncryptInitial(&_enc, plain, n)];
}
- (BOOL)sendEncryptedNoWait:(NSData *)plain {
    int ctr = [self nextCounter];
    if (ctr < 0) return NO;
    return [self writeWire:enc2EncryptFrame(&_enc, ctr, [plain bytes], [plain length])];
}
- (BOOL)sendEncryptedRequest:(NSData *)plain {
    int ctr = [self nextCounter];
    if (ctr < 0) return NO;
    return [self writeWire:enc2EncryptFrame(&_enc, ctr, [plain bytes], [plain length])];
}
static NSData *concatData(NSData *a, NSData *b) {
    NSMutableData *d = [NSMutableData dataWithData:a];
    [d appendData:b];
    return d;
}
static NSData *hexData(const uint8_t *b, NSUInteger n) {
    return [NSData dataWithBytes:b length:n];
}

// ---- Handshake: precomm -> identity -> (auto pair when syncing) ----
- (void)startHandshake {
    if (!_deviceName || [_deviceName length] == 0) {
        [self fail:@"蓝牙广播名称不可用，无法派生 Encryption2 初始密钥"];
        return;
    }
    enc2Init(&_enc, [_deviceName UTF8String]);
    _counter = 2;
    _highestReceived = -1;
    [_recvBuf setLength:0];
    [self status:@"蓝牙通道已连接，正在识别车辆…"];
    if (![self beginPending:PEND_PRECOMM initial:YES timeout:6.0]) {
        [self fail:@"上一条 BLE 请求尚未完成"];
        return;
    }
    static const uint8_t precomm[] = {0x5A,0xA5,0x00,0x3E,0x04,0x5B,0x00};
    if (![self sendInitial:precomm length:7]) {
        [self clearPending];
        [self fail:@"发送车辆识别请求失败"];
    }
}
- (void)onIdentityFrame:(const uint8_t *)f length:(NSUInteger)n {
    [_authParam release]; _authParam = [[NSData dataWithBytes:f+7 length:16] retain];
    [_serialBytes release]; _serialBytes = [[NSData dataWithBytes:f+23 length:14] retain];
    char buf[15]; int bi = 0;
    for (int i = 0; i < 14; i++) {
        char c = (char)f[23+i];
        if (c == '\0') continue;
        if (c >= 'a' && c <= 'z') c -= 32;
        buf[bi++] = c;
    }
    buf[bi] = '\0';
    char *s = buf; while (*s == ' ') s++;
    size_t sn = strlen(s); while (sn > 0 && s[sn-1] == ' ') s[--sn] = '\0';
    BOOL valid = sn == 14;
    for (size_t i = 0; valid && i < sn; i++) {
        char c = s[i];
        if (!((c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9'))) valid = NO;
    }
    if (!valid) { [self fail:@"车辆未返回有效的 14 字节序列号"]; return; }
    [_serial release]; _serial = [[NSString stringWithUTF8String:s] retain];
    if (![_serial hasPrefix:@"0WDA"]) {
        [self disconnectWithReason:@"该车辆不是 Mzmix2024，已拒绝连接"];
        return;
    }
    _hasIdentity = YES;
    // remember vehicle for direct connect (UUID/name only, never the key)
    NSUserDefaults *defs = [NSUserDefaults standardUserDefaults];
    if (_peripheralId) [defs setObject:_peripheralId forKey:@"vehicle_id"];
    if (_deviceName) [defs setObject:_deviceName forKey:@"vehicle_name"];
    [defs synchronize];
    [_deviceView setText:[NSString stringWithFormat:@"MzMix 2024 · SN ****%@",
        [_serial substringFromIndex:[_serial length] - 4]]];
    [self refresh];
    if (_syncing) {
        [self doPair];
    } else {
        [self status:@"请点击“配对认证”完成连接"];
    }
}
- (void)authenticate {
    if (![self beginPending:PEND_AUTH initial:NO timeout:6.0]) {
        _busy = NO;
        [self status:@"上一条 BLE 请求尚未完成"];
        if (_syncing) _syncing = NO;
        [self refresh];
        return;
    }
    _ignoreMac = YES;
    static const uint8_t head[] = {0x5A,0xA5,0x0E,0x3E,0x04,0x5D,0x00};
    NSData *frame = concatData(hexData(head, 7), _serialBytes);
    if (![self sendEncryptedRequest:frame]) {
        [self clearPending];
        _busy = NO;
        [self status:@"发送认证请求失败"];
        if (_syncing) _syncing = NO;
        [self refresh];
    }
}
- (void)onAuthenticated {
    _authenticated = YES;
    _busy = NO;
    _authMode = AUTH_NONE;
    [self status:@"认证成功，已就绪"];
    [self refresh];
    // skip the pre-read when a target is pending: write + readback confirms
    if (_pendingSync && _desiredKnown) [self applyToggle:_desired];
    else [self readState];
}

// ---- Pairing: no consent dialog, 100ms auth-frame interval ----
- (void)pairTapped {
    if (!_hasIdentity || _busy || _authenticated) return;
    [self doPair];
}
- (void)doPair {
    if (!_hasIdentity || _busy) return;
    _busy = YES;
    _authMode = AUTH_PAIR;
    [self refresh];
    [self status:@"正在配对，请按车辆按键确认…"];
    uint8_t secret[32];
    arc4random_buf(secret, 32);
    [_pairSecret release];
    _pairSecret = [[NSData dataWithBytes:secret length:32] retain];
    enc2Establish(&_enc, secret, [_authParam bytes]);
    _counter = 2;
    _highestReceived = -1;
    _pairAuthSent = 0;
    [self sendPairAuthStep];
}
- (void)sendPairAuthStep {
    if (_authMode != AUTH_PAIR || !_peripheral) return;
    if (_pairAuthSent >= 3) {
        [self sendPairingRequest];
        return;
    }
    static const uint8_t head[] = {0x5A,0xA5,0x0E,0x3E,0x04,0x5D,0x00};
    NSData *frame = concatData(hexData(head, 7), _serialBytes);
    if (![self sendEncryptedNoWait:frame]) {
        _busy = NO; _authMode = AUTH_NONE;
        [self status:@"配对失败：发送认证帧失败"];
        if (_syncing) _syncing = NO;
        [self refresh];
        return;
    }
    _pairAuthSent++;
    [self performSelector:@selector(sendPairAuthStep) withObject:nil afterDelay:0.10];
}
- (void)sendPairingRequest {
    enc2EstablishPairing(&_enc, [_authParam bytes]);
    [_recvBuf setLength:0];
    _highestReceived = -1;
    if (![self beginPending:PEND_PAIR initial:NO timeout:60.0]) {
        _busy = NO; _authMode = AUTH_NONE;
        [self status:@"配对失败：上一条 BLE 请求尚未完成"];
        if (_syncing) _syncing = NO;
        [self refresh];
        return;
    }
    _ignoreMac = YES;
    static const uint8_t head[] = {0x5A,0xA5,0x20,0x3E,0x04,0x5C,0x00};
    NSData *frame = concatData(hexData(head, 7), _pairSecret);
    if (![self sendEncryptedRequest:frame]) {
        [self clearPending];
        _busy = NO; _authMode = AUTH_NONE;
        [self status:@"配对失败：发送配对请求失败"];
        if (_syncing) _syncing = NO;
        [self refresh];
        return;
    }
    [self status:@"配对请求已发送，请在车辆按键上确认…"];
}
- (void)onPairReply:(const uint8_t *)f length:(NSUInteger)n {
    if (f[6] != 1) {
        _busy = NO; _authMode = AUTH_NONE;
        [self status:@"配对失败：车辆拒绝临时配对"];
        if (_syncing) _syncing = NO;
        [self refresh];
        return;
    }
    enc2Establish(&_enc, [_pairSecret bytes], [_authParam bytes]);
    [_recvBuf setLength:0];
    [self authenticate];
}

// ---- Display cap read / set + readback ----
- (void)readState {
    if (!_authenticated || _busy) return;
    _busy = YES; [self refresh];
    [self status:@"正在读取修复状态…"];
    [self exchangeDisplayCap:NO target:NO];
}
- (void)applyToggle:(BOOL)target {
    if (!_authenticated) return;
    if (_busy) return; // completion re-checks the newest desired
    _busy = YES; [self refresh];
    [self status:target ? @"正在开启并回读确认…" : @"正在关闭并回读确认…"];
    [self exchangeDisplayCap:YES target:target];
}
- (void)exchangeDisplayCap:(BOOL)isSet target:(BOOL)target {
    _displayIsSet = isSet;
    _displayTarget = target;
    _displayStage = 0;
    if (![self beginPending:PEND_DISPLAY initial:NO timeout:2.0]) {
        _busy = NO;
        [self status:@"请等待当前操作完成"];
        if (_syncing) _syncing = NO;
        [self refresh];
        return;
    }
    NSData *req = isSet ? displayCapSetRequest(target) : displayCapReadRequest();
    if (![self sendEncryptedRequest:req]) {
        [self clearPending];
        _busy = NO;
        [self status:@"未确认写入结果，请重新读取"];
        if (_syncing) _syncing = NO;
        [self refresh];
    }
}
- (void)onDisplayReply:(const uint8_t *)f length:(NSUInteger)n {
    BOOL actual = f[8] == 1;
    if (_displayIsSet && _displayStage == 0) {
        if (actual != _displayTarget) {
            _busy = NO;
            [self status:@"仪表显示修复写入未确认"];
            if (_syncing) _syncing = NO;
            [self refresh];
            return;
        }
        _displayStage = 1;
        if (![self beginPending:PEND_DISPLAY initial:NO timeout:2.0]) {
            _busy = NO;
            [self status:@"未确认写入结果，请重新读取"];
            if (_syncing) _syncing = NO;
            [self refresh];
            return;
        }
        if (![self sendEncryptedRequest:displayCapReadRequest()]) {
            [self clearPending];
            _busy = NO;
            [self status:@"未确认写入结果，请重新读取"];
            if (_syncing) _syncing = NO;
            [self refresh];
        }
        return;
    }
    if (_displayIsSet && actual != _displayTarget) {
        _busy = NO;
        [self status:@"仪表显示修复读取与写入不一致"];
        if (_syncing) _syncing = NO;
        [self refresh];
        return;
    }
    _busy = NO;
    if (_pendingSync && _desired != actual) {
        // switch flipped again mid-write: sync the newest desired
        [self saveDesired];
        [self refresh];
        [self applyToggle:_desired];
        return;
    }
    _desiredKnown = YES;
    _desired = actual;
    _pendingSync = NO;
    [self saveDesired];
    if (_displayIsSet) {
        [self status:actual ? @"修复已开启 · 无显示上限（已回读确认）"
                            : @"修复已关闭 · 最高 25 km/h（已回读确认）"];
    } else {
        [self status:actual ? @"修复已开启 · 无显示上限"
                            : @"修复已关闭 · 最高 25 km/h"];
    }
    if (_syncing) _syncing = NO;
    [self refresh];
}

// ---- Notification framing + dispatch ----
- (void)peripheral:(CBPeripheral *)peripheral didUpdateValueForCharacteristic:(CBCharacteristic *)c
             error:(NSError *)error {
    if (peripheral != _peripheral || c != _rx) return;
    if (error) return;
    NSData *value = [c value];
    if (!value) return;
    [_recvBuf appendData:value];
    while (YES) {
        const uint8_t *all = [_recvBuf bytes];
        NSUInteger len = [_recvBuf length];
        NSUInteger offset = 0;
        BOOL progressed = NO;
        while (len - offset >= 3) {
            if (all[offset] != 0x5A || all[offset+1] != 0xA5) { offset++; continue; }
            NSUInteger wireLen = (NSUInteger)all[offset+2] + 13;
            if (len - offset < wireLen) break;
            NSData *wire = [NSData dataWithBytes:all+offset length:wireLen];
            offset += wireLen;
            progressed = YES;
            NSData *rest = [NSData dataWithBytes:all+offset length:len-offset];
            [_recvBuf setLength:0];
            [_recvBuf appendData:rest];
            [self dispatchWire:wire];
            break;
        }
        if (!progressed) {
            if (offset > 0 && offset <= len) {
                NSData *rest = [NSData dataWithBytes:all+offset length:len-offset];
                [_recvBuf setLength:0];
                [_recvBuf appendData:rest];
            }
            break;
        }
    }
}
- (void)dispatchWire:(NSData *)wire {
    int kind = _pendingKind;
    if (kind == PEND_NONE) return;
    const uint8_t *w = [wire bytes];
    NSUInteger wn = [wire length];
    NSData *plainData = nil;
    if (_pendingInitial) {
        plainData = enc2DecryptInitial(&_enc, w, wn);
        if (!plainData) { [self fail:@"处理车辆通知失败"]; return; }
    } else {
        int counter = 0; BOOL valid = NO;
        plainData = enc2DecryptFrame(&_enc, w, wn, &counter, &valid);
        if (!plainData) { [self fail:@"处理车辆通知失败"]; return; }
        if (!valid) {
            if (_ignoreMac) return;
            [self fail:@"车辆响应 MAC 校验失败"];
            return;
        }
        if (counter <= _highestReceived) return;
        _highestReceived = counter;
        if (counter + 1 > _counter) _counter = counter + 1;
    }
    const uint8_t *f = [plainData bytes];
    NSUInteger n = [plainData length];
    if (n < 7 || n != (NSUInteger)f[2] + 7) {
        [self fail:@"车辆响应长度字段不一致"];
        return;
    }
    BOOL matched = NO;
    if (kind == PEND_PRECOMM) matched = n >= 37 && f[3] == 0x04 && f[5] == 0x5B;
    else if (kind == PEND_PAIR) matched = n >= 7 && f[3] == 0x04 && f[5] == 0x5C && f[6] != 0;
    else if (kind == PEND_AUTH) matched = n >= 7 && f[3] == 0x04 && f[5] == 0x5D;
    else if (kind == PEND_DISPLAY) matched = displayCapIsReply(f, n);
    if (!matched) {
        if (kind == PEND_PAIR && n >= 7 && f[3] == 0x04 && f[5] == 0x5C && f[6] == 0) {
            [self status:@"请在车辆按键上确认配对，最多等待 60 秒…"];
        }
        return;
    }
    [self clearPending];
    if (kind == PEND_PRECOMM) {
        [self onIdentityFrame:f length:n];
    } else if (kind == PEND_PAIR) {
        [self onPairReply:f length:n];
    } else if (kind == PEND_AUTH) {
        if (f[6] != 1) {
            _busy = NO;
            _authMode = AUTH_NONE;
            [self status:@"配对失败：车辆拒绝认证"];
            if (_syncing) _syncing = NO;
            [self refresh];
            return;
        }
        if (_authMode == AUTH_PAIR) {
            [self status:@"配对及认证成功"];
        }
        [self onAuthenticated];
    } else if (kind == PEND_DISPLAY) {
        [self onDisplayReply:f length:n];
    }
}
@end

@interface DFAppDelegate : NSObject {
    UIWindow *_window;
}
@end
@implementation DFAppDelegate
- (BOOL)application:(UIApplication *)app didFinishLaunchingWithOptions:(NSDictionary *)opts {
    _window = [[UIWindow alloc] initWithFrame:[[UIScreen mainScreen] bounds]];
    DFViewController *vc = [[DFViewController alloc] init];
    [_window setRootViewController:vc];
    [_window makeKeyAndVisible];
    return YES;
}
@end

int main(int argc, char **argv) {
    NSAutoreleasePool *pool = [[NSAutoreleasePool alloc] init];
    int rc = UIApplicationMain(argc, argv, nil, @"DFAppDelegate");
    [pool drain];
    return rc;
}
