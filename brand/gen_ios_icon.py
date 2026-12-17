"""Renders the iOS app icon (1024x1024, opaque) from the same web-mark
geometry as the Android adaptive icon (app/src/main/res/drawable/ic_launcher_*.xml).

Usage: python3 brand/gen_ios_icon.py   (needs Pillow)
"""
import math
import os

from PIL import Image, ImageDraw

SIZE = 1024
SS = 4  # supersampling for smooth lines
BG = "#120B0B"
ACCENT = "#FF6B6B"

OUT = os.path.join(
    os.path.dirname(__file__), "..", "ios", "Skyweb", "Assets.xcassets", "AppIcon.appiconset", "AppIcon-1024.png"
)


def main() -> None:
    s = SIZE * SS
    im = Image.new("RGB", (s, s), BG)
    d = ImageDraw.Draw(im)
    cx = cy = s / 2
    r = s * 0.36  # outer ring radius (Android uses 30/108 inside its safe zone)
    lw = int(s * 0.016)

    def line(pts):
        d.line(pts, fill=ACCENT, width=lw, joint="curve")
        for x, y in (pts[0], pts[-1]):
            d.ellipse([x - lw / 2, y - lw / 2, x + lw / 2, y + lw / 2], fill=ACCENT)

    for k in range(4):
        a = k * math.pi / 4
        line([(cx - r * math.cos(a), cy - r * math.sin(a)), (cx + r * math.cos(a), cy + r * math.sin(a))])
    # Rings at the same relative radii as the Android vector: 30, 18.6, 9 of 30.
    for f in (1.0, 0.62, 0.3):
        line([(cx + r * f * math.cos(k * math.pi / 4), cy + r * f * math.sin(k * math.pi / 4)) for k in range(9)])

    im = im.resize((SIZE, SIZE), Image.LANCZOS)
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print("wrote", os.path.normpath(OUT))


if __name__ == "__main__":
    main()
