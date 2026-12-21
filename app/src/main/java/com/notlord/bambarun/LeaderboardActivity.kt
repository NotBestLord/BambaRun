package com.notlord.bambarun

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.notlord.bambarun.interfaces.ScoreCallback
import com.notlord.bambarun.model.Score
import com.notlord.bambarun.utilities.SignalManager

class LeaderboardActivity : AppCompatActivity() {
    private lateinit var listFragment: ScoreListFragment
    private lateinit var mapFragment: MapFragment
    private lateinit var leaderboard_BTN_go_back: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_leaderboard)
        listFragment = ScoreListFragment()
        mapFragment = MapFragment()
        listFragment.callback = object : ScoreCallback {
            override fun onScoreClicked(score: Score) {
                val lat = score.lat
                val lng = score.lng
                if (lat != null && lng != null) {
                    mapFragment.zoomTo(lat, lng)
                } else {
                    SignalManager.getInstance().toast(
                        "No location for this score",
                        SignalManager.ToastLength.SHORT
                    )
                }
            }
        }
        supportFragmentManager.beginTransaction()
            .replace(R.id.high_scores_FRAME_list, listFragment)
            .replace(R.id.high_scores_FRAME_map, mapFragment)
            .commit()
        leaderboard_BTN_go_back = findViewById(R.id.leaderboard_BTN_go_back)
        leaderboard_BTN_go_back.setOnClickListener {
            startActivity(Intent(this, MainMenuActivity::class.java))
        }
    }
}