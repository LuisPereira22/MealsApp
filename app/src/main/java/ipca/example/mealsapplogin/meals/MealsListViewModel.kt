package ipca.example.mealsapplogin.meals

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import ipca.example.mealsapplogin.models.MealBrief
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException

data class MealsListState(
    val meals: List<MealBrief> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class MealsListViewModel : ViewModel() {

    var uiState = mutableStateOf(MealsListState())
        private set

    var favorites = mutableStateOf(listOf<MealBrief>())
        private set


    var notes = mutableStateOf(mutableMapOf<String, String>())
        private set


    private val client = OkHttpClient()

    private var searchJob: Job? = null
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    init {
        loadFavoritesFromFirestore()
    }

    fun updateSearch(query: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            fetchMeals(query)
        }
    }

    fun fetchMeals(query: String = "chicken") {
        uiState.value = uiState.value.copy(isLoading = true, error = null)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val url = "https://www.themealdb.com/api/json/v1/1/search.php?s=$query"
                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()

                if (!response.isSuccessful) {
                    uiState.value = uiState.value.copy(
                        isLoading = false,
                        error = "HTTP ${response.code}"
                    )
                    return@launch
                }

                val body = response.body?.string() ?: ""
                val json = JSONObject(body)
                val mealsList = mutableListOf<MealBrief>()

                if (!json.isNull("meals")) {
                    val mealsArray = json.getJSONArray("meals")
                    for (i in 0 until mealsArray.length()) {
                        val mealJson = mealsArray.getJSONObject(i)
                        val meal = MealBrief.fromJson(mealJson)
                        mealsList.add(meal)
                    }
                }

                uiState.value = uiState.value.copy(
                    isLoading = false,
                    meals = mealsList
                )

            } catch (e: IOException) {
                uiState.value = uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    private fun loadFavoritesFromFirestore() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("users")
            .document(uid)
            .collection("favorites")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        MealBrief.fromFirestore(doc.data ?: return@mapNotNull null)
                    }
                    favorites.value = list
                }
            }
    }


    fun toggleFavorite(meal: MealBrief) {
        val list = favorites.value.toMutableList()
        val userId = auth.currentUser?.uid ?: return

        if (list.any { it.idMeal == meal.idMeal }) {
            //remover local
            list.removeAll { it.idMeal == meal.idMeal }
            favorites.value = list
            //remover firebase
            db.collection("users")
                .document(userId)
                .collection("favorites")
                .document(meal.idMeal!!)
                .delete()

        } else {
            // adicionar local
            list.add(meal)
            favorites.value = list

            // adicionar no Firebase
            val mealMap = meal.toMap()
            db.collection("users")
                .document(userId)
                .collection("favorites")
                .document(meal.idMeal!!)
                .set(mealMap)
        }
    }

    fun updateNote(mealId: String, text: String) {
        val userId = auth.currentUser?.uid ?: return

        //Atualizar localmente
        val list = favorites.value.toMutableList()
        val index = list.indexOfFirst { it.idMeal == mealId }

        if (index != -1) {
            val meal = list[index]
            meal.note = text
            list[index] = meal
            favorites.value = list
        }

        //Atualizar Firebase
        db.collection("users")
            .document(userId)
            .collection("favorites")
            .document(mealId)
            .update("note", text)
    }
}