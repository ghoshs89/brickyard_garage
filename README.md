# Brickyard Garage

An offline match-3 and modular brick-car building game for Android and Amazon Fire tablets, designed for a young builder who loves cars and brick engineering.

Solve puzzle boards to earn stars, restore Grandpa Bo's **five garage bays**, customize **five modular brick vehicles**, build custom tracks with stunt loops, race live head-to-head **Championship Cups**, and master **Blueprints**, **Compound & Ratchet Gear Fix-Its**, and **Shop Contraptions** — all completely offline with zero permissions.

- **Latest release (`v2.0.0`, `versionCode 3`):** download from [GitHub Releases](https://github.com/ghoshs89/brickyard_garage/releases) or grab `dist/BrickyardGarage.apk`.
- **Install & Fire tablet Kids profile guide:** see [INSTALL.md](INSTALL.md).
- **Zero permissions:** no internet, accounts, ads, purchases, lives, or level timers.
- **Docs:** [Plan](docs/PLAN.md) · [Roadmap](docs/ROADMAP.md) · [Dev Log](docs/DEVLOG.md) · [Latest Verified Handoff](docs/HANDOFF.md).

## What's New in `v2.0.0`

- **2 New Garage Bays & Vehicles (75 Story Levels total):**
  - **Bay 4 — Heavy Construction & Crane Bay:** unlock **The Titan** (*6×6 Monster Brick Hauler*) and **Frost Ice** (`1–2` layer translucent ice cracked by direct or adjacent matches).
  - **Bay 5 — Speed Lab & Rocket Strip:** unlock **The Volt** (*Twin-Jet Rocket Dragster*) and **Magnet Coils** (`2`-hit energized coils firing a 4-way cross zap on clear, triggering chain zaps!).
- **Brick Chassis Lab & 2-Gear Transmission:**
  - Snap up to 6 buyable modular **Chassis Blocks** onto each vehicle (`Speed`, `Grip`, `Boost`, and **`Weight`** trade-offs — heavier cars track straight on Frost Ice!).
  - Tune each car's live **Drive → Wheel Gearbox** (`8T`/`16T`/`24T`) trading hill/mud torque vs. straight/boost top speed.
- **Custom Track Builder & Head-to-Head Championship Cups:**
  - Build and save up to **3 custom courses** (`Straight`, `Jump Ramp`, `Mud Pit`, `Steep Hill`, plus unlockable **Ice Sheet**, **Boost Pad**, and full 360° **Stunt Loop**) with auto-computed Gold/Silver/Bronze par times.
  - Compete in **4 multi-stage Championship Cups** racing live head-to-head against **Grandpa Bo**, **Juno**, and **Sprocket** rival builds!
- **Expanded Logic Suite:**
  - **24 solver-proven Blueprint Puzzles** (`bp-01..bp-24`) with visible refill queues, unlimited Undo, and **3-tier Progressive Hints** (`Nudge → Clue → Exact Step`).
  - **21 Gear Fix-Its** (`gear-01..gear-21`) adding **coaxial compound stacked gears** (`×4`, `×6`, `×9`, `¼×`, `⅙×`) and **one-way ratchets**, plus 3-tier hints and the **Free-Build Gear Pegboard**.
  - **8 Shop Contraptions** (`contraption-01..contraption-08`): deterministic pin, flip-switch, and heavy-ball pressure-plate rolling-ball puzzles verified by exhaustive bitmask solver.
- **Quality-of-Life & Safe-Failure Fixes:**
  - **`1×` / `1.6×` Fast Animation toggle** in the match-3 top bar (persisted in save profile).
  - **1-move Story Rewind** on every Story & Track Day run.
  - **"Peek at Board"** button + **Run Highlights** (`power-ups built · combos · obstacles · max chain`) on the Loss/Win cards.
  - Expanded **Grandpa Bo's Shop Manual** with an **Obstacles & Gears** tab.
- **Seamless `v1.1.0 → v2.0.0` save migration:** profile schema `version: 2` automatically upgrades `v1` saves with zero data loss and keeps `trackDayUnlock` at `b3-r5`.

## Screenshots (`v2.0`)

| Garage Hub (5 Bays) | Brick Chassis Lab | Gearbox Tuner |
|---|---|---|
| ![Garage Hub v2](docs/screenshots/hub_v2.png) | ![Chassis Lab](docs/screenshots/chassis_lab_v2.png) | ![Gearbox Tuner](docs/screenshots/gearbox_v2.png) |

| Custom Track Builder | Shop Manual (Obstacles & Gears) | Free-Build Gear Pegboard |
|---|---|---|
| ![Track Builder](docs/screenshots/track_builder_v2.png) | ![Shop Manual v2](docs/screenshots/manual_v2.png) | ![Gear Pegboard](docs/screenshots/gear_pegboard_v2.png) |

## Build

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17
./gradlew :engine:test          # 58 engine unit tests
./gradlew :tools:verifyAllContent # full content, solver & difficulty gate
./gradlew :app:distApk          # signed release APK -> dist/BrickyardGarage.apk (runs gate first)
```

## Content tools

```bash
python3 scripts/gen/levels.py                        # 75 story levels + campaign (edit scripts, not JSON)
python3 scripts/gen/garage.py                        # 5 bays, 5 vehicles, 90 parts, 5 tracks, chassis blocks, cups
python3 scripts/gen/gears.py                         # 21 gear puzzles (compound stacks & ratchets)
python3 scripts/gen/contraptions.py                  # 8 contraption rigs
./gradlew :tools:run --args="tune content"           # set move limits from 600 bot runs per level
./gradlew :tools:run --args="forge content"          # search for solver-proven Blueprints
./gradlew :tools:run --args="gears content"          # prove gear puzzles, record witnesses
./gradlew :tools:run --args="contraptions content"   # exhaustively prove contraptions, record witnesses
./gradlew :tools:run --args="trace content b4-04"    # watch the bot play a level
```

## Emulator test hook

```bash
adb shell am start -n com.brickyard.garage/com.brickyard.app.MainActivity \
  --ez autopilot true --ei autopilotLevels 5 --ef autopilotSpeed 6
```

Plays hint moves, repairs, retries, and skips conversations, logging to logcat tag `BrickyardAuto`. Reachable only via an `adb` intent extra.
