package com.example.recipeexplorerapp.model

data class Recipe(
    val id: Int,
    val name: String,
    val image: String,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val servings: Int,
    val difficulty: String,
    val cuisine: String,
    val caloriesPerServing: Int,
    val rating: Double,
    val reviewCount: Int,
    val mealType: List<String>,
    val ingredients: List<String>,
    val instructions: List<String>
)

data class RecipesResponse(
    val recipes: List<Recipe>,
    val total: Int,
    val skip: Int,
    val limit: Int
)
