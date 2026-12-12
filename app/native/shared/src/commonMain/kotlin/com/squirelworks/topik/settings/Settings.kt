package com.squirelworks.topik.settings

import com.squirelworks.topik.data.Mark
import com.squirelworks.topik.data.StudyTier
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

data class StudySettings(
    val version: Int = 1,
    val languageChosen: Boolean = false,
    val languageCode: String = "en",
    val cumulative: Boolean = false,
    val easiestFirst: Boolean = false,
    val showHanja: Boolean = true,
    val tier: StudyTier = StudyTier.Consumer,
    val knownKeys: Set<String> = emptySet(),
    val learningKeys: Set<String> = emptySet(),
) {
    fun markOf(key: String): Mark? = when {
        key in knownKeys -> Mark.Known
        key in learningKeys -> Mark.Learning
        else -> null
    }

    fun withMark(key: String, mark: Mark?): StudySettings {
        val known = knownKeys - key
        val learning = learningKeys - key
        return when (mark) {
            Mark.Known -> copy(knownKeys = known + key, learningKeys = learning)
            Mark.Learning -> copy(knownKeys = known, learningKeys = learning + key)
            null -> copy(knownKeys = known, learningKeys = learning)
        }
    }

    fun clearedMarks(): StudySettings = copy(knownKeys = emptySet(), learningKeys = emptySet())
}

interface SettingsStore {
    fun load(): StudySettings
    fun save(settings: StudySettings)
}

class MemorySettingsStore(initial: StudySettings = StudySettings()) : SettingsStore {
    var current: StudySettings = initial
        private set

    override fun load(): StudySettings = current

    override fun save(settings: StudySettings) {
        current = settings
    }
}

object SettingsJson {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    fun encode(settings: StudySettings): String = json.encodeToString(SettingsDto.serializer(), settings.toDto())

    fun decode(text: String): StudySettings = json.decodeFromString(SettingsDto.serializer(), text).toSettings()
}

@Serializable
private data class SettingsDto(
    val version: Int = 1,
    val languageChosen: Boolean = false,
    val languageCode: String = "en",
    val cumulative: Boolean = false,
    val easiestFirst: Boolean = false,
    val showHanja: Boolean = true,
    val tier: String = "consumer",
    val knownKeys: List<String> = emptyList(),
    val learningKeys: List<String> = emptyList(),
)

private fun StudySettings.toDto() = SettingsDto(
    version = version,
    languageChosen = languageChosen,
    languageCode = languageCode,
    cumulative = cumulative,
    easiestFirst = easiestFirst,
    showHanja = showHanja,
    tier = if (tier == StudyTier.Expert) "expert" else "consumer",
    knownKeys = knownKeys.sorted(),
    learningKeys = learningKeys.sorted(),
)

private fun SettingsDto.toSettings() = StudySettings(
    version = version,
    languageChosen = languageChosen,
    languageCode = languageCode,
    cumulative = cumulative,
    easiestFirst = easiestFirst,
    showHanja = showHanja,
    tier = if (tier == "expert") StudyTier.Expert else StudyTier.Consumer,
    knownKeys = knownKeys.toSet(),
    learningKeys = learningKeys.toSet(),
)
