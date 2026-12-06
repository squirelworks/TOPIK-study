package com.squirelworks.topik

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.squirelworks.topik.platform.AndroidSettingsStore
import com.squirelworks.topik.platform.ClasspathStudySource
import com.squirelworks.topik.ui.App

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            App(
                source = ClasspathStudySource(),
                settings = AndroidSettingsStore(applicationContext),
            )
        }
    }
}
