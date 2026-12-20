package com.notlord.bambarun

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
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
            startActivity(playIntent)
        }
        menu_BTN_start_game_fast.setOnClickListener {
            val playIntent = Intent(this, MainActivity::class.java).apply {
                putExtra(Constants.Intent.FAST, true)
            }
            startActivity(playIntent)
        }
        menu_BTN_start_game_tilt.setOnClickListener {
            val playIntent = Intent(this, MainActivity::class.java).apply {
                putExtra(Constants.Intent.CONTROLLER, true)
            }
            startActivity(playIntent)
        }
        menu_BTN_scores.setOnClickListener {}
    }

    private fun findViews() {
        menu_BTN_start_game = findViewById(R.id.menu_BTN_start_game)
        menu_BTN_start_game_fast = findViewById(R.id.menu_BTN_start_game_fast)
        menu_BTN_start_game_tilt = findViewById(R.id.menu_BTN_start_game_tilt)
        menu_BTN_scores = findViewById(R.id.menu_BTN_scores)
    }
}