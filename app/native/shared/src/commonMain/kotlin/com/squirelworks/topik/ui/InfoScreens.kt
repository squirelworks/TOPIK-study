package com.squirelworks.topik.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import com.squirelworks.topik.platform.rememberExternalUrlOpener

private const val RELEASES_URL = "https://github.com/squirelworks/TOPIK-study/releases"
private const val REPO_URL = "https://github.com/squirelworks/TOPIK-study"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(model: StudyAppModel) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { StudyText("About", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { StudyTextButton("Back") { model.back() } },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StudyText("TOPIK Study is an offline study tool for levels 1 to 6. These are study lists, not an official TOPIK syllabus and not past papers.")
            StudyText("Levels", style = MaterialTheme.typography.titleMedium)
            StudyText("TOPIK publishes no word list. Each level here is unofficial and follows NIKL 2017 level n, the mapping recorded in docs/level-mapping.md. TOPIK I is levels 1 and 2. TOPIK II is levels 3 to 6. Questions on the exam can use words from outside a level.")
            StudyText("NIKL lists", style = MaterialTheme.typography.titleMedium)
            HangulText("본 저작물은 '국립국어원'에서 '2017년'에 작성하여 공공누리 제1유형으로 개방한 '2017년 국제 통용 한국어 표준 교육과정 적용 연구(4단계) 어휘, 문법 등급 목록'을 이용하였으며, 해당 저작물은 '국립국어원, https://www.korean.go.kr'에서 무료로 내려받으실 수 있습니다.")
            StudyText("National Institute of Korean Language (국립국어원), 2017 curriculum vocabulary and grammar grades, Korea Open Government License type 1 (공공누리 제1유형, attribution). The files were converted to CSV. https://www.kogl.or.kr/info/license.do")
            StudyText("krdict", style = MaterialTheme.typography.titleMedium)
            StudyText("Glosses, Korean definitions, pronunciations, and the hanja 원어 on each word come from 한국어기초사전 (Korean Learners' Dictionary), 국립국어원, https://krdict.korean.go.kr , under Creative Commons Attribution-ShareAlike 2.0 Korea. https://creativecommons.org/licenses/by-sa/2.0/kr/ The text was converted to CSV and was not rewritten. A language with no krdict gloss file shows English instead.")
            StudyText("Hanja", style = MaterialTheme.typography.titleMedium)
            StudyText("TOPIK does not test hanja. Characters on a word are the krdict 원어, shown as optional information. The Hanja list groups those characters by the first NIKL 2017 level that uses them. That list is unofficial and is not a TOPIK or NIKL syllabus. Hangul readings and the Korean romanization on that list are kHangul and kKorean from the Unicode Unihan database, Unicode License V3. https://www.unicode.org/license.txt")
            StudyText("Font", style = MaterialTheme.typography.titleMedium)
            StudyText("Desktop draws Hangul and hanja with Noto Sans KR (the Google Fonts variable font, weight set to 400), under the SIL Open Font License. The reserved font name in that licence is Source, which this file does not use. The licence text is fonts/OFL.txt beside the font. Android uses the system font. Gloss text uses the system font so other scripts keep their own letters. No font is downloaded while the app is running.")
            StudyText("This app", style = MaterialTheme.typography.titleMedium)
            StudyText("The app's own text is CC BY-SA 4.0, the same as the rest of the project writing. Study data keeps the licence of its source.")
            StudyText("PDF releases", style = MaterialTheme.typography.titleMedium)
            StudyText("PDFs are not published yet, and they are not inside this app. When they exist, they will be on this Releases page. You can copy the address:")
            SelectionContainer {
                StudyText(RELEASES_URL, modifier = Modifier.semantics { contentDescription = "Releases URL $RELEASES_URL" })
            }
            StudyText("Source repository:")
            SelectionContainer {
                StudyText(REPO_URL, modifier = Modifier.semantics { contentDescription = "Repository URL $REPO_URL" })
            }
            StudyOutlinedButton("Privacy policy", onClick = { model.open(Route.Privacy) }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyScreen(model: StudyAppModel) {
    val raw = remember {
        model.repositorySource("PRIVACY.md") ?: "The privacy policy file was not bundled."
    }
    val openUrl = rememberExternalUrlOpener()
    val text = remember(raw) { annotatedPrivacyPolicy(raw, openUrl) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { StudyText("Privacy", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { StudyTextButton("Back") { model.back() } },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
        ) {
            Text(text, style = MaterialTheme.typography.bodyLarge.withLocale("en"))
        }
    }
}

private val markdownLink = Regex("""\[([^\]]+)]\(([^)]+)\)""")
private val bareEmail = Regex("""[A-Za-z0-9._%+\-]+@[A-Za-z0-9.\-]+\.[A-Za-z]{2,}""")

internal fun annotatedPrivacyPolicy(raw: String, openUrl: (String) -> Unit = {}): AnnotatedString {
    data class Link(val start: Int, val end: Int, val visible: String, val url: String)
    val links = mutableListOf<Link>()
    markdownLink.findAll(raw).forEach { match ->
        links.add(Link(match.range.first, match.range.last + 1, match.groupValues[1], match.groupValues[2]))
    }
    bareEmail.findAll(raw).forEach { match ->
        if (links.any { match.range.first < it.end && match.range.last + 1 > it.start }) return@forEach
        links.add(Link(match.range.first, match.range.last + 1, match.value, "mailto:${match.value}"))
    }
    links.sortBy { it.start }
    return buildAnnotatedString {
        var cursor = 0
        for (link in links) {
            if (link.start > cursor) append(raw.substring(cursor, link.start))
            withLink(
                LinkAnnotation.Clickable(
                    tag = "link",
                    styles = TextLinkStyles(style = SpanStyle(textDecoration = TextDecoration.Underline)),
                    linkInteractionListener = { openUrl(link.url) },
                ),
            ) {
                append(link.visible)
            }
            cursor = link.end
        }
        if (cursor < raw.length) append(raw.substring(cursor))
    }
}
