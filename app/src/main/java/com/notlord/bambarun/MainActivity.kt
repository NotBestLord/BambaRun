package com.notlord.bambarun

import android.os.Bundle
import android.os.CombinedVibration
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.VibratorManager
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.notlord.bambarun.logic.GameManager
import com.notlord.bambarun.utilities.Constants
import com.notlord.bambarun.utilities.Constants.GameLogic.COLS
import com.notlord.bambarun.utilities.Constants.GameLogic.ROWS

class MainActivity : AppCompatActivity() {

    private lateinit var gameManager: GameManager
    private lateinit var main_FAB_left: FloatingActionButton
    private lateinit var main_FAB_right: FloatingActionButton
    private lateinit var main_IMG_hearts: Array<AppCompatImageView>
    private lateinit var main_IMG_grid : Array<AppCompatImageView>

    private lateinit var vibrator: VibratorManager
    private val handler: Handler = Handler(Looper.getMainLooper())

    private val tickRunnable: Runnable = Runnable {
        Log.d(Constants.Logging.GAME_STATUS, "Game Ticked!")
        gameManager.tick()
        refreshUI()
        if (!gameManager.isGameOver)
            handler.postDelayed(tickRunnable, Constants.GameLogic.TICK_DELAY)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onCreate")

        findViews()
        vibrator = getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager
        gameManager = GameManager(main_IMG_hearts.size)
        savedInstanceState?.let{ restoreInstanceState(it) }
        initViews()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onSaveInstanceState")
        outState.putStringArrayList(
            Constants.StateKeys.CURRENT_ENTITIES,
            ArrayList(gameManager.saveEntities())
        )
        outState.putLong(Constants.StateKeys.CURRENT_SCORE, gameManager.score)
        outState.putInt(Constants.StateKeys.CURRENT_POSITION, gameManager.x)
        outState.putInt(Constants.StateKeys.LIVES_LOST, gameManager.livesLost)

    }

    fun restoreInstanceState(savedInstanceState: Bundle) {
        val entities = savedInstanceState
            .getStringArrayList(Constants.StateKeys.CURRENT_ENTITIES) ?: return
        gameManager.restore(
            entities = entities,
            score = savedInstanceState.getLong(Constants.StateKeys.CURRENT_SCORE),
            x = savedInstanceState.getInt(Constants.StateKeys.CURRENT_POSITION),
            livesLost = savedInstanceState.getInt (Constants.StateKeys.LIVES_LOST)
        )
    }

    override fun onStart() {
        super.onStart()
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onStart")
        startTicking()
    }

    override fun onResume() {
        super.onResume()
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onResume")
        startTicking()
    }

    override fun onPause() {
        super.onPause()
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onStop")
        stopTicking()
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onDestroy")
    }

    private fun startTicking() {
        handler.removeCallbacks(tickRunnable)
        handler.postDelayed(tickRunnable, Constants.GameLogic.TICK_DELAY)
    }
    private fun stopTicking() {
        handler.removeCallbacks(tickRunnable)
    }
    private fun initViews() {
        main_FAB_left.setOnClickListener { move(-1) }
        main_FAB_right.setOnClickListener { move(1) }
        refreshUI()
    }

    private fun move(direction: Int) {
        if (gameManager.isGameOver) return
        gameManager.move(direction)
        refreshUI()
    }

    private fun refreshUI() {
        if (gameManager.isGameOver) { // Lose:
            Log.d(Constants.Logging.GAME_STATUS, "Game Over!")
            vibrator.vibrate(CombinedVibration.createParallel(VibrationEffect.createOneShot(500L, VibrationEffect.DEFAULT_AMPLITUDE)))
            Toast.makeText(this, R.string.toast_msg, Toast.LENGTH_SHORT).show()
            gameManager.reset()
        }
        // grid:
        main_IMG_grid.forEachIndexed { index, view ->
            val x: Int = index % COLS
            val y: Int = index / COLS
            if (y == ROWS - 1 && x == gameManager.x) {
                view.setImageResource(Constants.GameAssets.PLAYER_IMAGE)
                view.visibility = View.VISIBLE
            }
            else {
                if (gameManager.isObstacleAt(x, y))
                    view.setImageResource(Constants.GameAssets.OBSTACLE_IMAGE)
                else if (gameManager.isRewardAt(x, y))
                    view.setImageResource(Constants.GameAssets.REWARD_IMAGE)

                view.visibility = if (gameManager.isObstacleAt(x, y) || gameManager.isRewardAt(x, y))
                    View.VISIBLE
                else
                    View.INVISIBLE
            }
        }
        // hearts:
        val heartsLeft = main_IMG_hearts.size - gameManager.livesLost
        main_IMG_hearts.forEachIndexed { index, heart ->
            heart.visibility = if (index < heartsLeft)
                View.VISIBLE
            else
                View.INVISIBLE
        }
    }

    private fun findViews() {
        main_FAB_left = findViewById(R.id.main_FAB_left)
        main_FAB_right = findViewById(R.id.main_FAB_right)
        main_IMG_hearts = arrayOf(
            findViewById(R.id.main_IMG_heart_0),
            findViewById(R.id.main_IMG_heart_1),
            findViewById(R.id.main_IMG_heart_2),
        )
        main_IMG_grid = arrayOf(
            findViewById(R.id.main_IMG_grid_00),
            findViewById(R.id.main_IMG_grid_01),
            findViewById(R.id.main_IMG_grid_02),
            findViewById(R.id.main_IMG_grid_03),
            findViewById(R.id.main_IMG_grid_04),
            findViewById(R.id.main_IMG_grid_10),
            findViewById(R.id.main_IMG_grid_11),
            findViewById(R.id.main_IMG_grid_12),
            findViewById(R.id.main_IMG_grid_13),
            findViewById(R.id.main_IMG_grid_14),
            findViewById(R.id.main_IMG_grid_20),
            findViewById(R.id.main_IMG_grid_21),
            findViewById(R.id.main_IMG_grid_22),
            findViewById(R.id.main_IMG_grid_23),
            findViewById(R.id.main_IMG_grid_24),
            findViewById(R.id.main_IMG_grid_30),
            findViewById(R.id.main_IMG_grid_31),
            findViewById(R.id.main_IMG_grid_32),
            findViewById(R.id.main_IMG_grid_33),
            findViewById(R.id.main_IMG_grid_34),
            findViewById(R.id.main_IMG_grid_40),
            findViewById(R.id.main_IMG_grid_41),
            findViewById(R.id.main_IMG_grid_42),
            findViewById(R.id.main_IMG_grid_43),
            findViewById(R.id.main_IMG_grid_44),
            findViewById(R.id.main_IMG_grid_50),
            findViewById(R.id.main_IMG_grid_51),
            findViewById(R.id.main_IMG_grid_52),
            findViewById(R.id.main_IMG_grid_53),
            findViewById(R.id.main_IMG_grid_54),
        )
    }
}