package ch.benlu.smsforwarderapp.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.MobileAds
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Handles Google User Messaging Platform (UMP) consent and Mobile Ads SDK initialization.
 *
 * Ads are only requested after UMP reports that consent allows ad requests
 * ([canRequestAds]). In regions where consent is required (EEA, UK, Switzerland, and
 * US state privacy signals as configured in AdMob), UMP shows Google's consent form
 * before any ad request is made. Users can reopen the form from Settings whenever UMP
 * reports that privacy options are required.
 */
object AdConsentManager {
    private const val TAG = "AdConsentManager"

    private val _canRequestAds = MutableStateFlow(false)
    val canRequestAds: StateFlow<Boolean> = _canRequestAds.asStateFlow()

    private val _privacyOptionsRequired = MutableStateFlow(false)
    val privacyOptionsRequired: StateFlow<Boolean> = _privacyOptionsRequired.asStateFlow()

    private val mobileAdsInitialized = AtomicBoolean(false)

    /**
     * Requests fresh consent information and shows the consent form if required.
     * Must be called from the main thread (typically from Activity.onCreate).
     */
    fun refreshConsent(activity: Activity) {
        val consentInformation = UserMessagingPlatform.getConsentInformation(activity)
        val params = ConsentRequestParameters.Builder()
            .setTagForUnderAgeOfConsent(false)
            .build()

        consentInformation.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    if (formError != null) {
                        Log.w(TAG, "Consent form error ${formError.errorCode}: ${formError.message}")
                    }
                    updateStateAndInitialize(activity)
                }
            },
            {
                Log.w(TAG, "Consent info update failed ${it.errorCode}: ${it.message}")
                updateStateAndInitialize(activity)
            }
        )
    }

    /**
     * Reopens the UMP privacy options form (for users in regions where consent choices
     * must remain editable). [onFinished] is called with true when the form was shown
     * and dismissed without error.
     */
    fun showPrivacyOptionsForm(activity: Activity, onFinished: (Boolean) -> Unit = {}) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
            if (formError != null) {
                Log.w(TAG, "Privacy options form error ${formError.errorCode}: ${formError.message}")
            }
            updateStateAndInitialize(activity)
            onFinished(formError == null)
        }
    }

    private fun updateStateAndInitialize(context: Context) {
        val consentInformation = UserMessagingPlatform.getConsentInformation(context)
        val canRequest = consentInformation.canRequestAds()
        _canRequestAds.value = canRequest
        _privacyOptionsRequired.value =
            consentInformation.privacyOptionsRequirementStatus ==
                ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

        Log.d(
            TAG,
            "Consent status=${consentInformation.consentStatus}, canRequestAds=$canRequest, " +
                "privacyOptionsRequired=${_privacyOptionsRequired.value}"
        )

        // Initialize the Mobile Ads SDK only once consent allows ad requests.
        if (canRequest && mobileAdsInitialized.compareAndSet(false, true)) {
            MobileAds.initialize(context.applicationContext) {
                Log.d(TAG, "Mobile Ads SDK initialized")
            }
        }
    }
}
