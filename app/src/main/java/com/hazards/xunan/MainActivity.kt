package com.hazards.xunan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.hazards.xunan.ui.XunanApp
import com.hazards.xunan.ui.theme.XunanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            XunanTheme {
                XunanApp()
            }
        }
    }
}
