package com.thienanz.drinkordare.ads

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.thienanz.drinkordare.BuildConfig
import com.thienanz.drinkordare.analytics.AnalyticsTracker
import com.thienanz.drinkordare.util.findActivity
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

private const val TAG = "AdMobManager"

/**
 * Configurable frequency-capping policy for testing revenue vs retention balance.
 */
data class AdFrequencyPolicy(
    val minCompletedTurnsBetweenAds: Int = 6,
    val minCooldownMillis: Long = 90_000L,
    val maxInterstitialsPerSession: Int = 6
)

class InterstitialFrequencyCapper(
    var policy: AdFrequencyPolicy = AdFrequencyPolicy()
) {
    private var lastShownRound: Int = 0
    private var lastShownTimestampMs: Long = 0L
    private var sessionImpressions: Int = 0

    fun canShow(completedRounds: Int, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (completedRounds < policy.minCompletedTurnsBetweenAds) return false
        if (sessionImpressions >= policy.maxInterstitialsPerSession) return false
        if (lastShownRound > 0 && (completedRounds - lastShownRound) < policy.minCompletedTurnsBetweenAds) {
            return false
        }
        if (lastShownTimestampMs > 0L && (nowMs - lastShownTimestampMs) < policy.minCooldownMillis) {
            return false
        }
        return true
    }

    fun recordShown(completedRounds: Int, nowMs: Long = System.currentTimeMillis()): Int {
        lastShownRound = completedRounds
        lastShownTimestampMs = nowMs
        sessionImpressions += 1
        return sessionImpressions
    }

    fun resetMatchRounds() {
        lastShownRound = 0
    }

    fun resetAll() {
        lastShownRound = 0
        lastShownTimestampMs = 0L
        sessionImpressions = 0
    }
}

object AdMobManager {

    val bannerAdUnitId: String
        get() = if (BuildConfig.DEBUG) {
            "ca-app-pub-3940256099942544/6300978111"
        } else {
            "ca-app-pub-1541435540155901/1676359262"
        }

    val interstitialAdUnitId: String
        get() = if (BuildConfig.DEBUG) {
            "ca-app-pub-3940256099942544/1033173712"
        } else {
            "ca-app-pub-1541435540155901/7587161494"
        }

    val rewardedAdUnitId: String
        get() = if (BuildConfig.DEBUG) {
            "ca-app-pub-3940256099942544/5224354917"
        } else {
            "ca-app-pub-1541435540155901/2470566183"
        }

    private var appContext: Context? = null
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var isInterstitialLoading = false
    private var isRewardedLoading = false
    private var interstitialRetryAttempt = 0
    private var rewardedRetryAttempt = 0

    private val mainHandler = Handler(Looper.getMainLooper())
    val frequencyCapper = InterstitialFrequencyCapper()

    var isRewardedReady by mutableStateOf(false)
        private set

    var isFullScreenAdShowing by mutableStateOf(false)
        private set

    fun init(context: Context) {
        val app = context.applicationContext
        appContext = app
        try {
            MobileAds.initialize(app) { initializationStatus ->
                Log.d(TAG, "AdMob Initialized: $initializationStatus")
                mainHandler.post {
                    loadInterstitial(app)
                    loadRewarded(app)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize AdMob", e)
        }
    }

    fun onNewMatchStarted() {
        frequencyCapper.resetMatchRounds()
        appContext?.let {
            loadInterstitial(it)
            loadRewarded(it)
        }
    }

    fun loadInterstitial(context: Context) {
        val app = context.applicationContext
        if (interstitialAd != null || isInterstitialLoading) return
        isInterstitialLoading = true
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            app,
            interstitialAdUnitId,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    isInterstitialLoading = false
                    interstitialRetryAttempt = 0
                    Log.d(TAG, "Interstitial Ad Loaded successfully")
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    interstitialAd = null
                    isInterstitialLoading = false
                    Log.e(TAG, "Interstitial Ad Failed to load: ${adError.message}")
                    if (interstitialRetryAttempt < 3) {
                        interstitialRetryAttempt += 1
                        val delayMs = (1L shl interstitialRetryAttempt) * 4_000L
                        mainHandler.postDelayed({ loadInterstitial(app) }, delayMs)
                    }
                }
            }
        )
    }

    fun maybeShowInterstitial(
        context: Context,
        completedRounds: Int,
        canShowInGameState: Boolean,
        onFinished: () -> Unit = {}
    ) {
        if (!canShowInGameState || isFullScreenAdShowing) {
            onFinished()
            return
        }
        if (!frequencyCapper.canShow(completedRounds)) {
            onFinished()
            return
        }
        showInterstitial(context, completedRounds, onFinished)
    }

    fun showInterstitial(
        context: Context,
        completedRounds: Int = 0,
        onAdDismissed: () -> Unit = {}
    ) {
        val app = context.applicationContext
        val activity = context.findActivity()
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            Log.w(TAG, "Activity is finishing/destroyed or null. Not showing interstitial.")
            onAdDismissed()
            return
        }

        val ad = interstitialAd
        if (ad != null) {
            isFullScreenAdShowing = true
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdShowedFullScreenContent() {
                    val count = frequencyCapper.recordShown(completedRounds)
                    AnalyticsTracker.trackInterstitialAdShown(completedRounds, count)
                }

                override fun onAdDismissedFullScreenContent() {
                    interstitialAd = null
                    isFullScreenAdShowing = false
                    activity.runOnUiThread {
                        onAdDismissed()
                        loadInterstitial(app)
                    }
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    interstitialAd = null
                    isFullScreenAdShowing = false
                    activity.runOnUiThread {
                        onAdDismissed()
                        loadInterstitial(app)
                    }
                }
            }
            ad.show(activity)
        } else {
            activity.runOnUiThread {
                onAdDismissed()
                loadInterstitial(app)
            }
        }
    }

    fun loadRewarded(context: Context) {
        val app = context.applicationContext
        if (rewardedAd != null || isRewardedLoading) return
        isRewardedLoading = true
        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(
            app,
            rewardedAdUnitId,
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    isRewardedReady = true
                    isRewardedLoading = false
                    rewardedRetryAttempt = 0
                    Log.d(TAG, "Rewarded Ad Loaded successfully")
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    rewardedAd = null
                    isRewardedReady = false
                    isRewardedLoading = false
                    Log.e(TAG, "Rewarded Ad Failed to load: ${adError.message}")
                    if (rewardedRetryAttempt < 3) {
                        rewardedRetryAttempt += 1
                        val delayMs = (1L shl rewardedRetryAttempt) * 4_000L
                        mainHandler.postDelayed({ loadRewarded(app) }, delayMs)
                    }
                }
            }
        )
    }

    fun showRewarded(
        context: Context,
        placement: String = "summary_bonus",
        onRewardEarned: () -> Unit,
        onFailed: () -> Unit = {}
    ) {
        val app = context.applicationContext
        val activity = context.findActivity()
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            Log.w(TAG, "Activity is finishing/destroyed or null. Not showing rewarded ad.")
            onFailed()
            return
        }

        val ad = rewardedAd
        if (ad != null && !isFullScreenAdShowing) {
            isFullScreenAdShowing = true
            AnalyticsTracker.trackRewardedAdStarted(placement)
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    rewardedAd = null
                    isRewardedReady = false
                    isFullScreenAdShowing = false
                    activity.runOnUiThread { loadRewarded(app) }
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    rewardedAd = null
                    isRewardedReady = false
                    isFullScreenAdShowing = false
                    activity.runOnUiThread {
                        onFailed()
                        loadRewarded(app)
                    }
                }
            }
            ad.show(activity) { rewardItem ->
                Log.d(TAG, "User earned reward: ${rewardItem.amount} ${rewardItem.type}")
                AnalyticsTracker.trackRewardedAdCompleted(placement)
                activity.runOnUiThread { onRewardEarned() }
            }
        } else {
            Log.w(TAG, "Rewarded ad was not ready yet.")
            activity.runOnUiThread {
                onFailed()
                loadRewarded(app)
            }
        }
    }
}
