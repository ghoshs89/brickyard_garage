# Brickyard Garage — Latest Verified Handoff (`v2.0.0`)

- **Version:** `versionCode = 3`, `versionName = "2.0"` (`tag: v2.0.0`)
- **APK:** `dist/BrickyardGarage.apk` (`3.6 MB`, 0 Android permissions, `minSdk 22`, `targetSdk 35`)
- **Release Cert SHA-256:** `a270bed4b0b7342a1ae5505fa6d248c12fc427bc8a2059f03b226cab08e1b533` (v1 + v2 + v3 verified — matches `v1.0.0` and `v1.1.0` for seamless upgrades)
- **Content Totals (verified by `:tools:verifyAllContent`, 0 problems):**
  - **75** story levels across **5 bays** (all 75/75 in bot difficulty bands)
  - **5** modular brick vehicles (*The Comet*, *The Trailblazer*, *The Apex*, *The Titan*, *The Volt*), **90** parts, **8** Chassis Lab blocks
  - **5** Test Tracks + **Custom Track Builder** (up to 3 courses, `ice`/`boost`/`loop`) + **4** head-to-head **Championship Cups**
  - **24** solver-proven Blueprint Puzzles (`bp-01..bp-24`)
  - **21** Gear Fix-Its (`gear-01..gear-21`, including compound stacked & one-way ratchet rigs) + Free-Build Pegboard
  - **8** Shop Contraptions (`contraption-01..contraption-08`)
  - **30/30** Endless Track Day generated rounds playable & winnable
  - Economy: **840** guaranteed story coins vs. **748** cost to buy one module per vehicle/bay slot
- **Save Schema:** `Profile.VERSION = 2` (backward-compatible with `v1` saves; `trackDayUnlock` remains `"b3-r5"`).
- **Verified Emulator Checks:**
  - `v1.1.0 → v2.0.0` `adb install -r` upgrade on `firehd10_api30` (1920×1200): passed with 0 `AndroidRuntime` errors.
  - Visual screenshot QA passed for Hub (5 Bay tabs), Levels (5 Bay tabs), Contraptions list, Cups, Shop Manual (Obstacles & Gears), Brick Bench (Parts / Chassis Lab / Gearbox), Custom Track Builder, and Free-Build Gear Pegboard.
- **Brand & Privacy Hygiene:** Clean grep across `app/src`, `engine/src`, `tools/src`, `content`, `README.md`, and `docs/*.md` (only `tools/Main.java`'s ban-check line references trademarked words).
