package com.notlord.bambarun.logic

import com.notlord.bambarun.utilities.Constants
import com.notlord.bambarun.utilities.Constants.GameLogic.ROWS
import com.notlord.bambarun.utilities.Constants.GameLogic.COLS
import kotlin.random.Random

class GameManager(private val lives: Int = 3) {
    var x: Int = 1
        private set

    var isGameOver: Boolean = false
        private set

    var livesLost: Int = 0
        private set

    private var obstacles: MutableList<Obstacle> = mutableListOf()

    fun move(direction: Int) {
        if (x <= 0 && direction == -1) return
        if (x >= COLS - 1 && direction == 1) return

        x += direction
        if (isObstacleAt(x, ROWS - 1)) {
            obstacles.removeIf { ob -> ob.x == x && ob.y == ROWS - 1 }
            livesLost++
            if (livesLost >= lives) isGameOver = true
        }
    }

    private fun addObstacle() {
        obstacles.add(Obstacle(
            x = Random.nextInt(0, COLS),
            y = 0,
        ))
    }

    fun tick() {
        obstacles.forEach { ob -> ob.y++ }
        obstacles.removeIf { ob -> ob.y > ROWS - 1 }
        if (isObstacleAt(x, ROWS - 1)) {
            obstacles.removeIf { ob -> ob.x == x && ob.y == ROWS - 1 }
            livesLost++
            if (livesLost >= lives) isGameOver = true
        }
        if (Math.random() < Constants.GameLogic.OBSTACLE_CHANCE)
            addObstacle()
    }

    fun reset() {
        isGameOver = false
        livesLost = 0
        obstacles.clear()
    }

    fun isObstacleAt(x: Int, y: Int): Boolean {
        return obstacles.find { ob -> ob.x == x && ob.y == y } != null
    }

    fun saveObstacles(): List<String> {
        return obstacles.map { ob -> "${ob.x},${ob.y}" }.toList()
    }

    fun restore(obstacles: List<String>, x: Int, livesLost: Int) {
        this.obstacles = obstacles.map { ob -> Obstacle(ob[0].digitToInt(), ob[2].digitToInt()) }.toMutableList()
        this.x = x.coerceIn(0, COLS - 2)
        this.livesLost = livesLost.coerceIn(0, lives)
    }
}