package com.notlord.bambarun.utilities

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.notlord.bambarun.R

class SoundPlayer(context: Context) {
    private val soundPool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val crashId = soundPool.load(context, R.raw.crash, 1)

    fun playCrash() {
        soundPool.play(crashId, 1f, 1f, 1, 0, 1f)
    }

    fun release() = soundPool.release()
}