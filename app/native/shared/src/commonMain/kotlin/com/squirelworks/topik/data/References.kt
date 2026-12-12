package com.squirelworks.topik.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class ReferenceFile(
    val note: String = "",
    val entries: List<ReferenceEntry> = emptyList(),
)

@Serializable
data class ReferenceEntry(
    val title: String,
    val publisher: String,
    val description: String,
    val url: String,
    val licence: String,
)

private val referenceJson = Json { ignoreUnknownKeys = true }

fun loadReferences(text: String?): List<ReferenceEntry> {
    if (text.isNullOrBlank()) return emptyList()
    return runCatching { referenceJson.decodeFromString(ReferenceFile.serializer(), text).entries }
        .getOrDefault(emptyList())
}
