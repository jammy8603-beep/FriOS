#!/usr/bin/env python3
import os
import math
import zipfile
from PIL import Image, ImageDraw

WIDTH, HEIGHT = 1080, 2400
FPS = 60
PART0_FRAMES = 60
PART1_FRAMES = 60

def render_frame(frame_idx, total_frames, is_loop=False):
    img = Image.new("RGB", (WIDTH, HEIGHT), (7, 9, 14))
    draw = ImageDraw.Draw(img)
    cx, cy = WIDTH // 2, HEIGHT // 2

    t = frame_idx / float(total_frames)
    if not is_loop:
        ease = 1 - pow(1 - t, 3)
        radius = int(40 + 140 * ease)
        glow_alpha = int(255 * ease)
    else:
        pulse = math.sin(t * 2 * math.pi)
        radius = int(180 + 14 * pulse)
        glow_alpha = int(210 + 45 * pulse)

    cyan = (0, min(255, int(229 * (glow_alpha / 255))), 255)
    violet = (124, 92, 255)

    draw.ellipse([cx - radius, cy - radius, cx + radius, cy + radius], outline=cyan, width=6)

    angle = (t * math.pi / 2) if not is_loop else (math.pi / 2 + math.sin(t * 2 * math.pi) * 0.15)
    inner_r = radius * 0.62
    points = []
    for i in range(4):
        theta = angle + i * (math.pi / 2)
        points.append((cx + inner_r * math.cos(theta), cy + inner_r * math.sin(theta)))

    draw.polygon(points, outline=violet, width=8)

    core_r = 12
    draw.ellipse([cx - core_r, cy - core_r, cx + core_r, cy + core_r], fill=(255, 255, 255))
    return img

def build_zip(output_path="bootanimation.zip"):
    os.makedirs("build_boot/part0", exist_ok=True)
    os.makedirs("build_boot/part1", exist_ok=True)

    for i in range(PART0_FRAMES):
        render_frame(i, PART0_FRAMES, is_loop=False).save(f"build_boot/part0/{i:04d}.png")

    for i in range(PART1_FRAMES):
        render_frame(i, PART1_FRAMES, is_loop=True).save(f"build_boot/part1/{i:04d}.png")

    desc = f"{WIDTH} {HEIGHT} {FPS}\np 1 0 part0\np 0 0 part1\n"
    with open("build_boot/desc.txt", "w") as f:
        f.write(desc)

    with zipfile.ZipFile(output_path, "w", compression=zipfile.ZIP_STORED) as zf:
        zf.write("build_boot/desc.txt", "desc.txt")
        for part in ("part0", "part1"):
            for fname in sorted(os.listdir(f"build_boot/{part}")):
                zf.write(f"build_boot/{part}/{fname}", f"{part}/{fname}")

    print(f"Built {output_path} successfully.")

if __name__ == "__main__":
    build_zip()
