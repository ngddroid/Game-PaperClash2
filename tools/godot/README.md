# Paper Clash 2 – 3D art studio (Godot)

The album, level and store art is rendered from the game's **real 3D objects** with Godot 4.7.2
(free, MIT). The game itself stays native (OpenGL ES): Godot is only a build tool, so the art
always matches what you play on.

## Setup (once)
Godot is not committed. Download the official macOS build (about 170 MB) and unpack it here:

```bash
cd tools/godot && mkdir -p download bin
curl -L -o download/Godot_v4.7.2-stable_macos.universal.zip https://github.com/godotengine/godot/releases/download/4.7.2-stable/Godot_v4.7.2-stable_macos.universal.zip
(cd bin && unzip -q ../download/Godot_v4.7.2-stable_macos.universal.zip)
```

## Render + pack
```bash
# 1. export every object's game mesh (with ornaments and paint splats) and the theme colours
./gradlew :app:testDebugUnitTest --tests '*ExportArtTest*' -PexportArt=tools/godot/meshes
# 2. render (opens a small window for ~15 s)
cd tools/godot
bin/Godot.app/Contents/MacOS/Godot --path project --resolution 320x240 --script res://render.gd -- "$(pwd)/meshes" "$(pwd)/out"
# 3. crop, resize and convert to WebP in app/src/main/assets/art3d/
python3 pack.py
```

## Files
| File | What it does |
|---|---|
| `app/src/test/.../tools/ExportArtTest.kt` | Writes `meshes/<id>.obj` (vertex colours, ornaments), `themes.json`, `objects.txt` |
| `project/studio.gd` | OBJ loader, materials, 3-point light, SSAO, sky backgrounds, MSAA 8×, parallel viewports |
| `project/render.gd` | Renders `obj_<id>` (album/levels, transparent) and `theme_<id>` (store cards) |
| `pack.py` | Crops object renders, resizes, writes WebP |

`meshes/` and `out/` are build outputs (not committed). The app loads the WebP files through
`ui/art/Drawings.kt` (`ObjectArt`) and falls back to drawn badges if one is missing.
