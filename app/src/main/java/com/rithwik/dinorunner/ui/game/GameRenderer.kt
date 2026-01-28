package com.rithwik.dinorunner.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.rithwik.dinorunner.core.engine.GameConfig
import com.rithwik.dinorunner.core.engine.ObstacleType
import com.rithwik.dinorunner.domain.model.RenderCloud
import com.rithwik.dinorunner.domain.model.RenderObstacle
import com.rithwik.dinorunner.domain.model.RenderRect
import com.rithwik.dinorunner.domain.model.RenderState
import com.rithwik.dinorunner.ui.theme.GameColors

/**
 * Canvas-based game renderer.
 * Draws all game elements using procedural graphics.
 */
@Composable
fun GameRenderer(
    renderState: RenderState,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = if (darkTheme) GameColors.SkyNight else GameColors.SkyDay
    val foregroundColor = if (darkTheme) Color.White else GameColors.DinoColor

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        val scaleX = size.width / GameConfig.WORLD_WIDTH
        val scaleY = size.height / GameConfig.WORLD_HEIGHT

        // Draw clouds (background)
        renderState.clouds.forEach { cloud ->
            drawCloud(cloud, scaleX, scaleY, GameColors.CloudColor)
        }

        // Draw ground
        drawGround(renderState.groundOffset, scaleX, scaleY, foregroundColor)

        // Draw obstacles
        renderState.obstacles.forEach { obstacle ->
            drawObstacle(obstacle, scaleX, scaleY, foregroundColor)
        }

        // Draw player (dinosaur)
        drawDinosaur(
            rect = renderState.playerRect,
            isOnGround = renderState.playerIsOnGround,
            scaleX = scaleX,
            scaleY = scaleY,
            color = foregroundColor
        )
    }
}

/**
 * Draw the ground line with tick marks for scrolling effect.
 */
private fun DrawScope.drawGround(
    offset: Float,
    scaleX: Float,
    scaleY: Float,
    color: Color,
) {
    val groundY = GameConfig.GROUND_Y * scaleY

    // Draw main ground line
    drawLine(
        color = color,
        start = Offset(0f, groundY),
        end = Offset(size.width, groundY),
        strokeWidth = 2f * scaleY
    )

    // Draw tick marks for scrolling effect
    val tickSpacing = 20f * scaleX
    val tickHeight = 8f * scaleY
    val tickWidth = 2f * scaleX
    val startOffset = -(offset * scaleX) % tickSpacing

    var x = startOffset
    while (x < size.width) {
        if (x >= 0) {
            drawRect(
                color = color,
                topLeft = Offset(x, groundY),
                size = Size(tickWidth, tickHeight)
            )
        }
        x += tickSpacing
    }
}

/**
 * Draw the dinosaur player with simple geometric shapes.
 */
private fun DrawScope.drawDinosaur(
    rect: RenderRect,
    isOnGround: Boolean,
    scaleX: Float,
    scaleY: Float,
    color: Color,
) {
    val x = rect.x * scaleX
    val y = rect.y * scaleY
    val width = rect.width * scaleX
    val height = rect.height * scaleY

    // Body (rounded rectangle approximation with simple rect)
    val bodyWidth = width * 0.7f
    val bodyHeight = height * 0.6f
    val bodyX = x + width * 0.15f
    val bodyY = y + height * 0.25f

    drawRect(
        color = color,
        topLeft = Offset(bodyX, bodyY),
        size = Size(bodyWidth, bodyHeight)
    )

    // Head
    val headSize = width * 0.45f
    val headX = x + width * 0.5f
    val headY = y

    drawRect(
        color = color,
        topLeft = Offset(headX, headY),
        size = Size(headSize, headSize)
    )

    // Eye (negative space)
    val eyeSize = width * 0.08f
    val eyeX = headX + headSize * 0.6f
    val eyeY = headY + headSize * 0.25f

    drawRect(
        color = if (color == Color.White) Color.Black else Color.White,
        topLeft = Offset(eyeX, eyeY),
        size = Size(eyeSize, eyeSize)
    )

    // Tail
    val tailPath = Path().apply {
        moveTo(x, bodyY + bodyHeight * 0.3f)
        lineTo(x + width * 0.15f, bodyY)
        lineTo(x + width * 0.15f, bodyY + bodyHeight * 0.5f)
        close()
    }
    drawPath(tailPath, color)

    // Legs (only show if on ground or animate)
    val legWidth = width * 0.12f
    val legHeight = height * 0.25f
    val legY = y + height - legHeight

    // Front leg
    drawRect(
        color = color,
        topLeft = Offset(x + width * 0.5f, legY),
        size = Size(legWidth, legHeight)
    )

    // Back leg
    drawRect(
        color = color,
        topLeft = Offset(x + width * 0.25f, legY),
        size = Size(legWidth, legHeight)
    )

    // Arms
    val armWidth = width * 0.15f
    val armHeight = height * 0.12f
    val armX = x + width * 0.55f
    val armY = bodyY + bodyHeight * 0.3f

    drawRect(
        color = color,
        topLeft = Offset(armX, armY),
        size = Size(armWidth, armHeight)
    )
}

/**
 * Draw an obstacle (cactus or bird).
 */
private fun DrawScope.drawObstacle(
    obstacle: RenderObstacle,
    scaleX: Float,
    scaleY: Float,
    color: Color,
) {
    when (obstacle.type) {
        ObstacleType.SMALL_CACTUS -> drawSmallCactus(obstacle.rect, scaleX, scaleY, color)
        ObstacleType.LARGE_CACTUS -> drawLargeCactus(obstacle.rect, scaleX, scaleY, color)
        ObstacleType.BIRD_LOW, ObstacleType.BIRD_HIGH -> drawBird(obstacle.rect, scaleX, scaleY, color)
    }
}

/**
 * Draw a small cactus.
 */
private fun DrawScope.drawSmallCactus(
    rect: RenderRect,
    scaleX: Float,
    scaleY: Float,
    color: Color,
) {
    val x = rect.x * scaleX
    val y = rect.y * scaleY
    val width = rect.width * scaleX
    val height = rect.height * scaleY

    // Main trunk
    val trunkWidth = width * 0.4f
    val trunkX = x + width * 0.3f

    drawRect(
        color = color,
        topLeft = Offset(trunkX, y),
        size = Size(trunkWidth, height)
    )

    // Left arm
    val armHeight = height * 0.25f
    val armWidth = width * 0.3f
    val armY = y + height * 0.4f

    drawRect(
        color = color,
        topLeft = Offset(x, armY),
        size = Size(armWidth, armHeight)
    )

    // Left arm vertical part
    drawRect(
        color = color,
        topLeft = Offset(x, armY - armHeight * 0.5f),
        size = Size(armWidth * 0.5f, armHeight * 0.5f)
    )

    // Right arm
    drawRect(
        color = color,
        topLeft = Offset(x + width * 0.7f, armY + height * 0.1f),
        size = Size(armWidth, armHeight * 0.8f)
    )
}

/**
 * Draw a large cactus.
 */
private fun DrawScope.drawLargeCactus(
    rect: RenderRect,
    scaleX: Float,
    scaleY: Float,
    color: Color,
) {
    val x = rect.x * scaleX
    val y = rect.y * scaleY
    val width = rect.width * scaleX
    val height = rect.height * scaleY

    // Main trunk (wider)
    val trunkWidth = width * 0.35f
    val trunkX = x + width * 0.3f

    drawRect(
        color = color,
        topLeft = Offset(trunkX, y),
        size = Size(trunkWidth, height)
    )

    // Left arm
    val armHeight = height * 0.3f
    val armWidth = width * 0.35f
    val armY = y + height * 0.35f

    drawRect(
        color = color,
        topLeft = Offset(x, armY),
        size = Size(armWidth, armHeight * 0.4f)
    )

    drawRect(
        color = color,
        topLeft = Offset(x, armY - armHeight * 0.6f),
        size = Size(armWidth * 0.4f, armHeight * 0.6f)
    )

    // Right arm
    drawRect(
        color = color,
        topLeft = Offset(x + width * 0.65f, armY + height * 0.05f),
        size = Size(armWidth, armHeight * 0.4f)
    )

    drawRect(
        color = color,
        topLeft = Offset(x + width * 0.85f, armY - armHeight * 0.4f),
        size = Size(armWidth * 0.4f, armHeight * 0.6f)
    )
}

/**
 * Draw a bird (pterodactyl).
 */
private fun DrawScope.drawBird(
    rect: RenderRect,
    scaleX: Float,
    scaleY: Float,
    color: Color,
) {
    val x = rect.x * scaleX
    val y = rect.y * scaleY
    val width = rect.width * scaleX
    val height = rect.height * scaleY

    // Body
    val bodyWidth = width * 0.5f
    val bodyHeight = height * 0.4f
    val bodyX = x + width * 0.25f
    val bodyY = y + height * 0.3f

    drawRect(
        color = color,
        topLeft = Offset(bodyX, bodyY),
        size = Size(bodyWidth, bodyHeight)
    )

    // Head/beak
    val headWidth = width * 0.35f
    val headHeight = height * 0.25f

    drawRect(
        color = color,
        topLeft = Offset(x + width * 0.65f, bodyY + bodyHeight * 0.1f),
        size = Size(headWidth, headHeight)
    )

    // Wings (triangular shape)
    val wingPath = Path().apply {
        moveTo(bodyX, bodyY)
        lineTo(bodyX + bodyWidth * 0.5f, y)
        lineTo(bodyX + bodyWidth, bodyY)
        close()
    }
    drawPath(wingPath, color)

    // Tail
    val tailPath = Path().apply {
        moveTo(x, bodyY + bodyHeight * 0.5f)
        lineTo(bodyX, bodyY)
        lineTo(bodyX, bodyY + bodyHeight)
        close()
    }
    drawPath(tailPath, color)
}

/**
 * Draw a cloud.
 */
private fun DrawScope.drawCloud(
    cloud: RenderCloud,
    scaleX: Float,
    scaleY: Float,
    color: Color,
) {
    val x = cloud.x * scaleX
    val y = cloud.y * scaleY
    val width = GameConfig.CLOUD_WIDTH * scaleX
    val height = GameConfig.CLOUD_HEIGHT * scaleY

    // Simple cloud shape with overlapping circles/ovals approximated as rounded rects
    val puffSize = height * 0.8f

    // Left puff
    drawOval(
        color = color,
        topLeft = Offset(x, y + height * 0.2f),
        size = Size(puffSize * 1.2f, puffSize)
    )

    // Center puff (larger)
    drawOval(
        color = color,
        topLeft = Offset(x + width * 0.2f, y),
        size = Size(puffSize * 1.5f, puffSize * 1.2f)
    )

    // Right puff
    drawOval(
        color = color,
        topLeft = Offset(x + width * 0.5f, y + height * 0.15f),
        size = Size(puffSize * 1.3f, puffSize)
    )

    // Far right puff
    drawOval(
        color = color,
        topLeft = Offset(x + width * 0.7f, y + height * 0.25f),
        size = Size(puffSize, puffSize * 0.9f)
    )
}
