// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.link

import de.schnebeck.photoframe.domain.model.Interlude
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

private val WAITING_TIME = 5.minutes

/**
 * A wish of a client. A client writes each one as a file, the frame carries it out, answers with a
 * [Reply] and deletes the file.
 */
@Serializable
sealed interface FrameCommand {
    /** Whether only a manager may do this. */
    val needsManager: Boolean
        get() = true

    /** After this time nobody waits for the effect any more; null if the wish stays valid. */
    val validity: Duration?
        get() = null

    /** Only asks for an answer, which proves that the frame is running and has a network. */
    @Serializable
    @SerialName("greet")
    data object Greet : FrameCommand {
        override val needsManager: Boolean
            get() = false
        override val validity: Duration
            get() = WAITING_TIME
    }

    /** Shows a photo that the client has sent itself, by the name of its file. */
    @Serializable
    @SerialName("show-own-photo")
    data class ShowOwnPhoto(val name: String) : FrameCommand {
        override val needsManager: Boolean
            get() = false
        override val validity: Duration
            get() = WAITING_TIME
    }

    /** Shows a photo of the catalogue. */
    @Serializable
    @SerialName("show-photo")
    data class ShowPhoto(val id: String) : FrameCommand {
        override val validity: Duration
            get() = WAITING_TIME
    }

    @Serializable
    @SerialName("show-page")
    data class ShowPage(val page: Interlude) : FrameCommand {
        override val needsManager: Boolean
            get() = false
        override val validity: Duration
            get() = WAITING_TIME
    }

    /** Puts a note on the display, where it stays until somebody has read it. */
    @Serializable
    @SerialName("leave-note")
    data class LeaveNote(
        /** Chosen by the client, who recognises its note by it in the [FrameState]. */
        val id: String,
        val text: String,
    ) : FrameCommand {
        override val needsManager: Boolean
            get() = false
    }

    /** Shows a note of this client once more, by the id it was left with. */
    @Serializable
    @SerialName("show-note")
    data class ShowNote(val id: String) : FrameCommand {
        override val needsManager: Boolean
            get() = false
        override val validity: Duration
            get() = WAITING_TIME
    }

    /** Fields to change, in the form of [SettingsPatch]. All others keep their values. */
    @Serializable
    @SerialName("change-settings")
    data class ChangeSettings(val changes: JsonObject) : FrameCommand

    @Serializable
    @SerialName("set-favorites")
    data class SetFavorites(val ids: Set<String>, val isFavorite: Boolean) : FrameCommand

    /** Leaves photos out of the slideshow or takes them in again. The files stay where they are. */
    @Serializable
    @SerialName("set-hidden")
    data class SetHidden(val ids: Set<String>, val isHidden: Boolean) : FrameCommand

    /** Deletes photos of the clients in the cloud. Photos of the account are only read and remain. */
    @Serializable
    @SerialName("delete-photos")
    data class DeletePhotos(val ids: Set<String>) : FrameCommand

    /** Brings deleted photos back from the trash bin of the cloud. */
    @Serializable
    @SerialName("restore-photos")
    data class RestorePhotos(val ids: Set<String>) : FrameCommand

    /** Asks for the folders inside a folder of the account. */
    @Serializable
    @SerialName("list-folders")
    data class ListFolders(val path: String) : FrameCommand {
        override val validity: Duration
            get() = WAITING_TIME
    }

    /** Takes a folder of the account into the slideshow or out of it. The folder itself is not touched. */
    @Serializable
    @SerialName("use-folder")
    data class UseFolder(
        val path: String,
        val isUsed: Boolean,
        /** Whether its subfolders count as well; null leaves that as it is. */
        val withSubfolders: Boolean? = null,
    ) : FrameCommand

    /** Asks for the invitation of a new participant. */
    @Serializable
    @SerialName("invite")
    data class Invite(val name: String) : FrameCommand {
        override val validity: Duration
            get() = WAITING_TIME
    }
}

enum class Outcome {
    DONE,

    /** It is night, and the display stays dark. */
    ASLEEP,

    /** Somebody is using the settings of the frame. */
    BUSY,

    /** The frame does not have this photo, or has nothing to show on this page. */
    NOT_FOUND,
    NOT_ALLOWED,

    /** Too many notes of this client are still unread. */
    FULL,
    EXPIRED,
    FAILED,
}

/** Answer of the frame to a command. */
@Serializable
data class Reply(
    val outcome: Outcome,
    /** Answer to [FrameCommand.ListFolders]: names of the folders inside. */
    val folders: List<String> = emptyList(),
    /** Answer to [FrameCommand.Invite]. */
    val invitation: String? = null,
)
