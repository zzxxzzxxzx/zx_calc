package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.calculator.model.AppMode
import com.example.calculator.model.AppScreen
import com.example.calculator.ui.CalculatorScreen
import com.example.calculator.viewmodel.CalculatorViewModel
import com.example.ui.theme.ZxCalcTheme

class MainActivity : ComponentActivity() {

    private val viewModel: CalculatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            BackHandler(
                enabled = uiState.activeScreen != AppScreen.MAIN ||
                    uiState.appMode != AppMode.CALCULATOR
            ) {
                when {
                    uiState.activeScreen != AppScreen.MAIN -> viewModel.navigateTo(AppScreen.MAIN)
                    uiState.appMode != AppMode.CALCULATOR -> viewModel.setAppMode(AppMode.CALCULATOR)
                }
            }

            ZxCalcTheme(
                darkMode = uiState.darkMode,
                colorTheme = uiState.colorTheme,
                hapticEnabled = uiState.hapticEnabled
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CalculatorScreen(
                        viewModel = viewModel,
                        uiState = uiState
                    )
                }
            }
        }
    }
}
