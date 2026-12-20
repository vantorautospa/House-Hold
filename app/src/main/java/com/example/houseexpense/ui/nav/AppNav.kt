package com.example.houseexpense.ui.nav

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.houseexpense.ui.components.AppBackground
import com.example.houseexpense.ui.components.BottomBar
import com.example.houseexpense.ui.screens.AddExpenseScreen
import com.example.houseexpense.ui.screens.AddReceivedScreen
import com.example.houseexpense.ui.screens.HisaabScreen
import com.example.houseexpense.ui.screens.HomeScreen
import com.example.houseexpense.ui.screens.ProfileScreen
import com.example.houseexpense.ui.screens.SheetScreen
import com.example.houseexpense.viewmodel.AppViewModel

object Routes {
    const val PROFILE = "profile"
    const val HOME = "home"
    const val SHEET = "sheet"
    const val HISAAB = "hisaab"
    const val ADD_EXPENSE = "add_expense"
    const val ADD_RECEIVED = "add_received"
}

@Composable
fun AppNav(vm: AppViewModel) {
    val profile by vm.profile.collectAsState()
    AppBackground {
        // Wait for the first database read so the start screen is chosen correctly.
        if (profile.loaded) {
            AppContent(vm = vm, startOnProfile = profile.name.isNullOrBlank())
        }
    }
}

@Composable
private fun BoxScope.AppContent(vm: AppViewModel, startOnProfile: Boolean) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val current: String = entry?.destination?.route ?: ""
    val showBar = current == Routes.HOME || current == Routes.SHEET || current == Routes.HISAAB

    fun go(route: String) {
        nav.navigate(route) {
            popUpTo(Routes.HOME) { inclusive = false }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = nav,
        startDestination = if (startOnProfile) Routes.PROFILE else Routes.HOME,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(Routes.PROFILE) {
            ProfileScreen(
                vm = vm,
                onDone = {
                    nav.navigate(Routes.HOME) {
                        popUpTo(Routes.PROFILE) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                vm = vm,
                onAddExpense = { nav.navigate(Routes.ADD_EXPENSE) },
                onAddReceived = { nav.navigate(Routes.ADD_RECEIVED) },
                onOpenSheet = { go(Routes.SHEET) }
            )
        }
        composable(Routes.SHEET) { SheetScreen(vm = vm) }
        composable(Routes.HISAAB) { HisaabScreen(vm = vm) }
        composable(Routes.ADD_EXPENSE) {
            AddExpenseScreen(vm = vm, onBack = { nav.popBackStack() })
        }
        composable(Routes.ADD_RECEIVED) {
            AddReceivedScreen(vm = vm, onBack = { nav.popBackStack() })
        }
    }

    if (showBar) {
        BottomBar(
            current = current,
            onNavigate = { go(it) },
            onAdd = { nav.navigate(Routes.ADD_EXPENSE) },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
