package com.footballanalytics

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import com.footballanalytics.presentation.ui.navigation.AppNavHost
import com.footballanalytics.presentation.ui.theme.FootballAnalyticsTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FootballAnalyticsTheme {
                Surface {
                    AppNavHost()
                }
            }
        }
    }
}