package com.brickly.render

import android.content.Context
import android.view.MotionEvent
import android.view.ScaleGestureDetector

class CameraController(context: Context) {
    var theta = Math.toRadians(30.0).toFloat()
        private set
    var phi = Math.toRadians(-45.0).toFloat()
        private set
    var distance = 7f
        private set

    private var lastX = 0f
    private var lastY = 0f
    private var isDragging = false

    private val minDistance = 2f
    private val maxDistance = 20f

    private val scaleListener = object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            distance = (distance / detector.scaleFactor).coerceIn(minDistance, maxDistance)
            return true
        }
    }

    val scaleGestureDetector = ScaleGestureDetector(context, scaleListener)

    fun onTouchEvent(event: MotionEvent): Boolean {
        scaleGestureDetector.onTouchEvent(event)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastX = event.x
                lastY = event.y
                isDragging = true
            }
            MotionEvent.ACTION_MOVE -> {
                if (isDragging) {
                    val dx = event.x - lastX
                    val dy = event.y - lastY
                    phi += dx * 0.008f
                    theta = (theta + dy * 0.008f).coerceIn(
                        Math.toRadians(1.0).toFloat(),
                        Math.toRadians(89.0).toFloat()
                    )
                    lastX = event.x
                    lastY = event.y
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                isDragging = false
            }
        }
        return true
    }

    fun reset() {
        theta = Math.toRadians(30.0).toFloat()
        phi = Math.toRadians(-45.0).toFloat()
        distance = 7f
    }
}
