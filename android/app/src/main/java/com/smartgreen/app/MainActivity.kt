package com.smartgreen.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.smartgreen.app.navigation.SmartGreenApp
import com.smartgreen.core.designsystem.theme.SmartGreenTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val container = (application as SmartGreenApplication).container
        setContent {
            SmartGreenTheme {
                SmartGreenApp(container)
            }
        }
    }
}
