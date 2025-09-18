package com.bhuvanesh.bhuvaneshkumar_konathala_application

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.material3.Scaffold
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Assessment
import androidx.navigation.NavType
import com.google.accompanist.navigation.animation.AnimatedNavHost
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.bhuvanesh.bhuvaneshkumar_konathala_application.ui.theme.BhuvaneshKumar_Konathala_ApplicationTheme
import com.bhuvanesh.bhuvaneshkumar_konathala_application.ui.expense.ExpenseEntryScreen
import com.bhuvanesh.bhuvaneshkumar_konathala_application.ui.expense.ExpenseListScreen
import com.bhuvanesh.bhuvaneshkumar_konathala_application.ui.report.ExpenseReportScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BhuvaneshKumar_Konathala_ApplicationTheme {
				Surface(modifier = Modifier.fillMaxSize().navigationBarsPadding(), color = MaterialTheme.colorScheme.background) {
					AppScaffold()
				}
            }
        }
    }
}

private object Routes {
    const val Entry = "entry"
    const val List = "list/{epochDay}"
    const val Report = "report"
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun AppScaffold() {
    val navController = rememberNavController()
    val backStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry.value?.destination?.route
    val todayListRoute = "list/${java.time.LocalDate.now().toEpochDay()}"

    Scaffold(
        bottomBar = {
            NavigationBar {
                val items = listOf(
                    Triple(Routes.Entry, Icons.Filled.AddCircle, "Entry"),
                    Triple(todayListRoute, Icons.Filled.List, "List"),
                    Triple(Routes.Report, Icons.Filled.Assessment, "Report")
                )
                items.forEach { (route, icon, label) ->
                    val selected = when {
                        route == Routes.Entry -> currentRoute == Routes.Entry
                        route.startsWith("list/") -> currentRoute?.startsWith("list/") == true
                        route == Routes.Report -> currentRoute == Routes.Report
                        else -> false
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            val navigateRoute = if (route.startsWith("list/")) todayListRoute else route
                            navController.navigate(navigateRoute) {
                                popUpTo(Routes.Entry) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(imageVector = icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        AnimatedNavHost(
            navController = navController,
            startDestination = Routes.Entry,
            modifier = Modifier.padding(innerPadding)
        ,
            enterTransition = {
                val from = initialState.destination.route ?: ""
                val to = targetState.destination.route ?: ""
                val order = listOf(Routes.Entry, Routes.List, Routes.Report)
                val fromIndex = order.indexOfFirst { r -> from.startsWith(r.removeSuffix("/{epochDay}")) }
                val toIndex = order.indexOfFirst { r -> to.startsWith(r.removeSuffix("/{epochDay}")) }
                if (toIndex > fromIndex) slideInHorizontally(initialOffsetX = { it }) else slideInHorizontally(initialOffsetX = { -it })
            },
            exitTransition = {
                val from = initialState.destination.route ?: ""
                val to = targetState.destination.route ?: ""
                val order = listOf(Routes.Entry, Routes.List, Routes.Report)
                val fromIndex = order.indexOfFirst { r -> from.startsWith(r.removeSuffix("/{epochDay}")) }
                val toIndex = order.indexOfFirst { r -> to.startsWith(r.removeSuffix("/{epochDay}")) }
                if (toIndex > fromIndex) slideOutHorizontally(targetOffsetX = { -it }) else slideOutHorizontally(targetOffsetX = { it })
            }
        ) {
            composable(Routes.Entry) { ExpenseEntryScreen() }
            composable(
                route = Routes.List,
                arguments = listOf(navArgument("epochDay") { type = NavType.LongType })
            ) { backStackEntry ->
                val epochDay = backStackEntry.arguments?.getLong("epochDay") ?: 0L
                ExpenseListScreen(epochDay) {
                    navController.navigate(Routes.Entry) {
                        launchSingleTop = true
                    }
                }
            }
            composable(Routes.Report) { ExpenseReportScreen() }
        }
    }
}