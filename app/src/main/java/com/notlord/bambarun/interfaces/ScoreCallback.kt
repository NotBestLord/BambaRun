package com.notlord.bambarun.interfaces

import com.notlord.bambarun.model.Score

interface ScoreCallback {
    fun onScoreClicked(score: Score)
}