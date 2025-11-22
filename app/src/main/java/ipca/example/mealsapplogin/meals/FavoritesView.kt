package ipca.example.mealsapplogin.meals

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FavoritesView(
    viewModel: MealsListViewModel
) {
    val favoriteMeals = viewModel.favorites.value
    val notes = viewModel.notes.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {

        Text(
            text = "Favoritos",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        LazyColumn {

            items(favoriteMeals) { meal ->

                Column(modifier = Modifier.fillMaxWidth()) {

                    // CARD COM FAVORITO
                    MealViewCell(
                        mealBrief = meal,
                        isFavorite = true,
                        onToggleFavorite = {
                            viewModel.toggleFavorite(meal)
                        }
                    )

                    var noteText by remember(meal.idMeal) {
                        mutableStateOf(meal.note ?: "")
                    }

                    OutlinedTextField(
                        value = noteText,
                        onValueChange = {
                            noteText = it
                            meal.idMeal?.let { id ->
                                viewModel.updateNote(id, it)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        label = { Text("Notas sobre esta receita") },
                        maxLines = 3
                    )

                    // BOTAO REMOVER
                    Button(
                        onClick = {
                            viewModel.toggleFavorite(meal)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Remover dos Favoritos")
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}