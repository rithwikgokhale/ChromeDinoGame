# Game Design Documentation

## Overview

Dino Runner is an endless runner game inspired by Chrome's offline dinosaur game. The player controls a dinosaur that automatically runs forward, jumping over obstacles to survive as long as possible.

## Core Mechanics

### Player Movement

| Mechanic | Description |
|----------|-------------|
| Auto-run | Player moves right automatically (obstacles move left) |
| Jump | Single tap to jump; no double-jump |
| Gravity | Pulls player back to ground after jumping |

### Physics Constants

```kotlin
// From GameConfig.kt
GRAVITY = 2800f           // pixels/sec² - downward acceleration
JUMP_VELOCITY = -850f     // pixels/sec - upward impulse (negative = up)
MAX_FALL_VELOCITY = 1200f // pixels/sec - terminal velocity cap
```

### Jump Arc

The jump follows realistic projectile motion:

1. **Takeoff**: Instant velocity change to `JUMP_VELOCITY`
2. **Ascent**: Gravity decelerates upward motion
3. **Apex**: Velocity reaches zero
4. **Descent**: Gravity accelerates downward
5. **Landing**: Collision with ground plane stops motion

**Jump Height** (approximate):
```
h = v² / (2g)
h = 850² / (2 * 2800)
h ≈ 129 pixels
```

**Jump Duration** (approximate):
```
t = 2v / g
t = 2 * 850 / 2800
t ≈ 0.61 seconds
```

## Obstacles

### Types

| Type | Dimensions | Spawn Location | Behavior |
|------|------------|----------------|----------|
| Small Cactus | 25×50 px | Ground level | Static |
| Large Cactus | 50×70 px | Ground level | Static |
| Bird (Low) | 46×40 px | Ground level | Static |
| Bird (High) | 46×40 px | Jump height | Static |

### Spawn Logic

Obstacles spawn at the right edge of the screen with randomized gaps:

```kotlin
MIN_OBSTACLE_SPAWN_DISTANCE = 300f  // Minimum gap between obstacles
MAX_OBSTACLE_SPAWN_DISTANCE = 600f  // Maximum gap between obstacles
```

Birds only appear after the player reaches a score threshold:
```kotlin
BIRD_SPAWN_SCORE_THRESHOLD = 200
```

### Obstacle Selection

When spawning, type is chosen randomly:
- Before threshold: 50% small cactus, 50% large cactus
- After threshold: 25% small cactus, 25% large cactus, 25% low bird, 25% high bird

## Difficulty Ramp

The game becomes progressively harder through speed increases.

### Speed Progression

```kotlin
INITIAL_SPEED = 350f              // pixels/sec at start
MAX_SPEED = 800f                  // pixels/sec cap
SPEED_INCREMENT_PER_SECOND = 8f   // acceleration rate
```

**Time to Max Speed**:
```
t = (MAX_SPEED - INITIAL_SPEED) / INCREMENT
t = (800 - 350) / 8
t = 56.25 seconds
```

### Difficulty Curve

```
Speed
 800 ┤                           ────────────────
     │                      ────
     │                 ────
     │            ────
     │       ────
 350 ┼──────
     └────────────────────────────────────────── Time
     0s                    56s
```

## Scoring

### Score Calculation

Score increases linearly with time:

```kotlin
SCORE_PER_SECOND = 10
```

Since speed increases, faster speeds cover more "distance" per second, but score is purely time-based for simplicity.

### Milestones

Every 100 points triggers audio/haptic feedback:

```kotlin
MILESTONE_INTERVAL = 100
```

### High Score

- Persisted in DataStore
- Displayed during gameplay
- Highlighted on game over if beaten

## Collision Detection

### AABB (Axis-Aligned Bounding Box)

Collision uses simple rectangle intersection:

```kotlin
fun intersects(other: AABB): Boolean {
    return left < other.right &&
           right > other.left &&
           top < other.bottom &&
           bottom > other.top
}
```

### Hitbox Forgiveness

To make the game feel fair, hitboxes are shrunk:

```kotlin
HITBOX_SHRINK_FACTOR = 0.8f  // 80% of visual size
```

This means players can "graze" obstacles without dying.

## World Dimensions

```kotlin
WORLD_WIDTH = 800f   // Logical units
WORLD_HEIGHT = 400f  // Logical units
GROUND_Y = 320f      // Y coordinate of ground line
```

The renderer scales these to actual screen dimensions.

## Player Dimensions

```kotlin
PLAYER_WIDTH = 44f
PLAYER_HEIGHT = 47f
PLAYER_START_X = 80f  // Fixed X position (obstacles move toward player)
```

## Background Elements

### Clouds

Clouds provide parallax depth effect:

```kotlin
CLOUD_SPEED_FACTOR = 0.3f  // 30% of obstacle speed
CLOUD_MIN_Y = 80f          // Highest cloud position
CLOUD_MAX_Y = 160f         // Lowest cloud position
```

### Ground

The ground line scrolls with tick marks to convey movement:

```kotlin
GROUND_HEIGHT = 2f  // Thickness of ground line
```

Ground offset wraps around `WORLD_WIDTH` for seamless scrolling.

## Game States

```
    ┌─────────┐
    │  READY  │◄──────────────────────┐
    └────┬────┘                       │
         │ Start                      │
         ▼                            │
    ┌─────────┐      Pause       ┌────┴────┐
    │ RUNNING │─────────────────►│ PAUSED  │
    └────┬────┘◄─────────────────┴─────────┘
         │           Resume
         │ Collision
         ▼
    ┌──────────┐
    │ GAME_OVER│
    └────┬─────┘
         │ Start (restarts)
         └─────────────────────────────┘
```

## Tuning Guidelines

### Making Game Easier

- Decrease `GRAVITY` (floatier jumps)
- Increase `MIN_OBSTACLE_SPAWN_DISTANCE`
- Decrease `SPEED_INCREMENT_PER_SECOND`
- Decrease `HITBOX_SHRINK_FACTOR` (more forgiveness)

### Making Game Harder

- Increase `GRAVITY` (shorter jumps)
- Decrease spawn distances
- Increase speed increment
- Increase `HITBOX_SHRINK_FACTOR` toward 1.0

### Balancing Tips

1. Test with both mouse/keyboard and touch
2. Ensure high birds are consistently clearable
3. Verify no impossible obstacle combinations spawn
4. Check frame rate doesn't affect difficulty
