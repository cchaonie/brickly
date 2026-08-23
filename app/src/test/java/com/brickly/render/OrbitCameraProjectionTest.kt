package com.brickly.render

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.math.abs
import kotlin.math.PI

class OrbitCameraProjectionTest {

    private val viewWidth = 1080f
    private val viewHeight = 2340f
    private val defaultTheta = Math.toRadians(30.0).toFloat()
    private val defaultPhi = Math.toRadians(-45.0).toFloat()
    private val defaultDistance = 7f

    private val unitSpherePoints = listOf(
        floatArrayOf(0f, 0f, 0f),
        floatArrayOf(1f, 0f, 0f),
        floatArrayOf(-1f, 0f, 0f),
        floatArrayOf(0f, 1f, 0f),
        floatArrayOf(0f, -1f, 0f),
        floatArrayOf(0f, 0f, 1f),
        floatArrayOf(0f, 0f, -1f),
        floatArrayOf(0.6f, 0.8f, -0.5f),
        floatArrayOf(-0.5f, -0.5f, -0.5f),
        floatArrayOf(0.5f, 0.5f, 0.5f)
    )

    @Test
    fun `model center projects to screen center at default camera`() {
        val projection = newProjection(defaultTheta, defaultPhi, defaultDistance)

        val center = projection.project(0f, 0f, 0f)

        assertEquals(viewWidth / 2f, center.screenX, 0.01f)
        assertEquals(viewHeight / 2f, center.screenY, 0.01f)
    }

    @Test
    fun `model center stays at screen center while camera rotates`() {
        var phi = -PI.toFloat()
        while (phi <= PI) {
            val projection = newProjection(defaultTheta, phi, defaultDistance)
            val center = projection.project(0f, 0f, 0f)
            assertEquals(viewWidth / 2f, center.screenX, 0.01f)
            assertEquals(viewHeight / 2f, center.screenY, 0.01f)
            phi += 0.25f
        }
    }

    @Test
    fun `all unit sphere points project inside the view at default camera`() {
        val projection = newProjection(defaultTheta, defaultPhi, defaultDistance)

        for (p in unitSpherePoints) {
            val result = projection.project(p[0], p[1], p[2])
            assertTrue(
                result.screenX in 0f..viewWidth && result.screenY in 0f..viewHeight,
                "point (${p[0]}, ${p[1]}, ${p[2]}) projected to " +
                    "(${result.screenX}, ${result.screenY}) which is outside the view"
            )
        }
    }

    @Test
    fun `all unit sphere points stay inside the view while camera rotates`() {
        var phi = -PI.toFloat()
        while (phi <= PI) {
            val projection = newProjection(defaultTheta, phi, defaultDistance)
            for (p in unitSpherePoints) {
                val result = projection.project(p[0], p[1], p[2])
                assertTrue(
                    result.screenX in 0f..viewWidth && result.screenY in 0f..viewHeight,
                    "at phi=$phi point (${p[0]}, ${p[1]}, ${p[2]}) projected to " +
                        "(${result.screenX}, ${result.screenY}) which is outside the view"
                )
            }
            phi += 0.25f
        }
    }

    @Test
    fun `all unit sphere points are in front of the camera`() {
        val projection = newProjection(defaultTheta, defaultPhi, defaultDistance)

        for (p in unitSpherePoints) {
            val result = projection.project(p[0], p[1], p[2])
            assertTrue(result.depth > 0f, "point (${p[0]}, ${p[1]}, ${p[2]}) has non-positive depth")
        }
    }

    @Test
    fun `closer camera makes the model appear larger`() {
        val near = newProjection(defaultTheta, defaultPhi, 4f)
        val far = newProjection(defaultTheta, defaultPhi, 10f)

        val nearSpan = span(near)
        val farSpan = span(far)

        assertTrue(nearSpan > farSpan, "expected near camera span ($nearSpan) > far camera span ($farSpan)")
    }

    @Test
    fun `point closer to the camera along the view ray has smaller depth`() {
        val projection = newProjection(defaultTheta, defaultPhi, defaultDistance)

        val eye = eyePosition(defaultTheta, defaultPhi, defaultDistance)
        val halfway = floatArrayOf(eye[0] / 2f, eye[1] / 2f, eye[2] / 2f)
        val origin = projection.project(0f, 0f, 0f)
        val midway = projection.project(halfway[0], halfway[1], halfway[2])

        assertTrue(midway.depth < origin.depth, "midway depth ${midway.depth} should be less than origin depth ${origin.depth}")
    }

    @Test
    fun `eye altitude changes the projected position`() {
        val low = newProjection(Math.toRadians(20.0).toFloat(), defaultPhi, defaultDistance)
        val high = newProjection(Math.toRadians(60.0).toFloat(), defaultPhi, defaultDistance)

        val lowTop = low.project(0f, 1f, 0f).screenY
        val highTop = high.project(0f, 1f, 0f).screenY

        assertTrue(abs(lowTop - highTop) > 1f, "altitude should visibly change the projected position")
    }

    private fun newProjection(theta: Float, phi: Float, distance: Float): OrbitCameraProjection {
        return OrbitCameraProjection(
            thetaRad = theta,
            phiRad = phi,
            distance = distance,
            viewWidth = viewWidth,
            viewHeight = viewHeight
        )
    }

    private fun span(projection: OrbitCameraProjection): Float {
        val a = projection.project(0f, 0f, 0f)
        val b = projection.project(1f, 0f, 0f)
        return abs(a.screenX - b.screenX)
    }

    private fun eyePosition(theta: Float, phi: Float, distance: Float): FloatArray {
        return floatArrayOf(
            distance * kotlin.math.sin(theta) * kotlin.math.sin(phi),
            distance * kotlin.math.cos(theta),
            distance * kotlin.math.sin(theta) * kotlin.math.cos(phi)
        )
    }
}
