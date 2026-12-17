from PIL import Image, ImageDraw, ImageFont
import os
S = 1024
img = Image.new('RGB', (S, S))
px = img.load()
# diagonal teal gradient matching Android icon (dark teal top-left to green-teal)
c1 = (0, 105, 92); c2 = (0, 168, 140)
for y in range(S):
    for x in range(0, S, 4):
        t = (x + y) / (2 * S)
        col = tuple(int(c1[i] + (c2[i]-c1[i]) * t) for i in range(3))
        for dx in range(4):
            if x+dx < S: px[x+dx, y] = col
d = ImageDraw.Draw(img)
import glob
_cands = ['/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',
          '/System/Library/Fonts/Supplemental/Arial Bold.ttf',
          '/Library/Fonts/Arial Bold.ttf'] + glob.glob('/usr/share/fonts/**/DejaVuSans-Bold.ttf', recursive=True)
_font_path = next((c for c in _cands if os.path.exists(c)), None)
font = ImageFont.truetype(_font_path, 560) if _font_path else ImageFont.load_default()
text = '25'
bbox = d.textbbox((0,0), text, font=font)
tw, th = bbox[2]-bbox[0], bbox[3]-bbox[1]
d.text(((S-tw)/2 - bbox[0], (S-th)/2 - bbox[1]), text, font=font, fill=(255,255,255))
# slash with white outline and end dots (like Android icon)
import math
x1, y1, x2, y2 = 215, 815, 815, 215
d.line([x1,y1,x2,y2], fill=(255,255,255), width=118)
d.line([x1,y1,x2,y2], fill=(4,47,62), width=74)
for (cx,cy) in [(x1,y1),(x2,y2)]:
    d.ellipse([cx-62,cy-62,cx+62,cy+62], fill=(255,255,255))
    d.ellipse([cx-38,cy-38,cx+38,cy+38], fill=(4,47,62))
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'icons')
os.makedirs(out, exist_ok=True)
img.save(os.path.join(out, 'AppIcon1024.png'))
sizes = {
 'AppIcon20x20@2x':40,'AppIcon20x20@3x':60,'AppIcon29x29@2x':58,'AppIcon29x29@3x':87,
 'AppIcon40x40@2x':80,'AppIcon40x40@3x':120,'AppIcon60x60@2x':120,'AppIcon60x60@3x':180,
 'AppIcon76x76':76,'AppIcon76x76@2x':152,'AppIcon83.5x83.5@2x':167,
}
for name, s in sizes.items():
    img.resize((s,s), Image.LANCZOS).save(os.path.join(out, name + '.png'))
print('icons done', len(sizes)+1)
