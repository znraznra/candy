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

**Candy!** (`com.znraznra.candy`) is a cozy, 100% offline 3D confectionery group-collapse puzzle game built by **znraznra**. Set inside a **Magical Fantasy Kingdom** candy parlor with a **Pastel Macaron Dream** default palette, it pairs rolling frosting hills, floating pastries, peppermint-trimmed trays, and extruded 3D candy-shop lettering with snappy cluster-crunching gameplay.

Engineered strictly to load and run smoothly even on **512 MB RAM budget devices**, **Candy!** renders every candy piece, parlor backdrop, and audio chime procedurally—delivering 60 FPS volumetric 3D depth without heavy texture packs, 3D mesh engines, or network dependencies.

---

## Features

- **10 Sculpted 3D Confections & Rotating Assortments:**
  - Includes **Cherry Jelly Beans**, **Tangerine Hard Drops**, **Sunny Lemon Drops**, **Mint Pillow Caramels**, **Royal Grape Clusters**, **Blueberry Bonbons**, **Tri-Color Candy Corn**, **Black Licorice Coils**, **Peach Gumdrop Hearts**, and **Swirl Taffies**.
  - Early stages deal 5–6 flavors for satisfying big clusters, while higher levels and Daily Challenges rotate in extra candy varieties.
- **Four Complete Game Modes:**
  - **Classic Arcade:** Level-based progression (`10×10`, scaling to `12×12` at Level 4+) with 3-star score thermometers, move budgets, leftward column-collapse, and Clean Tray bonuses.
  - **Timed Sugar Rush:** 75-second arcade sprint with continuous top refills, bonus seconds on big clusters, and up to `4x` Fever combo multipliers.
  - **Endless Relaxation:** Cozy zero-pressure parlor mode with infinite moves, smooth refills, and automatic reshuffles.
  - **Daily Puzzle Challenge:** Deterministic date-seeded daily board (`YYYY-MM-DD`) tracking 3-star ratings and best scores locally.
- **Special Power-Candies & Bespoke Combo Callouts:**
  - Crunching clusters of **5–6**, **7–8**, or **9+** candies crafts **Striped Candies** (row/column blast), **Wrapped Bonbon Bombs** (3×3 blast), and **Rainbow Sprinkle Truffles** (clears an entire flavor).
  - Escalating 3D parlor callout banners celebrate every crunch: `Tasty!` → `Sweet!` → `Yummy!` → `Sugar Rush!` → `Bonbon Blast!` → `Master Baker!`.
- **7-Day Daily Login Bonus Calendar:**
  - A Magical Fantasy visual calendar awards daily login streaks with **Candy Mallets**, **Sugar Shuffles**, **Extra Moves/Time**, and **Starter Power-Candies** stored in your Parlor Pantry.
- **Cozy Synthesized Audio & Haptics:**
  - Lifecycle-aware `CandyAudioManager` synthesizes a gentle Pastel Macaron music-box waltz (BGM) and musical pentatonic pop chimes (SFX) directly into compact PCM buffers, paired with tactile haptic feedback.
- **Themes & Accessibility:**
  - Live-switchable themes: **Pastel Macaron Dream**, **Strawberry Parlor**, **Midnight Neon Arcade**, and **High-Contrast Citrus Shop**.
  - Dedicated accessibility toggles: **Color-Blind Candy Symbols** (distinct geometric marks embossed on every candy), **High-Contrast Candy Outlines**, and **Reduced Motion**.
- **Local High Scores & Trophy Room:**
  - Room SQLite persistence tracks top scores, star ratings, daily puzzle completions, and 8 unlockable parlor achievements completely offline.

---

## How to Play

1. **Pick a Mode or Claim Daily Treats:** Choose any of the four modes on the home screen, or open the **Daily Login Calendar** to claim today's boosters and starter power-candies.
2. **Tap Connected Clusters:** Press any group of **2 or more** matching candies to preview the cluster with a 3D z-lift, then release to crunch them and earn quadratic combo points (`n * (n - 1) * 10`).
3. **Chain Power-Candies & Boosters:** Craft and trigger Striped Candies, Wrapped Bombs, and Rainbow Truffles—or activate **Mallet**, **Shuffle**, and **+5 Moves / +15s** from the booster bar.
4. **Customize Your Parlor:** Tap the **Settings** gear button (top-right or bottom menu) to toggle cozy background music, SFX, haptics, Color-Blind Mode, Reduced Motion, or switch candy shop themes.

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
