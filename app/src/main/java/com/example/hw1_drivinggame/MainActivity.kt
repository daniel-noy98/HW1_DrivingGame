package com.example.hw1_drivinggame

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var menuScreen: LinearLayout
    private lateinit var gameScreen: View
    private lateinit var gameOverScreen: LinearLayout
    private lateinit var gameView: GameView
    private lateinit var livesContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Find views
        menuScreen = findViewById(R.id.menuScreen)
        gameScreen = findViewById(R.id.gameScreen)
        gameOverScreen = findViewById(R.id.gameOverScreen)
        gameView = findViewById(R.id.gameView)
        livesContainer = findViewById(R.id.livesContainer)

        // Start button
        findViewById<Button>(R.id.startButton).setOnClickListener {
            startGame()
        }

        // Restart button
        findViewById<Button>(R.id.restartButton).setOnClickListener {
            startGame()
        }

        // Control buttons
        findViewById<Button>(R.id.leftButton).setOnClickListener {
            gameView.moveLeft()
        }

        findViewById<Button>(R.id.rightButton).setOnClickListener {
            gameView.moveRight()
        }

        // Set game over callback
        gameView.setGameOverCallback {
            runOnUiThread {
                showGameOver()
            }
        }

        // Set lives update callback
        gameView.setLivesUpdateCallback { lives ->
            runOnUiThread {
                updateLives(lives)
            }
        }
    }

    private fun startGame() {
        menuScreen.visibility = View.GONE
        gameOverScreen.visibility = View.GONE
        gameScreen.visibility = View.VISIBLE
        updateLives(3)
        gameView.startGame()
    }

    private fun showGameOver() {
        gameScreen.visibility = View.GONE
        gameOverScreen.visibility = View.VISIBLE
    }

    private fun updateLives(lives: Int) {
        livesContainer.removeAllViews()
        for (i in 0 until lives) {
            val heart = View(this)
            val params = LinearLayout.LayoutParams(60, 60)
            params.marginEnd = 8
            heart.layoutParams = params
            heart.setBackgroundResource(R.drawable.heart)
            livesContainer.addView(heart)
        }
    }
}