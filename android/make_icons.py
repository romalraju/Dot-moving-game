"""Draws the launcher icon (blue tile, white fence, two marbles) at every Android density."""
import os, sys
from PIL import Image, ImageDraw
out = sys.argv[1]
S = 512
def draw(size, round_):
    im = Image.new('RGBA', (S, S), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    if round_: d.ellipse([0, 0, S - 1, S - 1], fill=(47, 123, 245))
    else: d.rounded_rectangle([0, 0, S - 1, S - 1], radius=112, fill=(47, 123, 245))
    # soft lower shade
    sh = Image.new('RGBA', (S, S), (0, 0, 0, 0)); ds = ImageDraw.Draw(sh)
    if round_: ds.ellipse([0, 0, S - 1, S - 1], fill=(26, 86, 196))
    else: ds.rounded_rectangle([0, 0, S - 1, S - 1], radius=112, fill=(26, 86, 196))
    mask = Image.new('L', (S, S), 0); ImageDraw.Draw(mask).rectangle([0, int(S * .78), S, S], fill=255)
    im.paste(sh, (0, 0), Image.composite(sh.split()[3], Image.new('L', (S, S), 0), mask))
    if round_: d.ellipse([0, 0, S - 1, int(S * .97)], fill=(47, 123, 245))
    else: d.rounded_rectangle([0, 0, S - 1, int(S * .95)], radius=112, fill=(47, 123, 245))
    w = (255, 255, 255)
    d.rounded_rectangle([104, 232, 408, 280], radius=24, fill=w)              # fence
    d.ellipse([196, 92, 316, 212], fill=(255, 255, 255, 190))                 # marble above
    d.ellipse([196, 300, 316, 420], fill=w)                                   # marble below
    return im.resize((size, size), Image.LANCZOS)
for name, px in [('mdpi', 48), ('hdpi', 72), ('xhdpi', 96), ('xxhdpi', 144), ('xxxhdpi', 192)]:
    dd = os.path.join(out, 'mipmap-' + name); os.makedirs(dd, exist_ok=True)
    draw(px, False).save(os.path.join(dd, 'ic_launcher.png'))
draw(512, False).save(os.path.join(out, 'icon-512.png'))
