package com.example.recipeexplorerapp.storage

import android.content.Context
import com.example.recipeexplorerapp.model.Recipe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class OfflineRecipeStorage(private val context: Context) {
    private val cacheFile: File
        get() = File(context.filesDir, "recipes_offline_cache.json")

    suspend fun saveRecipes(recipes: List<Recipe>) = withContext(Dispatchers.IO) {
        try {
            val array = JSONArray()
            recipes.forEach { recipe ->
                array.put(
                    JSONObject().apply {
                        put("id", recipe.id)
                        put("name", recipe.name)
                        put("image", recipe.image)
                        put("prepTimeMinutes", recipe.prepTimeMinutes)
                        put("cookTimeMinutes", recipe.cookTimeMinutes)
                        put("servings", recipe.servings)
                        put("difficulty", recipe.difficulty)
                        put("cuisine", recipe.cuisine)
                        put("caloriesPerServing", recipe.caloriesPerServing)
                        put("rating", recipe.rating)
                        put("reviewCount", recipe.reviewCount)
                        put("mealType", JSONArray(recipe.mealType))
                        put("ingredients", JSONArray(recipe.ingredients))
                        put("instructions", JSONArray(recipe.instructions))
                    }
                )
            }
            cacheFile.writeText(array.toString())
        } catch (_: Exception) {
        }
    }

    suspend fun loadRecipes(): List<Recipe> = withContext(Dispatchers.IO) {
        if (!cacheFile.exists()) return@withContext emptyList()
        try {
            val array = JSONArray(cacheFile.readText())
            val list = mutableListOf<Recipe>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                list.add(
                    Recipe(
                        id = obj.optInt("id"),
                        name = obj.optString("name"),
                        image = obj.optString("image"),
                        prepTimeMinutes = obj.optInt("prepTimeMinutes"),
                        cookTimeMinutes = obj.optInt("cookTimeMinutes"),
                        servings = obj.optInt("servings"),
                        difficulty = obj.optString("difficulty"),
                        cuisine = obj.optString("cuisine"),
                        caloriesPerServing = obj.optInt("caloriesPerServing"),
                        rating = obj.optDouble("rating", 0.0),
                        reviewCount = obj.optInt("reviewCount", 0),
                        mealType = obj.optJSONArray("mealType").toList(),
                        ingredients = obj.optJSONArray("ingredients").toList(),
                        instructions = obj.optJSONArray("instructions").toList()
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun JSONArray?.toList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { idx -> optString(idx).takeIf { it.isNotBlank() } }
    }
}