package com.example.recipeexplorerapp.storage

import android.content.Context
import androidx.core.content.edit
import com.example.recipeexplorerapp.model.Recipe
import org.json.JSONArray
import org.json.JSONObject

class FavoritesStorage(context: Context) {

    private val prefs = context.getSharedPreferences("recipe_bookmarks_prefs", Context.MODE_PRIVATE)
    private val keySavedRecipes = "saved_recipes_json"

    fun getFavoriteIds(): Set<Int> {
        val stored = prefs.getStringSet("favorite_recipe_ids", emptySet()) ?: emptySet()
        return stored.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun saveFavoriteIds(ids: Set<Int>) {
        prefs.edit {
            putStringSet("favorite_recipe_ids", ids.map { it.toString() }.toSet())
            }
    }

    fun loadSavedRecipes(): Map<Int, Recipe> {
        val raw = prefs.getString(keySavedRecipes, null) ?: return emptyMap()
        return try {
            val array = JSONArray(raw)
            val result = mutableMapOf<Int, Recipe>()
            for (i in 0 until array.length()) {
                val recipe = jsonToRecipe(array.getJSONObject(i))
                result[recipe.id] = recipe
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveSavedRecipes(recipesById: Map<Int, Recipe>) {
        val array = JSONArray()
        recipesById.values.forEach { recipe ->
            array.put(recipeToJson(recipe))
        }
        prefs.edit { putString(keySavedRecipes, array.toString())}
    }

    private fun recipeToJson(recipe: Recipe): JSONObject = JSONObject().apply {
        put("id", recipe.id)
        put("name", recipe.name)
        put("image", recipe.image)
        put("rating", recipe.rating)
        put("reviewCount", recipe.reviewCount)
        put("prepTimeMinutes", recipe.prepTimeMinutes)
        put("cookTimeMinutes", recipe.cookTimeMinutes)
        put("servings", recipe.servings)
        put("difficulty", recipe.difficulty)
        put("cuisine", recipe.cuisine)
        put("caloriesPerServing", recipe.caloriesPerServing)
        put("ingredients", JSONArray(recipe.ingredients))
        put("instructions", JSONArray(recipe.instructions))
        put("mealType", JSONArray(recipe.mealType))
    }

    private fun jsonToRecipe(obj: JSONObject): Recipe = Recipe(
        id = obj.optInt("id"),
        name = obj.optString("name"),
        image = obj.optString("image"),
        rating = obj.optDouble("rating", 0.0),
        reviewCount = obj.optInt("reviewCount", 0),
        prepTimeMinutes = obj.optInt("prepTimeMinutes", 0),
        cookTimeMinutes = obj.optInt("cookTimeMinutes", 0),
        servings = obj.optInt("servings", 1),
        difficulty = obj.optString("difficulty", "Easy"),
        cuisine = obj.optString("cuisine", ""),
        caloriesPerServing = obj.optInt("caloriesPerServing", 0),
        ingredients = obj.optJSONArray("ingredients").toStringList(),
        instructions = obj.optJSONArray("instructions").toStringList(),
        mealType = obj.optJSONArray("mealType").toStringList()
    )

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return List(length()) { idx -> optString(idx) }.filter { it.isNotBlank() }
    }
}