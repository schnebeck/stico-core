// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

@file:Suppress("DEPRECATION")

package de.schnebeck.photoframe.data.secure

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.io.IOException
import java.security.GeneralSecurityException

/** Preferences file that is encrypted with a key of the Android Keystore. Opening it takes a while. */
class SecurePreferences(private val context: Context, private val fileName: String) {
    private var opened: SharedPreferences? = null

    /**
     * A file whose key is gone from the Keystore cannot be decrypted by anything; it is replaced
     * by an empty one.
     */
    @Synchronized
    fun open(): SharedPreferences {
        opened?.let { return it }
        val preferences = try {
            create()
        } catch (e: GeneralSecurityException) {
            replace(e)
        } catch (e: IOException) {
            replace(e)
        }
        opened = preferences
        return preferences
    }

    private fun replace(cause: Exception): SharedPreferences {
        Log.w(TAG, "The encrypted file is unreadable: ${cause.javaClass.simpleName}")
        context.deleteSharedPreferences(fileName)
        return create()
    }

    private fun create(): SharedPreferences {
        val key = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            context,
            fileName,
            key,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    private companion object {
        const val TAG = "SecurePreferences"
    }
}
