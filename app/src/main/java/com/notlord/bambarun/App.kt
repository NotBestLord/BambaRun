package com.notlord.bambarun

import android.app.Application
import com.notlord.bambarun.utilities.ImageLoader
import com.notlord.bambarun.utilities.SharedPreferencesManager
import com.notlord.bambarun.utilities.SignalManager

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        SharedPreferencesManager.init(this)
        ImageLoader.init()
        SignalManager.init(this)
    }
}