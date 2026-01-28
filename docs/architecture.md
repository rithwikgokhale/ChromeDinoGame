# Architecture Documentation

## Overview

Dino Runner follows Clean Architecture principles with a clear separation between:
1. **Core Engine** - Pure Kotlin game logic
2. **Domain Layer** - Business logic interfaces and models
3. **Data Layer** - Platform-specific implementations
4. **UI Layer** - Compose screens and ViewModels

## Module Responsibilities

### Core Engine (`core/engine/`)

The game engine is **pure Kotlin with zero Android imports**. This is intentional and provides:

- **Full unit testability** without Android instrumentation
- **Deterministic behavior** for reproducible debugging
- **Platform independence** - could run on any Kotlin target

#### Components

| File | Responsibility |
|------|----------------|
| `GameEngine.kt` | Main game loop, processes intents, coordinates updates |
| `Physics.kt` | Pure physics calculations (gravity, collision, movement) |
| `Entities.kt` | Immutable state models (Player, Obstacle, Cloud, etc.) |
| `GameConfig.kt` | Tuning constants (speeds, dimensions, thresholds) |
| `RandomSource.kt` | Injectable RNG for deterministic tests |
| `Clock.kt` | Injectable time source for deterministic tests |

### Domain Layer (`domain/`)

Defines interfaces and models that the UI layer uses.

| Package | Purpose |
|---------|---------|
| `model/` | UI-facing state models (RenderState, Settings) |
| `mapper/` | Transform EngineState → RenderState |
| `repository/` | Repository interfaces (Score, Settings) |
| `audio/` | SoundManager interface |
| `haptics/` | HapticsManager interface |

### Data Layer (`data/`)

Implements domain interfaces with Android-specific code.

| Package | Implementation |
|---------|----------------|
| `repository/` | DataStore-backed repositories |
| `audio/` | ToneGenerator-based sound |
| `haptics/` | Vibrator-based haptics |

### UI Layer (`ui/`)

Compose screens that observe state and send intents.

| Package | Contents |
|---------|----------|
| `game/` | GameScreen, GameViewModel, GameRenderer |
| `settings/` | SettingsScreen, SettingsViewModel |
| `navigation/` | NavGraph, route definitions |
| `theme/` | Material 3 theme, colors, typography |

## Data Flow

```
┌─────────────────────────────────────────────────────────────────┐
│                        User Input                                │
│                    (tap to jump/start)                          │
└─────────────────────────────┬───────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                       GameScreen                                 │
│                   (Compose UI layer)                            │
│                                                                  │
│  - Observes RenderState via collectAsState()                    │
│  - Sends GameIntent on user actions                             │
└─────────────────────────────┬───────────────────────────────────┘
                              │ GameIntent
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      GameViewModel                               │
│                                                                  │
│  - Receives intents via onIntent()                              │
│  - Runs game loop coroutine (~60 FPS)                           │
│  - Delegates to GameEngine                                       │
│  - Maps EngineState → RenderState                               │
│  - Exposes StateFlow<RenderState>                               │
└─────────────────────────────┬───────────────────────────────────┘
                              │ tick(deltaMs)
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                       GameEngine                                 │
│                   (Pure Kotlin - NO Android)                     │
│                                                                  │
│  nextState = tick(currentState, deltaMs)                        │
│                                                                  │
│  - Updates player physics (gravity, position)                   │
│  - Moves obstacles                                               │
│  - Checks collisions                                             │
│  - Spawns new obstacles                                          │
│  - Updates score and speed                                       │
└─────────────────────────────┬───────────────────────────────────┘
                              │ EngineState
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      StateMapper                                 │
│                                                                  │
│  RenderState = toRenderState(engineState, highScore)            │
│                                                                  │
│  - Extracts only UI-relevant data                               │
│  - Calculates derived values (speedFactor)                      │
│  - Adds high score from repository                              │
└─────────────────────────────┬───────────────────────────────────┘
                              │ RenderState
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      GameRenderer                                │
│                   (Compose Canvas)                               │
│                                                                  │
│  - Draws player dinosaur                                        │
│  - Draws obstacles (cacti, birds)                               │
│  - Draws ground with scrolling ticks                            │
│  - Draws clouds                                                  │
└─────────────────────────────────────────────────────────────────┘
```

## Why Engine is Pure + Deterministic

### Problem with Traditional Game Loops

Many game implementations mix:
- Platform-specific time sources
- Non-deterministic random numbers
- UI concerns

This makes testing difficult and behavior unpredictable.

### Our Solution

The engine accepts **injected dependencies**:

```kotlin
class GameEngine(
    private val randomSource: RandomSource = DefaultRandomSource()
)
```

For production:
- `DefaultRandomSource` uses `kotlin.random.Random`

For tests:
- `SeededRandomSource(seed)` produces identical sequences

### Reducer Pattern

State updates follow a functional reducer pattern:

```kotlin
fun tick(state: EngineState, deltaMs: Long): EngineState {
    // Pure function: same inputs → same outputs
    return state.copy(
        player = Physics.updatePlayer(state.player, deltaSec),
        obstacles = Physics.updateObstacles(state.obstacles, ...),
        // ... other updates
    )
}
```

Benefits:
- **Testable**: Assert on returned state
- **Debuggable**: Log state transitions
- **Time-travel**: Can replay sequences

## Dependency Injection

Hilt provides the DI graph:

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    fun provideGameEngine(randomSource: RandomSource): GameEngine {
        return GameEngine(randomSource)
    }
}
```

ViewModels receive dependencies via `@Inject constructor`:

```kotlin
@HiltViewModel
class GameViewModel @Inject constructor(
    private val gameEngine: GameEngine,
    private val scoreRepository: ScoreRepository,
    // ...
) : ViewModel()
```

## State Models

### EngineState (Internal)

Contains everything the engine needs:

```kotlin
data class EngineState(
    val phase: GamePhase,
    val worldTimeMs: Long,
    val speedPxPerSec: Float,
    val player: PlayerState,
    val obstacles: List<ObstacleState>,
    val clouds: List<CloudState>,
    val score: Int,
    val nextObstacleSpawnX: Float,
    val groundOffset: Float
)
```

### RenderState (UI-facing)

Contains only what UI needs to render:

```kotlin
data class RenderState(
    val phase: GamePhase,
    val score: Int,
    val highScore: Int,
    val playerRect: RenderRect,
    val playerIsOnGround: Boolean,
    val obstacles: List<RenderObstacle>,
    val clouds: List<RenderCloud>,
    val groundOffset: Float,
    val speedFactor: Float
)
```

This separation:
- Prevents UI from depending on engine internals
- Allows engine refactoring without UI changes
- Enables optimization of UI-specific data
