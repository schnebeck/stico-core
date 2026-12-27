// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.webdav

import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserException

private const val NAMESPACE_DAV = "DAV:"
private const val NAMESPACE_OWNCLOUD = "http://owncloud.org/ns"
private const val NAMESPACE_NEXTCLOUD = "http://nextcloud.org/ns"

internal fun XmlPullParser.isDav(name: String): Boolean = namespace == NAMESPACE_DAV && this.name == name

internal fun XmlPullParser.isOwncloud(name: String): Boolean =
    namespace == NAMESPACE_OWNCLOUD && this.name == name

internal fun XmlPullParser.isNextcloud(name: String): Boolean =
    namespace == NAMESPACE_NEXTCLOUD && this.name == name

/**
 * Calls [onChild] for each direct child element of the current element. The callback has to consume
 * the child up to its end tag, either with nextText or with [skipElement].
 */
internal inline fun XmlPullParser.forEachChild(onChild: () -> Unit) {
    val parentDepth = depth
    while (true) {
        when (next()) {
            XmlPullParser.START_TAG -> onChild()
            XmlPullParser.END_TAG -> if (depth <= parentDepth) return
            XmlPullParser.END_DOCUMENT -> throw XmlPullParserException("Unexpected end of document")
        }
    }
}

/** Moves to the end tag of the current element. */
internal fun XmlPullParser.skipElement() {
    val startDepth = depth
    while (true) {
        when (next()) {
            XmlPullParser.END_TAG -> if (depth <= startDepth) return
            XmlPullParser.END_DOCUMENT -> throw XmlPullParserException("Unexpected end of document")
        }
    }
}
