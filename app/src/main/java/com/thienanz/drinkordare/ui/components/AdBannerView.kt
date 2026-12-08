package com.thienanz.drinkordare.ui.components

import android.content.res.Configuration
import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowInsets
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.thienanz.drinkordare.ads.AdMobManager
import com.thienanz.drinkordare.util.findActivity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
fun AdBannerView(
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var adViewRef by remember { mutableStateOf<AdView?>(null) }

    DisposableEffect(lifecycleOwner, adViewRef) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> adViewRef?.resume()
                Lifecycle.Event.ON_PAUSE -> adViewRef?.pause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            modifier = Modifier.wrapContentHeight(),
            factory = { context ->
                val activity = context.findActivity()
                val adView = AdView(activity ?: context)
                adView.adUnitId = AdMobManager.bannerAdUnitId

                val adWidthPixels = if (activity != null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        val windowMetrics = activity.windowManager.currentWindowMetrics
                        val bounds = windowMetrics.bounds
                        var insets = windowMetrics.windowInsets.getInsetsIgnoringVisibility(
                            WindowInsets.Type.systemBars()
                        )
                        if (activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                            insets = windowMetrics.windowInsets.getInsetsIgnoringVisibility(
                                WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
                            )
                        }
                        val insetsWidth = insets.right + insets.left
                        (bounds.width() - insetsWidth).toFloat()
                    } else {
                        val displayMetrics = DisplayMetrics()
                        @Suppress("DEPRECATION")
                        activity.windowManager.defaultDisplay.getMetrics(displayMetrics)
                        displayMetrics.widthPixels.toFloat()
                    }
                } else {
                    context.resources.displayMetrics.widthPixels.toFloat()
                }

                val density = context.resources.displayMetrics.density.coerceAtLeast(1f)
                val adWidth = (adWidthPixels / density).toInt().coerceAtLeast(320)

                val adaptiveAdSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                    activity ?: context,
                    adWidth
                )
                adView.setAdSize(adaptiveAdSize)
                adView.loadAd(AdRequest.Builder().build())
                adViewRef = adView
                adView
            },
            onRelease = { adView ->
                adView.destroy()
                if (adViewRef === adView) {
                    adViewRef = null
                }
            }
        )
    }
}
