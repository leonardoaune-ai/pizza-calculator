package com.leonardoaune.pizzacalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.leonardoaune.pizzacalculator.ui.PizzaCalculatorApp
import com.leonardoaune.pizzacalculator.ui.theme.PizzaCalculatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzaCalculatorTheme {
                PizzaCalculatorApp()
            }
        }
    }
}
