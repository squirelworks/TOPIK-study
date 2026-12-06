package com.squirelworks.topik.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font as DesktopFont
import com.squirelworks.topik.data.StudySource
import com.squirelworks.topik.settings.SettingsJson
import com.squirelworks.topik.settings.SettingsStore
import com.squirelworks.topik.settings.StudySettings
import java.io.File

class ClasspathStudySource : StudySource {
    override fun read(path: String): ByteArray? =
        javaClass.classLoader?.getResourceAsStream(path)?.use { it.readBytes() }
}

class FileSettingsStore(private val file: File) : SettingsStore {
    override fun load(): StudySettings {
        if (!file.isFile) return StudySettings()
        return runCatching { SettingsJson.decode(file.readText()) }.getOrDefault(StudySettings())
    }

    override fun save(settings: StudySettings) {
        file.parentFile?.mkdirs()
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(SettingsJson.encode(settings))
        if (!tmp.renameTo(file)) {
            file.writeText(tmp.readText())
            tmp.delete()
        }
    }
}

fun defaultSettingsFile(): File = File(System.getProperty("user.home"), ".topik-study/settings.json")

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) = Unit

@Composable
actual fun rememberExternalUrlOpener(): (String) -> Unit = { url ->
    runCatching { java.awt.Desktop.getDesktop().browse(java.net.URI(url)) }
}

@Composable
actual fun rememberHangulFontFamily(): FontFamily {
    return remember {
        val stream = Thread.currentThread().contextClassLoader?.getResourceAsStream(FONT_RESOURCE)
            ?: ClasspathStudySource::class.java.classLoader?.getResourceAsStream(FONT_RESOURCE)
        if (stream == null) {
            FontFamily.Default
        } else {
            val dir = File(System.getProperty("java.io.tmpdir"), "topik-study")
            dir.mkdirs()
            val file = File(dir, "NotoSansKR-Regular.ttf")
            if (!file.isFile || file.length() < 1000L) {
                stream.use { input -> file.outputStream().use { input.copyTo(it) } }
            } else {
                stream.close()
            }
            FontFamily(DesktopFont(file, FontWeight.Normal))
        }
    }
}

private const val FONT_RESOURCE = "fonts/NotoSansKR-Regular.ttf"
