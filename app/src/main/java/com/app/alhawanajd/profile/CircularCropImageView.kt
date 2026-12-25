package com.app.alhawanajd.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import kotlin.math.max
import kotlin.math.min

/**
 * Circular "Move and Scale" crop preview: pan + pinch zoom, dim outside circle.
 */
class CircularCropImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var sourceBitmap: Bitmap? = null
    private val drawMatrix = Matrix()

    private var lastFocusX = 0f
    private var lastFocusY = 0f
    private var isDragging = false

    private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.WHITE
        strokeWidth = resources.displayMetrics.density * 1.5f
    }
    private val dimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#99000000")
    }
    private val clearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
    }
    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    private val circleRect = RectF()
    private val viewRect = RectF()

    private var minScale = 1f
    private var maxScale = 6f

    private val scaleDetector = ScaleGestureDetector(
        context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                val scaleFactor = detector.scaleFactor
                val focusX = detector.focusX
                val focusY = detector.focusY
                val current = getCurrentScale()
                var target = current * scaleFactor
                target = target.coerceIn(minScale, maxScale)
                val factor = target / current
                drawMatrix.postScale(factor, factor, focusX, focusY)
                constrainTranslation()
                invalidate()
                return true
            }
        }
    )

    fun setImageBitmap(bitmap: Bitmap?) {
        sourceBitmap = bitmap
        post { fitImageToCircle(); invalidate() }
    }

    /** Square crop of the circle contents (opaque JPEG-friendly). */
    fun getCroppedSquareBitmap(outputSize: Int = 800): Bitmap? {
        val src = sourceBitmap ?: return null
        if (width <= 0 || height <= 0 || circleRect.isEmpty) return null

        val viewBmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val viewCanvas = Canvas(viewBmp)
        viewCanvas.drawBitmap(src, drawMatrix, bitmapPaint)

        val left = circleRect.left.toInt().coerceIn(0, width - 1)
        val top = circleRect.top.toInt().coerceIn(0, height - 1)
        val right = circleRect.right.toInt().coerceIn(left + 1, width)
        val bottom = circleRect.bottom.toInt().coerceIn(top + 1, height)
        val side = min(right - left, bottom - top)
        if (side <= 0) {
            viewBmp.recycle()
            return null
        }

        val cropped = Bitmap.createBitmap(viewBmp, left, top, side, side)
        viewBmp.recycle()

        return if (cropped.width == outputSize && cropped.height == outputSize) {
            cropped
        } else {
            val scaled = Bitmap.createScaledBitmap(cropped, outputSize, outputSize, true)
            if (scaled !== cropped) cropped.recycle()
            scaled
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        viewRect.set(0f, 0f, w.toFloat(), h.toFloat())
        val diameter = min(w, h) * 0.78f
        val cx = w / 2f
        val cy = h / 2f
        circleRect.set(cx - diameter / 2f, cy - diameter / 2f, cx + diameter / 2f, cy + diameter / 2f)
        fitImageToCircle()
    }

    private fun fitImageToCircle() {
        val bmp = sourceBitmap ?: return
        if (circleRect.isEmpty) return

        drawMatrix.reset()
        val scale = max(
            circleRect.width() / bmp.width,
            circleRect.height() / bmp.height
        )
        minScale = scale
        maxScale = scale * 6f

        drawMatrix.postScale(scale, scale)
        val dx = circleRect.centerX() - (bmp.width * scale) / 2f
        val dy = circleRect.centerY() - (bmp.height * scale) / 2f
        drawMatrix.postTranslate(dx, dy)
        constrainTranslation()
    }

    private fun getCurrentScale(): Float {
        val values = FloatArray(9)
        drawMatrix.getValues(values)
        return values[Matrix.MSCALE_X]
    }

    private fun constrainTranslation() {
        val bmp = sourceBitmap ?: return
        val displayed = RectF(0f, 0f, bmp.width.toFloat(), bmp.height.toFloat())
        drawMatrix.mapRect(displayed)

        var dx = 0f
        var dy = 0f

        // Image must fully cover the circle
        if (displayed.width() < circleRect.width()) {
            dx = circleRect.centerX() - displayed.centerX()
        } else {
            if (displayed.left > circleRect.left) dx = circleRect.left - displayed.left
            if (displayed.right < circleRect.right) dx = circleRect.right - displayed.right
        }

        if (displayed.height() < circleRect.height()) {
            dy = circleRect.centerY() - displayed.centerY()
        } else {
            if (displayed.top > circleRect.top) dy = circleRect.top - displayed.top
            if (displayed.bottom < circleRect.bottom) dy = circleRect.bottom - displayed.bottom
        }

        if (dx != 0f || dy != 0f) {
            drawMatrix.postTranslate(dx, dy)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val bmp = sourceBitmap
        if (bmp != null) {
            canvas.drawBitmap(bmp, drawMatrix, bitmapPaint)
        }

        val save = canvas.saveLayer(viewRect, null)
        canvas.drawRect(viewRect, dimPaint)
        canvas.drawCircle(circleRect.centerX(), circleRect.centerY(), circleRect.width() / 2f, clearPaint)
        canvas.restoreToCount(save)

        canvas.drawCircle(circleRect.centerX(), circleRect.centerY(), circleRect.width() / 2f, circlePaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                isDragging = true
                lastFocusX = event.x
                lastFocusY = event.y
                parent?.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_MOVE -> {
                if (isDragging && !scaleDetector.isInProgress && event.pointerCount == 1) {
                    val dx = event.x - lastFocusX
                    val dy = event.y - lastFocusY
                    drawMatrix.postTranslate(dx, dy)
                    constrainTranslation()
                    lastFocusX = event.x
                    lastFocusY = event.y
                    invalidate()
                } else if (event.pointerCount > 1) {
                    lastFocusX = event.getX(0)
                    lastFocusY = event.getY(0)
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                isDragging = false
                parent?.requestDisallowInterceptTouchEvent(false)
            }
        }
        return true
    }
}
