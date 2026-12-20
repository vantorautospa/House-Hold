package com.example.houseexpense

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.houseexpense.ui.nav.AppNav
import com.example.houseexpense.ui.theme.HouseExpenseTheme
import com.example.houseexpense.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HouseExpenseTheme {
                // One ViewModel for the whole app, shared by every screen.
                val vm: AppViewModel = viewModel()
                AppNav(vm = vm)
            }
        }
    }
}
