package io.github.ih8legal.waterprep

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import io.github.ih8legal.waterprep.ui.App
import io.github.ih8legal.waterprep.ui.AppTheme

class MainActivity : ComponentActivity() {
    private val model: StudyModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AppTheme { App(model) } }
    }

    override fun onResume() {
        super.onResume()
        model.lookAtDate()
    }
}
