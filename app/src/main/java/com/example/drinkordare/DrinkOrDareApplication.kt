package com.example.drinkordare

import android.app.Application
import com.example.drinkordare.ads.AdMobManager
import com.example.drinkordare.audio.GameAudioManager
import com.example.drinkordare.data.LanguageManager

class DrinkOrDareApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        LanguageManager.init(this)
        GameAudioManager.init(this)
        AdMobManager.init(this)
    }

    override fun onTerminate() {
        super.onTerminate()
        GameAudioManager.release()
    }
}
