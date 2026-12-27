// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.metadata

import de.schnebeck.photoframe.domain.info.TextSanitizer
import java.io.IOException
import java.io.StringReader
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserException

/** Takes the caption out of an XMP packet: dc:description, or dc:title if that is empty. */
class XmpCaptionParser(private val newParser: () -> XmlPullParser) {
    fun parse(packet: String): String? {
        val description = LanguageTexts()
        val title = LanguageTexts()
        try {
            val parser = newParser()
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
            parser.setInput(StringReader(packet.trimEnd('\u0000')))
            read(parser, description, title)
        } catch (_: XmlPullParserException) {
            // The texts found before the damaged part are still valid
        } catch (_: IOException) {
            // Same as above
        }
        return description.best() ?: title.best()
    }

    private fun read(parser: XmlPullParser, description: LanguageTexts, title: LanguageTexts) {
        var target: LanguageTexts? = null
        var language: String? = null
        while (true) {
            when (parser.next()) {
                XmlPullParser.END_DOCUMENT -> return
                XmlPullParser.START_TAG -> when {
                    parser.isElement(NAMESPACE_DC, DESCRIPTION) -> target = description
                    parser.isElement(NAMESPACE_DC, TITLE) -> target = title
                    parser.isElement(NAMESPACE_RDF, "li") ->
                        language = parser.getAttributeValue(NAMESPACE_XML, "lang")
                    // Simple values may be written as attributes
                    parser.isElement(NAMESPACE_RDF, "Description") -> {
                        description.add(null, parser.getAttributeValue(NAMESPACE_DC, DESCRIPTION))
                        title.add(null, parser.getAttributeValue(NAMESPACE_DC, TITLE))
                    }
                }
                XmlPullParser.TEXT -> target?.add(language, parser.text)
                XmlPullParser.END_TAG -> when {
                    parser.isElement(NAMESPACE_RDF, "li") -> language = null
                    parser.namespace == NAMESPACE_DC -> target = null
                }
            }
        }
    }

    private fun XmlPullParser.isElement(namespace: String, name: String): Boolean =
        this.namespace == namespace && this.name == name

    /** Variants of one text; the default language wins, then the first one. */
    private class LanguageTexts {
        private val texts = LinkedHashMap<String, String>()

        fun add(language: String?, raw: String?) {
            val text = TextSanitizer.singleLine(raw.orEmpty(), MAX_CAPTION_LENGTH)
            if (text.isNotEmpty()) {
                texts.putIfAbsent(language ?: DEFAULT_LANGUAGE, text)
            }
        }

        fun best(): String? = texts[DEFAULT_LANGUAGE] ?: texts.values.firstOrNull()
    }

    private companion object {
        const val NAMESPACE_DC = "http://purl.org/dc/elements/1.1/"
        const val NAMESPACE_RDF = "http://www.w3.org/1999/02/22-rdf-syntax-ns#"
        const val NAMESPACE_XML = "http://www.w3.org/XML/1998/namespace"
        const val DESCRIPTION = "description"
        const val TITLE = "title"
        const val DEFAULT_LANGUAGE = "x-default"
        const val MAX_CAPTION_LENGTH = 300
    }
}
