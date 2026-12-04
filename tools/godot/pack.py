#!/usr/bin/env python3
"""Packs Godot renders (<workspace>/out/*.png) into app art (app/src/main/assets/art3d/*.webp).

The heavy Godot workspace (meshes, renders, the .godot cache and the Godot binary) lives OUTSIDE
this repo so the IDE does not index it. By default it is the sibling folder ../paperclash-godot;
override with the GODOT_WS env var or a path argument.

Usage:
    python3 pack.py                 # workspace = $GODOT_WS or ../paperclash-godot
    python3 pack.py /path/to/ws     # explicit workspace
    python3 pack.py --check         # print the resolved paths and exit (writes nothing)

obj_* renders are cropped to their visible pixels (plus a margin) and fitted in 256 px;
theme_* cards are resized to 384 px wide.
"""
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.abspath(os.path.join(HERE, "..", ".."))                 # repo root (…/Game-PaperClash2)
DEFAULT_WS = os.path.join(os.path.dirname(REPO), "paperclash-godot")   # sibling of the repo


def resolve_workspace(argv):
    for a in argv:
        if not a.startswith("-"):
            return os.path.abspath(a)
    return os.path.abspath(os.environ.get("GODOT_WS") or DEFAULT_WS)


def main():
    check = "--check" in sys.argv
    ws = resolve_workspace(sys.argv[1:])
    src = os.path.join(ws, "out")
    dst = os.path.join(REPO, "app", "src", "main", "assets", "art3d")

    print(f"workspace : {ws}")
    print(f"renders   : {src}")
    print(f"app art   : {dst}")
    if not os.path.isdir(src):
        print(f"ERROR: renders dir not found: {src}", file=sys.stderr)
        print("Run the export + Godot render first (see README), or pass the workspace path.",
              file=sys.stderr)
        sys.exit(2)
    if check:
        n = len([f for f in os.listdir(src) if f.endswith(".png")])
        print(f"OK: {n} PNG renders ready to pack (no files written; --check).")
        return

    from PIL import Image
    os.makedirs(dst, exist_ok=True)
    total = 0
    count = 0
    for f in sorted(os.listdir(src)):
        if not f.endswith(".png"):
            continue
        name = f[:-4]
        im = Image.open(os.path.join(src, f)).convert("RGBA")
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
        path = os.path.join(dst, name + ".webp")
        out.save(path, "WEBP", quality=88, method=6)
        total += os.path.getsize(path)
        count += 1
    print(f"packed {count} files, {total // 1024} KB")


if __name__ == "__main__":
    main()
