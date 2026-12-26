#!/usr/bin/env python3
"""Generates clean Windows 11-inspired Fluent bloom wallpapers (dark & light) locally."""
import math
import os
from PIL import Image, ImageDraw, ImageFilter

OUT_DIR = "/usr/share/backgrounds/trixiedesk"
os.makedirs(OUT_DIR, exist_ok=True)


def render_bloom(filename: str, dark: bool, width: int = 1920, height: int = 1080) -> None:
    if dark:
        base = Image.new("RGB", (width, height), (9, 17, 36))
        petals = [
            ((0.50, 0.54), 470, (24, 92, 210, 210)),
            ((0.46, 0.48), 370, (44, 130, 240, 195)),
            ((0.55, 0.47), 350, (98, 86, 232, 165)),
            ((0.50, 0.58), 260, (112, 196, 255, 175)),
            ((0.50, 0.45), 185, (190, 232, 255, 120)),
        ]
    else:
        base = Image.new("RGB", (width, height), (222, 236, 252))
        petals = [
            ((0.50, 0.54), 480, (46, 125, 240, 215)),
            ((0.45, 0.47), 360, (92, 168, 255, 200)),
            ((0.56, 0.46), 340, (124, 134, 248, 175)),
            ((0.50, 0.58), 255, (176, 224, 255, 210)),
            ((0.50, 0.44), 190, (238, 248, 255, 205)),
        ]

    # Subtle vertical ambient gradient
    grad = ImageDraw.Draw(base)
    for y in range(height):
        t = y / height
        if dark:
            r = int(9 + 10 * t)
            g = int(17 + 16 * t)
            b = int(36 + 34 * t)
        else:
            r = int(214 + 28 * t)
            g = int(231 + 17 * t)
            b = int(250 + 5 * t)
        grad.line([(0, y), (width, y)], fill=(r, g, b))

    # Layered translucent ribbons resembling Fluent bloom petals
    overlay = Image.new("RGBA", (width, height), (0, 0, 0, 0))
    draw = ImageDraw.Draw(overlay)
    for (cx_r, cy_r), radius, color in petals:
        cx, cy = int(width * cx_r), int(height * cy_r)
        pts = []
        for i in range(64):
            a = (i / 64.0) * math.tau
            wave = 1.0 + 0.16 * math.sin(a * 3.0) + 0.08 * math.cos(a * 5.0)
            rx = radius * 1.18 * wave * math.cos(a)
            ry = radius * 0.72 * wave * math.sin(a)
            pts.append((cx + rx, cy + ry))
        draw.polygon(pts, fill=color)

    overlay = overlay.filter(ImageFilter.GaussianBlur(radius=34))
    result = Image.alpha_composite(base.convert("RGBA"), overlay).convert("RGB")
    result.save(os.path.join(OUT_DIR, filename), "PNG", optimize=True)


if __name__ == "__main__":
    render_bloom("win11-bloom-dark.png", dark=True)
    render_bloom("win11-bloom-light.png", dark=False)
    print("Generated TrixieDesk Fluent bloom wallpapers.")
