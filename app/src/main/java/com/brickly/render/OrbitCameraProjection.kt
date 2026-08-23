package com.brickly.render

import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Orbit camera that always looks at the model center (the origin) combined with
 * a pinhole perspective projection. Pure Kotlin so it can be unit tested on the
 * JVM.
 *
 * Coordinates are expected in "model units" where the model roughly fits inside
 * a unit sphere centred on the origin (see [ModelBounds]). [distance] is
 * expressed in those same units.
 */
class OrbitCameraProjection(
    thetaRad: Float,
    phiRad: Float,
    distance: Float,
    private val viewWidth: Float,
    private val viewHeight: Float
) {
    private val eyeX = distance * sin(thetaRad) * sin(phiRad)
    private val eyeY = distance * cos(thetaRad)
    private val eyeZ = distance * sin(thetaRad) * cos(phiRad)

    private val forward = normalize(floatArrayOf(-eyeX, -eyeY, -eyeZ))
    private val right = normalize(cross(forward, WORLD_UP))
    private val up = cross(right, forward)

    private val scale = min(viewWidth, viewHeight) * 0.3f
    private val centerX = viewWidth / 2f
    private val centerY = viewHeight / 2f

    fun project(x: Float, y: Float, z: Float): ProjectedPoint {
        val vx = x - eyeX
        val vy = y - eyeY
        val vz = z - eyeZ
        val camX = dot(vx, vy, vz, right)
        val camY = dot(vx, vy, vz, up)
        val camZ = dot(vx, vy, vz, forward)
        val perspective = FOCAL / camZ
        return ProjectedPoint(
            screenX = centerX + camX * perspective * scale,
            screenY = centerY - camY * perspective * scale,
            depth = camZ
        )
    }

    data class ProjectedPoint(
        val screenX: Float,
        val screenY: Float,
        val depth: Float
    )

    private companion object {
        const val FOCAL = 8f
        val WORLD_UP = floatArrayOf(0f, 1f, 0f)

        fun normalize(v: FloatArray): FloatArray {
            val length = kotlin.math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2])
            return if (length == 0f) v
            else floatArrayOf(v[0] / length, v[1] / length, v[2] / length)
        }

        fun cross(a: FloatArray, b: FloatArray): FloatArray = floatArrayOf(
            a[1] * b[2] - a[2] * b[1],
            a[2] * b[0] - a[0] * b[2],
            a[0] * b[1] - a[1] * b[0]
        )

        fun dot(ax: Float, ay: Float, az: Float, b: FloatArray): Float =
            ax * b[0] + ay * b[1] + az * b[2]
    }
}
