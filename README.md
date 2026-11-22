# Paper Clash 2

An original territory-capture game for Android by NG Studio.

You fly a paper plane over the whole surface of a 3D object. Leave your land and a ribbon trails behind you. Fly back in, and everything your loop cuts off becomes yours. Snip a rival's ribbon to pop them, and keep your own ribbon safe.

Everything is played on a 3D object: a puffy cube, a duck, a ringed planet, a cupcake, a robot and 95 more.

The game has three parts, in this order of importance:

1. **Shape Journey** (the main mode): 100 shapes that open one by one. Rounds have no timer, and the land you gain in each round adds up on that shape. At 100% the shape is conquered, you get a coin bonus and the next shape opens.
2. **Levels:** 5000 levels across 100 worlds, with goals, timers and stars.
3. **Shop:** planes, ribbons, boosters and 12 playground themes, bought with the coins you earn.

## Features

- **Shape Journey:** 100 shapes, from soft and easy (a puffy cube, a bubble) to spiky and crowded. Rivals, power-ups and scissor hazards arrive as you go. The Shapes tab is the journey map: conquered shapes wear a crown, the next ones are silhouettes. Leaving a round from the pause menu keeps what you gained.
- **5000 deterministic levels.** Levels 1–10 are handcrafted so a new player wins them. A headless simulator checks that a novice wins levels 1–5 at least 97% of the time and levels 6–10 at least 92%. After that the difficulty rises slowly in a saw-tooth curve, with a boss level every 50.
- **Seven modes:** Conquer (the journey), Claim, Coin Rush, Knockout, Dominate, Survive and Boss.
- **Pickups and hazards:** power-ups (speed, shield, bomb, freeze, star) and scissor hazards.
- **Rival AI** with distinct personalities: passive, timid, builder, hunter, trickster, and two bosses. Early rivals play gently.
- **A real 3D playground (custom OpenGL ES 3.0 renderer):**
  - 100 closed 3D objects built from signed-distance shapes, with ornaments (eyes, beaks, stems, a planet's ring). You fly all the way round them; there are no walls.
  - Thick, glossy paint baked on the GPU and seamless across the object, with patterns and a capture wave; raised ribbons in 12 styles.
  - Origami planes with ink outlines that bank and follow the surface; a camera that rides above you without spinning; a mini globe in the HUD; themed skies.
  - It runs at 60 fps on a Realme RMX5313 with 8 planes.
- **Themes store:** 12 playground themes (Craft Sky, Bubblegum, Mint Garden, Sunset Clay, Deep Sea, Night Lights, Snow Globe, Lemonade, Marble Gallery, Galaxy, Woodshop, Golden Hour) to buy with coins and equip, plus world themes. Each changes the sky, its floating decor, the object's material and the light.
- **Meta game:**
  - 48 plane skins, 12 ribbon styles and boosters.
  - Daily gift, lucky spin, quests and achievements.
  - The Star Road chest track, and shareable result cards (a 3D snapshot of your painted object).
- **App screens:**
  - Splash; onboarding with no Skip button; a home screen with a live 3D showcase and a five-tab dock.
  - Settings with sound, music, vibration, graphics quality, reduce motion, colour-assist patterns, controls and a left-handed mode.
  - Game-themed Privacy Policy and Terms pages, loaded from `assets/legal`.
- **Original assets only.** All art, sound effects and music come from the scripts in `tools/`: the object thumbnails and theme cards are rendered from the game's own meshes with Godot 4.7.2 (`tools/godot`). The fonts are Baloo 2 and Fredoka, both under the SIL Open Font License.

## Build

Requirements: Android Studio (or a JDK 21 install) and the Android SDK (compile SDK 37, minimum SDK 24).

```sh
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"   # macOS + Android Studio
./gradlew :app:assembleDebug      # app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:assembleRelease    # app/build/outputs/apk/release/app-release.apk (R8)
./gradlew :engine:test            # rules, all 5000 levels, the 100-shape journey, balance gate
```

Release builds are signed with the debug key until you add `keystore.properties` in the project root. The file is git-ignored:

```properties
storeFile=../keys/paperclash2.jks
storePassword=…
keyAlias=paperclash2
keyPassword=…
```

### Debug and release builds

| | Debug | Release |
|---|---|---|
| Unlocked at start | Shape 1 and level 1 only | Shape 1 and level 1 only |
| Tapping a locked shape | Test rewarded-ad dialog; watching opens the shape | "Conquer the shape before it" and a button to play it |
| Tapping a locked level | Test rewarded-ad dialog; watching unlocks the level | "Beat level N first" |
| Ad buttons (revive, double coins, extra spin, quest reroll, skin unlock) | A fake ad screen | Hidden until a real ad network is added |
| Developer panel (Settings) | Coins, unlock all, jump to a level, current shape to 96%, open all shapes, reset daily, FPS counter, replay onboarding | Stripped by R8 |

## Project layout

```
engine/                 Pure Kotlin game core: 3D surface grid and objects, rules, levels, AI, simulator (JVM tests)
app/src/main/java/…/
  gl/                   OpenGL renderer: 3D object, paint bake, ribbons, planes, sprites, camera
  game/                 Scenes (play, showcase, store pedestal), themes, skins, palettes, HUD state
  ui/                   Compose screens and components
  data/                 Save file, progress, quests, achievements
  audio/                Sound effects, music, haptics
  ads/                  Ad interface (fake ad in src/debug, empty provider in src/release)
app/src/main/assets/    legal HTML, music, sfx, textures, 3D art (art3d), OFL font copies
tools/art, tools/audio  Asset generators (Python)
tools/godot             3D art studio: renders object thumbnails and theme cards (Godot 4.7.2)
art/store/              Play Store icon (512) and feature graphic (1024×500)
docs/BALANCE_REPORT.md  Output of ./gradlew :engine:balanceReport
PAPER_CLASH_3D_SCRIPT.md  The 3D design and build plan (reference and market analysis)
MASTER_BUILD_SCRIPT.md  The original design and build plan
```

`CLAUDE.md` has the architecture notes and conventions.

## Before publishing

1. **Legal pages.** Replace `[contact email]` and `[Country / State]` in `app/src/main/assets/legal/privacy.html` and `terms.html`. Host the privacy policy at a public URL for the Play Console.
2. **Signing.** Create an upload keystore and `keystore.properties` (see above). Use Play App Signing.
3. **Ads.** Add the AdMob SDK and your app and ad-unit IDs, and implement them in `app/src/release/java/…/ads/AdProvider.kt`; the `AdService` interface and placements already exist. When ads go in:
   - Update the Privacy Policy, which currently says "No ads, no purchases" and that no advertising ID is used.
   - Update the Play Data safety form.
   - Add a consent flow (UMP) for regions that need it.
4. **Store listing.** Use `art/store/play_icon_512.png` and `art/store/feature_graphic_1024x500.png`, and take phone screenshots from a release build.
5. **Content rating.** Fill in the IARC questionnaire: cartoon competition, no violence or gore. Choose a target audience; if it includes children, the Families policy applies to any ad SDK.
6. Run `./gradlew :engine:test -Pseeds=200` and smoke-test a release build on a real device.
