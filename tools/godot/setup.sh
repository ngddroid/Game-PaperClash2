#!/usr/bin/env bash
# Sets up the Godot art studio workspace OUTSIDE this repo, so Android Studio never indexes its
# 1 GB of meshes/renders/cache. Safe to re-run: it only creates folders and syncs the small
# studio scripts (project.godot, render.gd, studio.gd) into the workspace.
#
#   ./tools/godot/setup.sh                 # workspace = ../paperclash-godot (sibling of the repo)
#   ./tools/godot/setup.sh /path/to/ws     # explicit workspace
#   GODOT_WS=/path/to/ws ./tools/godot/setup.sh
set -euo pipefail

HERE="$(cd "$(dirname "$0")" && pwd)"
REPO="$(cd "$HERE/../.." && pwd)"
WS="${1:-${GODOT_WS:-$(dirname "$REPO")/paperclash-godot}}"
WS="$(mkdir -p "$WS" && cd "$WS" && pwd)"   # absolutise

mkdir -p "$WS/meshes" "$WS/out" "$WS/project"
cp "$HERE/studio/project.godot" "$HERE/studio/render.gd" "$HERE/studio/studio.gd" "$WS/project/"

echo "Workspace ready: $WS"
echo "  meshes/  out/  project/   (+ bin/ once Godot is downloaded)"
echo
if [ ! -x "$WS/bin/Godot.app/Contents/MacOS/Godot" ]; then
  echo "Godot 4.7.2 not found in the workspace. To install it (macOS, ~170 MB):"
  echo "  mkdir -p \"$WS/download\" \"$WS/bin\""
  echo "  curl -L -o \"$WS/download/Godot.zip\" https://github.com/godotengine/godot/releases/download/4.7.2-stable/Godot_v4.7.2-stable_macos.universal.zip"
  echo "  (cd \"$WS/bin\" && unzip -q \"$WS/download/Godot.zip\")"
  echo
fi
echo "Then render + pack (from the repo root):"
echo "  ./gradlew :app:testDebugUnitTest --tests '*ExportArtTest*' -PexportArt=\"$WS/meshes\""
echo "  \"$WS/bin/Godot.app/Contents/MacOS/Godot\" --path \"$WS/project\" --resolution 320x240 --script res://render.gd -- \"$WS/meshes\" \"$WS/out\""
echo "  python3 tools/godot/pack.py \"$WS\""
