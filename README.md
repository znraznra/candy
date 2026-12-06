<div align="center">

<img src="app/src/main/res/drawable/candy_bonbon_icon_1796548738344.jpg" width="96" height="96" alt="Candy! App Icon" />

# Candy!

**A 100% offline, cozy 3D confectionery puzzle game for Android.**

[![Platform](https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-3DDC84?style=flat-square&logo=android&logoColor=white)](https://github.com/znraznra/candy)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://github.com/znraznra/candy)
[![RAM Budget](https://img.shields.io/badge/RAM%20Budget-512MB%20Optimized-EC407A?style=flat-square)](#low-memory-architecture)
[![Offline](https://img.shields.io/badge/Mode-100%25%20Offline-7E57C2?style=flat-square)](#privacy--permissions)
[![License: MIT](https://img.shields.io/badge/License-MIT-F59E0B?style=flat-square)](LICENSE)

</div>

---

## Official Download Notice

> **Important:** **GitHub Releases** (`https://github.com/znraznra/candy/releases`) is the **sole official download source** for **Candy!**.
> There is **no other official place** (no third-party APK mirrors, app stores, or external sites) authorized to distribute **Candy!**. Always verify releases come directly from `znraznra/candy`.

---

## About

**Candy!** (`com.znraznra.candy`) is a cozy, 100% offline 3D confectionery line-sliding puzzle game built by **znraznra**, inspired by classic **Super Candy Cruncher** arcade puzzles. Set inside a **Magical Fantasy Kingdom** candy parlor with a **Pastel Macaron Dream** default palette, it pairs rolling frosting hills, floating pastries, peppermint-trimmed trays, and extruded 3D candy-shop lettering with fast, strategic 6×6 row-and-column sliding gameplay.

Engineered strictly to load and run smoothly even on **512 MB RAM budget devices**, **Candy!** renders every candy piece, parlor backdrop, and audio chime procedurally—delivering 60 FPS volumetric 3D depth without heavy texture packs, 3D mesh engines, or network dependencies.

---

## Features

- **Classic Super Candy Cruncher 6×6 Sliding Mechanics:**
  - Tap or swipe any candy (or segment of candies) in the same row or column as the open space to slide them into alignment.
  - Complete a full horizontal row or vertical column of **6 matching candies** to crunch the line, score combos, and decrement your **"To Go"** counter!
- **10 Sculpted 3D Confections, Wildcards & Black Licorice Blockers:**
  - Features **Cherry Jelly Beans**, **Tangerine Hard Drops**, **Sunny Lemon Drops**, **Mint Pillow Caramels**, **Royal Grape Clusters**, **Blueberry Bonbons**, **Tri-Color Candy Corn**, **Peach Gumdrop Hearts**, **Swirl Taffies**, and **Black Licorice Coils** (unmatchable obstacles introduced in higher stages).
  - **Rainbow Sprinkle Truffles** act as Wildcards matching any candy flavor in a row or column, while **Striped** and **Wrapped** power-candies blast extra lines and clear adjacent Black Licorice blockers.
- **Four Complete Game Modes:**
  - **Classic Arcade:** Level-based `6×6` progression (`To Go` lines objective) against an animated burning **Red Licorice Fuse Timer**, introducing extra candy flavors and Black Licorice obstacles as you climb levels.
  - **Timed Sugar Rush:** 75-second arcade sprint where every crunched line feeds extra seconds back onto the Red Licorice timer and builds up to `4x` Fever multipliers.
  - **Endless Relaxation:** Cozy zero-timer `6×6` candy sliding parlor with infinite play.
  - **Daily Puzzle Challenge:** Deterministic date-seeded `6×6` daily puzzle (`YYYY-MM-DD`) with a fixed slide budget and 3-star local records.
- **Escalating Parlor Callouts & Boosters:**
  - Celebrates crunches and multi-line chains with 3D banners (`Tasty!` → `Sweet!` → `Yummy!` → `Sugar Rush!` → `Bonbon Blast!` → `Master Baker!`) and tactical **Mallet**, **Shuffle**, and **+15s / +10 Slides** boosters.
- **7-Day Daily Login Bonus Calendar:**
  - A Magical Fantasy visual calendar awards daily login streaks with **Candy Mallets**, **Sugar Shuffles**, **Extra Boosts**, and **Starter Power-Candies** stored in your Parlor Pantry.
- **Cozy Synthesized Audio & Haptics:**
  - Lifecycle-aware `CandyAudioManager` synthesizes a gentle Pastel Macaron music-box waltz (BGM) and crisp slide/crunch chimes (SFX) directly into compact PCM buffers, paired with tactile haptic feedback.
- **Themes & Accessibility:**
  - Live-switchable themes: **Pastel Macaron Dream**, **Strawberry Parlor**, **Midnight Neon Arcade**, and **High-Contrast Citrus Shop**.
  - Dedicated accessibility toggles: **Color-Blind Candy Symbols** (distinct geometric marks embossed on every candy), **High-Contrast Candy Outlines**, and **Reduced Motion**.
- **Local High Scores & Trophy Room:**
  - Room SQLite persistence tracks top scores, star ratings, daily puzzle completions, and 8 unlockable parlor achievements completely offline.

---

## How to Play

1. **Pick a Mode or Claim Daily Treats:** Choose any of the four modes on the home screen, or open the **Daily Login Calendar** to claim today's boosters and starter power-candies.
2. **Slide Rows & Columns:** Tap or swipe any candy in the same row or column as the empty space to slide that line of candies into the gap.
3. **Complete Full Lines of 6:** Align 6 matching candies horizontally or vertically (using **Rainbow Truffle** wildcards when handy, and routing around **Black Licorice** blockers) to crunch the line before the **Red Licorice Fuse** burns out!
4. **Use Boosters & Customize Your Parlor:** Smash pesky Black Licorice with the **Mallet**, scramble with **Shuffle**, add **+15s** to the licorice fuse, or open **Settings** to customize audio, haptics, Color-Blind Mode, or themes.

---

## Privacy & Permissions

- **100% Offline, Zero Permissions Needed:** Requires no internet, storage, location, camera, contacts, or notification permissions.
- **Zero Tracking:** No analytics SDKs, ads, accounts, or external servers. All high scores, trophies, daily login streaks, and preferences remain strictly on-device in Room SQLite and `SharedPreferences`.

---

## Low-Memory Architecture

| Component | Implementation | Memory Strategy |
| :--- | :--- | :--- |
| **3D Candy Rendering** | Procedural Compose `Canvas` + `graphicsLayer` 3D tilt | Volumetric radial shaders & painter's-algorithm layering; zero large bitmap sheets |
| **3D Typography** | Multi-pass `Paint` outline/gradient renderer (`Candy3DText`) | Cached `Typeface` & `Paint` objects; zero per-frame allocations |
| **Audio Engine** | Procedural PCM synth (`CandyAudioManager`) | Tiny 22.05 kHz buffers (~32 KB) with no MP3/WAV asset bloat |
| **Particle System** | Pooled `CandyParticle` & `FloatingScorePopup` lists | Strictly capped active particle count (`<= 48`) for 60 FPS on 512 MB RAM devices |
| **Local Persistence** | Room SQLite (`AppDatabase`) + `SharedPreferences` | Lightweight indexed tables & reactive `StateFlow` queries |
| **APK Optimization** | Unused network/cloud SDKs disabled in Gradle | Minimal APK size and fast cold start |

---

## Build from Source

### Prerequisites
- JDK 11+ (JDK 21 recommended for CI/Gradle 9)
- Android SDK (`compileSdk 36`, `minSdk 24`)

### Commands

```bash
# Clone the official repository
git clone https://github.com/znraznra/candy.git
cd candy

# Run JVM unit tests
./gradlew :app:testDebugUnitTest

# Build debug APK
./gradlew :app:assembleDebug

# Build signed release APK (requires a keystore with alias "upload")
export KEYSTORE_PATH=/path/to/my-upload-key.jks   # defaults to ./my-upload-key.jks
export STORE_PASSWORD=your_store_password
export KEY_PASSWORD=your_key_password
./gradlew :app:assembleRelease
```

On Windows:

```bat
gradlew.bat :app:testDebugUnitTest
gradlew.bat :app:assembleDebug
```

---

## License

Licensed under the [MIT License](LICENSE) © 2026 **znraznra**.
