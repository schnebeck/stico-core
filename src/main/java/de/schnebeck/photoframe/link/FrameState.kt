// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.link

import de.schnebeck.photoframe.domain.model.FrameSettings
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** What the frame tells one client about itself. */
@Serializable
data class FrameState(
    val frame: String,
    /** Name under which the client is listed on the frame. */
    val client: String,
    val role: ClientRole,
    /** Only for managers. */
    val control: FrameControl? = null,
    /**
     * Longest time until the frame notices something, because its cloud does not report changes;
     * null if it does.
     */
    val looksEveryMinutes: Int? = null,
    /** Why the cloud does not report changes; null if it does or if the frame does not know the reason. */
    val reportGap: ReportGap? = null,
    /** End of the night in seconds since 1970, if the frame sleeps and does not answer until then. */
    val restsUntil: Long? = null,
    /** Notes of this client that the frame has received, the latest first. */
    val notes: List<NoteState> = emptyList(),
    /** Whether videos appear in the slideshow. A frame that does not mention it knows only photos. */
    val showsVideos: Boolean = false,
    /** Names of the photos and videos of this client that have a heart, the latest ones if there are many. */
    val favorites: List<String> = emptyList(),
    /** Whether the frame can bring a read note back to its display. */
    val repeatsNotes: Boolean = false,
    /** Null if the frame does not tell. A frame without power or network cannot correct its last word. */
    val display: DisplayMode? = null,
)

/** What somebody in front of the frame sees. */
@Serializable
enum class DisplayMode {
    @SerialName("on")
    ON,

    /** Black because of the schedule or the light in the room; the frame still follows its clients. */
    @SerialName("dark")
    DARK,

    /** The display is off, or something else covers the frame. */
    @SerialName("off")
    OFF,
}

/** What keeps the app "Client Push" from reporting changes to the frame. */
@Serializable
enum class ReportGap {
    /** The cloud names no address for it: it is not installed or not set up. */
    @SerialName("missing")
    MISSING,

    /** The cloud names an address, but the frame cannot log in there. */
    @SerialName("unanswered")
    UNANSWERED,

    /** The login works, but the change of a file is not reported. */
    @SerialName("mute")
    MUTE,
}

/** What has become of a note. */
@Serializable
data class NoteState(
    val id: String,
    val text: String,
    /** Arrival in the cloud in seconds since 1970. */
    val receivedAt: Long,
    /** Time of the tap that has confirmed it, in seconds since 1970; null while it is unread. */
    val readAt: Long? = null,
)

/** What a manager can change. */
@Serializable
data class FrameControl(
    val settings: FrameSettings,
    val folders: List<FrameFolder>,
    val hasLightSensor: Boolean = false,
    /** Whether the frame can switch its display off and on again by itself. */
    val canSwitchOff: Boolean = false,
)

/** A folder of the slideshow. */
@Serializable
data class FrameFolder(
    /** Path in the account; the favourites have a name without a slash instead. */
    val path: String,
    val photoCount: Int,
    /** Client whose photos are in this folder; null for a folder of the account. */
    val client: String? = null,
    /** Whether the photos in its subfolders run as well; null if the frame does not offer that for this folder. */
    val withSubfolders: Boolean? = null,
)

/** Read-only access of a manager to the catalogue. */
@Serializable
data class CatalogAccess(val token: String, val password: String)

/**
 * All photos of the frame. The favourites are no folder with copies but a mark at the place where
 * each photo is.
 */
@Serializable
data class Catalog(
    /** The photos of the slideshow. */
    val photos: List<CatalogPhoto>,
    /** Photos the slideshow leaves out. */
    val hidden: List<CatalogPhoto> = emptyList(),
    /** Photos of the clients that a manager has deleted and that the trash bin of the cloud still holds. */
    val deleted: List<CatalogPhoto> = emptyList(),
    /** Whether older photos of large folders are missing from the list. */
    val isExcerpt: Boolean = false,
)

@Serializable
data class CatalogPhoto(
    /** Also the name of the thumbnail. */
    val id: String,
    /** Place of the photo in the account. */
    val path: String,
    val folder: String,
    val caption: String? = null,
    /** Date and time of the exposure in the ISO format. */
    val takenAt: String? = null,
    val isFavorite: Boolean = false,
    /** Client that has sent the photo; null for a photo of the account, which the frame only reads. */
    val sender: String? = null,
    val isVideo: Boolean = false,
)
