package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.FlopFlipApp
import com.example.ui.theme.FlopFlipTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FlopFlipTheme {
                FlopFlipApp(viewModel = gameViewModel)
            }
        }
    }

    override fun onPause() {
        gameViewModel.onAppBackgrounded()
        super.onPause()
    }

    override fun onStop() {
        gameViewModel.onAppBackgrounded()
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        gameViewModel.onAppForegrounded()
    }
}
