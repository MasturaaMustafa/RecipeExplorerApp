package com.example.recipeexplorerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.recipeexplorerapp.ui.RecipeExplorerApp
import com.example.recipeexplorerapp.ui.RecipeExplorerTheme
import com.example.recipeexplorerapp.viewmodel.RecipeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RecipeExplorerTheme {
                val viewModel: RecipeViewModel = viewModel()
                RecipeExplorerApp(viewModel = viewModel)
            }
        }
    }
}