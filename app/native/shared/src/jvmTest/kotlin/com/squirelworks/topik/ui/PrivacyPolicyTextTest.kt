package com.squirelworks.topik.ui

import androidx.compose.ui.text.LinkAnnotation
import com.squirelworks.topik.platform.ClasspathStudySource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PrivacyPolicyTextTest {
    @Test
    fun markdownMailtoBecomesATappableAddress() {
        val opened = mutableListOf<String>()
        val text = annotatedPrivacyPolicy(
            "Questions about this policy: [brianhack@hackingcovfefe.com](mailto:brianhack@hackingcovfefe.com)\n",
        ) { opened.add(it) }
        assertEquals(
            "Questions about this policy: brianhack@hackingcovfefe.com\n",
            text.text,
        )
        val links = text.getLinkAnnotations(0, text.length)
        assertEquals(1, links.size)
        val link = links[0].item as LinkAnnotation.Clickable
        link.linkInteractionListener?.onClick(link)
        assertEquals(listOf("mailto:brianhack@hackingcovfefe.com"), opened)
    }

    @Test
    fun bundledPolicyNamesBrianHackAndKeepsTheContactAddress() {
        val raw = ClasspathStudySource().read("PRIVACY.md")!!.decodeToString()
        assertTrue(raw.contains("Vibe Developer: Brian Hack"))
        assertTrue(raw.contains("published by Brian Hack"))
        assertTrue(raw.contains("do not collect"))
        val text = annotatedPrivacyPolicy(raw)
        assertTrue(text.text.contains("brianhack@hackingcovfefe.com"))
        assertTrue(!text.text.contains("](mailto:"))
        assertTrue(text.getLinkAnnotations(0, text.length).isNotEmpty())
    }
}
