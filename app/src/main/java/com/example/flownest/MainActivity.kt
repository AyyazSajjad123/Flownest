package com.flownest.app

import android.os.Bundle
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.flownest.app.ui.DailyBoardScreen
import com.flownest.app.ui.FlowBuilderScreen
import com.flownest.app.ui.theme.FlowNestTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Workaround: some devices crash on ACTION_HOVER_EXIT
    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_HOVER_EXIT) return true
        return super.dispatchGenericMotionEvent(event)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FlowNestTheme {
                // ✅ Warm-up: seed demo flows if DB is empty
                com.flownest.app.ui.AppWarmUp()

                val nav = rememberNavController()
                AppScaffold(nav)
            }
        }
    }
}

private object Routes {
    const val Board = "board"
    const val Builder = "builder"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppScaffold(nav: NavHostController) {
    val current = nav.currentBackStackEntryAsState().value?.destination?.route
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = current == Routes.Board,
                    onClick = { nav.navigate(Routes.Board) { popUpTo(0) } },
                    label = { Text("Board") },
                    icon = {}
                )
                NavigationBarItem(
                    selected = current == Routes.Builder,
                    onClick = { nav.navigate(Routes.Builder) { popUpTo(0) } },
                    label = { Text("Builder") },
                    icon = {}
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Routes.Board,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.Board) {
                DailyBoardScreen(
                    onCreate = { nav.navigate(Routes.Builder) },
                    onInsights = { /* reserved for next phases */ }
                )
            }
            composable(Routes.Builder) {
                FlowBuilderScreen(onDone = { nav.navigate(Routes.Board) })
            }
        }
    }
}
