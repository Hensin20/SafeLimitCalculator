package com.safelimit.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.safelimit.app.ui.MainScreen
import com.safelimit.app.ui.theme.SafeLimitTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SafeLimitTheme {
                MainScreen()
            }
        }
    }
}