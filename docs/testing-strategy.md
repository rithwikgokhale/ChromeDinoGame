# Testing Strategy Documentation

## Overview

This document describes the testing approach for Dino Runner, emphasizing **determinism** and **pure function testing** enabled by the engine's architecture.

## Test Categories

### 1. Unit Tests (Pure Kotlin)

Location: `app/src/test/java/com/rithwik/dinorunner/`

| Test Class | Coverage |
|------------|----------|
| `GameEngineTest` | State transitions, tick behavior, determinism |
| `PhysicsTest` | Gravity, jump, collision, movement |
| `AABBTest` | Collision detection accuracy |
| `StateMapperTest` | Engine-to-UI state transformation |

### 2. What's NOT Tested

- UI rendering (Compose previews serve as visual tests)
- Android platform integration (DataStore, haptics, sound)
- Navigation flows

## Determinism Strategy

### Problem

Games typically have non-deterministic elements:
- System time for delta calculations
- Random number generation for spawns
- Frame timing variations

This makes testing unreliable - the same test might pass or fail randomly.

### Solution: Injectable Dependencies

The engine accepts injected implementations:

```kotlin
class GameEngine(
    private val randomSource: RandomSource = DefaultRandomSource()
)
```

For tests, we inject deterministic versions:

```kotlin
@Before
fun setUp() {
    randomSource = SeededRandomSource(12345L)
    engine = GameEngine(randomSource)
}
```

## Seeded Random Source

### Implementation

```kotlin
class SeededRandomSource(seed: Long) : RandomSource {
    private val random = Random(seed)
    
    override fun nextFloat(): Float = random.nextFloat()
    override fun nextInt(from: Int, until: Int): Int = random.nextInt(from, until)
}
```

### Usage in Tests

```kotlin
@Test
fun `deterministic with same seed produces same results`() {
    val engine1 = GameEngine(SeededRandomSource(SEED))
    val engine2 = GameEngine(SeededRandomSource(SEED))
    
    var state1 = engine1.start(EngineState.initial())
    var state2 = engine2.start(EngineState.initial())
    
    repeat(100) {
        state1 = engine1.tick(state1, 16L)
        state2 = engine2.tick(state2, 16L)
    }
    
    assertEquals(state1.score, state2.score)
    assertEquals(state1.obstacles.size, state2.obstacles.size)
}
```

### Verification

Two engines with the same seed:
- Spawn obstacles at identical positions
- Produce identical scores
- Have identical state after N frames

Two engines with different seeds:
- Produce different obstacle patterns
- Are both valid but divergent

## Test Categories Detail

### GameEngine Tests

#### State Transitions

```kotlin
@Test
fun `start transitions from Ready to Running`() {
    val initial = EngineState.initial()
    val started = engine.start(initial)
    assertEquals(GamePhase.RUNNING, started.phase)
}

@Test
fun `pause transitions Running to Paused`() {
    val running = EngineState.initial().copy(phase = GamePhase.RUNNING)
    val paused = engine.pause(running)
    assertEquals(GamePhase.PAUSED, paused.phase)
}
```

#### Tick Behavior

```kotlin
@Test
fun `tick does not modify state when not Running`() {
    val ready = EngineState.initial()
    val afterTick = engine.tick(ready, 16L)
    assertEquals(ready, afterTick)
}

@Test
fun `tick increases world time`() {
    val running = EngineState.initial().copy(phase = GamePhase.RUNNING)
    val afterTick = engine.tick(running, 16L)
    assertEquals(16L, afterTick.worldTimeMs)
}
```

#### Collision Detection

```kotlin
@Test
fun `collision triggers GameOver`() {
    val obstacle = ObstacleState(
        x = GameConfig.PLAYER_START_X,  // Same x as player
        y = playerY,
        // ...
    )
    val state = runningState.copy(obstacles = listOf(obstacle))
    val afterTick = engine.tick(state, 16L)
    assertEquals(GamePhase.GAME_OVER, afterTick.phase)
}
```

### Physics Tests

#### Gravity

```kotlin
@Test
fun `gravity accelerates falling player`() {
    val player = PlayerState(y = 100f, velocityY = 0f, isOnGround = false)
    val updated = Physics.updatePlayer(player, 0.016f)
    assertTrue(updated.velocityY > 0)  // Falling
    assertTrue(updated.y > player.y)   // Moved down
}
```

#### Jump

```kotlin
@Test
fun `jump applies upward velocity`() {
    val grounded = PlayerState(y = groundY, velocityY = 0f, isOnGround = true)
    val jumped = Physics.jump(grounded)
    assertEquals(GameConfig.JUMP_VELOCITY, jumped.velocityY)
    assertFalse(jumped.isOnGround)
}

@Test
fun `jump does nothing when in air`() {
    val airborne = PlayerState(y = 200f, velocityY = -100f, isOnGround = false)
    val jumped = Physics.jump(airborne)
    assertEquals(airborne, jumped)  // Unchanged
}
```

### AABB Tests

```kotlin
@Test
fun `overlapping boxes intersect`() {
    val box1 = AABB(0f, 0f, 50f, 50f)
    val box2 = AABB(25f, 25f, 50f, 50f)
    assertTrue(box1.intersects(box2))
}

@Test
fun `touching edges do not intersect`() {
    val box1 = AABB(0f, 0f, 50f, 50f)
    val box2 = AABB(50f, 0f, 50f, 50f)  // Adjacent, not overlapping
    assertFalse(box1.intersects(box2))
}
```

### StateMapper Tests

```kotlin
@Test
fun `maps phase correctly`() {
    val engineState = createState(phase = GamePhase.RUNNING)
    val renderState = StateMapper.toRenderState(engineState, highScore = 100)
    assertEquals(GamePhase.RUNNING, renderState.phase)
}

@Test
fun `calculates speed factor correctly`() {
    val midSpeed = (GameConfig.INITIAL_SPEED + GameConfig.MAX_SPEED) / 2f
    val state = createState(speed = midSpeed)
    val render = StateMapper.toRenderState(state, 0)
    assertEquals(0.5f, render.speedFactor, 0.01f)
}
```

## Running Tests

### Command Line

```bash
# Run all tests
./gradlew test

# Run specific test class
./gradlew test --tests "com.rithwik.dinorunner.core.engine.GameEngineTest"

# Run with verbose output
./gradlew test --info
```

### IDE

- Right-click test class → Run
- Use gutter icons next to test methods

### CI

GitHub Actions runs tests on every push:

```yaml
- name: Run unit tests
  run: ./gradlew test
```

## Test Reports

After running `./gradlew test`:

- HTML report: `app/build/reports/tests/testDebugUnitTest/index.html`
- XML results: `app/build/test-results/testDebugUnitTest/`

## Coverage Considerations

### What MUST be Tested

1. **All state transitions** - Verify each phase change
2. **Collision edge cases** - Ensure hitboxes work correctly
3. **Physics boundaries** - Ground collision, terminal velocity
4. **Determinism** - Same seed = same results

### What Can Skip Testing

1. **UI rendering** - Use Compose Previews instead
2. **Platform audio/haptics** - Manual testing sufficient
3. **DataStore serialization** - Framework-tested

## Debugging Failed Tests

### Common Issues

1. **Floating-point precision**
   ```kotlin
   // Bad
   assertEquals(expected, actual)
   // Good
   assertEquals(expected, actual, 0.01f)  // Tolerance
   ```

2. **State mutation** (should never happen with data classes)
   ```kotlin
   // Engine should never modify input state
   val before = state.copy()
   val after = engine.tick(state, 16L)
   assertEquals(before, state)  // Original unchanged
   ```

3. **Non-deterministic test**
   ```kotlin
   // Bad - uses random
   val engine = GameEngine(DefaultRandomSource())
   
   // Good - uses seeded
   val engine = GameEngine(SeededRandomSource(12345L))
   ```

## Future Testing Improvements

1. **Property-based testing** - Use kotlintest for generative tests
2. **Screenshot testing** - Compose snapshot tests for UI
3. **Integration tests** - Espresso for full flows
4. **Performance tests** - Benchmark game loop timing
