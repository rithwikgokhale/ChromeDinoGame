# Dino Runner Kotlin

A production-quality Android endless runner game inspired by the Chrome Dino game, built with modern Android development best practices.

## Why This Project Demonstrates Engineering Quality

This project showcases several key software engineering principles:

1. **Clean Architecture**: Clear separation between pure game logic (engine), domain layer, data layer, and UI
2. **Deterministic Game Engine**: Pure Kotlin engine with no Android dependencies, making it fully testable
3. **MVVM Pattern**: ViewModel orchestrates game state while UI remains passive
4. **Dependency Injection**: Hilt provides clean DI throughout the app
5. **Comprehensive Testing**: Unit tests for physics, collision, and game state transitions
6. **Build Hygiene**: ktlint + detekt for consistent code quality
7. **CI/CD Ready**: GitHub Actions workflow for automated testing

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                         UI Layer                                 │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────┐  │
│  │  GameScreen  │  │SettingsScreen│  │   Canvas Renderer    │  │
│  └──────┬───────┘  └──────────────┘  └──────────────────────┘  │
│         │ observes                                               │
│  ┌──────▼───────┐                                               │
│  │  GameViewModel│◄──────── intents (Jump, Pause, etc.)        │
│  └──────┬───────┘                                               │
└─────────┼───────────────────────────────────────────────────────┘
          │ calls
┌─────────▼───────────────────────────────────────────────────────┐
│                       Domain Layer                               │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────┐  │
│  │  StateMapper │  │  Repositories│  │   Sound/Haptics      │  │
│  │              │  │  (interfaces)│  │   (interfaces)       │  │
│  └──────────────┘  └──────────────┘  └──────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
          │ uses
┌─────────▼───────────────────────────────────────────────────────┐
│                    Core Engine (Pure Kotlin)                     │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────┐  │
│  │  GameEngine  │  │   Physics    │  │      Entities        │  │
│  │  (tick loop) │  │  (gravity,   │  │  (Player, Obstacle,  │  │
│  │              │  │   collision) │  │   Cloud, etc.)       │  │
│  └──────────────┘  └──────────────┘  └──────────────────────┘  │
│  ┌──────────────┐  ┌──────────────┐                            │
│  │ RandomSource │  │    Clock     │  ◄─── Injectable for tests │
│  │  (seedable)  │  │ (controllable│                            │
│  └──────────────┘  └──────────────┘                            │
└─────────────────────────────────────────────────────────────────┘
```

### Why Engine is Pure + Deterministic

The game engine contains **zero Android imports**. This provides:

- **100% unit testable** without Android instrumentation
- **Deterministic** behavior with seeded random sources
- **Portable** logic that could run on any Kotlin platform
- **Easy debugging** - same inputs always produce same outputs

## How to Run

### Prerequisites
- Android Studio Hedgehog or newer
- JDK 17
- Android SDK 34

### Building

```bash
# Clone the repository
git clone https://github.com/rithwikgokhale/ChromeDinoGame.git
cd ChromeDinoGame

# Build the project
./gradlew assembleDebug

# Install on connected device/emulator
./gradlew installDebug
```

### Running Quality Checks

```bash
# Run all tests
./gradlew test

# Run ktlint
./gradlew ktlintCheck

# Run detekt
./gradlew detekt

# Run all quality gates (what CI runs)
./gradlew test ktlintCheck detekt assembleDebug
```

## How to Play

1. **Start**: Tap anywhere on the screen to begin
2. **Jump**: Tap while running to jump over obstacles
3. **Pause**: Tap the pause button (top-left during gameplay)
4. **Settings**: Access from the gear icon when not playing

### Gameplay Mechanics

- **Score**: Increases with distance traveled
- **Speed**: Gradually increases as you play
- **Obstacles**: Dodge cacti and birds at different heights
- **High Score**: Automatically saved between sessions

## Testing Strategy

### Unit Tests (`./gradlew test`)

| Area | What's Tested |
|------|---------------|
| `GameEngine` | State transitions, tick behavior, determinism |
| `Physics` | Gravity, jump impulse, ground collision |
| `AABB` | Collision detection accuracy |
| `StateMapper` | Engine-to-UI state transformation |

### Determinism Testing

Tests use `SeededRandomSource` to ensure:
- Same seed produces identical obstacle patterns
- Game behavior is reproducible for debugging
- Edge cases can be reliably tested

## Project Structure

```
app/src/main/java/com/rithwik/dinorunner/
├── core/engine/          # Pure Kotlin game logic
│   ├── GameEngine.kt     # Main game loop
│   ├── Physics.kt        # Physics calculations
│   ├── Entities.kt       # State models
│   ├── GameConfig.kt     # Tuning constants
│   ├── RandomSource.kt   # Seedable RNG
│   └── Clock.kt          # Injectable time
├── domain/
│   ├── model/            # UI-facing models
│   ├── mapper/           # State transformation
│   ├── repository/       # Repository interfaces
│   ├── audio/            # Sound interface
│   └── haptics/          # Haptics interface
├── data/
│   ├── repository/       # DataStore implementations
│   ├── audio/            # Android sound impl
│   └── haptics/          # Android haptics impl
├── ui/
│   ├── game/             # Game screen + ViewModel
│   ├── settings/         # Settings screen
│   ├── navigation/       # Nav graph
│   └── theme/            # Material 3 theme
└── di/                   # Hilt modules
```

## Demo Script (2-3 minutes)

### For Recruiters/Technical Review

1. **Show Architecture** (30 sec)
   - Open `core/engine/` - note zero Android imports
   - Show `GameEngine.kt` - pure reducer pattern

2. **Show Tests** (45 sec)
   - Run `./gradlew test`
   - Open `GameEngineTest.kt` - determinism test
   - Show seeded random produces same results

3. **Show Game Loop** (30 sec)
   - Open `GameViewModel.kt`
   - Show how ticks drive engine updates
   - Show intent handling

4. **Run the App** (30 sec)
   - Play a few rounds
   - Show pause/resume
   - Show settings

5. **Show Quality Gates** (15 sec)
   - Run `./gradlew ktlintCheck detekt`
   - Show CI workflow file

## Tech Stack

| Category | Technology |
|----------|------------|
| Language | Kotlin 1.9 |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture |
| DI | Hilt |
| Persistence | DataStore Preferences |
| Async | Coroutines + Flow |
| Testing | JUnit + MockK + Turbine |
| Linting | ktlint + detekt |
| CI | GitHub Actions |

## Configuration

### Game Tuning (`GameConfig.kt`)

| Parameter | Value | Description |
|-----------|-------|-------------|
| `INITIAL_SPEED` | 350 px/s | Starting movement speed |
| `MAX_SPEED` | 800 px/s | Maximum speed cap |
| `JUMP_VELOCITY` | -850 px/s | Jump impulse (negative = up) |
| `GRAVITY` | 2800 px/s² | Downward acceleration |
| `HITBOX_SHRINK_FACTOR` | 0.8 | Forgiving collision boxes |

## License

MIT License - See LICENSE file for details.

## Author

Built by Rithwik Gokhale as a demonstration of Android engineering best practices.
