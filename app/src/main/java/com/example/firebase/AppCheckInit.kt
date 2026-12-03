package com.example.firebase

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
private const val APP_CHECK_META_PREFS = "aetherforge_appcheck_meta"
private const val HAS_INJECTED_TOKEN_PREFIX = "has_injected_token_"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        if (BuildConfig.DEBUG) {
            val persistenceKey = FirebaseApp.getInstance().persistenceKey
            val prefs = context.getSharedPreferences(
                "$DEBUG_STORE_PREFIX$persistenceKey",
                Context.MODE_PRIVATE
            )
            val metaPrefs = context.getSharedPreferences(
                APP_CHECK_META_PREFS,
                Context.MODE_PRIVATE
            )

            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            val hasInjectedToken = if (!debugToken.isNullOrEmpty()) {
                // CRITICAL: synchronous commit() avoids race with DebugAppCheckProviderFactory
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                metaPrefs.edit()
                    .putBoolean("$HAS_INJECTED_TOKEN_PREFIX$persistenceKey", true)
                    .commit()
                Log.d(TAG, "App Check debug secret configured successfully.")
                true
            } else {
                val persistedInjected = metaPrefs.getBoolean(
                    "$HAS_INJECTED_TOKEN_PREFIX$persistenceKey",
                    false
                ) && !prefs.getString(DEBUG_SECRET_KEY, null).isNullOrBlank()
                if (!persistedInjected) {
                    Log.w(TAG, "No injected debug token found; preferring reCAPTCHA Enterprise for device attestation.")
                }
                persistedInjected
            }

            if (hasInjectedToken) {
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                Log.d(TAG, "DebugAppCheckProviderFactory installed.")
            } else if (!installRecaptchaProvider(context)) {
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                Log.d(TAG, "DebugAppCheckProviderFactory installed (reCAPTCHA fallback unavailable).")
            }
        } else {
            installRecaptchaProvider(context)
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

private fun installRecaptchaProvider(context: Context): Boolean {
    return try {
        val resId = context.resources.getIdentifier(
            RECAPTCHA_SITE_KEY_RES,
            "string",
            context.packageName
        )
        if (resId == 0) {
            Log.e(TAG, "recaptcha_site_key string resource not found in package.")
            return false
        }
        val siteKey = context.getString(resId)
        if (siteKey.isBlank()) {
            Log.e(TAG, "recaptcha_site_key resource string is blank.")
            return false
        }
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
            RecaptchaAppCheckProviderFactory.getInstance(siteKey)
        )
        Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
        true
    } catch (e: Exception) {
        Log.e(TAG, "Failed to install RecaptchaAppCheckProviderFactory", e)
        false
    }
}

fun isUnattestedSandboxBuild(context: Context): Boolean {
    if (!BuildConfig.DEBUG) return false
    return try {
        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        val metaPrefs = context.getSharedPreferences(APP_CHECK_META_PREFS, Context.MODE_PRIVATE)
        val hasInjectedToken = metaPrefs.getBoolean("$HAS_INJECTED_TOKEN_PREFIX$persistenceKey", false)
        val resId = context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
        val hasRecaptcha = resId != 0 && context.getString(resId).isNotBlank()
        !hasInjectedToken && !hasRecaptcha
    } catch (_: Exception) {
        true
    }
}
