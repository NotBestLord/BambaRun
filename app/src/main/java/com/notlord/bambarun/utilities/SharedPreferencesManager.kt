package com.notlord.bambarun.utilities

import android.content.Context
import android.content.SharedPreferences
import com.notlord.bambarun.utilities.Constants.Files.SHARED_PREFS_FILENAME
import androidx.core.content.edit

class SharedPreferencesManager private constructor(context: Context) {
    val sharedPrefs: SharedPreferences = context.getSharedPreferences(
        SHARED_PREFS_FILENAME, Context.MODE_PRIVATE
    )
    companion object {
        private lateinit var manager: SharedPreferencesManager

        fun init(context: Context) = run { manager = SharedPreferencesManager(context) }
        fun getInstance() = manager
    }


    fun putString(key: String, value: String) {
        sharedPrefs.edit { putString(key, value) }
    }


    fun getString(key: String, default: String): String =
        sharedPrefs.getString(key, default) ?: default

}