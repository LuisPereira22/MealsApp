package ipca.example.mealsapplogin.meals

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction


@Composable
fun MealsListView(
    navController: NavController,
    viewModel: MealsListViewModel,
    query: String = "chicken"
) {
    val uiState by viewModel.uiState

    LaunchedEffect(query) {
        viewModel.fetchMeals(query)
    }

    MealsListViewContent(
        uiState = uiState,
        onSearch = { viewModel.updateSearch(it) },
        navController = navController,
        viewModel = viewModel
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealsListViewContent(
    uiState: MealsListState,
    onSearch: (String) -> Unit,
    navController: NavController,
    viewModel: MealsListViewModel
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        var search by remember { mutableStateOf("") }

        OutlinedTextField(
            value = search,
            onValueChange = {
                search = it
                onSearch(it)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            label = { Text("Pesquisar receitas") },
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = "Pesquisar")
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(
                onSearch = {
                    onSearch(search)
                }
            )
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator()

                uiState.error != null -> Text(
                    uiState.error!!,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )

                else -> LazyColumn {
                    itemsIndexed(uiState.meals) { _, mealBrief ->
                        MealViewCell(
                            mealBrief = mealBrief,
                            isFavorite = viewModel.favorites.value.any { it.idMeal == mealBrief.idMeal },
                            onToggleFavorite = {
                                mealBrief.idMeal?.let { id ->
                                    viewModel.toggleFavorite(mealBrief)
                                }
                            },
                            onClick = {
                                navController.navigate("meal/${mealBrief.idMeal}")
                            }
                        )
                    }
                }
            }
        }
    }
}
