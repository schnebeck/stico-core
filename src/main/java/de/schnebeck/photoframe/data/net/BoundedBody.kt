// SPDX-FileCopyrightText: (C) 2026 Thorsten Schnebeck <thorsten.schnebeck@gmx.net>
// SPDX-License-Identifier: GPL-3.0-or-later
// Producer: thorsten.schnebeck@gmx.net
// Generator: Claude Opus 5.6

package de.schnebeck.photoframe.data.net

import java.io.File
import java.io.IOException
import okhttp3.ResponseBody
import okio.Buffer
import okio.buffer
import okio.sink

/** A response that is larger than the caller accepts. */
class PayloadTooLargeException(limit: Long) : IOException("Response exceeds $limit bytes")

private const val COPY_CHUNK_BYTES = 64L * 1024L

/** Reads the body as UTF-8, at most [maxBytes]. */
fun ResponseBody.readTextBounded(maxBytes: Long): String {
    val source = source()
    if (source.request(maxBytes + 1)) {
        throw PayloadTooLargeException(maxBytes)
    }
    return source.readUtf8()
}

/** Streams the body into [target], at most [maxBytes]. */
fun ResponseBody.copyToBounded(target: File, maxBytes: Long) {
    val source = source()
    val chunk = Buffer()
    var total = 0L
    target.sink().buffer().use { sink ->
        while (true) {
            val read = source.read(chunk, COPY_CHUNK_BYTES)
            if (read == -1L) {
                break
            }
            total += read
            if (total > maxBytes) {
                throw PayloadTooLargeException(maxBytes)
            }
            sink.write(chunk, read)
        }
    }
}
