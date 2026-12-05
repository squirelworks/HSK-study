package com.squirelworks.hsk.data

/** Bytes of one file under the repository `data/` tree, such as `hsk3.0/L1/vocabulary/vocabulary.csv`. */
interface StudySource {
    fun read(path: String): ByteArray?
}
