package com.example.ai

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"

private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val INTENT_TOKEN_PREFS = "ondi_appcheck_meta"
private const val HAS_INTENT_TOKEN_KEY = "has_intent_debug_token"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

@Volatile
var activeAppCheckProvider: String = "uninitialized"
    private set

private fun resolveRecaptchaSiteKey(context: Context): String? {
    val resId = context.resources.getIdentifier(
        RECAPTCHA_SITE_KEY_RES,
        "string",
        context.packageName
    )
    if (resId == 0) return null
    return context.getString(resId).takeIf { it.isNotBlank() }
}

private fun installRecaptcha(context: Context): Boolean {
    val siteKey = resolveRecaptchaSiteKey(context)
    return if (siteKey != null) {
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
            RecaptchaAppCheckProviderFactory.getInstance(siteKey)
        )
        activeAppCheckProvider = "reCAPTCHA Enterprise"
        Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
        true
    } else {
        Log.e(TAG, "recaptcha_site_key string resource not found or blank.")
        false
    }
}

fun readLocalDebugTokenIfDebug(context: Context): String? {
    if (!BuildConfig.DEBUG) return null
    return try {
        val app = FirebaseApp.getApps(context).firstOrNull() ?: return null
        val prefs = context.getSharedPreferences(
            "$DEBUG_STORE_PREFIX${app.persistenceKey}",
            Context.MODE_PRIVATE
        )
        prefs.getString(DEBUG_SECRET_KEY, null)?.takeIf { it.isNotBlank() }
    } catch (_: Exception) {
        null
    }
}

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            val metaPrefs = context.getSharedPreferences(INTENT_TOKEN_PREFS, Context.MODE_PRIVATE)

            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                // Must use commit() synchronously so the token is persisted before DebugAppCheckProviderFactory reads it.
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                metaPrefs.edit()
                    .putBoolean(HAS_INTENT_TOKEN_KEY, true)
                    .commit()
                Log.d(TAG, "App Check debug secret configured successfully.")
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                activeAppCheckProvider = "Debug (intent token)"
                Log.d(TAG, "DebugAppCheckProviderFactory installed.")
            } else if (metaPrefs.getBoolean(HAS_INTENT_TOKEN_KEY, false)) {
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                activeAppCheckProvider = "Debug (saved intent token)"
                Log.d(TAG, "DebugAppCheckProviderFactory installed (saved intent token).")
            } else {
                // Standalone debug APK on a real phone has no AI Studio intent extra; prefer reCAPTCHA Enterprise when configured.
                if (!installRecaptcha(context)) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        DebugAppCheckProviderFactory.getInstance()
                    )
                    activeAppCheckProvider = "Debug (auto-generated)"
                    Log.w(TAG, "No intent debug token and no recaptcha_site_key; fell back to DebugAppCheckProviderFactory.")
                }
            }
        } else {
            installRecaptcha(context)
        }
    } catch (e: Exception) {
        activeAppCheckProvider = "error: ${e.message}"
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}
