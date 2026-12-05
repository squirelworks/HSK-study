package com.squirelworks.hsk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.squirelworks.hsk.platform.AndroidSettingsStore
import com.squirelworks.hsk.platform.ClasspathStudySource
import com.squirelworks.hsk.ui.App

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
