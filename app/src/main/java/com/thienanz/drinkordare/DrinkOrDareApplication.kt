package com.thienanz.drinkordare

import android.app.Application
import com.thienanz.drinkordare.ads.AdMobManager
import com.thienanz.drinkordare.analytics.AnalyticsTracker
import com.thienanz.drinkordare.audio.GameAudioManager
import com.thienanz.drinkordare.data.LanguageManager

class DrinkOrDareApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        LanguageManager.init(this)
        GameAudioManager.init(this)
        AdMobManager.init(this)
        AnalyticsTracker.initAndTrackAppStart(this)
    }
}
