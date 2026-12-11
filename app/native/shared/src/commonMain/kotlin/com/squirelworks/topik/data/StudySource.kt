package com.squirelworks.topik.data

/** Bytes of one file under the repository `data/` tree, such as `nikl-standard-2017/L1/vocabulary.csv`. */
interface StudySource {
    fun read(path: String): ByteArray?
}

class MissingStudyFileException(val path: String) : IllegalStateException("Missing study file $path")
