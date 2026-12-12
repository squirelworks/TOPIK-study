package com.squirelworks.topik.data

import com.squirelworks.topik.settings.SettingsJson
import com.squirelworks.topik.settings.StudySettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SettingsTest {
    @Test
    fun knownAndLearningAreExclusive() {
        val settings = StudySettings()
            .withMark("vocabulary/L1/1", Mark.Learning)
            .withMark("vocabulary/L1/1", Mark.Known)
        assertEquals(Mark.Known, settings.markOf("vocabulary/L1/1"))
        assertEquals(emptySet(), settings.learningKeys)
        val cleared = settings.withMark("vocabulary/L1/1", null)
        assertNull(cleared.markOf("vocabulary/L1/1"))
    }

    @Test
    fun settingsRoundTripKeepsMarksAndLanguage() {
        val settings = StudySettings(
            languageChosen = true,
            languageCode = "fr",
            cumulative = true,
            showHanja = false,
            knownKeys = setOf("vocabulary/L1/2"),
            learningKeys = setOf("grammar/L3/4"),
        )
        val decoded = SettingsJson.decode(SettingsJson.encode(settings))
        assertEquals(settings, decoded)
        val cleared = decoded.clearedMarks()
        assertEquals(emptySet(), cleared.knownKeys)
        assertEquals(emptySet(), cleared.learningKeys)
        assertEquals("fr", cleared.languageCode)
        assertEquals(true, cleared.cumulative)
        assertEquals(StudyTier.Consumer, cleared.tier)
    }

    @Test
    fun expertTierRoundTripsAndAMissingTierStaysConsumer() {
        val expert = StudySettings(tier = StudyTier.Expert)
        assertEquals(StudyTier.Expert, SettingsJson.decode(SettingsJson.encode(expert)).tier)
        val old = """{"version":1,"languageChosen":true,"languageCode":"en"}"""
        assertEquals(StudyTier.Consumer, SettingsJson.decode(old).tier)
        assertEquals(StudyTier.Consumer, SettingsJson.decode("""{"tier":"nope"}""").tier)
    }
}
