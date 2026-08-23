package com.brickly.render

import com.brickly.model.BrickData
import kotlin.math.max
import kotlin.math.min

/**
 * Axis-aligned bounding box of a model's bricks. Bricks are laid out in world
 * space as unit cubes centred at `(x * 0.5, y * 0.5, z * 0.5)`.
 *
 * Used to translate + scale a model so that it fits inside a unit sphere
 * centred on the origin, keeping every model the same apparent size on screen.
 */
class ModelBounds private constructor(
    val centerX: Float,
    val centerY: Float,
    val centerZ: Float,
    val radius: Float
) {
    fun normalize(x: Float, y: Float, z: Float): FloatArray = floatArrayOf(
        (x - centerX) / radius,
        (y - centerY) / radius,
        (z - centerZ) / radius
    )

    companion object {
        fun of(bricks: List<BrickData>): ModelBounds {
            if (bricks.isEmpty()) return ModelBounds(0f, 0f, 0f, 1f)

            var minX = Float.MAX_VALUE
            var maxX = -Float.MAX_VALUE
            var minY = Float.MAX_VALUE
            var maxY = -Float.MAX_VALUE
            var minZ = Float.MAX_VALUE
            var maxZ = -Float.MAX_VALUE

            for (brick in bricks) {
                val cx = brick.x * 0.5f
                val cy = brick.y * 0.5f
                val cz = brick.z * 0.5f
                minX = min(minX, cx - 0.5f)
                maxX = max(maxX, cx + 0.5f)
                minY = min(minY, cy - 0.5f)
                maxY = max(maxY, cy + 0.5f)
                minZ = min(minZ, cz - 0.5f)
                maxZ = max(maxZ, cz + 0.5f)
            }

            return ModelBounds(
                centerX = (minX + maxX) / 2f,
                centerY = (minY + maxY) / 2f,
                centerZ = (minZ + maxZ) / 2f,
                radius = max(maxX - minX, max(maxY - minY, maxZ - minZ)) / 2f
            )
        }
    }
}
