package com.notlord.bambarun

import android.app.Application
import com.notlord.bambarun.model.SharedPreferencesManager

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        SharedPreferencesManager.init(this)
    }
}