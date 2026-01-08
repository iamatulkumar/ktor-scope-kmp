package io.ktorscope.model.plugin.decoder

import io.ktorscope.model.HttpLogEntry


fun interface InspektBodyDecoder {

    fun decode(
        entry: HttpLogEntry,
        bytes: ByteArray
    ): String?
}