package com.notlord.bambarun

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import com.notlord.bambarun.utilities.ImageLoader
import com.notlord.bambarun.utilities.SharedPreferencesManager
import com.notlord.bambarun.utilities.SignalManager
import com.notlord.bambarun.utilities.TiltManager

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        SharedPreferencesManager.init(this)
        ImageLoader.init()
        SignalManager.init(this)
        TiltManager.init(this)
    }
}