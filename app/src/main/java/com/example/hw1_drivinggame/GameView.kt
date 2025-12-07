package com.example.hw1_drivinggame

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.AttributeSet
import android.view.View
import kotlin.random.Random

class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint()
    private var carPosition = 1
    private var lives = 3
    private var speed = 5f
    private val obstacles = mutableListOf<Obstacle>()
    private var isGameRunning = false

    private val lanes = 3
    private var laneWidth = 0f
    private var gameWidth = 0f
    private var gameHeight = 0f

    private val handler = Handler(Looper.getMainLooper())
    private val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

    private var gameOverCallback: (() -> Unit)? = null
    private var livesUpdateCallback: ((Int) -> Unit)? = null

    data class Obstacle(
        var lane: Int,
        var y: Float,
        var collided: Boolean = false
    )

    init {
        paint.isAntiAlias = true
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        gameWidth = w.toFloat()
        gameHeight = h.toFloat()
        laneWidth = gameWidth / lanes
    }

    fun startGame() {
        carPosition = 1
        lives = 3
        speed = 5f
        obstacles.clear()
        isGameRunning = true
        livesUpdateCallback?.invoke(lives)
        gameLoop()
    }

    fun moveLeft() {
        if (isGameRunning && carPosition > 0) {
            carPosition--
        }
    }

    fun moveRight() {
        if (isGameRunning && carPosition < lanes - 1) {
            carPosition++
        }
    }

    fun setGameOverCallback(callback: () -> Unit) {
        gameOverCallback = callback
    }

    fun setLivesUpdateCallback(callback: (Int) -> Unit) {
        livesUpdateCallback = callback
    }

    private fun gameLoop() {
        if (!isGameRunning) return

        val iterator = obstacles.iterator()
        while (iterator.hasNext()) {
            val obstacle = iterator.next()
            obstacle.y += speed

            if (!obstacle.collided && obstacle.y > gameHeight - 200 && obstacle.y < gameHeight - 100 && obstacle.lane == carPosition) {
                obstacle.collided = true
                handleCrash()
            }

            if (obstacle.y > gameHeight + 50) {
                iterator.remove()
            }
        }

        if (Random.nextFloat() < 0.02f) {
            obstacles.add(Obstacle(Random.nextInt(lanes), -50f))
        }

        speed = minOf(speed + 0.001f, 12f)

        invalidate()
        handler.postDelayed({ gameLoop() }, 30)
    }

    private fun handleCrash() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(200)
        }

        lives--
        livesUpdateCallback?.invoke(lives)

        if (lives <= 0) {
            isGameRunning = false
            gameOverCallback?.invoke()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (gameWidth == 0f || gameHeight == 0f) return

        paint.color = Color.parseColor("#374151")
        canvas.drawRect(0f, 0f, gameWidth, gameHeight, paint)

        paint.color = Color.WHITE
        paint.alpha = 80
        paint.strokeWidth = 4f
        for (i in 1 until lanes) {
            val x = i * laneWidth
            var y = 0f
            while (y < gameHeight) {
                canvas.drawLine(x, y, x, y + 40, paint)
                y += 80
            }
        }

        paint.color = Color.parseColor("#4B5563")
        paint.alpha = 255
        for (obstacle in obstacles) {
            val left = obstacle.lane * laneWidth + (laneWidth - 50) / 2
            val top = obstacle.y
            canvas.drawRoundRect(
                RectF(left, top, left + 50, top + 50),
                8f, 8f, paint
            )
        }

        paint.color = Color.parseColor("#EF4444")
        val carLeft = carPosition * laneWidth + (laneWidth - 60) / 2
        val carTop = gameHeight - 150
        canvas.drawRoundRect(
            RectF(carLeft, carTop, carLeft + 60, carTop + 80),
            12f, 12f, paint
        )

        paint.color = Color.parseColor("#FCA5A5")
        paint.alpha = 128
        canvas.drawRoundRect(
            RectF(carLeft + 8, carTop + 8, carLeft + 52, carTop + 40),
            8f, 8f, paint
        )
    }
}