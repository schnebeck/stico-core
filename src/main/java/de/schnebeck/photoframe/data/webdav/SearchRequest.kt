// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.webdav

/** Document for the search of a Nextcloud, which looks through a folder and everything below it. */
internal object SearchRequest {
    /** The scope is a plain path and not a URL, so only characters with a meaning in XML are replaced. */
    fun pictures(user: String, folder: String, first: Int, count: Int): String {
        val scope = escape("/files/$user" + folder.trimEnd('/'))
        return """
            <?xml version="1.0" encoding="UTF-8"?>
            <d:searchrequest xmlns:d="DAV:" xmlns:oc="http://owncloud.org/ns" xmlns:s="$PAGING_NAMESPACE">
              <d:basicsearch>
                <d:select>
                  <d:prop>
                    <oc:etag/>
                    <d:getetag/>
                    <d:getcontenttype/>
                    <d:getcontentlength/>
                    <d:getlastmodified/>
                    <d:resourcetype/>
                  </d:prop>
                </d:select>
                <d:from><d:scope><d:href>$scope</d:href><d:depth>infinity</d:depth></d:scope></d:from>
                <d:where><d:or>${typeIs("image/%")}${typeIs("video/%")}</d:or></d:where>
                <d:orderby>
                  <d:order><d:prop><d:getlastmodified/></d:prop><d:descending/></d:order>
                  <d:order><d:prop><d:displayname/></d:prop><d:ascending/></d:order>
                </d:orderby>
                <d:limit><d:nresults>$count</d:nresults><s:firstresult>$first</s:firstresult></d:limit>
              </d:basicsearch>
            </d:searchrequest>
        """.trimIndent()
    }

    private fun typeIs(pattern: String): String =
        "<d:like><d:prop><d:getcontenttype/></d:prop><d:literal>$pattern</d:literal></d:like>"

    private fun escape(text: String): String =
        text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

    private const val PAGING_NAMESPACE = "https://github.com/icewind1991/SearchDAV/ns"
}
