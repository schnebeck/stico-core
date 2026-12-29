// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.link

import java.security.SecureRandom
import java.util.Locale

/**
 * Folders and files through which the frame and its clients talk to each other:
 *
 *     Stico-Photoframe/<frame>/clients/<client>/state.json      written by the frame
 *                                              /catalog.json    access to the catalogue, only for managers
 *                                              /photos/         written by the client
 *                                              /commands/       written by the client, emptied by the frame
 *                                              /replies/        written by the frame, emptied by the client
 *                             /catalog/index.json               all photos of the frame, also the hidden and deleted
 *                                     /thumbs/                  a small picture of each photo
 *                             /marks.json                       hearts and hidden photos, for the next device
 *                             /probe.json                       written and removed by the frame to hear the report
 *
 * The link of a client leads to the folder of this client and nowhere else. A manager has a second
 * link that can only read the catalogue.
 */
object LinkLayout {
    const val ROOT = "Stico-Photoframe"
    const val CLIENTS = "clients"
    const val PHOTOS = "photos"
    const val COMMANDS = "commands"
    const val REPLIES = "replies"
    const val STATE_FILE = "state.json"
    const val ACCESS_FILE = "catalog.json"
    const val CATALOG = "catalog"
    const val INDEX_FILE = "index.json"
    const val THUMBS = "thumbs"
    const val MARKS_FILE = "marks.json"
    const val PROBE_FILE = "probe.json"

    const val MAX_DOCUMENT_BYTES = 256L * 1024L
    const val MAX_INDEX_BYTES = 16L * 1024L * 1024L
    const val MAX_THUMB_BYTES = 512L * 1024L
    const val MAX_PHOTO_BYTES = 30L * 1024L * 1024L
    const val MAX_VIDEO_BYTES = 100L * 1024L * 1024L

    /** Ending of a video from a phone; everything else is a photo. */
    const val VIDEO_SUFFIX = ".mp4"

    /** The most photos one command may name, so that its answer does not take too long. */
    const val MAX_PHOTOS_AT_ONCE = 100

    /** Name of the favourites where a folder is expected; real folders begin with a slash. */
    const val FAVORITES = "favorites"

    private const val ID_BYTES = 8
    private const val PASSWORD_BYTES = 16
    private const val TIME_DIGITS = 13
    private val id = Regex("[0-9a-f]{${2 * ID_BYTES}}")
    private val commandFile = Regex("[0-9]{$TIME_DIGITS}-[0-9a-f]{${2 * ID_BYTES}}\\.json")
    private val random by lazy { SecureRandom() }

    fun newId(): String = randomHex(ID_BYTES)

    /** The fixed end satisfies servers that demand certain kinds of characters. */
    fun newPassword(): String = randomHex(PASSWORD_BYTES) + "Aa1!"

    fun clientFolder(client: String): String = "$CLIENTS/$client"

    /** Names begin with the time, so that the commands of one client keep their order. */
    fun newCommandFile(millis: Long): String = "%0${TIME_DIGITS}d-%s.json".format(Locale.ROOT, millis, newId())

    /** Names come from the server; everything else than an id could lead out of the folder. */
    fun isId(name: String): Boolean = id.matches(name)

    fun isVideo(name: String): Boolean = name.endsWith(VIDEO_SUFFIX)

    fun isCommandFile(name: String): Boolean = commandFile.matches(name)

    private fun randomHex(bytes: Int): String =
        ByteArray(bytes).also(random::nextBytes).joinToString("") { "%02x".format(Locale.ROOT, it) }
}
