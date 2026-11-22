#!/usr/bin/env python3
"""Packs Godot renders (tools/godot/out/*.png) into app art (app/src/main/assets/art3d/*.webp).

obj_* renders are cropped to their visible pixels (plus a margin) and fitted in 256 px;
theme_* cards are resized to 384 px wide.
"""
import os
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(HERE, "out")
DST = os.path.join(HERE, "..", "..", "app", "src", "main", "assets", "art3d")


def main():
    os.makedirs(DST, exist_ok=True)
    total = 0
    count = 0
    for f in sorted(os.listdir(SRC)):
        if not f.endswith(".png"):
            continue
        name = f[:-4]
        im = Image.open(os.path.join(SRC, f)).convert("RGBA")
        if name.startswith("obj_"):
            box = im.getchannel("A").point(lambda a: 255 if a > 8 else 0).getbbox()
            if box is None:
                continue
            w = box[2] - box[0]
            h = box[3] - box[1]
            side = int(max(w, h) * 1.08)
            cx = (box[0] + box[2]) // 2
            cy = (box[1] + box[3]) // 2
            canvas = Image.new("RGBA", (side, side), (0, 0, 0, 0))
            canvas.paste(im.crop((cx - side // 2, cy - side // 2, cx - side // 2 + side, cy - side // 2 + side)), (0, 0))
            out = canvas.resize((256, 256), Image.LANCZOS)
        else:
            out = im.resize((384, int(384 * im.height / im.width)), Image.LANCZOS)
        path = os.path.join(DST, name + ".webp")
        out.save(path, "WEBP", quality=88, method=6)
        total += os.path.getsize(path)
        count += 1
    print(f"packed {count} files, {total // 1024} KB")


if __name__ == "__main__":
    main()
