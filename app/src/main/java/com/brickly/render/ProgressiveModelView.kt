package com.brickly.render

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.MotionEvent
import android.view.View
import com.brickly.model.ModelData
import kotlin.math.roundToInt

class ProgressiveModelView(
    context: Context,
    val model: ModelData,
    private var completedCount: Int = 0
) : View(context) {

    private val camera = CameraController(context)
    private val modelBounds = ModelBounds.of(model.bricks)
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

    private val facePathCache = mutableMapOf<Int, List<Pair<Path, Int>>>()
    private var lastCompletedCount = -1
    private var lastAngle = 0
    private var lastTheta = 0f
    private var lastDistance = 0f
    private var lastWidth = 0
    private var lastHeight = 0
    private var autoRotationAngle = 0f
    private var isAutoRotating = false

    init {
        setLayerType(LAYER_TYPE_HARDWARE, null)
    }

    fun updateProgress(completed: Int) {
        completedCount = completed
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val angle = (camera.phi + (if (isAutoRotating) autoRotationAngle else 0f))
        val projection = OrbitCameraProjection(
            thetaRad = camera.theta,
            phiRad = angle,
            distance = camera.distance,
            viewWidth = width.toFloat(),
            viewHeight = height.toFloat()
        )

        val cacheKey = (angle * 10).roundToInt()
        val cacheHit = cacheKey == lastAngle && camera.theta == lastTheta &&
            camera.distance == lastDistance && completedCount == lastCompletedCount &&
            width == lastWidth && height == lastHeight

        if (!cacheHit) {
            facePathCache.clear()
            lastAngle = cacheKey
            lastTheta = camera.theta
            lastDistance = camera.distance
            lastCompletedCount = completedCount
            lastWidth = width
            lastHeight = height
        }

        val projected = model.bricks.mapIndexed { index, brick ->
            val wx = brick.x * 0.5f
            val wy = brick.y * 0.5f
            val wz = brick.z * 0.5f
            val pVerts = boxVertices.map { v ->
                val n = modelBounds.normalize(v[0] + wx, v[1] + wy, v[2] + wz)
                projection.project(n[0], n[1], n[2])
            }
            val avgZ = pVerts.map { it.depth }.average().toFloat()
            val screenVerts = pVerts.map { p -> floatArrayOf(p.screenX, p.screenY) }
            val isCompleted = index < completedCount
            val colorInt = parseColor(brick.color, isCompleted)

            val cachedPaths = facePathCache[index]
            val paths = if (cachedPaths != null && cacheHit) {
                cachedPaths
            } else {
                buildBrickPaths(screenVerts, colorInt).also { facePathCache[index] = it }
            }

            ProjectedBrick(paths, avgZ)
        }.sortedByDescending { it.avgZ }

        for (brick in projected) {
            for ((path, color) in brick.paths) {
                brickPaint.color = color
                canvas.drawPath(path, brickPaint)
                canvas.drawPath(path, edgePaint)
            }
        }
    }

    private fun buildBrickPaths(verts: List<FloatArray>, baseColor: Int): List<Pair<Path, Int>> {
        return faces.map { face ->
            val fv = face.map { i -> verts[i] }
            val avgDepth = fv.map { it[1] }.average()
            val brightness = (0.6f + 0.4f * ((avgDepth / 3f + 0.5f).toFloat().coerceIn(0f, 1f)))
            val r = (Color.red(baseColor) * brightness).roundToInt().coerceIn(0, 255)
            val g = (Color.green(baseColor) * brightness).roundToInt().coerceIn(0, 255)
            val b = (Color.blue(baseColor) * brightness).roundToInt().coerceIn(0, 255)
            val faceColor = Color.rgb(r, g, b)

            val path = Path().apply {
                moveTo(fv[0][0], fv[0][1])
                for (i in 1 until fv.size) lineTo(fv[i][0], fv[i][1])
                close()
            }
            path to faceColor
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        camera.onTouchEvent(event)
        if (isAutoRotating) {
            isAutoRotating = false
            invalidate()
        }
        return true
    }

    private fun parseColor(hex: String, completed: Boolean): Int {
        val c = try { Color.parseColor(hex) } catch (_: Exception) { Color.GRAY }
        return if (completed) c else {
            val gray = (Color.red(c) * 0.3f + Color.green(c) * 0.59f + Color.blue(c) * 0.11f).roundToInt()
            Color.rgb(gray, gray, gray)
        }
    }

    private data class ProjectedBrick(
        val paths: List<Pair<Path, Int>>,
        val avgZ: Float
    )
}
