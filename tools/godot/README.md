# Paper Clash 2 – 3D art studio (Godot)

The album, level and store art is rendered from the game's **real 3D objects** with Godot 4.7.2
(free, MIT). The game itself stays native (OpenGL ES): Godot is only a build tool, so the art
always matches what you play on.

## Where the workspace lives

The heavy parts of the studio — the exported `meshes/` (~1 GB), the Godot `out/` renders, the
`.godot` import cache and the Godot binary — **live OUTSIDE this repo** so Android Studio never
indexes them (that is what made project sync/analysis slow). Only the small scripts are committed
here:

| In the repo (`tools/godot/`) | What it is |
|---|---|
| `studio/project.godot`, `studio/studio.gd`, `studio/render.gd` | the Godot project source (copied into the workspace by `setup.sh`) |
| `pack.py` | crops/resizes the renders into `app/src/main/assets/art3d/*.webp` |
| `setup.sh` | creates/syncs the external workspace |

The workspace defaults to the sibling folder **`../paperclash-godot`** (next to this repo).
Override it anywhere with the `GODOT_WS` env var or a path argument.

## Setup (once)

```bash
./tools/godot/setup.sh          # creates ../paperclash-godot and copies the studio scripts
```

Then download Godot into the workspace (the command is printed by `setup.sh`; macOS, ~170 MB):

```bash
WS=../paperclash-godot
mkdir -p "$WS/download" "$WS/bin"
curl -L -o "$WS/download/Godot.zip" https://github.com/godotengine/godot/releases/download/4.7.2-stable/Godot_v4.7.2-stable_macos.universal.zip
(cd "$WS/bin" && unzip -q "$WS/download/Godot.zip")
```

## Render + pack

```bash
WS=../paperclash-godot
# 1. export every object's game mesh (ornaments + paint splats) and the theme colours
./gradlew :app:testDebugUnitTest --tests '*ExportArtTest*' -PexportArt="$WS/meshes"
# 2. render (opens a small window for ~15 s)
"$WS/bin/Godot.app/Contents/MacOS/Godot" --path "$WS/project" --resolution 320x240 --script res://render.gd -- "$WS/meshes" "$WS/out"
# 3. crop, resize and convert to WebP in app/src/main/assets/art3d/
python3 tools/godot/pack.py "$WS"        # or just: python3 tools/godot/pack.py  (uses the default/GODOT_WS)
```

`python3 tools/godot/pack.py --check` prints the resolved paths and confirms the renders are
present without writing anything.

> If you edit `studio/*.gd` in the repo, re-run `./tools/godot/setup.sh` to copy the change into
> the workspace before rendering. Always open the **workspace** project in the Godot editor
> (`$WS/project`), never the in-repo `studio/` copy — that keeps the `.godot` cache out of the tree.

## Pipeline files
| File | What it does |
|---|---|
| `app/src/test/.../tools/ExportArtTest.kt` | Writes `meshes/<id>.obj` (vertex colours, ornaments), `themes.json`, `objects.txt` |
| `studio/studio.gd` | OBJ loader, materials, 3-point light, SSAO, sky backgrounds, MSAA 8×, parallel viewports |
| `studio/render.gd` | Renders `obj_<id>` (album/levels, transparent) and `theme_<id>` (store cards) |
| `pack.py` | Crops object renders, resizes, writes WebP |

The app loads the WebP files through `ui/art/Drawings.kt` (`ObjectArt`) and falls back to drawn
badges if one is missing.
