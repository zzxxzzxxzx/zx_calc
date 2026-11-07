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

            // Handle back button for closing open sheets, scientific keypad, or returning to calculator mode
            BackHandler(
                enabled = uiState.isThemePickerOpen ||
                    uiState.isHistoryOpen ||
                    uiState.isScientificOpen ||
                    uiState.appMode == com.example.calculator.model.AppMode.CONVERTER
            ) {
                when {
                    uiState.isThemePickerOpen -> viewModel.setThemePickerOpen(false)
                    uiState.isHistoryOpen -> viewModel.setHistoryOpen(false)
                    uiState.isScientificOpen -> viewModel.onToggleScientific()
                    uiState.appMode == com.example.calculator.model.AppMode.CONVERTER ->
                        viewModel.setAppMode(com.example.calculator.model.AppMode.CALCULATOR)
                }
            }

            ZxCalcTheme(
                darkMode = uiState.darkMode,
                colorTheme = uiState.colorTheme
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
