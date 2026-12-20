package com.notlord.bambarun.utilities

import com.notlord.bambarun.R

object Constants {
    object GameLogic {
        const val ROWS: Int = 6
        const val COLS: Int = 5
        const val ENTITY_CHANCE: Double = 0.8
        const val OBSTACLE_CHANCE: Double = 0.8
        const val REWARD_SCORE: Long = 20L
        const val TICK_DELAY: Long = 1_000L
        const val MIN_TICK_DELAY: Long = 400L
        const val TILT_DELAY: Long = 200L
        const val MIN_TILT_DEG: Int = 30
    }
    object GameAssets {
        val OBSTACLE_IMAGE: Int = R.drawable.cheetos
        val REWARD_IMAGE: Int = R.drawable.bamba_bag
        val PLAYER_IMAGE: Int = R.drawable.bamba
    }
    object Intent {
        const val CONTROLLER: String = "CONTROLLER"
        const val FAST: String = "FAST"
    }
    object Logging {
        const val LIFECYCLE_TAG: String = "Lifecycle"
        const val GAME_STATUS: String = "Game Status"
    }
    object Files {
        const val SHARED_PREFS_FILENAME: String = "bamba_run"
    }
    object StateKeys {
        const val CURRENT_POSITION: String = "CURRENT_POSITION"
        const val CURRENT_SCORE: String = "CURRENT_SCORE"
        const val CURRENT_SPEED: String = "CURRENT_SPEED"
        const val CURRENT_ENTITIES: String = "CURRENT_ENTITIES"
        const val LIVES_LOST: String = "LIVES_LOST"
        const val TILT_CONTROLLED: String = "TILT_CONTROLLED"
    }
}