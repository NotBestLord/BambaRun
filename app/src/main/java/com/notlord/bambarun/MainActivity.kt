package com.notlord.bambarun

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorManager
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.notlord.bambarun.logic.GameManager
import com.notlord.bambarun.model.Score
import com.notlord.bambarun.model.ScoreRepository
import com.notlord.bambarun.utilities.Constants
import com.notlord.bambarun.utilities.Constants.GameLogic.COLS
import com.notlord.bambarun.utilities.Constants.GameLogic.ROWS
import com.notlord.bambarun.utilities.Constants.Intent.CONTROLLER
import com.notlord.bambarun.utilities.ImageLoader
import com.notlord.bambarun.utilities.LocationProvider
import com.notlord.bambarun.utilities.SignalManager
import com.notlord.bambarun.utilities.SoundPlayer
import com.notlord.bambarun.utilities.TiltManager

class MainActivity : AppCompatActivity() {

    private lateinit var gameManager: GameManager
    private lateinit var main_FAB_left: FloatingActionButton
    private lateinit var main_FAB_right: FloatingActionButton
    private lateinit var main_IMG_hearts: Array<AppCompatImageView>
    private lateinit var main_IMG_grid : Array<AppCompatImageView>

    private lateinit var scoreRepository: ScoreRepository
    private lateinit var locationProvider: LocationProvider
    private lateinit var soundPlayer: SoundPlayer
    private val handler: Handler = Handler(Looper.getMainLooper())

    private val tickRunnable: Runnable = Runnable {
        Log.d(Constants.Logging.GAME_STATUS, "Game Tick!")
        when (gameManager.tick()) {
            GameManager.TickResult.CRASH -> {
                soundPlayer.playCrash()
            }
            else -> {}
        }
        refreshUI()
        if (!gameManager.isGameOver)
            handler.postDelayed(tickRunnable, gameManager.speed)
    }

    private val tiltTickRunnable: Runnable = Runnable {
        Log.d(Constants.Logging.GAME_STATUS, "Tilt Tick!")
        if (isTiltControlled) {
            if (TiltManager.getInstance().isTiltedLeft())
                moveCharacter(-1)
            if (TiltManager.getInstance().isTiltedRight())
                moveCharacter(1)
            if (TiltManager.getInstance().isTiltedForward())
                gameManager.speed -= 20
            if (TiltManager.getInstance().isTiltedBackward())
                gameManager.speed += 20
        }
        refreshUI()
        if (!gameManager.isGameOver && isTiltControlled)
            handler.postDelayed(tiltTickRunnable, Constants.GameLogic.TILT_DELAY)
    }

    private var isTiltControlled: Boolean = false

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

        scoreRepository = ScoreRepository(this)
        locationProvider = LocationProvider(this)
        soundPlayer = SoundPlayer(this)

        isTiltControlled = intent.getBooleanExtra(CONTROLLER, false)

        findViews()

        gameManager = GameManager(main_IMG_hearts.size)
        if (intent.getBooleanExtra(Constants.Intent.FAST, false))
            gameManager.speed = Constants.GameLogic.MIN_TICK_DELAY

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
        outState.putLong(Constants.StateKeys.CURRENT_SPEED, gameManager.score)
        outState.putLong(Constants.StateKeys.CURRENT_SCORE, gameManager.speed)
        outState.putInt(Constants.StateKeys.CURRENT_POSITION, gameManager.x)
        outState.putInt(Constants.StateKeys.LIVES_LOST, gameManager.livesLost)
        outState.putBoolean(Constants.StateKeys.TILT_CONTROLLED, isTiltControlled)
    }

    fun restoreInstanceState(savedInstanceState: Bundle) {
        val entities = savedInstanceState
            .getStringArrayList(Constants.StateKeys.CURRENT_ENTITIES) ?: return
        gameManager.restore(
            entities = entities,
            score = savedInstanceState.getLong(Constants.StateKeys.CURRENT_SCORE),
            speed = savedInstanceState.getLong(Constants.StateKeys.CURRENT_SPEED),
            x = savedInstanceState.getInt(Constants.StateKeys.CURRENT_POSITION),
            livesLost = savedInstanceState.getInt (Constants.StateKeys.LIVES_LOST)
        )
        isTiltControlled = savedInstanceState.getBoolean(Constants.StateKeys.TILT_CONTROLLED)
    }

    override fun onStart() {
        super.onStart()
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onStart")
        startTicking()
        TiltManager.getInstance().calibrate()
    }

    override fun onResume() {
        super.onResume()
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onResume")
        startTicking()
        TiltManager.getInstance().calibrate()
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
        soundPlayer.release()
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onDestroy")
    }

    private fun startTicking() {
        handler.removeCallbacks(tickRunnable)
        handler.removeCallbacks(tiltTickRunnable)
        handler.postDelayed(tickRunnable, gameManager.speed)
        if (isTiltControlled)
            handler.postDelayed(tiltTickRunnable, Constants.GameLogic.TILT_DELAY)
    }
    private fun stopTicking() {
        handler.removeCallbacks(tickRunnable)
        handler.removeCallbacks(tiltTickRunnable)
    }

    fun moveCharacter(dir: Int) {
        when (gameManager.move(dir)) {
            GameManager.TickResult.CRASH -> {
                soundPlayer.playCrash()
            }
            else -> {}
        }
    }

    private fun initViews() {
        if (isTiltControlled) {
            main_FAB_left.hide()
            main_FAB_right.hide()
        }
        else {
            main_FAB_left.setOnClickListener { move(-1) }
            main_FAB_right.setOnClickListener { move(1) }
        }
        refreshUI()
    }

    private fun move(direction: Int) {
        if (gameManager.isGameOver) return
        moveCharacter(direction)
        refreshUI()
    }

    private fun refreshUI() {
        if (gameManager.isGameOver) { // Lose:
            Log.d(Constants.Logging.GAME_STATUS, "Game Over!")
            main_IMG_hearts.forEach { heart -> heart.isVisible = false }
            SignalManager.getInstance().vibrate()
            SignalManager.getInstance().toast("Bamba Baby is DEAD!", SignalManager.ToastLength.SHORT)
            soundPlayer.playCrash()
            locationProvider.getLocation { location ->
                val record = Score(
                    name = "Me",
                    score = gameManager.score,
                    timestamp = System.currentTimeMillis(),
                    lat = location?.latitude,
                    lng = location?.longitude
                )
                scoreRepository.add(record)
                startActivity(Intent(this, LeaderboardActivity::class.java))
                finish()
            }
            return
        }
        // grid:
        main_IMG_grid.forEachIndexed { index, view ->
            val x: Int = index % COLS
            val y: Int = index / COLS
            if (y == ROWS - 1 && x == gameManager.x) {
                ImageLoader.getInstance().loadImage(
                    Constants.GameAssets.PLAYER_IMAGE, view
                )
                view.visibility = View.VISIBLE
            }
            else {
                if (gameManager.isObstacleAt(x, y))
                    ImageLoader.getInstance().loadImage(
                        Constants.GameAssets.OBSTACLE_IMAGE, view
                    )
                else if (gameManager.isRewardAt(x, y))
                    ImageLoader.getInstance().loadImage(
                        Constants.GameAssets.REWARD_IMAGE, view
                    )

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