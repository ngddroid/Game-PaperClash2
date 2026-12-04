# CLAUDE.md

Paper Clash 2 is an original territory-capture game for Android. Paper planes fly over the whole surface of closed 3D objects: a puffy cube, a duck, a ringed planet, a cupcake and 96 more. A plane leaves a ribbon behind it, and closing a loop back into its own land claims everything it cuts off.

Feature priority: **the Shape Journey is the core** (100 shapes that open one by one; every round's gain adds up until a shape is 100% conquered), **levels come second** (5000 deterministic levels), and **the shop is third**.

`PAPER_CLASH_3D_SCRIPT.md` is the current design and build plan (3D playground, themes store, Godot art). `MASTER_BUILD_SCRIPT.md` is the original plan. Read them before you make design-level changes.

## Commands

The Gradle wrapper needs a JDK. Android Studio's bundled JDK works:

```sh
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
```

| Task | Command |
|---|---|
| Debug APK | `./gradlew :app:assembleDebug` |
| Release APK (R8) | `./gradlew :app:assembleRelease` (signed with the debug key unless `keystore.properties` exists) |
| Engine tests | `./gradlew :engine:test` |
| Full balance gate | `./gradlew :engine:test -Pseeds=200` |
| Balance report | `./gradlew :engine:balanceReport` (writes `docs/BALANCE_REPORT.md`, a few minutes) |
| Per-level diagnostics | `./gradlew :engine:balanceDiag -Plevels=20,100,2001 -Pseeds=16` |
| Regenerate art | `/usr/bin/python3 tools/art/gen_all.py` |
| Regenerate audio | `tools/.venv/bin/python tools/audio/gen_audio.py` (setup in `tools/audio/README.md`) |
| Regenerate 3D art (object thumbnails, theme cards) | see `tools/godot/README.md`: export meshes with `ExportArtTest`, render with Godot 4.7.2, `python3 tools/godot/pack.py` |

The engine tests include `LevelsTest` (all 5000 levels build and validate), `JourneyTest` (all 100 shapes, every journey round validates, a novice conquers the first shapes) and `BalanceGateTest`. The gate fails if a simulated novice player wins levels 1–5 less than 97% of the time or levels 6–10 less than 92%. Run the engine tests after any engine change.

## Modules

`:engine` is pure Kotlin/JVM with no Android imports. It holds every game rule, so it is deterministic and fast to test. Its packages (under `com.ngstudio.landrush.paperclash.io3d.engine`):

| Package | Contents |
|---|---|
| `core` | SplitMix64 `Rng`, primitive lists, math helpers |
| `surface` | `CubeGrid` (equiangular cube-sphere cells and neighbours), `Sdf` 3D primitives, `SolidLibrary` (100 objects + ornaments), `SolidShape` (radial surface table), `Planet` (an object turned, scaled so 1 cell ≈ 1 unit², spawns) |
| `world` | `World` (3D movement on the surface, ribbons, capture = every region but the largest, snipping, power-ups, great-circle scissor hazards), `Player` (unit-direction position, tangent heading), items and events |
| `ai` | `BotProfile` (archetypes, mercy and avoid-ribbon flags), `BotBrain` (loop planning, chasing, collecting), `PathFinder` |
| `level` | `LevelSpec`/`Goal`/modes, `Journey` (the 100-shape order and per-round specs), `Handcrafted` (levels 1–10), `LevelGenerator` (levels 11–5000), `LevelValidator`, `Worlds` |
| `game` | `GameSession`: one level's or journey round's state machine (READY → PLAYING → DOWN → ENDED), goals and stars, revive, `bank` (end a journey round and keep its gain), autopilot |
| `sim` | Headless `Simulator` and `BalanceReport` |

`:app` is the Android app: Compose UI over an OpenGL ES 3.0 renderer. Its packages (under `com.ngstudio.landrush.paperclash.io3d`):

| Package | Contents |
|---|---|
| `gl` | `GameSurfaceView` (4× MSAA, 24-bit depth), `Shaders`, `PlanetGeometry` (worker-built object mesh, padded paint-atlas layout, ornaments), `PlanetBoard` (sky, lit object, paint bake and layers, ribbons), `Planes` (origami meshes + ink outline, `drawOn` surface orientation), `SpriteBatch` (incl. surface decals), `Atlas`/`Labels`, `Camera` (look-at, shake), `Particles` (radial gravity) |
| `game` | `GameController` (owns the GL resources and switches scenes), `PlayScene` (levels and the home showcase), `PreviewScene` (store pedestal), `Themes` (12 store themes), `Skins`, `Palette`, `HudState` |
| `ui` | `AppState`/`Root` (screen router), `theme`, `components` (GameButton, PaperCard, GameDialog, GameSlider...), and one package per screen: `splash`, `main`, `shapes` (the journey map), `levels`, `shop`, `quests`, `settings`, `game` |
| `data` | `SaveData` (kotlinx.serialization), `SaveRepository` (AtomicFile + `.bak`, debounced), `Progress`, `Quests`/`Achievements` |
| `audio` | `AudioManager` (SoundPool effects, MediaPlayer music with crossfade), `Haptics` |
| `ads` | `AdService` interface; `AdProvider` differs per source set (see below) |

## Architecture notes

- **Threads:** scenes run on the GL thread. The UI reads `GameController.hud`, `events` and `minimap` (StateFlow/SharedFlow). UI → GL calls go through the controller's methods, such as `steer`, `setPaused`, `startLevel` and `revive`, which queue onto the GL thread. Never touch GL objects from the UI thread.
- **Fixed-step simulation:** the session steps at a fixed rate and `PlayScene` interpolates for rendering. Slow motion and hit-stop only scale the accumulator.
- **3D playground:** every level is a closed object. Positions are unit directions; `Planet.radiusAt` gives the surface. The camera rides above the plane along the surface normal with a parallel-transported screen-up (it never spins), and swipes are turned into a surface heading with the camera's axes. Intro and results orbit the whole object.
- **Territory rendering:** the owner grid goes into a padded R8UI atlas: one tile per cube face, carrying 2 cells of its neighbours. A bake pass builds a smoothed field plus owner-pair ids per tile, so paint is seamless across face edges. Two passes draw it, lifted off the surface: side + contact shadow, then the lit glossy top. `World` tracks dirty faces, so only changed tiles re-upload and re-bake.
- **Scene switches:** a scene's level, rules and geometry are built on a worker thread (`Scene.prepare`); the GL thread only uploads. Board shaders are compiled once per GL context and pre-warmed when the surface is created.
- **Themes:** `SaveData.theme` (a `Themes` id or `auto` = per world) reaches the scenes through `SceneSettings.theme`. The store's Themes tab previews a theme on the pedestal before buying.
- **Shape Journey:** `Mode.CONQUER` rounds have no timer (`timeLimit = 0`). A round's gain is `bestPercent − startPercent`, so popping, ending the round from the pause menu (`GameSession.bank`) and conquering all keep it. `Progress.applyJourney` adds it to `SaveData.shapeProgress[id]` (capped at 100); at 100% the shape is conquered, its album sticker is added, the next shape opens and `Journey.reward(k)` coins are paid. A round that gained under 1% (and snipped no one) pays nothing, so quitting rounds can't farm coins. Progress is keyed by shape id, but unlocks follow `Journey.order`, so don't reorder it after release. `Journey.spec(k, round)` is deterministic per shape and round.
- **Level determinism:** `LevelGenerator.VERSION` (now 3, the 100 objects) is part of every seed. Any change to generator output (shapes, rival counts, goals) changes which level a player gets for a number. Bump `VERSION` only on purpose, re-run `LevelsTest`, `BalanceGateTest` and `balanceReport`, and think about saved stars.
- **Unlocks:** only shape 1 and level 1 start unlocked, in debug and release. A shape opens when the one before it is conquered (`Progress.isShapeUnlocked`); in debug, tapping a locked shape offers a test rewarded ad that opens it (`Progress.unlockShapeByAd`). For levels, `Progress.isUnlocked` = `level <= maxUnlocked || level in extraUnlocked`. Winning unlocks the next level. In debug, tapping a locked level offers a test rewarded ad that unlocks it (`Progress.unlockByAd`).
- **Ads:** the fake ad overlay exists only in `app/src/debug/.../ads/AdProvider.kt`. The release `AdProvider` reports no ads, so every ad button hides itself. Real ads must replace the release `AdProvider` (AdMob IDs are not set up yet).
- **Legal pages:** `assets/legal/privacy.html` and `terms.html` load through `WebViewAssetLoader` with JavaScript and file access off. They still contain the placeholders `[contact email]` and `[Country / State]`.
- **Save format:** `SaveData` fields all have defaults, so adding a field is backward compatible. Renaming or removing one is not.

- **R8:** release builds optimize the whole app. Don't bring back the template's `optimization.packageScope` (libraries only): with it, R8 moved the Kotlin stdlib class `CollectionsKt__MutableCollectionsJVMKt` out of its package, away from its package-private parent class, and the app crashed at startup with `IllegalAccessError`. After R8 changes, install a release APK on a device and smoke-test launch, a level, results and share.
- **Sharing:** the result card is a PNG served through `FileProvider` (`${applicationId}.files`). The send intent needs `ClipData` and `FLAG_GRANT_READ_URI_PERMISSION`, or the system chooser can't show the preview.

## Ground rules

- Keep it original: no names, art, sounds or UI copied from Paper.io / Voodoo or any other game. All art and audio are generated by our own scripts in `tools/`, and the fonts are OFL (licences in `assets/fonts`).
- UI text lives in Kotlin, not `strings.xml`.
- Release builds must not contain debug-only features. The developer panel is gated on `BuildConfig.DEBUG`, and the fake ad is in the debug source set.
- Don't commit `keystore.properties`, keystores or real ad unit IDs that are meant to stay private.

## Testing on a device

- The app must hold about 60 fps. Debug builds log `PaperGL fps=… scene=…` once a second with `Log.i`; some OEM ROMs drop `Log.d`. Read it with `adb logcat | grep PaperGL`.
- The developer panel (Settings, debug builds only) can grant coins, unlock all levels, jump to any level, set the current shape to 96% (to test a conquest in one round), open all 100 shapes, reset the daily gift and spin, and replay onboarding.
- Hard levels such as 2001 are good stress tests: 8 planes, scissor hazards and a large, spiky object (the crown).
- Debug builds also log a frame breakdown (`cpu=` and `prof=` simulation/render ms) and read `adb shell setprop debug.paper.skip <bits>` to switch draw layers off for A/B tests.
