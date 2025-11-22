package ipca.example.mealsapplogin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import ipca.example.mealsapplogin.components.MyBottomBar
import ipca.example.mealsapplogin.meals.MealsListView
import ipca.example.mealsapplogin.ui.theme.MealsApp3Theme
import ipca.example.mealsapplogin.ui.theme.login.LoginView
import ipca.example.mealsapplogin.meals.AccountView
import ipca.example.mealsapplogin.meals.FavoritesView
import ipca.example.mealsapplogin.meals.MealsListViewModel


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MealsApp3Theme {
                val navController = rememberNavController()
                val auth = remember { FirebaseAuth.getInstance() }

                val startDestination =
                    if (auth.currentUser != null) "home" else "login"

                Scaffold(
                    bottomBar = {
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentRoute = navBackStackEntry?.destination?.route

                        if (currentRoute != "login") {
                            MyBottomBar(
                                navController = navController,
                                currentRoute = currentRoute
                            )
                        }
                    }
                ) { innerPadding ->

                    val sharedViewModel: MealsListViewModel = viewModel()

                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("login") {
                            LoginView {
                                navController.navigate("home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        }

                        composable("home") {
                            MealsListView(
                                navController = navController,
                                viewModel = sharedViewModel
                            )
                        }

                        composable("favorites") {
                            FavoritesView(
                                viewModel = sharedViewModel
                            )
                        }

                        composable("account") {
                            AccountView(navController = navController)
                        }
                    }
                }
            }
        }
    }
}