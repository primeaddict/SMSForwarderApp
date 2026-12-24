package ch.benlu.smsforwarderapp.ads

import ch.benlu.smsforwarderapp.BuildConfig

/**
 * Ad unit IDs used by the app.
 *
 * Real IDs come from the untracked `admob.properties` file (or environment variables).
 * When those are not configured, or in debug builds, Google's official test ad unit is
 * used so that no real ads are served (and no invalid traffic is generated) during
 * development. See `README.md` for setup instructions.
 */
object AdIds {
    /** Google's official test banner ad unit ID. */
    const val TEST_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"

    /** True when the app is serving test ads instead of real AdMob ads. */
    val isUsingTestAds: Boolean
        get() = BuildConfig.DEBUG || BuildConfig.ADMOB_USING_TEST_ADS

    val bannerUnitId: String
        get() = if (isUsingTestAds) TEST_BANNER_UNIT_ID else BuildConfig.ADMOB_BANNER_UNIT_ID
}
