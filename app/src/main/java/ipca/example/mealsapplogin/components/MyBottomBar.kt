package ipca.example.mealsapplogin.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController

@Composable
fun MyBottomBar(
    navController: NavController,
    currentRoute: String? = null
) {
    BottomAppBar {

        NavigationBarItem(
            selected = currentRoute == "home",
            icon = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Home"
                )
            },
            label = { Text("Home") },
            onClick = {
                navController.navigate("home") {
                    popUpTo("home") { inclusive = false }
                }
            }
        )

        NavigationBarItem(
            selected = currentRoute == "favorites",
            icon = {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Favoritos"
                )
            },
            label = { Text("Favoritos") },
            onClick = {
                navController.navigate("favorites") {
                    popUpTo("home")
                }
            }
        )

        NavigationBarItem(
            selected = currentRoute == "account",
            icon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Conta"
                )
            },
            label = { Text("Conta") },
            onClick = {
                navController.navigate("account") {
                    popUpTo("home")
                }
            }
        )
    }
}