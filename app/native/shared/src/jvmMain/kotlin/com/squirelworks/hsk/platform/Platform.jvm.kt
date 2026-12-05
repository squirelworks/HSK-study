package com.squirelworks.hsk.platform

import com.squirelworks.hsk.data.StudySource

class ClasspathStudySource : StudySource {
    override fun read(path: String): ByteArray? =
        javaClass.classLoader?.getResourceAsStream(path)?.use { it.readBytes() }
}
