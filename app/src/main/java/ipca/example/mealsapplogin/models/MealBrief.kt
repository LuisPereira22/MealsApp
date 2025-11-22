package ipca.example.mealsapplogin.models

import org.json.JSONObject
import java.net.URLDecoder
import java.net.URLEncoder

data class MealBrief(
    var idMeal: String? = null,
    var strMeal: String? = null,
    var strMealThumb: String? = null,
    var note: String? = null
) {

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "idMeal" to idMeal,
            "strMeal" to strMeal,
            "strMealThumb" to strMealThumb,
            "note" to note
        )
    }

    companion object {

        fun fromJson(json: JSONObject): MealBrief {
            return MealBrief(
                idMeal = json.getString("idMeal"),
                strMeal = json.getString("strMeal"),
                strMealThumb = json.getString("strMealThumb"),
                note = null   // API não tem notas
            )
        }

        fun fromFirestore(data: Map<String, Any?>): MealBrief {
            return MealBrief(
                idMeal = data["idMeal"] as? String,
                strMeal = data["strMeal"] as? String,
                strMealThumb = data["strMealThumb"] as? String,
                note = data["note"] as? String
            )
        }
    }


    fun String.encodeUrl(): String {
        return URLEncoder.encode(this, "UTF-8")
    }

    fun String.decodeUrl(): String {
        return URLDecoder.decode(this, "UTF-8")
    }
}
