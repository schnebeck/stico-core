// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.webdav

import de.schnebeck.photoframe.data.net.MalformedResponseException
import java.io.StringReader
import java.time.DateTimeException
import java.time.Instant
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserException

/** Reads the multistatus document a WebDAV server answers a PROPFIND request with. */
class PropfindParser(private val newParser: () -> XmlPullParser) {
    fun parse(xml: String): List<DavEntry> {
        try {
            val parser = newParser()
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
            parser.setInput(StringReader(xml))
            return readMultistatus(parser)
        } catch (e: XmlPullParserException) {
            throw MalformedResponseException("PROPFIND answer is not valid XML: ${e.message}")
        }
    }

    private fun readMultistatus(parser: XmlPullParser): List<DavEntry> {
        val entries = mutableListOf<DavEntry>()
        var isMultistatus = false
        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            if (parser.eventType != XmlPullParser.START_TAG) {
                continue
            }
            when {
                parser.isDav("multistatus") -> isMultistatus = true
                parser.isDav("response") -> readResponse(parser)?.let(entries::add)
            }
        }
        if (!isMultistatus) {
            throw MalformedResponseException("PROPFIND answer has no multistatus element")
        }
        return entries
    }

    private fun readResponse(parser: XmlPullParser): DavEntry? {
        var href: String? = null
        val properties = DavProperties()
        parser.forEachChild {
            when {
                parser.isDav("href") -> href = parser.nextText().trim()
                parser.isDav("propstat") -> readPropstat(parser)?.let(properties::mergeFrom)
                else -> parser.skipElement()
            }
        }
        return href?.let(properties::toEntry)
    }

    /** Properties of one propstat block, or null if its status is not a success. */
    private fun readPropstat(parser: XmlPullParser): DavProperties? {
        val properties = DavProperties()
        var isSuccess = false
        parser.forEachChild {
            when {
                parser.isDav("status") -> isSuccess = STATUS_OK in parser.nextText()
                parser.isDav("prop") -> readProperties(parser, properties)
                else -> parser.skipElement()
            }
        }
        return properties.takeIf { isSuccess }
    }

    private fun readProperties(parser: XmlPullParser, target: DavProperties) {
        parser.forEachChild {
            when {
                parser.isDav("getetag") -> target.davEtag = normalizeEtag(parser.nextText())
                parser.isOwncloud("etag") -> target.owncloudEtag = normalizeEtag(parser.nextText())
                parser.isDav("getcontenttype") -> target.contentType = parser.nextText().trim()
                parser.isDav("getcontentlength") -> target.size = parser.nextText().trim().toLongOrNull()
                parser.isDav("getlastmodified") -> target.lastModified = parseHttpDate(parser.nextText())
                parser.isNextcloud("trashbin-original-location") -> target.origin = parser.nextText()
                parser.isDav("resourcetype") -> parser.forEachChild {
                    target.isCollection = target.isCollection || parser.isDav("collection")
                    parser.skipElement()
                }
                else -> parser.skipElement()
            }
        }
    }

    private class DavProperties {
        var davEtag: String? = null
        var owncloudEtag: String? = null
        var contentType: String? = null
        var lastModified: Instant? = null
        var isCollection = false
        var size: Long? = null
        var origin: String? = null

        fun mergeFrom(other: DavProperties) {
            davEtag = other.davEtag ?: davEtag
            owncloudEtag = other.owncloudEtag ?: owncloudEtag
            contentType = other.contentType ?: contentType
            lastModified = other.lastModified ?: lastModified
            isCollection = other.isCollection || isCollection
            size = other.size ?: size
            origin = other.origin ?: origin
        }

        fun toEntry(href: String) = DavEntry(
            href = href,
            etag = owncloudEtag ?: davEtag,
            contentType = contentType,
            lastModified = lastModified,
            isCollection = isCollection,
            size = size,
            origin = origin,
        )
    }

    private companion object {
        const val STATUS_OK = " 200"
        const val WEAK_PREFIX = "W/"

        /** Quotes and the weak marker are transport details of the same version identifier. */
        fun normalizeEtag(raw: String): String? =
            raw.trim().removePrefix(WEAK_PREFIX).trim('"').takeIf { it.isNotEmpty() }

        fun parseHttpDate(raw: String): Instant? = try {
            ZonedDateTime.parse(raw.trim(), DateTimeFormatter.RFC_1123_DATE_TIME).toInstant()
        } catch (_: DateTimeException) {
            null
        }
    }
}
