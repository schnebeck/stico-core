// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.link

import de.schnebeck.photoframe.domain.config.SettingsLimits
import de.schnebeck.photoframe.domain.model.FrameSettings
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject

/**
 * Difference between two versions of the settings as a JSON merge patch (RFC 7396). Two managers
 * who change different settings at the same time do not undo each other's work.
 */
object SettingsPatch {
    private val serializer = FrameSettings.serializer()

    fun between(old: FrameSettings, new: FrameSettings): JsonObject = difference(tree(old), tree(new))

    /** Adds [later] to [earlier]; the later one wins. */
    fun merge(earlier: JsonObject, later: JsonObject): JsonObject = JsonObject(
        earlier + later.mapValues { (key, value) ->
            val before = earlier[key]
            if (before is JsonObject && value is JsonObject) merge(before, value) else value
        },
    )

    /**
     * Null if [patch] does not fit the settings. Values out of range are corrected. What the device
     * may do, only the settings on the frame decide.
     */
    fun apply(patch: JsonObject, settings: FrameSettings): FrameSettings? = try {
        val changed = LinkJson.format.decodeFromJsonElement(serializer, patched(tree(settings), patch))
        SettingsLimits.apply(changed).copy(autostart = settings.autostart, keepInFront = settings.keepInFront)
    } catch (_: SerializationException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }

    private fun tree(settings: FrameSettings): JsonObject =
        LinkJson.format.encodeToJsonElement(serializer, settings) as JsonObject

    private fun difference(old: JsonObject, new: JsonObject): JsonObject {
        val changes = LinkedHashMap<String, JsonElement>()
        for ((key, value) in new) {
            val before = old[key]
            if (before is JsonObject && value is JsonObject) {
                difference(before, value).takeIf { it.isNotEmpty() }?.let { changes[key] = it }
            } else if (before != value) {
                changes[key] = value
            }
        }
        return JsonObject(changes)
    }

    private fun patched(target: JsonObject, patch: JsonObject): JsonObject {
        val result = LinkedHashMap(target)
        for ((key, value) in patch) {
            val before = result[key]
            when {
                value is JsonNull -> result.remove(key)
                before is JsonObject && value is JsonObject -> result[key] = patched(before, value)
                else -> result[key] = value
            }
        }
        return JsonObject(result)
    }
}
