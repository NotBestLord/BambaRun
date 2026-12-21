package com.notlord.bambarun

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.notlord.bambarun.utilities.Constants

class MainMenuActivity : AppCompatActivity() {
    private lateinit var menu_BTN_start_game: MaterialButton
    private lateinit var menu_BTN_start_game_fast: MaterialButton
    private lateinit var menu_BTN_start_game_tilt: MaterialButton
    private lateinit var menu_BTN_scores: MaterialButton
    private var pendingGameIntent: Intent? = null

    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        pendingGameIntent?.let { startActivity(it) }
        pendingGameIntent = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main_menu)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViews()
        initViews()
    }

    private fun initViews() {
        menu_BTN_start_game.setOnClickListener {
            val playIntent = Intent(this, MainActivity::class.java)
            startGame(playIntent)
        }
        menu_BTN_start_game_fast.setOnClickListener {
            val playIntent = Intent(this, MainActivity::class.java).apply {
                putExtra(Constants.Intent.FAST, true)
            }
            startGame(playIntent)
        }
        menu_BTN_start_game_tilt.setOnClickListener {
            val playIntent = Intent(this, MainActivity::class.java).apply {
                putExtra(Constants.Intent.CONTROLLER, true)
            }
            startGame(playIntent)
        }
        menu_BTN_scores.setOnClickListener {
            startActivity(Intent(this, LeaderboardActivity::class.java))
        }
    }

    fun Context.hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED

    private fun startGame(intent: Intent) {
        if (hasLocationPermission()) {
            startActivity(intent)
        } else {
            pendingGameIntent = intent
            locationPermissionRequest.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    private fun findViews() {
        menu_BTN_start_game = findViewById(R.id.menu_BTN_start_game)
        menu_BTN_start_game_fast = findViewById(R.id.menu_BTN_start_game_fast)
        menu_BTN_start_game_tilt = findViewById(R.id.menu_BTN_start_game_tilt)
        menu_BTN_scores = findViewById(R.id.menu_BTN_scores)
    }
}