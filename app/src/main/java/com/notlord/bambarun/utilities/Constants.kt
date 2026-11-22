package com.notlord.bambarun.utilities

import com.notlord.bambarun.R

object Constants {
    object GameLogic {
        const val ROWS: Int = 4
        const val COLS: Int = 3
        const val OBSTACLE_CHANCE: Double = 0.66
        const val TICK_DELAY: Long = 1_000L
    }
    object GameAssets {
        val obstacleImage: Int = R.drawable.cheetos
        val playerImage: Int = R.drawable.bamba
    }
    object Logging {
        const val LIFECYCLE_TAG: String = "Lifecycle"
        const val GAME_STATUS: String = "Game Status"
    }
    object StateKeys {
        const val CURRENT_POSITION: String = "CURRENT_POSITION"
        const val CURRENT_OBSTACLES: String = "CURRENT_OBSTACLES"
        const val LIVES_LOST: String = "LIVES_LOST"
    }
}