package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.VachanaiApp
import com.example.ui.VachanaiViewModel
import com.example.ui.theme.VachanaiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VachanaiTheme {
                val vm: VachanaiViewModel = viewModel()
                VachanaiApp(viewModel = vm)
            }
        }
    }
}
