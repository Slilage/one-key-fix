// Mzmix显示修复 iOS v1.0.0
// Ported from Android Mzmix-DisplayFix (one-key-fix):
//   DisplayCapProtocol.java, NinebotEncryption2.java, VehicleBleClient.java,
//   EncryptedNotificationBuffer.java, MainActivity.java, PairingKeyStore.java
// Only Mzmix2024 (advertised name ^0WDA[A-Z0-9]{10}$, NBNavi excluded).
// No firmware flashing, no lighting, no other models.
// Built without an Apple SDK: minimal declarations below, linked against
// hand-written .tbd stubs. Manual retain/release.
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
static inline CGRect CGRectMake(CGFloat x, CGFloat y, CGFloat w, CGFloat h) {
    CGRect r; r.origin.x = x; r.origin.y = y; r.size.width = w; r.size.height = h; return r;
}
static inline CGSize CGSizeMake(CGFloat w, CGFloat h) { CGSize s; s.width = w; s.height = h; return s; }
static inline NSRange NSMakeRange(NSUInteger l, NSUInteger n) { NSRange r; r.location = l; r.length = n; return r; }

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
- (BOOL)boolValue;
- (int)intValue;
@end
@interface NSArray : NSObject
- (NSUInteger)count;
- (id)objectAtIndex:(NSUInteger)i;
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
- (BOOL)synchronize;
@end
@interface NSUUID : NSObject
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

// ---- UIKit (minimal) ----
@class UIColor, UIFont, UIView, UILabel, UIButton, UISwitch, CALayer;
@interface CALayer : NSObject
- (void)setCornerRadius:(CGFloat)r;
- (void)setMasksToBounds:(BOOL)b;
@end
@interface UIResponder : NSObject
@end
@interface UIView : UIResponder
- (id)initWithFrame:(CGRect)f;
- (void)addSubview:(UIView *)v;
- (void)setBackgroundColor:(UIColor *)c;
- (void)setFrame:(CGRect)f;
- (CGRect)frame;
- (CGRect)bounds;
- (CALayer *)layer;
- (void)setAutoresizingMask:(NSUInteger)m;
- (void)setAlpha:(CGFloat)a;
- (void)setUserInteractionEnabled:(BOOL)b;
@end
@interface UIScrollView : UIView
- (void)setContentSize:(CGSize)s;
- (void)setShowsVerticalScrollIndicator:(BOOL)b;
@end
@interface UILabel : UIView
- (void)setText:(NSString *)t;
- (void)setFont:(UIFont *)f;
- (void)setTextColor:(UIColor *)c;
- (void)setNumberOfLines:(NSInteger)n;
- (void)setTextAlignment:(NSInteger)a;
@end
@interface UIButton : UIView
+ (id)buttonWithType:(NSInteger)t;
- (void)setTitle:(NSString *)t forState:(NSUInteger)s;
- (void)setTitleColor:(UIColor *)c forState:(NSUInteger)s;
- (UILabel *)titleLabel;
- (void)addTarget:(id)t action:(SEL)a forControlEvents:(NSUInteger)e;
- (void)setEnabled:(BOOL)b;
- (void)setContentHorizontalAlignment:(NSInteger)a;
@end
@interface UISwitch : UIView
- (void)setOn:(BOOL)on animated:(BOOL)a;
- (BOOL)isOn;
- (void)addTarget:(id)t action:(SEL)a forControlEvents:(NSUInteger)e;
- (void)setOnTintColor:(UIColor *)c;
- (void)setEnabled:(BOOL)b;
@end
@interface UIColor : NSObject
+ (id)colorWithRed:(CGFloat)r green:(CGFloat)g blue:(CGFloat)b alpha:(CGFloat)a;
+ (id)whiteColor;
+ (id)clearColor;
@end
@interface UIFont : NSObject
+ (id)fontWithName:(NSString *)n size:(CGFloat)s;
+ (id)systemFontOfSize:(CGFloat)s;
+ (id)boldSystemFontOfSize:(CGFloat)s;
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
enum { AUTH_NONE = 0, AUTH_LOGIN, AUTH_PAIR };

static UIColor *rgb(int r, int g, int b) {
    return [UIColor colorWithRed:r/255.0 green:g/255.0 blue:b/255.0 alpha:1.0];
}
static UIColor *rgba(int r, int g, int b, double a) {
    return [UIColor colorWithRed:r/255.0 green:g/255.0 blue:b/255.0 alpha:a];
}
static UIFont *fontNamed(NSString *name, CGFloat size, BOOL bold) {
    UIFont *f = [UIFont fontWithName:name size:size];
    if (f) return f;
    return bold ? [UIFont boldSystemFontOfSize:size] : [UIFont systemFontOfSize:size];
}
static UIFont *fontReg(CGFloat s) { return fontNamed(@"MiSans", s, NO); }
static UIFont *fontMed(CGFloat s) { return fontNamed(@"MiSans-Medium", s, NO); }
static UIFont *fontBold(CGFloat s) { return fontNamed(@"MiSans-Bold", s, YES); }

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
    NSMutableArray *_hits; // NSDictionary: peripheral, name, rssi
    // identity
    BOOL _hasIdentity;
    BOOL _savedKey;
    NSData *_authParam;
    NSData *_serialBytes;
    NSString *_serial;
    int _authMode;
    NSData *_pairSecret;
    int _pairAuthSent;
    // display exchange
    BOOL _displayIsSet;
    BOOL _displayTarget;
    int _displayStage; // 0 first request, 1 readback after set
    BOOL _hasState;
    BOOL _lastState;
    BOOL _intentionalDisconnect;
    NSString *_disconnectReason;
    // UI
    UILabel *_statusView;
    UILabel *_deviceView;
    UILabel *_heroState;
    UILabel *_stateCapsule;
    UISwitch *_toggle;
    UIButton *_scanButton;
    UIButton *_pairButton;
    UIButton *_disconnectButton;
    BOOL _suppressToggle;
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
- (UIView *)card:(CGRect)f color:(UIColor *)c radius:(CGFloat)r {
    UIView *v = [[[UIView alloc] initWithFrame:f] autorelease];
    [v setBackgroundColor:c];
    [[v layer] setCornerRadius:r];
    [[v layer] setMasksToBounds:YES];
    [v setAutoresizingMask:2]; // flexible width
    return v;
}
- (UIButton *)rowButton:(NSString *)title y:(CGFloat)y width:(CGFloat)w color:(UIColor *)color action:(SEL)action {
    UIButton *b = [UIButton buttonWithType:0];
    [b setFrame:CGRectMake(18, y, w - 36, 62)];
    [b setTitle:title forState:0];
    [b setTitleColor:color forState:0];
    [[b titleLabel] setFont:fontMed(17)];
    [b setContentHorizontalAlignment:1]; // left
    [b addTarget:self action:action forControlEvents:64];
    [b setAutoresizingMask:2];
    return b;
}

- (void)viewDidLoad {
    [super viewDidLoad];
    _recvBuf = [[NSMutableData alloc] init];
    _hits = [[NSMutableArray alloc] init];
    _counter = 2;
    _highestReceived = -1;
    _central = [[CBCentralManager alloc] initWithDelegate:self queue:nil];

    UIView *root = [self view];
    [root setBackgroundColor:rgb(247,247,250)];
    CGRect bounds = [root bounds];
    CGFloat W = bounds.size.width;
    CGFloat H = bounds.size.height;
    UIScrollView *scroll = [[[UIScrollView alloc] initWithFrame:bounds] autorelease];
    [scroll setAutoresizingMask:2 | 16];
    [scroll setShowsVerticalScrollIndicator:NO];
    [root addSubview:scroll];
    UIView *content = [[[UIView alloc] initWithFrame:CGRectMake(0,0,W,980)] autorelease];
    [content setAutoresizingMask:2];
    [scroll addSubview:content];
    [scroll setContentSize:CGSizeMake(W, 980)];
    CGFloat cw = W - 44; // card width
    CGFloat y = 64;

    UILabel *capsule = [self label:@"  MZMIX 2024 ONLY  " size:14 color:rgb(10,132,255) bold:YES];
    [capsule setFrame:CGRectMake(22, y, 190, 28)];
    [capsule setBackgroundColor:rgba(10,132,255,0.11)];
    [[capsule layer] setCornerRadius:14];
    [[capsule layer] setMasksToBounds:YES];
    [capsule setTextAlignment:1];
    [content addSubview:capsule];
    y += 42;
    UILabel *title = [self label:@"显示修复" size:38 color:rgb(20,20,24) bold:YES];
    [title setFrame:CGRectMake(22, y, cw, 48)];
    [content addSubview:title];
    y += 54;
    UILabel *sub = [self label:@"修复仪表 25 显示漏洞\n开启后取消 25 km/h 显示上限，车辆重启后关闭"
                          size:15 color:rgb(110,110,118) bold:NO];
    [sub setFrame:CGRectMake(22, y, cw, 48)];
    [content addSubview:sub];
    y += 72;

    // Hero card with integrated toggle
    UIView *hero = [self card:CGRectMake(22, y, cw, 218) color:rgb(13,92,86) radius:36];
    [content addSubview:hero];
    UILabel *badge = [self label:@"25" size:16 color:[UIColor whiteColor] bold:YES];
    [badge setFrame:CGRectMake(24, 24, 52, 52)];
    [badge setBackgroundColor:rgba(255,255,255,0.22)];
    [[badge layer] setCornerRadius:26];
    [[badge layer] setMasksToBounds:YES];
    [badge setTextAlignment:1];
    [hero addSubview:badge];
    UILabel *heroLabel = [self label:@"一键 25 km/h" size:14 color:rgba(255,255,255,0.82) bold:YES];
    [heroLabel setFrame:CGRectMake(90, 40, cw - 114, 22)];
    [hero addSubview:heroLabel];
    _heroState = [[self label:@"状态未知" size:27 color:[UIColor whiteColor] bold:YES] retain];
    [_heroState setFrame:CGRectMake(24, 88, cw - 48, 36)];
    [hero addSubview:_heroState];
    UILabel *heroSub = [self label:@"连接车辆后自动读取当前状态" size:15 color:rgba(255,255,255,0.75) bold:NO];
    [heroSub setFrame:CGRectMake(24, 128, cw - 48, 22)];
    [hero addSubview:heroSub];
    _stateCapsule = [[self label:@"  待读取  " size:14 color:[UIColor whiteColor] bold:YES] retain];
    [_stateCapsule setFrame:CGRectMake(24, 168, 104, 30)];
    [_stateCapsule setBackgroundColor:rgba(255,255,255,0.18)];
    [[_stateCapsule layer] setCornerRadius:15];
    [[_stateCapsule layer] setMasksToBounds:YES];
    [_stateCapsule setTextAlignment:1];
    [hero addSubview:_stateCapsule];
    _toggle = [[UISwitch alloc] initWithFrame:CGRectMake(cw - 24 - 51, 164, 51, 31)];
    [_toggle setOnTintColor:rgb(52,199,123)];
    [_toggle setAutoresizingMask:1]; // flexible left margin
    [_toggle addTarget:self action:@selector(toggleChanged:) forControlEvents:4096];
    [hero addSubview:_toggle];
    y += 218 + 16;

    // Device card
    UIView *dev = [self card:CGRectMake(22, y, cw, 132) color:[UIColor whiteColor] radius:36];
    [content addSubview:dev];
    UILabel *devBadge = [self label:@"车" size:20 color:[UIColor whiteColor] bold:YES];
    [devBadge setFrame:CGRectMake(22, 20, 44, 44)];
    [devBadge setBackgroundColor:rgb(14,159,138)];
    [[devBadge layer] setCornerRadius:22];
    [[devBadge layer] setMasksToBounds:YES];
    [devBadge setTextAlignment:1];
    [dev addSubview:devBadge];
    UILabel *devLabel = [self label:@"车辆" size:14 color:rgb(140,140,150) bold:YES];
    [devLabel setFrame:CGRectMake(78, 32, 120, 20)];
    [dev addSubview:devLabel];
    _deviceView = [[self label:@"未连接车辆" size:20 color:rgb(28,28,30) bold:YES] retain];
    [_deviceView setFrame:CGRectMake(22, 72, cw - 44, 26)];
    [dev addSubview:_deviceView];
    _statusView = [[self label:@"请扫描并连接 Mzmix2024" size:15 color:rgb(110,110,118) bold:NO] retain];
    [_statusView setFrame:CGRectMake(22, 100, cw - 44, 24)];
    [dev addSubview:_statusView];
    y += 132 + 16;

    // Actions card
    UIView *actions = [self card:CGRectMake(22, y, cw, 202) color:[UIColor whiteColor] radius:36];
    [content addSubview:actions];
    _scanButton = [[self rowButton:@"扫描 Mzmix2024" y:8 width:cw color:rgb(28,28,30)
                            action:@selector(scanTapped:)] retain];
    [actions addSubview:_scanButton];
    UIView *d1 = [[[UIView alloc] initWithFrame:CGRectMake(22, 70, cw - 44, 1)] autorelease];
    [d1 setBackgroundColor:rgb(232,232,237)]; [d1 setAutoresizingMask:2];
    [actions addSubview:d1];
    _pairButton = [[self rowButton:@"配对认证" y:71 width:cw color:rgb(28,28,30)
                            action:@selector(pairTapped:)] retain];
    [actions addSubview:_pairButton];
    UIView *d2 = [[[UIView alloc] initWithFrame:CGRectMake(22, 133, cw - 44, 1)] autorelease];
    [d2 setBackgroundColor:rgb(232,232,237)]; [d2 setAutoresizingMask:2];
    [actions addSubview:d2];
    _disconnectButton = [[self rowButton:@"断开连接" y:134 width:cw color:rgb(255,59,48)
                                  action:@selector(disconnectTapped:)] retain];
    [actions addSubview:_disconnectButton];
    y += 202 + 22;

    UILabel *note = [self label:@"配对密钥只保存在本机 首次需在此 App 内配对一次（按车辆按键确认）；配对会更新车辆连接密钥，另一 App 若无法认证，在那边重新配对即可"
                           size:14 color:rgb(168,168,176) bold:NO];
    [note setFrame:CGRectMake(38, y, cw - 32, 84)];
    [note setTextAlignment:1];
    [content addSubview:note];
    (void)H;

    NSUserDefaults *defs = [NSUserDefaults standardUserDefaults];
    if ([defs boolForKey:@"known"]) {
        _hasState = YES;
        _lastState = [defs boolForKey:@"enabled"];
    }
    [self renderState];
    [self refresh];
}

- (void)status:(NSString *)s { [_statusView setText:s]; }

- (void)renderState {
    if (!_toggle) return;
    _suppressToggle = YES;
    [_toggle setOn:(_hasState && _lastState) animated:YES];
    _suppressToggle = NO;
    [_heroState setText:!_hasState ? @"状态未知"
        : (_lastState ? @"已开启 · 无上限" : @"已关闭 · 25 km/h")];
    [_stateCapsule setText:!_hasState ? @"  待读取  "
        : (_lastState ? @"  ● 已开启  " : @"  ○ 已关闭  ")];
}
- (void)refresh {
    BOOL connected = _hasIdentity || _authenticated || _peripheral != nil;
    BOOL canScan = !_scanning && !_busy && !connected;
    [_scanButton setEnabled:canScan];
    [_scanButton setAlpha:canScan ? 1.0 : 0.35];
    BOOL canPair = _hasIdentity && !_authenticated && !_busy;
    [_pairButton setEnabled:canPair];
    [_pairButton setAlpha:canPair ? 1.0 : 0.35];
    [_toggle setEnabled:_authenticated && !_busy];
    BOOL canDisc = connected && !_busy;
    [_disconnectButton setEnabled:canDisc];
    [_disconnectButton setAlpha:canDisc ? 1.0 : 0.35];
    [self renderState];
}
- (void)saveState:(BOOL)enabled {
    NSUserDefaults *defs = [NSUserDefaults standardUserDefaults];
    [defs setBool:enabled forKey:@"enabled"];
    [defs setBool:YES forKey:@"known"];
    [defs synchronize];
}

// ---- Scan / connect (MainActivity.java) ----
- (void)scanTapped:(id)sender { [self startScan]; }
- (void)startScan {
    if ([_central state] != 5) { // PoweredOn
        [self status:@"请开启蓝牙后重试"];
        return;
    }
    if (_scanning) return;
    [_hits removeAllObjects];
    _scanning = YES;
    [self refresh];
    [self status:@"扫描中，请让车辆仪表保持通电…"];
    [_central scanForPeripheralsWithServices:nil options:nil];
    [self performSelector:@selector(finishScan) withObject:nil afterDelay:8.0];
}
static BOOL isMzmixName(NSString *name) {
    if (!name) return NO;
    const char *s = [name UTF8String];
    if (!s) return NO;
    // trim spaces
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
    if ([central state] != 5 && _scanning) {
        _scanning = NO;
        [NSObject cancelPreviousPerformRequestsWithTarget:self selector:@selector(finishScan) object:nil];
        [self status:@"蓝牙不可用，请开启蓝牙后重试"];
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
}
- (void)finishScan {
    if (!_scanning) return;
    _scanning = NO;
    [_central stopScan];
    [self refresh];
    if ([_hits count] == 0) {
        [self status:@"未发现 Mzmix2024，请靠近车辆后重试"];
        return;
    }
    // sort by RSSI descending (selection sort)
    for (NSUInteger i = 0; i < [_hits count]; i++) {
        for (NSUInteger j = i + 1; j < [_hits count]; j++) {
            int ri = [[[_hits objectAtIndex:i] objectForKey:@"rssi"] intValue];
            int rj = [[[_hits objectAtIndex:j] objectForKey:@"rssi"] intValue];
            if (rj > ri) {
                id tmp = [[_hits objectAtIndex:i] retain];
                // NSMutableArray has no exchange declared; rebuild via replace trick
                [_hits removeObjectAtIndex:i];
                [_hits insertObject:[_hits objectAtIndex:j-1] atIndex:i];
                [_hits removeObjectAtIndex:j];
                [_hits insertObject:tmp atIndex:j];
                [tmp release];
            }
        }
    }
    if ([_hits count] == 1) { [self connectHit:[_hits objectAtIndex:0]]; return; }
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
    _hasState = NO;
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
    [self status:@"蓝牙通道已连接，正在识别车辆…"];
    [_peripheral discoverServices:nil];
}
- (void)centralManager:(CBCentralManager *)central didFailToConnectPeripheral:(CBPeripheral *)peripheral
                 error:(NSError *)error {
    if (peripheral != _peripheral) return;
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
    _authenticated = NO;
    _busy = NO;
    _hasIdentity = NO;
    _authMode = AUTH_NONE;
    [_tx release]; _tx = nil;
    [_rx release]; _rx = nil;
    [_peripheral release]; _peripheral = nil;
    [_recvBuf setLength:0];
    [_deviceView setText:@"未连接车辆"];
    [self status:reason];
    [self refresh];
}
- (void)disconnectWithReason:(NSString *)reason {
    _intentionalDisconnect = YES;
    [_disconnectReason release]; _disconnectReason = [reason retain];
    if (_peripheral) {
        [_central cancelPeripheralConnection:_peripheral];
        // didDisconnect will finish cleanup; also handle synchronously if already disconnected
        if ([_peripheral state] == 0) {
            _intentionalDisconnect = NO;
            [self handleDisconnected:reason];
        }
    } else {
        _intentionalDisconnect = NO;
        [self handleDisconnected:reason];
    }
}
- (void)disconnectTapped:(id)sender { [self disconnectWithReason:@"已断开车辆连接"]; }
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

// ---- Pending request machinery (VehicleBleClient.java) ----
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
        // Android: display timeout keeps the connection
        _busy = NO;
        _hasState = NO;
        [self status:@"车辆响应超时，请稍后重试"];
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
    NSInteger type = ([_tx properties] & 4) ? 1 : 0; // without response if supported
    if (type == 1) {
        // Chunk to the negotiated MTU so long frames (pairing) are not truncated;
        // the vehicle reassembles the byte stream (same framing as Android).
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

// ---- Handshake: precomm -> identity -> login or pair prompt ----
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
    _savedKey = f[6] != 0;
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
    // trim spaces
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
        [self status:@"该车辆不是 Mzmix2024，已拒绝连接"];
        [self disconnectWithReason:@"该车辆不是 Mzmix2024，已拒绝连接"];
        return;
    }
    _hasIdentity = YES;
    [_deviceView setText:[NSString stringWithFormat:@"MzMix 2024 · SN ****%@",
        [_serial substringFromIndex:[_serial length] - 4]]];
    NSData *key = [self loadKey];
    if (_savedKey && key) {
        _busy = YES; [self refresh];
        [self status:@"正在用本机保存的密钥认证…"];
        [self loginWithKey:key];
    } else {
        [self status:@"请点击“配对认证”完成连接"];
        [self refresh];
    }
}
- (NSString *)keyDefaultsKey {
    return [NSString stringWithFormat:@"pairing_key_%@", _peripheralId ? _peripheralId : @"device"];
}
- (NSData *)loadKey {
    id v = [[NSUserDefaults standardUserDefaults] objectForKey:[self keyDefaultsKey]];
    if (v && [v isKindOfClass:[NSData class]] && [(NSData *)v length] == 16) return v;
    return nil;
}
- (void)saveKey:(NSData *)key {
    NSUserDefaults *defs = [NSUserDefaults standardUserDefaults];
    [defs setObject:key forKey:[self keyDefaultsKey]];
    [defs synchronize];
}
- (void)loginWithKey:(NSData *)key {
    if (!_savedKey) {
        _busy = NO;
        [self status:@"车辆没有已保存的 BLE 密码，请先临时配对"];
        [self refresh];
        return;
    }
    _authMode = AUTH_LOGIN;
    enc2Establish(&_enc, [key bytes], [_authParam bytes]);
    _counter = 2;
    _highestReceived = -1;
    [self authenticate];
}
- (void)authenticate {
    if (![self beginPending:PEND_AUTH initial:NO timeout:6.0]) {
        _busy = NO;
        [self status:@"上一条 BLE 请求尚未完成"];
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
        [self refresh];
    }
}
- (void)onAuthenticated {
    _authenticated = YES;
    _busy = NO;
    _authMode = AUTH_NONE;
    NSUserDefaults *defs = [NSUserDefaults standardUserDefaults];
    if (_peripheralId) [defs setObject:_peripheralId forKey:@"last_device_id"];
    if (_deviceName) [defs setObject:_deviceName forKey:@"last_device_name"];
    [defs synchronize];
    [self status:@"认证成功，已就绪"];
    [self refresh];
    [self readState];
}

// ---- Pairing ----
- (void)pairTapped:(id)sender {
    if (!_hasIdentity) return;
    UIAlertController *alert = [UIAlertController alertControllerWithTitle:@"确认配对认证"
        message:@"配对会更新车辆连接密钥 请在 60 秒内按下车辆按键确认" preferredStyle:1];
    [alert addAction:[UIAlertAction actionWithTitle:@"取消" style:1 handler:nil]];
    [alert addAction:[UIAlertAction actionWithTitle:@"开始配对" style:0
        handler:^(UIAlertAction *a) { [self doPair]; }]];
    [self presentViewController:alert animated:YES completion:nil];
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
    [self status:@"正在准备临时配对…"];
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
        [self refresh];
        return;
    }
    _pairAuthSent++;
    [self performSelector:@selector(sendPairAuthStep) withObject:nil afterDelay:0.51];
}
- (void)sendPairingRequest {
    enc2EstablishPairing(&_enc, [_authParam bytes]);
    [_recvBuf setLength:0];
    _highestReceived = -1;
    if (![self beginPending:PEND_PAIR initial:NO timeout:60.0]) {
        _busy = NO; _authMode = AUTH_NONE;
        [self status:@"配对失败：上一条 BLE 请求尚未完成"];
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
        [self refresh];
        return;
    }
    [self status:@"配对请求已发送，请在车辆按键上确认…"];
}
- (void)onPairReply:(const uint8_t *)f length:(NSUInteger)n {
    if (f[6] != 1) {
        _busy = NO; _authMode = AUTH_NONE;
        [self status:@"配对失败：车辆拒绝临时配对"];
        [self refresh];
        return;
    }
    enc2Establish(&_enc, [_pairSecret bytes], [_authParam bytes]);
    [_recvBuf setLength:0];
    [self authenticate]; // _authMode stays AUTH_PAIR; key saved on auth success
}

// ---- Display cap read / set + readback ----
- (void)toggleChanged:(UISwitch *)sender {
    if (_suppressToggle) return;
    if (!_authenticated || _busy) { [self renderState]; return; }
    if (!_hasState) { [self renderState]; [self readState]; return; }
    BOOL target = [sender isOn];
    if (target == _lastState) return;
    [self applyToggle:target];
}
- (void)readState {
    if (!_authenticated || _busy) return;
    _busy = YES; [self refresh];
    [self status:@"正在读取修复状态…"];
    [self exchangeDisplayCap:NO target:NO];
}
- (void)applyToggle:(BOOL)target {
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
        [self refresh];
        return;
    }
    NSData *req = isSet ? displayCapSetRequest(target) : displayCapReadRequest();
    if (![self sendEncryptedRequest:req]) {
        [self clearPending];
        _busy = NO;
        _hasState = NO;
        [self status:@"未确认写入结果，请重新读取"];
        [self refresh];
    }
}
- (void)onDisplayReply:(const uint8_t *)f length:(NSUInteger)n {
    BOOL actual = f[8] == 1;
    if (_displayIsSet && _displayStage == 0) {
        if (actual != _displayTarget) {
            _busy = NO; _hasState = NO;
            [self status:@"仪表显示修复写入未确认"];
            [self refresh];
            return;
        }
        // Independent readback after the write ACK (Android behaviour)
        _displayStage = 1;
        if (![self beginPending:PEND_DISPLAY initial:NO timeout:2.0]) {
            _busy = NO; _hasState = NO;
            [self status:@"未确认写入结果，请重新读取"];
            [self refresh];
            return;
        }
        if (![self sendEncryptedRequest:displayCapReadRequest()]) {
            [self clearPending];
            _busy = NO; _hasState = NO;
            [self status:@"未确认写入结果，请重新读取"];
            [self refresh];
        }
        return;
    }
    if (_displayIsSet && actual != _displayTarget) {
        _busy = NO; _hasState = NO;
        [self status:@"仪表显示修复读取与写入不一致"];
        [self refresh];
        return;
    }
    _busy = NO;
    _hasState = YES;
    _lastState = actual;
    [self saveState:actual];
    if (_displayIsSet) {
        [self status:actual ? @"修复已开启 · 无显示上限（已回读确认）"
                            : @"修复已关闭 · 最高 25 km/h（已回读确认）"];
    } else {
        [self status:actual ? @"修复已开启 · 无显示上限"
                            : @"修复已关闭 · 最高 25 km/h"];
    }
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
    // EncryptedNotificationBuffer.java: resync on 5A A5, wire length = byte2 + 13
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
            // consume up to offset before dispatch (dispatch may reset buffer)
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
            if (_ignoreMac) return; // old-session frame during pairing/key switch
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
            if (_authMode == AUTH_PAIR) {
                _authMode = AUTH_NONE;
                [self status:@"配对失败：车辆拒绝认证"];
            } else {
                _authMode = AUTH_NONE;
                [self status:@"自动认证失败，请点“配对认证”"];
            }
            [self refresh];
            return;
        }
        if (_authMode == AUTH_PAIR && _pairSecret) {
            [self saveKey:[_pairSecret subdataWithRange:NSMakeRange(0, 16)]];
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
