package com.example.drinkordare.ui.components

import android.app.Activity
import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowInsets
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.drinkordare.ads.AdMobManager
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
fun AdBannerView(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            modifier = Modifier.wrapContentHeight(),
            factory = { context ->
                val adView = AdView(context)
                adView.adUnitId = AdMobManager.bannerAdUnitId

                var adWidthPixels = 0f
                if (context is Activity) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        val windowMetrics = context.windowManager.currentWindowMetrics
                        val bounds = windowMetrics.bounds
                        var insets = windowMetrics.windowInsets.getInsetsIgnoringVisibility(
                            WindowInsets.Type.systemBars()
                        )
                        if (context.resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE) {
                            insets = windowMetrics.windowInsets.getInsetsIgnoringVisibility(
                                WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
                            )
                        }
                        val insetsWidth = insets.right + insets.left
                        adWidthPixels = (bounds.width() - insetsWidth).toFloat()
                    } else {
                        val displayMetrics = DisplayMetrics()
                        @Suppress("DEPRECATION")
                        context.windowManager.defaultDisplay.getMetrics(displayMetrics)
                        adWidthPixels = displayMetrics.widthPixels.toFloat()
                    }
                } else {
                    val displayMetrics = context.resources.displayMetrics
                    adWidthPixels = displayMetrics.widthPixels.toFloat()
                }

                val density = context.resources.displayMetrics.density
                val adWidth = (adWidthPixels / density).toInt()

                val adaptiveAdSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidth)
                adView.setAdSize(adaptiveAdSize)
                adView.loadAd(AdRequest.Builder().build())
                adView
            }
        )
    }
}
