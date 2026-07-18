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

class ProgressiveModelView(
    context: Context,
    val model: ModelData,
    private var completedCount: Int = 0
) : View(context) {

    private val camera = CameraController(context)
    private val brickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 2f; color = Color.argb(80, 0, 0, 0)
    }

    private val boxVertices = Array(8) { FloatArray(3) }.apply {
        this[0] = floatArrayOf(-0.5f, -0.5f, -0.5f)
        this[1] = floatArrayOf(0.5f, -0.5f, -0.5f)
        this[2] = floatArrayOf(0.5f, 0.5f, -0.5f)
        this[3] = floatArrayOf(-0.5f, 0.5f, -0.5f)
        this[4] = floatArrayOf(-0.5f, -0.5f, 0.5f)
        this[5] = floatArrayOf(0.5f, -0.5f, 0.5f)
        this[6] = floatArrayOf(0.5f, 0.5f, 0.5f)
        this[7] = floatArrayOf(-0.5f, 0.5f, 0.5f)
    }

    private val faces = listOf(
        intArrayOf(0, 1, 2, 3), intArrayOf(4, 5, 6, 7),
        intArrayOf(0, 1, 5, 4), intArrayOf(2, 3, 7, 6),
        intArrayOf(0, 3, 7, 4), intArrayOf(1, 2, 6, 5)
    )

    private var autoRotationAngle = 0f
    private var isAutoRotating = true

    fun updateProgress(completed: Int) {
        completedCount = completed
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val scale = minOf(width, height) * 0.3f

        if (isAutoRotating) {
            autoRotationAngle += 0.02f
            invalidate()
        }

        val t = camera.theta.toDouble()
        val p = (camera.phi + if (isAutoRotating) autoRotationAngle else 0f).toDouble()
        val d = camera.distance.toDouble()
        val eyeX = d * sin(t) * sin(p)
        val eyeY = d * cos(t)
        val eyeZ = d * sin(t) * cos(p)

        val projected = model.bricks.mapIndexed { index, brick ->
            val wx = brick.x * 0.5f
            val wy = brick.y * 0.5f
            val wz = brick.z * 0.5f
            val worldVerts = boxVertices.map { v -> floatArrayOf(v[0] + wx, v[1] + wy, v[2] + wz) }
            val pVerts = worldVerts.map { v -> projectVertex(v, eyeX.toFloat(), eyeY.toFloat(), eyeZ.toFloat()) }
            val avgZ = pVerts.map { it[2] }.average().toFloat()
            val screenVerts = pVerts.map { p -> floatArrayOf(cx + p[0] * scale, cy - p[1] * scale) }
            val isCompleted = index < completedCount
            val colorInt = parseColor(brick.color, isCompleted)
            ProjectedBrick(screenVerts, avgZ, colorInt)
        }.sortedByDescending { it.avgZ }

        for (brick in projected) drawBrick(canvas, brick.verts, brick.color)
    }

    private fun projectVertex(v: FloatArray, ex: Float, ey: Float, ez: Float): FloatArray {
        val dx = v[0] - ex; val dy = v[1] - ey; val dz = v[2] - ez
        val persp = 3f / (3f + dz)
        return floatArrayOf(dx * persp, dy * persp, dz)
    }

    private fun drawBrick(canvas: Canvas, verts: List<FloatArray>, color: Int) {
        for (face in faces) {
            val path = Path()
            val fv = face.map { i -> verts[i] }
            val avgDepth = fv.map { it[1] }.average()
            val b = (0.6f + 0.4f * ((avgDepth / 3f + 0.5f).toFloat().coerceIn(0f, 1f)))
            val r = (Color.red(color) * b).roundToInt().coerceIn(0, 255)
            val g = (Color.green(color) * b).roundToInt().coerceIn(0, 255)
            val bl = (Color.blue(color) * b).roundToInt().coerceIn(0, 255)
            brickPaint.color = Color.rgb(r, g, bl)
            path.moveTo(fv[0][0], fv[0][1])
            for (i in 1 until fv.size) path.lineTo(fv[i][0], fv[i][1])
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

    private fun parseColor(hex: String, completed: Boolean): Int {
        val c = try { Color.parseColor(hex) } catch (_: Exception) { Color.GRAY }
        return if (completed) c else {
            val gray = (Color.red(c) * 0.3f + Color.green(c) * 0.59f + Color.blue(c) * 0.11f).roundToInt()
            Color.rgb(gray, gray, gray)
        }
    }

    private data class ProjectedBrick(val verts: List<FloatArray>, val avgZ: Float, val color: Int)
}
