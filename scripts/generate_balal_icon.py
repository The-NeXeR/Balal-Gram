#!/usr/bin/env python3
"""
Generates BalalGram Android launcher mipmap and adaptive foreground icons
from a high-resolution square source image (passed via --source).
"""

import argparse
import math
import os
from PIL import Image, ImageDraw


BG_COLOR = (0x13, 0x26, 0x44)  # Deep navy background inside BalalgramIcon.jpg

DENSITIES_LEGACY = {
    "mdpi": 48,
    "hdpi": 72,
    "xhdpi": 96,
    "xxhdpi": 144,
    "xxxhdpi": 192,
}

DENSITIES_ADAPTIVE = {
    "mdpi": 108,
    "hdpi": 162,
    "xhdpi": 216,
    "xxhdpi": 324,
    "xxxhdpi": 432,
}


def find_inner_card_box(im: Image.Image):
    """Find inner square avoiding the outer white rounded-rect frame."""
    w, h = im.size
    px = im.load()
    xs = [x for x in range(w) if px[x, h // 2][0] < 240]
    ys = [y for y in range(h) if px[w // 2, y][0] < 240]
    if not xs or not ys:
        return (0, 0, w, h)
    # Inset by ~12% from card corners so rounded white corners are completely excluded
    x0, x1 = min(xs), max(xs)
    y0, y1 = min(ys), max(ys)
    # Center square
    cx = (x0 + x1) // 2
    cy = (y0 + y1) // 2
    side = min(x1 - x0, y1 - y0)
    # Safe inset square that stays inside rounded corners while keeping all artwork
    return (cx - side // 2, cy - side // 2, cx + side // 2, cy + side // 2)


def make_full_bleed_square(im: Image.Image) -> Image.Image:
    """
    Replaces outer white rounded corners with BG_COLOR seamlessly so any launcher
    mask (circle, squircle, teardrop, rounded square) shows zero white halo.
    """
    w, h = im.size
    # Crop centered on card
    x0, y0, x1, y1 = find_inner_card_box(im)
    card = im.crop((x0, y0, x1, y1)).convert("RGBA")
    cw, ch = card.size
    px = card.load()
    # Replace near-white pixels outside central 75% radius with opaque BG_COLOR
    cx, cy = cw / 2.0, ch / 2.0
    max_r = min(cw, ch) * 0.42
    for y in range(ch):
        for x in range(cw):
            r, g, b, _ = px[x, y]
            dist_c = math.hypot(x - cx, y - cy)
            if dist_c > max_r and r > 180 and g > 180 and b > 180:
                px[x, y] = (*BG_COLOR, 255)
            elif dist_c > max_r and r > 60 and g > 60 and b > 70 and abs(r - g) < 25:
                # Smooth corner transition
                px[x, y] = (*BG_COLOR, 255)
    return card


def make_transparent_foreground(card_rgba: Image.Image, target_size: int) -> Image.Image:
    """
    Extracts the corn artwork onto a transparent adaptive-icon canvas sized target_size,
    respecting the Android adaptive icon 66/108 safe zone (~64% inner scale).
    """
    cw, ch = card_rgba.size
    src = card_rgba.copy()
    px = src.load()
    br, bg, bb = BG_COLOR
    # Artwork spans roughly x: 20%..80%, y: 12%..88%; clear outer 8% margin completely so card rounded-edge antialiasing never leaks
    margin_x = int(cw * 0.08)
    margin_y = int(ch * 0.08)
    for y in range(ch):
        for x in range(cw):
            if x < margin_x or x >= cw - margin_x or y < margin_y or y >= ch - margin_y:
                px[x, y] = (0, 0, 0, 0)
                continue
            r, g, b, _ = px[x, y]
            dist = math.sqrt((r - br) ** 2 + (g - bg) ** 2 + (b - bb) ** 2)
            if dist <= 18.0:
                px[x, y] = (r, g, b, 0)
            elif dist < 34.0:
                alpha = int(((dist - 18.0) / 16.0) * 255.0)
                px[x, y] = (r, g, b, max(0, min(255, alpha)))
            else:
                px[x, y] = (r, g, b, 255)

    # Tighten to opaque bounding box, then place centered at ~64% of target_size (within 66/108 safe zone)
    bbox = src.getbbox()
    if bbox:
        src = src.crop(bbox)
    max_art = int(round(target_size * 0.64))
    src.thumbnail((max_art, max_art), Image.Resampling.LANCZOS)
    canvas = Image.new("RGBA", (target_size, target_size), (0, 0, 0, 0))
    ox = (target_size - src.width) // 2
    oy = (target_size - src.height) // 2
    canvas.paste(src, (ox, oy), src)
    return canvas


def make_round_bitmap(square: Image.Image, size: int) -> Image.Image:
    resized = square.resize((size * 2, size * 2), Image.Resampling.LANCZOS)
    mask = Image.new("L", (size * 2, size * 2), 0)
    draw = ImageDraw.Draw(mask)
    inset = 2
    draw.ellipse((inset, inset, size * 2 - inset - 1, size * 2 - inset - 1), fill=255)
    resized.putalpha(mask)
    return resized.resize((size, size), Image.Resampling.LANCZOS)


def main():
    parser = argparse.ArgumentParser(description="Generate BalalGram Android launcher mipmaps")
    parser.add_argument("--source", required=True)
    parser.add_argument("--res-dir", required=True)
    args = parser.parse_args()

    im = Image.open(args.source).convert("RGB")
    card = make_full_bleed_square(im)

    # Generate legacy & round launcher icons
    for density, size in DENSITIES_LEGACY.items():
        out_dir = os.path.join(args.res_dir, f"mipmap-{density}")
        os.makedirs(out_dir, exist_ok=True)
        sq = card.resize((size, size), Image.Resampling.LANCZOS)
        # Apply gentle rounded corners matching Telegram launcher PNGs (~18% radius)
        sq_mask = Image.new("L", (size * 2, size * 2), 0)
        d = ImageDraw.Draw(sq_mask)
        rad = int(round(size * 2 * 0.19))
        d.rounded_rectangle((0, 0, size * 2 - 1, size * 2 - 1), radius=rad, fill=255)
        sq2 = card.resize((size * 2, size * 2), Image.Resampling.LANCZOS)
        sq2.putalpha(sq_mask)
        sq = sq2.resize((size, size), Image.Resampling.LANCZOS)
        sq.save(os.path.join(out_dir, "icon_balal_launcher.png"), "PNG")

        rnd = make_round_bitmap(card, size)
        rnd.save(os.path.join(out_dir, "icon_balal_launcher_round.png"), "PNG")

    # Generate adaptive foreground layers (mdpi..xxxhdpi)
    for density, size in DENSITIES_ADAPTIVE.items():
        out_dir = os.path.join(args.res_dir, f"mipmap-{density}")
        os.makedirs(out_dir, exist_ok=True)
        fg = make_transparent_foreground(card, size)
        fg.save(os.path.join(out_dir, "icon_balal_foreground.png"), "PNG")
        fg.save(os.path.join(out_dir, "icon_balal_foreground_round.png"), "PNG")
        fg.save(os.path.join(out_dir, "icon_balal_foreground_sa.png"), "PNG")

    print(f"Generated BalalGram launcher icons into {args.res_dir}")


if __name__ == "__main__":
    main()
