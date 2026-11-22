# Paper Clash 2 — 3D rebuild: single-phase script

This script answers the review of 22 Nov 2026:

- "This is not the 3D playground I wanted."
- "Play the reference (Paper.io 3D, installed on the Realme) and analyse it."
- "Use Godot (free) for graphics."
- "Make the design unique."
- "Give the player a store and theme options, so earning coins and opening the store keeps them playing."
- "Deeply analyse the market games and write one single-phase script."
- "Then implement, finish, test, polish and fix without waiting."

---

## 0. One-screen summary

| Area | Decision |
|---|---|
| Playground | **Real 3D objects.** You fly over the whole surface of a closed 3D object (a puffy cube, a planet, a duck, a heart, a dice, a pumpkin…), paint it, and the object turns under you, like the reference. There are no walls: the surface has no edge. |
| Engine | The deterministic `:engine` becomes a **surface engine**. A cube-sphere grid of cells covers each object, so 4-neighbour flood fills and ribbons work unchanged. Movement uses 3D unit-vector maths, so there are no seams to cross. |
| Renderer | The existing native OpenGL ES 3.0 renderer at 60 fps, with:<br>• a lit object mesh;<br>• a GPU-baked smooth paint layer with thickness;<br>• 3D ribbons;<br>• planes that bank and pitch over the surface;<br>• a camera that rides above the plane and never spins;<br>• a mini 3D globe in the HUD. |
| Godot 4.7.2 (free) | The **3D art studio**, run as a build tool, as in our other projects:<br>• it renders every object thumbnail, theme card and store art from the engine's real meshes (exported as OBJ);<br>• the APK stays small and native;<br>• the art matches the game exactly. |
| Store and themes | The store gains a **Themes** tab: 12 worlds to buy with coins and equip.<br>• Each theme changes the sky, the floating decor, the object's material, the light and the paint gloss.<br>• Plus the existing 48 planes, 12 trails and boosters.<br>• Coins come from levels, captures, snips, the daily gift, the spin wheel, quests, achievements and the Star Road. |
| Levels | Keep **5000 levels**. A level is an object, a size, rivals, a goal and a timer. Levels 1–10 stay hand-made and are simulation-tested so a novice wins them. Only level 1 starts open; in debug, the watch-ad unlock remains. |
| Unique design | Our own identity is **"craft-paper toys in the sky"**:<br>• paper planes, not cubes;<br>• paper-craft objects with stitched seams and cut-paper paint;<br>• origami confetti;<br>• themed skies.<br>No names, art, sounds or UI from the reference. |

---

## 1. Reference analysis — Paper.io 3D (played on the Realme RMX5313, v3.5.12)

### 1.1 What each screen does

| Screen | What we saw |
|---|---|
| Home | A big rounded cube that turns, showing your saved paint. A lock bubble reads "31 / 50 ★": stars unlock the next object. A BEST % bar with a "?" ("Reach 100% to unlock a mystery reward"). PLAY. A skin cube with "+". A name field. A banner ad. Gear and No-Ads buttons. |
| Play | A camera close above your character. The cube's face fills the screen, and its edges curve away to the next face. Your land starts as a disc. Rival land is **shaped like the rival's skin** (a star, a duck). Trails are thick raised strips. Name + % tags float over players. A leaderboard (rank, %, name) sits top right. Top left: your % bar, kills and BEST. A **translucent mini cube** shows where you are on the object. |
| Death | Paint debris (small cubes) bursts out. "GAME OVER" shows a heart that counts down 3→1 with **EXTRA LIFE** (a video ad), then an interstitial ad. |
| Results | The object with your paint. Rows: "% → ★", "Kills → ★", "Total ★". **COLLECT** or **COLLECT ×3** (a video ad). Then another interstitial. |

### 1.2 Strengths to match

- The object reads as solid 3D right away.
- Paint is thick and glossy.
- The camera is smooth.
- One-thumb control.
- Instant restart.
- Progress on an object stays between runs.

### 1.3 Weaknesses to beat

- Two full-screen ads in one short session: one after death and one after Collect. One was a playable ad.
- The results screen ignored taps twice and had to be restarted.
- We died in seconds when a rival spawned close.
- There is little meta: only skins and objects.
- The store reviews complain about freezes, lost progress and running out of objects.

---

## 2. Market analysis (territory and .io games)

| Game | Loop | Meta / economy | Takeaway for us |
|---|---|---|---|
| Paper.io 2 (Voodoo) | 2D territory, endless rounds | A large skin library; daily rewards; seasonal timed events ("Collect to Win"); an update every 3 weeks | Seasonal events and a big cosmetic catalogue drive return visits |
| Paper.io 3D (Voodoo) | Territory on 3D objects | Stars unlock objects; skins; a 100% mystery reward | 3D objects are the hook, but content runs out (few objects) |
| Hole.io (Voodoo) | Timed arena, grow by eating | Skins; ~195M downloads in 19 months (Sensor Tower) | A short timed round plus cosmetics scales |
| Hole Feast / Fish Eater.io | .io with menu upgrades | Coins buy start size and speed; merging | Hybrid-casual: meta that changes play raises long-term value |
| Color Galaxy, Blobland.io, Paint Fill 3D | Paint / claim | Levels, light meta | Almost **no competitive territory game on 3D objects with deep meta**: a gap we can fill |

Hybrid-casual guidance, from GameAnalytics, Homa and the App Annie retention studies:

- Keep the core loop simple and put depth in the meta.
- Give a few unlocks early and stage new layers over days 3–7.
- Use a lucky spin, collections and daily login rewards.
- Benchmark retention for this genre is roughly D1 40–50%, D7 10–12%.

**Our answer:**
- **Core:** 3D surface territory, 60 fps, fair spawns, no ads during a round.
- **Meta that pays coins:**
  - 5000 levels with 1–3 stars;
  - the Star Road (stars → chests);
  - a sticker album of objects (collection);
  - daily gift, lucky spin, quests and achievements.
- **What coins are for:** the **store**, with themes, planes, trails and boosters, so there is always a next thing to buy.
- **Staged unlocks:**
  - themes open in the store after level 3;
  - boosters after level 5;
  - the album after the first new object.

---

## 3. Surface engine (`:engine`)

### 3.1 Grid: `surface/CubeGrid`

- An **equiangular cube-sphere** with `n` cells per face edge and `6·n²` cells in total.
- `cellOf(dir)` uses the face with the largest axis, then `u = atan(a/c)·4/π`.
- Each cell has a centre direction, 4 neighbours (built from direction maths, so seams and the 8 cube corners are handled), and its face, row and column.
- `n` comes from the level's size: `n = round(√(cells / 6))`, from 21 (2.6K cells) to 45 (12K cells).

### 3.2 Objects: `surface/Solid`, `SolidLibrary`

- An object is a **radial surface**: `point(dir) = dir · R(dir) · scale`.
- `R` comes from a 3D signed-distance shape: bisection along the ray from the object's centre, sampled once per grid vertex.
- `scale` makes the surface area equal the cell count, so 1 cell ≈ 1 world unit².
- **42 objects** in 5 categories, built from SDF primitives with smooth unions:
  - Basics: sphere, puffy cube, dice, pill, egg, gem, donut-free disc, pyramid-puff, octa-puff, drum.
  - Food: apple, pumpkin, cupcake, mushroom, peanut, lemon, cookie, onigiri, strawberry, donut-ball.
  - Animals: duck, cat head, bear head, pig, owl, chick, fish, whale, turtle, frog.
  - Things: planet (with a decorative ring), cloud, heart, star, crown-puff, bell, lantern, rocket-nose, teapot-body, trophy-cup.
  - Celestial: moon (craters), sun (rays), comet.
- Each object has a tier for difficulty and a palette hint.
- Decorations (a duck's eyes and beak, a planet's ring, a cupcake cherry) are **render-only** meshes. Paint never covers them.

### 3.3 World: `world/World` (rewritten)

- Player position: a unit direction (`x, y, z`). Heading: a unit tangent.
- **Movement per tick:**
  - `dir ← normalize(dir + heading · step / R(dir))`;
  - re-project the heading onto the new tangent plane;
  - turn toward the target heading at `turnRate`.
- Diagonal cell steps go through a shared neighbour, so ribbons stay 4-connected and can never slip through one another.
- **Rules ported from the 2D engine:**
  - leave land → ribbon;
  - re-enter → capture;
  - cross a ribbon → snip (your own ribbon pops you);
  - a plane with no land left pops;
  - power-ups: speed, shield, bomb, freeze, star;
  - Scissor Spinners patrol **great circles**;
  - respawns, revive with land handed back, the Ink Burst disc.
- **Capture on a closed surface:**
  - turn the ribbon into land;
  - find the connected regions of cells you don't own;
  - claim **every region except the largest**. On a sphere a loop has two sides; the smaller side is the inside.
- Events carry 3D positions. Dirty cells are tracked per face, so the renderer re-uploads only what changed.

### 3.4 Rivals: `ai/BotBrain` (rewritten for the surface)

- Distance fields are BFS on the cell graph: to own land, and to each rival's ribbon.
- Steering targets are directions. The bot turns by the signed angle in its tangent plane.
- **Loop plan:**
  1. Exit along the outward normal of its land.
  2. Run `L` cells.
  3. Turn 90° (left or right, whichever is roomier) and run `W` cells.
  4. Head home down the BFS gradient.
- Bots go home early when a rival comes near their ribbon (`caution`).
- Hunters chase ribbons within `chaseRange`. Collectors grab pickups.
- Mercy rivals (levels 1–10) never snip the player.
- Kept from `BotProfile`: speed, turn rate, think rate, loop size, caution, chase, noise, overreach, max ribbon length.

### 3.5 Levels

- `LevelGenerator` schedules **objects** instead of 2D shapes. Each object comes with a spin variant (random orientation), a size, rivals, a mode and a timer.
- `VERSION` is bumped to 2.
- `Handcrafted` levels 1–10 move to soft, round objects (puffy cube, sphere, apple, cloud, dice…) with mercy rivals.
- **Tests:**
  - `GridTest`: neighbours are symmetric, every cell is reached, corners are sound.
  - `WorldRulesTest`: capture, snip, self-snip, enclose, revive, no ribbon slip-through.
  - `LevelsTest`: all 5000 levels build and spawn fairly.
  - `BalanceGateTest`: a novice wins ≥97% of levels 1–5 and ≥92% of levels 6–10.
- `docs/BALANCE_REPORT.md` is regenerated.

---

## 4. Renderer (`:app/gl`)

| Layer | How |
|---|---|
| Sky | A full-screen gradient per theme, plus slowly drifting decor sprites (clouds, bubbles, stars, leaves, confetti), drawn far behind |
| Object | Each face is an `(m+1)²` vertex grid, with `m` ≈ 48 per face whatever `n` is, so the silhouette stays smooth. Normals come from neighbouring points. Lit by a key light, a fill light and a rim light, with the theme's material: paper grain, clay, candy gloss, marble, ice, wood, felt, metal. A soft dot grid gives a sense of speed. |
| Paint | The owner grid uploads into a **padded per-face atlas**: each face tile carries a 2-cell border copied from its neighbour faces. The existing B-spline bake pass runs per tile, so paint is smooth and has no seams. Three passes over the object mesh, pushed out along the normal: contact shadow, side (darker shade), and a top lit by the object's normal with gloss. This gives thick paint that follows the curvature. |
| Ribbons | Raised 3D strips: a side layer and a top layer, along the plane's path, pushed out along the surface normal |
| Planes | Origami meshes with an ink outline, oriented by the surface normal and heading. They bank into turns and hover. Each casts a blob shadow on the surface. |
| Pickups, scissors | Billboards and sprites on the surface. Scissors spin along their great circle. |
| Labels | Name + % tags as billboards |
| Camera | It rides above the plane along the surface normal at a tilt. The screen's "up" is **parallel-transported**, so the view never spins and swipe directions stay true on screen. It follows with a spring and pulls back as your ribbon and land grow. Intro: an orbit around the whole object, then a dive. Win: a pull-back orbit of the painted object. |
| Mini globe | A second small viewport (top left): the whole object with all paint, turned so the player is in front, with a pulsing dot |
| Effects | Paint-chip debris when a plane pops (sized to your colour), confetti, sparkles, a capture wave |

**Input:** the swipe direction on screen is turned into a tangent heading using the camera's right and up vectors at the plane.

**Budget:**
- 60 fps on the Realme (Mali-G57, 720p, 4× MSAA).
- Object mesh: ~15K vertices.
- No per-frame allocations.
- Level geometry is built on a worker thread, so switching levels never stalls the screen.

---

## 5. Themes and store

### 5.1 Themes (new Store tab)

12 themes. A theme sets:
- the sky gradient and its decor;
- the object material;
- the light colour;
- the paint gloss;
- the HUD accent.

| # | Theme | Price | Look |
|---|---|---|---|
| 1 | Craft Sky (default) | free | Cream paper object, blue sky with paper clouds |
| 2 | Bubblegum | 600 | Pink candy-gloss object, bubbles |
| 3 | Mint Garden | 800 | Felt-green object, floating leaves |
| 4 | Sunset Clay | 1000 | Terracotta clay, orange-violet sky |
| 5 | Deep Sea | 1200 | Pearl object, deep blue water, rising bubbles |
| 6 | Night Lights | 1500 | Navy object with glow paint, stars |
| 7 | Snow Globe | 1500 | Ice object, falling snow |
| 8 | Lemonade | 1800 | Yellow gloss object, sunbeams |
| 9 | Marble Gallery | 2000 | White marble with veins, gallery-grey sky |
| 10 | Galaxy | 2500 | Purple nebula sky, rocky moon material |
| 11 | Woodshop | 2500 | Wood grain object, warm shop light |
| 12 | Golden Hour | 4000, or the Star Road 100★ chest | Gold metal object, sunset |

- **Auto (by world)** is also selectable: it uses each world's theme.
- Equipping a theme takes effect at once on Home, in the shop preview and in levels.

### 5.2 Economy

Coin sources (same as now):

| Source | Coins |
|---|---|
| Level win | 30 + 20 per star |
| Each capture | 1–5 coins, by size |
| Each snip | 10 |
| Daily gift | 7-day ladder, up to 400 |
| Spin | Up to 500 |
| Quests | 50–200 |
| Achievements | Varies |
| Star Road chests | Varies |

- First week target: about 4,000–6,000 coins, enough for 3–4 themes or planes.
- That leaves a long tail: the Golden theme and rare planes.

---

## 6. Godot 3D art studio (`tools/godot`)

- `./gradlew :engine:exportSolids` writes every object's mesh (with decorations) to `tools/godot/meshes/*.obj`.
- The Godot project (built in code, `project/*.gd`) loads them and renders, with soft 3-point light, MSAA 8× and transparent backgrounds:
  - **object thumbnails** (Album, Levels, level sheet): 42 × 256 px, painted with 2–3 paint splats;
  - **theme cards** (Store): 12 × 512 px, each object in its theme's material and sky;
  - **Home "next object"** silhouettes.
- `pack.py` trims and converts to WebP in `app/src/main/assets/art3d/`. The UI falls back to drawn icons if a file is missing.
- Godot is not committed. `tools/godot/README.md` gives the one-line download, as in our other projects.

---

## 7. App screens touched

| Screen | Change |
|---|---|
| Home | The current level's object, whole, turning while two bots paint it. A "Next object" chip. The rest is unchanged: Star Road, gift, spin, quests, album, PLAY. |
| Game HUD | The mini globe replaces the 2D minimap. The leaderboard stays. Swipe steering is screen-relative. |
| Shop | New Themes tab with Godot cards, Buy and Equip, and a preview on the 3D pedestal |
| Album | Object stickers with Godot thumbnails, in 5 category pages |
| Levels | Each level card shows its object thumbnail |
| Results | Pull-back orbit of the painted object. The share card shows the object thumbnail and your % |

---

## 8. Execution stages (one continuous run)

1. Surface engine: grid, solids, world, capture, tests.
2. Bots, session, levels, balance gate.
3. Renderer: object, paint atlas, ribbons, planes, camera, mini globe, sky. Then Home, Play and the shop preview.
4. Themes: data, store tab, equip, save field.
5. Godot studio: mesh export, renders, pack. Then wire thumbnails into the Album, Levels and Store.
6. Realme pass:
   - fps on levels 1, 5, 20 and 2001;
   - capture and snip checks;
   - screenshots against the reference;
   - fix and polish.
7. Release build smoke test, docs (`README.md`, `CLAUDE.md`), local commit.

## 9. Acceptance checklist

- [ ] The playground is a closed 3D object that you fly all the way around. The view never spins. Swipes go where you swipe on screen.
- [ ] Paint is thick, glossy, smooth-edged and seamless across cube faces.
- [ ] 60 fps on the Realme in levels 1–20, and ≥55 on level 2001.
- [ ] Engine tests and the balance gate pass. Levels 1–10 can be won by a novice.
- [ ] The Themes tab works: buy with coins, equip, and the look changes everywhere.
- [ ] Godot-rendered thumbnails appear in the Album, Levels and Store.
- [ ] Only level 1 is open on a fresh install. Debug locked level → watch ad → unlocked.
- [ ] A release build launches, plays a level and shows results, with no debug features.

---

## 10. Phase 2: the Shape Journey (100 shapes)

The second review asked for:

- a way to play without levels, like the shape path in our iOS PaperClash project;
- about 100 shapes that unlock one by one, each after the one before it is completed;
- a new priority order: **shapes are the core feature, levels second, the shop third.**

### 10.1 Rules

| Rule | Decision |
|---|---|
| Shapes | `SolidLibrary` grows from 47 to 100 objects (53 new: bean, barrel, tetra, spinner, ice cream, macaron, bunny, panda, penguin, octopus, dino, bulb, kettle, boat, car, cactus, Earth, satellite, sunflower, snowflake, atom, hot-air balloon…). `Journey.order` starts with the puffy cube, then goes tier by tier with the 5 families taking turns. |
| Mode | `Mode.CONQUER`. No timer. A round ends when you are popped, when you end it from the pause menu (End Round), or when the shape is conquered. |
| Progress | Each round's gain (`bestPercent − startPercent`) adds to the shape's total, capped at 100%. Getting popped or ending a round keeps the gain. A round that gained under 1% pays nothing. |
| Unlocks | Only shape 1 starts open. Conquering shape *k* opens shape *k + 1*. In debug, a locked shape offers a test rewarded ad; release shows "Conquer the shape before it" and a button to play it. |
| Difficulty | `Journey.difficulty(k)` rises from 0.04 to 0.85. The first shapes have 2–3 gentle rivals (passive, then timid and builder, with mercy); later shapes have up to 8 rivals of every archetype. Power-ups start at shape 4, rivals use them from shape 21, scissor hazards appear from shape 31. Board size grows with the rival count so planes are never crowded. |
| Coins | A round pays `10 + 1.2 × gain + 8 × snips`; conquering shape *k* adds `300 + 40k`. Double coins by rewarded ad. |
| Balance | Simulated novice (`Simulator.journeyRound`): about 2 rounds for the first shapes, 4–6 rounds for late ones. `JourneyTest` checks that a novice conquers each of shapes 1–4 within 8 rounds. |

### 10.2 Screens

| Screen | Change |
|---|---|
| Dock | Shapes, Levels, Home, Shop, Quests. The Shapes tab replaces the Album. |
| Home | The current shape turning in 3D, "SHAPE k OF 100", its name, a progress strip and a big PLAY. A smaller LEVEL N button underneath keeps levels one tap away. |
| Shapes tab | The journey map: 100 cards in a 3-column grid. Conquered shapes wear a crown, the current one pulses, locked ones are silhouettes marked "???". |
| Round HUD | No timer. The goal panel shows the shape's total % and "+x% this round". |
| Pause | Resume, or End Round (keeps the gain). |
| Round result | CONQUERED!, POPPED! or ROUND OVER; the gain, an animated bar from the old total to the new one, and coins. On conquest: the crowned shape, the bonus and a "New shape unlocked!" card with NEXT SHAPE. Otherwise: an "Up next" card with the locked shape's silhouette and PLAY AGAIN. |

### 10.3 Determinism

- `LevelGenerator.VERSION` is now 3, because levels pick from 100 objects.
- `Journey.spec(k, round)` has its own salt and is deterministic per shape and round.
- Save data keys journey progress by shape id (`shapeProgress`, `shapeRounds`, `adShapes`), but unlocks follow `Journey.order`. Don't reorder it after release.

### 10.4 Acceptance checklist

- [x] 100 shapes in the journey, each exactly once, all rounds validate (`JourneyTest`).
- [x] Only shape 1 is open on a fresh install. Conquering opens the next one. Debug: locked shape → watch ad → open.
- [x] Rounds have no timer. Popped, ended and conquered rounds all keep their gain (`JourneyProgressTest`).
- [x] On the Realme: Home → PLAY → round → End Round → result; a 96% shape → conquest → NEXT SHAPE → shape 2 at 60 fps.
- [x] Levels still play from Home (LEVEL N) and the Levels tab.
