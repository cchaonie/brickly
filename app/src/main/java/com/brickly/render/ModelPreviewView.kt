package com.brickly.render

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.MotionEvent
import android.view.View
import com.brickly.model.ModelData
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

class ModelPreviewView(
    context: Context,
    val model: ModelData
) : View(context) {

    private val camera = CameraController(context)
    private val brickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        color = Color.argb(80, 0, 0, 0)
    }

    private val boxVertices = Array(8) { FloatArray(3) }

    init {
        boxVertices[0] = floatArrayOf(-0.5f, -0.5f, -0.5f)
        boxVertices[1] = floatArrayOf(0.5f, -0.5f, -0.5f)
        boxVertices[2] = floatArrayOf(0.5f, 0.5f, -0.5f)
        boxVertices[3] = floatArrayOf(-0.5f, 0.5f, -0.5f)
        boxVertices[4] = floatArrayOf(-0.5f, -0.5f, 0.5f)
        boxVertices[5] = floatArrayOf(0.5f, -0.5f, 0.5f)
        boxVertices[6] = floatArrayOf(0.5f, 0.5f, 0.5f)
        boxVertices[7] = floatArrayOf(-0.5f, 0.5f, 0.5f)
    }

    private var autoRotationAngle = 0f
    private var isAutoRotating = true

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val cx = width / 2f
        val cy = height / 2f
        val scale = minOf(width, height) * 0.3f

        if (isAutoRotating) {
            autoRotationAngle += 0.02f
            invalidate()
        }

        val theta = camera.theta.toDouble()
        val phi = (camera.phi + if (isAutoRotating) autoRotationAngle else 0f).toDouble()
        val dist = camera.distance.toDouble()

        val eyeX = dist * sin(theta) * sin(phi)
        val eyeY = dist * cos(theta)
        val eyeZ = dist * sin(theta) * cos(phi)

        val projected = mutableListOf<ProjectedBrick>()

        for (brick in model.bricks) {
            val wx = brick.x * 0.5f
            val wy = brick.y * 0.5f
            val wz = brick.z * 0.5f

            val worldVertices = boxVertices.map { v ->
                floatArrayOf(v[0] + wx, v[1] + wy, v[2] + wz)
            }

            val projectedVerts = worldVertices.map { v ->
                projectVertex(v, eyeX.toFloat(), eyeY.toFloat(), eyeZ.toFloat())
            }

            val avgZ = projectedVerts.map { it[2] }.average().toFloat()

            val screenVerts = projectedVerts.map { p ->
                floatArrayOf(
                    cx + p[0] * scale,
                    cy - p[1] * scale
                )
            }

            val colorInt = parseColor(brick.color)
            projected.add(ProjectedBrick(screenVerts, avgZ, colorInt))
        }

        projected.sortByDescending { it.avgZ }

        for (brick in projected) {
            drawBrick(canvas, brick.verts, brick.color)
        }
    }

    private fun projectVertex(
        v: FloatArray,
        eyeX: Float, eyeY: Float, eyeZ: Float
    ): FloatArray {
        val dx = v[0] - eyeX
        val dy = v[1] - eyeY
        val dz = v[2] - eyeZ
        val d = 3f
        val perspective = d / (d + dz)
        return floatArrayOf(dx * perspective, dy * perspective, dz)
    }

    private fun drawBrick(canvas: Canvas, verts: List<FloatArray>, color: Int) {
        for (face in faces) {
            val path = Path()
            val faceVerts = face.map { i -> verts[i] }
            val avgDepth = faceVerts.map { it[1] }.average()
            val brightness = (0.6f + 0.4f * ((avgDepth / 3f) + 0.5f).toFloat().coerceIn(0f, 1f))

            val r = (Color.red(color) * brightness).roundToInt().coerceIn(0, 255)
            val g = (Color.green(color) * brightness).roundToInt().coerceIn(0, 255)
            val b = (Color.blue(color) * brightness).roundToInt().coerceIn(0, 255)

            brickPaint.color = Color.rgb(r, g, b)

            path.moveTo(faceVerts[0][0], faceVerts[0][1])
            for (i in 1 until faceVerts.size) {
                path.lineTo(faceVerts[i][0], faceVerts[i][1])
            }
            path.close()

            canvas.drawPath(path, brickPaint)
            canvas.drawPath(path, edgePaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        camera.onTouchEvent(event)
        isAutoRotating = false
        invalidate()
        return true
    }

    private fun parseColor(hex: String): Int {
        return try {
            Color.parseColor(hex)
        } catch (_: Exception) {
            Color.GRAY
        }
    }

    private val faces = listOf(
        intArrayOf(0, 1, 2, 3),
        intArrayOf(4, 5, 6, 7),
        intArrayOf(0, 1, 5, 4),
        intArrayOf(2, 3, 7, 6),
        intArrayOf(0, 3, 7, 4),
        intArrayOf(1, 2, 6, 5)
    )

    private data class ProjectedBrick(
        val verts: List<FloatArray>,
        val avgZ: Float,
        val color: Int
    )
}
