from PIL import Image
import os
here = os.path.dirname(os.path.abspath(__file__))
src = os.path.join(here, '..', 'icon-1024.png')
img = Image.open(src).convert('RGB')
out = os.path.join(here, 'icons')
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
