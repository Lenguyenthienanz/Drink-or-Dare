# 🍻 Drink or Dare - Ultimate Party Game

**Drink or Dare** is a modern, high-energy party game built with **Kotlin** and **Jetpack Compose**, featuring Tactile Neo-Brutalism design, multi-language support (English & Vietnamese), extensible game modes, interactive spinning wheel, and secret rounds.

---

## 🌟 Key Features

1. **Flexible Game Modes Architecture**:
   - **Party Classic**: Standard pass-the-phone Truth or Dare with Skip & Replace power-ups.
   - **Chaos Wheel (Vòng Quay Định Mệnh)**: Interactive Canvas spinning wheel with smooth deceleration physics, needle bounce, and auto-challenge reveal.
   - **Chaos Time Attack**: Fast-paced 15s turn timer with speed bonus points.
   - **Spicy Couples**: Intimate questions and bold dares for couples.
   - **Mystery Roulette**: Unpredictable card draws with instant point boosts and power tokens.
2. **Secret Round (Vòng Bí Mật)**:
   - Pseudo-randomly triggers every 3–6 turns.
   - Features a 6-card interactive grid with 3D Y-axis flip animation and categorized secret challenges.
3. **Bilingual Localization (EN / VI)**:
   - Instant language switching (🇻🇳 VI / 🇬🇧 EN) with persistent local storage.
4. **Match Length & Auto-Ranking**:
   - Configurable round limits (10, 15, 20, 30, or ∞ Unlimited) with automatic leaderboard display at match end.
5. **Tactile Neo-Brutalism Design & Audio**:
   - Spring press physics, hard drop shadows, bold borders, and custom PCM synthesized sound effects (`GameAudioManager`).

---

## 🛠️ Tech Stack & Architecture

- **UI Framework**: Jetpack Compose & Material 3.
- **Architecture**: Unidirectional Data Flow (UDF), Clean separation of Engine, Repository, Audio, and UI components.
- **Concurrency**: Kotlin Coroutines & Flow.
- **Build**: Gradle Kotlin DSL (`build.gradle.kts`), R8 code shrinking & resource minification enabled for release builds.

---

## 🚀 Getting Started

1. Clone the repository.
2. Open the project in **Android Studio**.
3. Sync Gradle and run on an Android emulator or physical device (Min SDK 24, Target SDK 37).
