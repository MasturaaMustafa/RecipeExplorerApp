package com.example.recipeexplorerapp.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.example.recipeexplorerapp.network.ImageCache
import com.example.recipeexplorerapp.network.RecipeApiService

@Composable
fun RecipeImage(
    imageUrl: String,
    contentDescription: String,
    apiService: RecipeApiService,
    modifier: Modifier = Modifier
) {
    var bitmap by remember(imageUrl) {
        mutableStateOf(ImageCache.get(imageUrl))
    }

    LaunchedEffect(imageUrl) {
        if (bitmap == null && imageUrl.isNotBlank()) {
            bitmap = apiService.fetchImageBitmap(imageUrl)
        }
    }

    val currentBitmap = bitmap
    if (currentBitmap != null) {
        Image(
            bitmap = currentBitmap.asImageBitmap(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Text("Image", style = MaterialTheme.typography.labelSmall)
        }
    }
}