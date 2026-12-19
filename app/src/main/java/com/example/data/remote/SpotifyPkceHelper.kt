package com.example.data.remote

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsClient
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri
import com.example.BuildConfig
import java.security.MessageDigest
import java.security.SecureRandom

object SpotifyPkceHelper {
    const val REDIRECT_URI = "volna://spotify-callback"
    const val SPOTIFY_WEB_URL = "https://open.spotify.com"
    const val SPOTIFY_DASHBOARD_URL = "https://developer.spotify.com/dashboard"
    private const val AUTH_ENDPOINT = "https://accounts.spotify.com/authorize"
    private const val SCOPES = "user-read-private user-read-email user-library-read user-top-read user-read-recently-played playlist-read-private playlist-read-collaborative"

    private val PREFERRED_CUSTOM_TAB_PACKAGES = listOf(
        "com.android.chrome",
        "com.chrome.beta",
        "com.chrome.dev",
        "com.brave.browser",
        "com.sec.android.app.sbrowser",
        "org.mozilla.firefox",
        "com.opera.browser",
        "com.microsoft.emmx"
    )

    fun generateCodeVerifier(): String {
        val bytes = ByteArray(64)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    fun generateState(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    fun generateCodeChallenge(verifier: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
        return Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    fun buildAuthorizeUri(
        verifier: String,
        state: String,
        clientIdOverride: String? = null,
        showDialog: Boolean = false
    ): Uri? {
        val clientId = clientIdOverride?.trim()?.takeIf { it.isNotBlank() } ?: BuildConfig.SPOTIFY_CLIENT_ID
        if (clientId.isBlank() || clientId == "YOUR_SPOTIFY_CLIENT_ID") return null
        val challenge = generateCodeChallenge(verifier)
        return AUTH_ENDPOINT.toUri().buildUpon()
            .appendQueryParameter("client_id", clientId)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("redirect_uri", REDIRECT_URI)
            .appendQueryParameter("code_challenge_method", "S256")
            .appendQueryParameter("code_challenge", challenge)
            .appendQueryParameter("state", state)
            .appendQueryParameter("scope", SCOPES)
            .apply {
                if (showDialog) {
                    appendQueryParameter("show_dialog", "true")
                }
            }
            .build()
    }

    fun launchAuthFlow(context: Context, uri: Uri): Boolean = openUriInCustomTabsOrBrowser(context, uri)

    fun openExternalUrl(context: Context, url: String): Boolean =
        runCatching { url.toUri() }.getOrNull()?.let { openUriInCustomTabsOrBrowser(context, it) } ?: false

    private fun openUriInCustomTabsOrBrowser(context: Context, uri: Uri): Boolean {
        val needsNewTask = context !is Activity
        val customTabsPackage = runCatching {
            CustomTabsClient.getPackageName(context, PREFERRED_CUSTOM_TAB_PACKAGES, false)
        }.getOrNull()

        val darkColors = CustomTabColorSchemeParams.Builder()
            .setToolbarColor(0xFF12161B.toInt())
            .setSecondaryToolbarColor(0xFF12161B.toInt())
            .setNavigationBarColor(0xFF0E1216.toInt())
            .build()

        fun buildCustomTabsIntent(pkg: String?): CustomTabsIntent =
            CustomTabsIntent.Builder()
                .setShowTitle(true)
                .setUrlBarHidingEnabled(true)
                .setShareState(CustomTabsIntent.SHARE_STATE_OFF)
                .setColorScheme(CustomTabsIntent.COLOR_SCHEME_DARK)
                .setDefaultColorSchemeParams(darkColors)
                .setInstantAppsEnabled(false)
                .build()
                .apply {
                    if (!pkg.isNullOrBlank()) {
                        intent.setPackage(pkg)
                    }
                    if (needsNewTask) {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                }

        if (!customTabsPackage.isNullOrBlank()) {
            val launchedPreferred = runCatching {
                buildCustomTabsIntent(customTabsPackage).launchUrl(context, uri)
                true
            }.getOrDefault(false)
            if (launchedPreferred) return true
        }

        val launchedDefaultTabs = runCatching {
            buildCustomTabsIntent(null).launchUrl(context, uri)
            true
        }.getOrDefault(false)
        if (launchedDefaultTabs) return true

        val directBrowserIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            if (needsNewTask) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        val launchedBrowser = try {
            context.startActivity(directBrowserIntent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: Exception) {
            false
        }
        if (launchedBrowser) return true

        return runCatching {
            val chooser = Intent.createChooser(directBrowserIntent, null).apply {
                if (needsNewTask) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }
}

