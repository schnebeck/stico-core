// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.domain.model

import kotlinx.serialization.Serializable

/** Access data of the Nextcloud account the frame reads from. */
data class FrameCredentials(
    val serverUrl: String,
    val user: String,
    val appPassword: String,
) {
    /** Leaves the password out, so that it cannot end up in a log. */
    override fun toString(): String = "FrameCredentials(serverUrl=$serverUrl, user=$user)"
}

@Serializable
data class GeoPoint(
    val latitude: Double,
    val longitude: Double,
)

/** Place the weather is shown for. */
@Serializable
data class WeatherPlace(
    val name: String,
    /** State and country, to tell places of the same name apart. */
    val region: String = "",
    /** Null until the name has been looked up. */
    val point: GeoPoint? = null,
    /** The place follows the location service of the device and has no name. */
    val isDevicePosition: Boolean = false,
)

/** Everything the frame shows: photo folders and the optional information sources. */
@Serializable
data class FrameSources(
    val folders: List<String> = emptyList(),
    /** Those of the [folders] whose subfolders belong to the slideshow, too. */
    val deepFolders: Set<String> = emptySet(),
    val weatherPlace: WeatherPlace? = null,
    /** Calendar to read instead of the birthday calendar of the account. */
    val birthdayIcsUrl: String? = null,
    /** Path inside the Nextcloud or an https URL of a text; null stands for the quote service. */
    val quotesSource: String? = null,
) {
    /** Another choice of folders; those that stay keep their subfolders. */
    fun choosing(folders: List<String>): FrameSources =
        copy(folders = folders, deepFolders = deepFolders.intersect(folders.toSet()))

    /** Takes the subfolders of a chosen [folder] in or leaves them out. */
    fun reaching(folder: String, isDeep: Boolean): FrameSources =
        copy(deepFolders = if (isDeep && folder in folders) deepFolders + folder else deepFolders - folder)
}

data class FrameConfig(
    val credentials: FrameCredentials,
    val sources: FrameSources,
    /** Settings taken over from another frame; null leaves those of this device as they are. */
    val settings: FrameSettings? = null,
)
