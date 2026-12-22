#!/usr/bin/env python3
"""Draw the launcher icon and the store icon of the agent (needs Pillow).

The agent icon is the SolidPing logo (store/graphics/logo.png, never recolored) on the brand navy,
with a location pin: it must not be mistaken for the SolidPing app, which has the plain logo on white.
Usage: python3 scripts/icons.py
"""

import math
from pathlib import Path

from PIL import Image, ImageChops, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "app/src/main/res"
GRAPHICS = ROOT / "store/graphics"

DENSITIES = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}
# Adaptive icon canvas, in dp. Launchers may crop to a circle of radius 33 dp around the center.
CANVAS = 108
VISIBLE = 72
SCALE = 16  # master pixels per dp, downscaled for every output

# Same colors as res/drawable/ic_launcher_background.xml.
NAVY_TOP, NAVY_BOTTOM = (0x14, 0x2A, 0x57), (0x04, 0x09, 0x1B)
PIN_TOP, PIN_BOTTOM = (0x00, 0xB0, 0xE4), (0x17, 0x5E, 0xE8)

# In dp on the 108 dp canvas.
SHIELD_CENTER, SHIELD_HEIGHT = (51, 52), 49
PIN_HEAD, PIN_RADIUS, PIN_TIP = (69.5, 63), 9.5, 80
PIN_GAP = 2.6  # transparent ring that separates the pin from the shield


def gradient(size, top, bottom):
    column = Image.new("RGB", (1, size[1]))
    for y in range(size[1]):
        t = y / max(1, size[1] - 1)
        column.putpixel((0, y), tuple(round(a + (b - a) * t) for a, b in zip(top, bottom)))
    return column.resize(size)


def pin_mask(size, grow=0.0):
    """A map pin: a disc and the two tangents that meet at the tip."""
    mask = Image.new("L", (size, size))
    draw = ImageDraw.Draw(mask)
    (x, y), r = PIN_HEAD, PIN_RADIUS + grow
    # Growing the outline by a constant width moves the tip further than the disc.
    distance = (PIN_TIP - y) * r / PIN_RADIUS
    draw.ellipse([v * SCALE for v in (x - r, y - r, x + r, y + r)], fill=255)
    dy = r * r / distance
    dx = r * math.sqrt(1 - (r / distance) ** 2)
    points = [(x - dx, y + dy), (x + dx, y + dy), (x, y + distance)]
    draw.polygon([(px * SCALE, py * SCALE) for px, py in points], fill=255)
    return mask


def foreground():
    """The adaptive icon foreground, on a transparent 108 dp canvas."""
    size = CANVAS * SCALE
    logo = Image.open(GRAPHICS / "logo.png").convert("RGBA")
    logo = logo.crop(logo.getchannel("A").getbbox())
    height = SHIELD_HEIGHT * SCALE
    logo = logo.resize((round(logo.width * height / logo.height), height), Image.LANCZOS)
    image = Image.new("RGBA", (size, size))
    cx, cy = (v * SCALE for v in SHIELD_CENTER)
    image.paste(logo, (round(cx - logo.width / 2), round(cy - height / 2)))
    image.putalpha(ImageChops.subtract(image.getchannel("A"), pin_mask(size, PIN_GAP)))

    (x, y), r = PIN_HEAD, PIN_RADIUS
    box = [round(v * SCALE) for v in (x - r, y - r, x + r, PIN_TIP)]
    fill = Image.new("RGB", (size, size))
    fill.paste(gradient((box[2] - box[0], box[3] - box[1]), PIN_TOP, PIN_BOTTOM), box[:2])
    image.paste(fill, (0, 0), pin_mask(size))
    dot = 3.9
    ImageDraw.Draw(image).ellipse([v * SCALE for v in (x - dot, y - dot, x + dot, y + dot)], fill="white")
    return image


def full_icon(front):
    """What a launcher shows before masking: the central 72 dp, on navy."""
    icon = gradient(front.size, NAVY_TOP, NAVY_BOTTOM).convert("RGBA")
    icon.alpha_composite(front)
    margin = (CANVAS - VISIBLE) // 2 * SCALE
    return icon.crop((margin, margin, front.width - margin, front.height - margin))


def main():
    front = foreground()
    icon = full_icon(front)
    for density, factor in DENSITIES.items():
        folder = RES / f"mipmap-{density}"
        side = round(CANVAS * factor)
        front.resize((side, side), Image.LANCZOS).save(folder / "ic_launcher_foreground.png")
        side = round(48 * factor)  # Android 7, which has no adaptive icons
        icon.resize((side, side), Image.LANCZOS).save(folder / "ic_launcher.png")
    icon.resize((512, 512), Image.LANCZOS).save(GRAPHICS / "icon-512.png")


if __name__ == "__main__":
    main()
