package com.notlord.bambarun.logic

import android.util.Log
import com.notlord.bambarun.utilities.Constants
import com.notlord.bambarun.utilities.Constants.GameLogic
import com.notlord.bambarun.utilities.Constants.GameLogic.COLS
import com.notlord.bambarun.utilities.Constants.GameLogic.TICK_DELAY
import com.notlord.bambarun.utilities.Constants.GameLogic.MIN_TICK_DELAY
import com.notlord.bambarun.utilities.Constants.GameLogic.ROWS
import kotlin.random.Random

class GameManager(private val lives: Int = 3) {
    var speed: Long = TICK_DELAY
        set(value) {
            field = Math.clamp(value, MIN_TICK_DELAY, TICK_DELAY)
        }
    var score: Long = 0L
        private set
    var x: Int = 1
        private set

    var isGameOver: Boolean = false
        private set

    var livesLost: Int = 0
        private set

    private var entities: MutableList<Entity> = mutableListOf()

    fun move(direction: Int) {
        if (x <= 0 && direction == -1) return
        if (x >= COLS - 1 && direction == 1) return

        x += direction
        if (isObstacleAt(x, ROWS - 1)) {
            entities.removeIf { ob -> ob.x == x && ob.y == ROWS - 1 }
            livesLost++
            if (livesLost >= lives) isGameOver = true
        }
        if (isRewardAt(x, ROWS - 1)) {
            entities.removeIf { ob -> ob.x == x && ob.y == ROWS - 1 }
            score += GameLogic.REWARD_SCORE
        }
    }

    private fun addEntity() {
        entities.add(Entity(
            x = Random.nextInt(0, COLS),
            y = 0,
            Math.random() < GameLogic.OBSTACLE_CHANCE
        ))
    }

    fun tick() {
        entities.forEach { ob -> ob.y++ }
        entities.removeIf { ob -> ob.y > ROWS - 1 }
        if (isObstacleAt(x, ROWS - 1)) {
            entities.removeIf { ob -> ob.x == x && ob.y == ROWS - 1 }
            livesLost++
            if (livesLost >= lives) {
                isGameOver = true
                return
            }
        }
        if (isRewardAt(x, ROWS - 1)) {
            entities.removeIf { ob -> ob.x == x && ob.y == ROWS - 1 }
            score += GameLogic.REWARD_SCORE
        }
        score++
        if (Math.random() < GameLogic.ENTITY_CHANCE)
            addEntity()
    }

    fun reset() {
        score = 0L
        isGameOver = false
        livesLost = 0
        entities.clear()
    }

    fun isRewardAt(x: Int, y: Int): Boolean {
        return entities.find { ob -> ob.x == x && ob.y == y && !ob.isObstacle } != null
    }

    fun isObstacleAt(x: Int, y: Int): Boolean {
        return entities.find { ob -> ob.x == x && ob.y == y && ob.isObstacle } != null
    }

    fun saveEntities(): List<String> {
        return entities.map { ob -> "${ob.x},${ob.y},${if (ob.isObstacle) "T" else "F"}" }.toList()
    }

    fun restore(entities: List<String>, score: Long, speed: Long, x: Int, livesLost: Int) {
        this.entities = entities.map { ob -> Entity(ob[0].digitToInt(), ob[2].digitToInt(), ob[4] == 'T') }.toMutableList()
        this.score = score
        this.speed = speed
        this.x = x.coerceIn(0, COLS - 2)
        this.livesLost = livesLost.coerceIn(0, lives)
    }
}