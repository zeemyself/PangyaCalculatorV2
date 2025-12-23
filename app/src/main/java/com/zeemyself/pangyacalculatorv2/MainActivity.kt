package com.zeemyself.pangyacalculatorv2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.zeemyself.pangyacalculatorv2.ui.CalculatorScreen
import com.zeemyself.pangyacalculatorv2.ui.theme.PangyaCalculatorV2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PangyaCalculatorV2Theme {
                CalculatorScreen()
            }
        }
    }
}