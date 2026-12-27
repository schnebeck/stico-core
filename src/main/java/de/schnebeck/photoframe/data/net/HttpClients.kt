// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.net

import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient

/** Builds the one HTTP client of an app. */
object HttpClients {
    private const val CONNECT_TIMEOUT_SECONDS = 15L
    private const val READ_TIMEOUT_SECONDS = 30L
    private const val CALL_TIMEOUT_SECONDS = 300L

    /** The [userAgent] names the app and its version, nothing else. */
    fun create(userAgent: String): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .callTimeout(CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        // A redirect from https to http would send the request in the clear
        .followSslRedirects(false)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder().header("User-Agent", userAgent).build()
            chain.proceed(request)
        }
        .build()
}
