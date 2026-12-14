package com.example.recipeexplorerapp.network

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.recipeexplorerapp.model.Recipe
import com.example.recipeexplorerapp.model.RecipesResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class RecipeApiService {

    suspend fun fetchRecipes(limit: Int = 10, skip: Int = 0): RecipesResponse =
        withContext(Dispatchers.IO) {
            val endpoint = "https://dummyjson.com/recipes?limit=$limit&skip=$skip"
            parseRecipesResponse(getRequest(endpoint))
        }

    suspend fun searchRecipes(query: String): RecipesResponse =
        withContext(Dispatchers.IO) {
            val encodedQuery = URLEncoder.encode(query.trim(), "UTF-8")
            val endpoint = "https://dummyjson.com/recipes/search?q=$encodedQuery"
            parseRecipesResponse(getRequest(endpoint))
        }

    suspend fun fetchAllRecipesForFiltering(): RecipesResponse =
        withContext(Dispatchers.IO) {
            val endpoint = "https://dummyjson.com/recipes?limit=0"
            parseRecipesResponse(jsonText = getRequest(urlString = endpoint))
        }

    suspend fun fetchImageBitmap(imageUrl: String): Bitmap? =
        withContext(Dispatchers.IO) {
            if (imageUrl.isBlank()) return@withContext null
            ImageCache.get(imageUrl)?.let { return@withContext it }

            var connection: HttpURLConnection? = null
            try {
                connection = (URL(imageUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    doInput = true
                    connect()
                }
                if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                    connection.inputStream.use { input ->
                        val bitmap = BitmapFactory.decodeStream(input)
                        if (bitmap != null) {
                            ImageCache.put(imageUrl, bitmap)
                        }
                        bitmap
                    }
                } else {
                    null
                }
            } catch (_: Exception) {
                null
            } finally {
                connection?.disconnect()
            }
        }

    private fun getRequest(urlString: String): String {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                connect()
            }
            val code = connection.responseCode
            if (code !in 200..299) {
                throw Exception("Network request failed (HTTP $code)")
            }
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection?.disconnect()
        }
    }

    private fun parseRecipesResponse(jsonText: String): RecipesResponse {
        val root = JSONObject(jsonText)
        val array = root.optJSONArray("recipes") ?: JSONArray()
        val parsed = mutableListOf<Recipe>()

        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            parsed.add(parseRecipe(item))
        }

        return RecipesResponse(
            recipes = parsed,
            total = root.optInt("total", parsed.size),
            skip = root.optInt("skip", 0),
            limit = root.optInt("limit", parsed.size)
        )
    }

    private fun parseRecipe(obj: JSONObject): Recipe {
        return Recipe(
            id = obj.optInt("id"),
            name = obj.optString("name", "Untitled Recipe"),
            image = obj.optString("image", ""),
            prepTimeMinutes = obj.optInt("prepTimeMinutes", 0),
            cookTimeMinutes = obj.optInt("cookTimeMinutes", 0),
            servings = obj.optInt("servings", 1),
            difficulty = obj.optString("difficulty", "Unknown"),
            cuisine = obj.optString("cuisine", ""),
            caloriesPerServing = obj.optInt("caloriesPerServing", 0),
            rating = obj.optDouble("rating", 0.0),
            reviewCount = obj.optInt("reviewCount", 0),
            mealType = obj.optJSONArray("mealType").toStringList(),
            ingredients = obj.optJSONArray("ingredients").toStringList(),
            instructions = obj.optJSONArray("instructions").toStringList()
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        val result = mutableListOf<String>()
        for (i in 0 until length()) {
            val value = optString(i)
            if (value.isNotBlank()) result.add(value)
        }
        return result
    }
}