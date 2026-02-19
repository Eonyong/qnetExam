package com.qnetexam.qnetexan.util

import android.content.pm.ApplicationInfo
import android.content.Context
import com.qnetexam.qnetexan.R

object AdMobConfig {
    // Google sample test ad unit IDs for development/debug builds.
    private const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
    private const val TEST_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    private const val TEST_NATIVE_AD_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"

    fun getBannerAdUnitId(context: Context): String {
        return if (isDebuggable(context)) TEST_BANNER_AD_UNIT_ID else context.getString(R.string.ad_sdk)
    }

    fun getInterstitialAdUnitId(context: Context): String {
        return if (isDebuggable(context)) TEST_INTERSTITIAL_AD_UNIT_ID else context.getString(R.string.full_ad)
    }

    fun getNativeAdUnitId(context: Context): String {
        return if (isDebuggable(context)) TEST_NATIVE_AD_UNIT_ID else context.getString(R.string.native_ad)
    }

    private fun isDebuggable(context: Context): Boolean {
        return (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    }
}
