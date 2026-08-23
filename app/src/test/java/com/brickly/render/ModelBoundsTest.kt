package com.brickly.render

import com.brickly.model.BrickData
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ModelBoundsTest {

    @Test
    fun `bounds include full brick cubes`() {
        val bricks = listOf(
            BrickData(0f, 0f, 0f, "#FF0000"),
            BrickData(1f, 0f, 0f, "#00FF00")
        )

        val bounds = ModelBounds.of(bricks)

        assertEquals(0.25f, bounds.centerX)
        assertEquals(0f, bounds.centerY)
        assertEquals(0f, bounds.centerZ)
        assertEquals(0.75f, bounds.radius)
    }

    @Test
    fun `normalized brick corners stay inside unit cube`() {
        val bricks = listOf(
            BrickData(0f, 0f, 0f, "#FF0000"),
            BrickData(1f, 2f, 3f, "#00FF00")
        )
        val bounds = ModelBounds.of(bricks)

        val corners = listOf(
            floatArrayOf(-1f, -1f, -1f), floatArrayOf(1f, 1f, 1f)
        )
        for (brick in bricks) {
            for (corner in corners) {
                val world = worldCorner(brick, corner)
                val n = bounds.normalize(world[0], world[1], world[2])
                assertTrue(n[0] in -1f..1f && n[1] in -1f..1f && n[2] in -1f..1f)
            }
        }
    }

    @Test
    fun `bounds center maps to model center`() {
        val bricks = listOf(
            BrickData(0f, 0f, 0f, "#FF0000"),
            BrickData(1f, 2f, 3f, "#00FF00")
        )
        val bounds = ModelBounds.of(bricks)

        val n = bounds.normalize(bounds.centerX, bounds.centerY, bounds.centerZ)

        assertEquals(0f, n[0], 0.001f)
        assertEquals(0f, n[1], 0.001f)
        assertEquals(0f, n[2], 0.001f)
    }

    private fun worldCorner(brick: BrickData, corner: FloatArray): FloatArray {
        return floatArrayOf(
            brick.x * 0.5f + corner[0] * 0.5f,
            brick.y * 0.5f + corner[1] * 0.5f,
            brick.z * 0.5f + corner[2] * 0.5f
        )
    }
}
