package com.example.recipeexplorerapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipeexplorerapp.model.Recipe
import com.example.recipeexplorerapp.network.RecipeApiService
import com.example.recipeexplorerapp.storage.FavoritesStorage
import com.example.recipeexplorerapp.storage.OfflineRecipeStorage
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

data class RecipeUiState(
    val recipes: List<Recipe> = emptyList(),
    val filteredRecipes: List<Recipe> = emptyList(),
    val bookmarkedRecipes: List<Recipe> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,
    val topRatedRecipes: List<Recipe> = emptyList(),
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val selectedDifficulty: String = "All",
    val selectedMealType: String = "All",
    val favoriteIds: Set<Int> = emptySet(),
    val isOfflineData: Boolean = false,
    val total: Int = 0,
    val refreshKey: Int = 0

)

class RecipeViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        const val PAGE_SIZE = 10
    }

    private val apiService = RecipeApiService()
    private val favoritesStorage = FavoritesStorage(application)
    private val offlineStorage = OfflineRecipeStorage(application)

    private var pageGeneration = 0

    // Holds all matching recipes when a Meal Type or Difficulty chip is selected
    private var filteredPool: List<Recipe> = emptyList()
    private var savedRecipesMap: MutableMap<Int, Recipe> =
        favoritesStorage.loadSavedRecipes().toMutableMap()

    private val _uiState = MutableStateFlow(
        run {
            val initialIds = favoritesStorage.getFavoriteIds()
            RecipeUiState(
                favoriteIds = initialIds,
                bookmarkedRecipes = initialIds.mapNotNull { id -> savedRecipesMap[id] }
            )
        }
    )
    val uiState: StateFlow<RecipeUiState> = _uiState.asStateFlow()

    init {
        val initialFavoriteIds = favoritesStorage.getFavoriteIds()
        val initialSavedRecipes = favoritesStorage.loadSavedRecipes()
        savedRecipesMap.clear()
        savedRecipesMap.putAll(initialSavedRecipes)
        savedRecipesMap.keys.retainAll(initialFavoriteIds)

        _uiState.update { state ->
            state.copy(
                favoriteIds = initialFavoriteIds,
                bookmarkedRecipes = initialFavoriteIds.mapNotNull { id -> savedRecipesMap[id] }
            )
        }

        loadInitialRecipes()
    }

    private fun hasActiveChipFilter(state: RecipeUiState = _uiState.value): Boolean {
        return state.selectedDifficulty != "All" || state.selectedMealType != "All"
    }

    fun loadInitialRecipes() {
        val currentGen = ++pageGeneration
        filteredPool = emptyList()
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    isLoadingMore = false,
                    errorMessage = null,
                    isOfflineData = false
                )
            }
            try {
                refreshTopRatedPool(currentGen)

                if (hasActiveChipFilter()) {
                    loadFilteredPageOne(currentGen)
                    return@launch
                }

                val response = apiService.fetchRecipes(limit = PAGE_SIZE, skip = 0)
                if (currentGen != pageGeneration) return@launch

                val firstPage = response.recipes.distinctBy { it.id }.take(PAGE_SIZE)
                offlineStorage.saveRecipes(firstPage)
                _uiState.update { state ->
                    state.copy(
                        recipes = firstPage,
                        filteredRecipes = firstPage,
                        bookmarkedRecipes = syncBookmarksWithLoadedRecipes(
                            firstPage,
                            state.favoriteIds
                        ),
                        isLoading = false,
                        isLoadingMore = false,
                        total = response.total,
                        errorMessage = null,
                        isOfflineData = false
                    )
                }
            } catch (e: Exception) {
                if (currentGen != pageGeneration) return@launch
                val cached = offlineStorage.loadRecipes().take(PAGE_SIZE)
                _uiState.update { state ->
                    if (cached.isNotEmpty()) {
                        val filteredCached = applyClientSideFilters(
                            cached,
                            state.selectedDifficulty,
                            state.selectedMealType
                        ).take(PAGE_SIZE)
                        state.copy(
                            recipes = cached,
                            filteredRecipes = filteredCached,
                            bookmarkedRecipes = syncBookmarksWithLoadedRecipes(
                                filteredCached,
                                state.favoriteIds
                            ),
                            isLoading = false,
                            isLoadingMore = false,
                            isOfflineData = true,
                            errorMessage = formatErrorMessage(e, hasCachedData = true)
                        )
                    } else {
                        state.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            errorMessage = formatErrorMessage(e, hasCachedData = false)
                        )
                    }
                }
            }
        }
    }

    private fun formatErrorMessage(e: Exception, hasCachedData: Boolean): String {
        val isNetworkError = e is java.net.UnknownHostException ||
                e is java.net.ConnectException ||
                e is java.net.NoRouteToHostException

        return when {
            isNetworkError && hasCachedData ->
                "No internet connection. Please check your Wi-Fi or mobile data."

            isNetworkError && !hasCachedData ->
                "No internet connection. Please check your Wi-Fi or mobile data and try again."

            e is java.net.SocketTimeoutException ->
                "Connection timed out. Tap Retry to try again."

            hasCachedData ->
                "Couldn't refresh recipes. Check your internet connection."

            else ->
                "Something went wrong while loading recipes. Tap Retry to try again."
        }
    }

    private suspend fun loadFilteredPageOne(currentGen: Int) {
        val stateSnapshot = _uiState.value
        val response = apiService.fetchAllRecipesForFiltering()
        if (currentGen != pageGeneration) return

        val allUnique = response.recipes.distinctBy { it.id }
        val matching = applyClientSideFilters(
            allUnique,
            stateSnapshot.selectedDifficulty,
            stateSnapshot.selectedMealType
        )
        filteredPool = matching
        val firstTen = matching.take(PAGE_SIZE)

        _uiState.update { state ->
            state.copy(
                recipes = firstTen,
                filteredRecipes = firstTen,
                bookmarkedRecipes = syncBookmarksWithLoadedRecipes(allUnique, state.favoriteIds),
                total = matching.size,
                isLoading = false,
                isRefreshing = false,
                isLoadingMore = false,
                isOfflineData = false,
                errorMessage = null
            )
        }
    }

    private fun refreshTopRatedPool(generation: Int) {
        viewModelScope.launch {
            try {
                val allResponse = apiService.fetchAllRecipesForFiltering()
                if (generation != pageGeneration) return@launch

                val highRated = allResponse.recipes
                    .distinctBy { it.id }
                    .filter { it.rating in 4.8..5.0 }
                    .sortedByDescending { it.rating }

                _uiState.update { it.copy(topRatedRecipes = highRated) }
            } catch (_: Exception) {
                // Keep existing topRatedRecipes if background fetch fails
            }
        }
    }

    fun loadMoreRecipes() {
        val current = _uiState.value
        if (current.searchQuery.isNotBlank()) return
        if (current.isLoading || current.isLoadingMore || current.isRefreshing) return
        if (current.total > 0 && current.filteredRecipes.size >= current.total) return

        val requestGen = pageGeneration

        // If a Meal Type or Difficulty chip is selected, show the next 10 from filteredPool
        if (hasActiveChipFilter(current)) {
            val nextCount =
                (current.filteredRecipes.size + PAGE_SIZE).coerceAtMost(filteredPool.size)
            val nextSlice = filteredPool.take(nextCount)
            _uiState.update { state ->
                state.copy(
                    recipes = nextSlice,
                    filteredRecipes = nextSlice,
                    bookmarkedRecipes = syncBookmarksWithLoadedRecipes(
                        nextSlice,
                        state.favoriteIds
                    ),
                    isLoadingMore = false,
                    total = filteredPool.size
                )
            }
            return
        }

        // Default "See All" + "All Levels": fetch next 10 from API
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true, errorMessage = null) }
            try {
                val nextSkip = current.recipes.size
                val response = apiService.fetchRecipes(limit = PAGE_SIZE, skip = nextSkip)
                if (requestGen != pageGeneration) return@launch

                val nextBatch = response.recipes.distinctBy { it.id }.take(PAGE_SIZE)
                val merged = (current.recipes + nextBatch).distinctBy { it.id }
                offlineStorage.saveRecipes(merged)
                _uiState.update { state ->
                    state.copy(
                        recipes = merged,
                        filteredRecipes = merged,
                        bookmarkedRecipes = syncBookmarksWithLoadedRecipes(
                            merged,
                            state.favoriteIds
                        ),
                        isLoadingMore = false,
                        total = response.total
                    )
                }
            } catch (e: Exception) {
                if (requestGen != pageGeneration) return@launch
                _uiState.update { state ->
                    state.copy(
                        isLoadingMore = false,
                        errorMessage = formatErrorMessage(
                            e = e,
                            hasCachedData = state.filteredRecipes.isNotEmpty()
                        )
                    )
                }
            }
        }
    }

    fun refreshRecipes() {
        val currentGen = ++pageGeneration
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRefreshing = true,
                    isLoadingMore = false,
                    errorMessage = null,
                    recipes = emptyList(),
                    filteredRecipes = emptyList(),
                    refreshKey = it.refreshKey + 1
                )
            }
            val query = _uiState.value.searchQuery.trim()
            try {
                refreshTopRatedPool(currentGen)

                if (query.isNotEmpty()) {
                    val response = apiService.searchRecipes(query)
                    if (currentGen != pageGeneration) return@launch

                    val unique = response.recipes.distinctBy { it.id }
                    val filtered = applyClientSideFilters(
                        items = unique,
                        difficulty = _uiState.value.selectedDifficulty,
                        mealType = _uiState.value.selectedMealType
                    )
                    _uiState.update { state ->
                        state.copy(
                            recipes = unique,
                            filteredRecipes = filtered,
                            bookmarkedRecipes = syncBookmarksWithLoadedRecipes(
                                loadedRecipes = unique,
                                favoriteIds = state.favoriteIds
                            ),
                            isRefreshing = false,
                            isLoadingMore = false,
                            total = filtered.size,
                            isOfflineData = false,
                            errorMessage = null
                        )
                    }
                } else if (hasActiveChipFilter()) {
                    loadFilteredPageOne(currentGen)
                } else {
                    val response = apiService.fetchRecipes(limit = PAGE_SIZE, skip = 0)
                    if (currentGen != pageGeneration) return@launch

                    val refreshedList = response.recipes.distinctBy { it.id }.take(PAGE_SIZE)
                    offlineStorage.saveRecipes(refreshedList)
                    _uiState.update { state ->
                        state.copy(
                            recipes = refreshedList,
                            filteredRecipes = refreshedList,
                            bookmarkedRecipes = syncBookmarksWithLoadedRecipes(
                                loadedRecipes = refreshedList,
                                favoriteIds = state.favoriteIds
                            ),
                            isRefreshing = false,
                            isLoadingMore = false,
                            total = response.total,
                            isOfflineData = false,
                            errorMessage = null
                        )
                    }
                }
            } catch (e: Exception) {
                if (currentGen != pageGeneration) return@launch
                val cachedFallback = offlineStorage.loadRecipes()
                _uiState.update { state ->
                    val filteredFallback = applyClientSideFilters(
                        items = cachedFallback,
                        difficulty = state.selectedDifficulty,
                        mealType = state.selectedMealType
                    )
                    state.copy(
                        recipes = cachedFallback,
                        filteredRecipes = filteredFallback,
                        bookmarkedRecipes = syncBookmarksWithLoadedRecipes(
                            loadedRecipes = filteredFallback,
                            favoriteIds = state.favoriteIds
                        ),
                        isRefreshing = false,
                        isLoadingMore = false,
                        isOfflineData = cachedFallback.isNotEmpty(),
                        errorMessage = formatErrorMessage(
                            e = e,
                            hasCachedData = cachedFallback.isNotEmpty()
                        )
                    )
                }
            }
        }
    }

    fun onDifficultyChanged(difficulty: String) {
        _uiState.update { it.copy(selectedDifficulty = difficulty) }
        if (_uiState.value.searchQuery.isNotBlank()) {
            _uiState.update { state ->
                state.copy(
                    filteredRecipes = applyClientSideFilters(
                        state.recipes,
                        difficulty,
                        state.selectedMealType
                    )
                )
            }
        } else {
            loadInitialRecipes()
        }
    }

    fun onMealTypeChanged(mealType: String) {
        _uiState.update { it.copy(selectedMealType = mealType) }
        if (_uiState.value.searchQuery.isNotBlank()) {
            _uiState.update { state ->
                state.copy(
                    filteredRecipes = applyClientSideFilters(
                        state.recipes,
                        state.selectedDifficulty,
                        mealType
                    )
                )
            }
        } else {
            loadInitialRecipes()
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        if (query.isBlank()) {
            searchJob?.cancel()
            loadInitialRecipes()
        } else {
            searchRecipes()
        }
    }

    private var searchJob: Job? = null

    fun searchRecipes() {
        val query = _uiState.value.searchQuery.trim()
        if (query.isEmpty()) {
            searchJob?.cancel()
            loadInitialRecipes()
            return
        }

        searchJob?.cancel()
        val currentGen = ++pageGeneration

        searchJob = viewModelScope.launch {
            delay(250.milliseconds)
            _uiState.update {
                it.copy(
                    isLoading = true,
                    isLoadingMore = false,
                    errorMessage = null
                )
            }
            try {
                val response = apiService.searchRecipes(query)
                if (currentGen != pageGeneration) return@launch

                val queryMatched = response.recipes
                    .distinctBy { it.id }
                    .filter { recipe ->
                        recipe.name.contains(query, ignoreCase = true) ||
                                recipe.cuisine.contains(query, ignoreCase = true) ||
                                recipe.ingredients.any { it.contains(query, ignoreCase = true) }
                    }

                val filtered = applyClientSideFilters(
                    items = queryMatched,
                    difficulty = _uiState.value.selectedDifficulty,
                    mealType = _uiState.value.selectedMealType,
                    query = query
                )

                _uiState.update { state ->
                    state.copy(
                        recipes = filtered,
                        filteredRecipes = filtered,
                        bookmarkedRecipes = syncBookmarksWithLoadedRecipes(
                            loadedRecipes = filtered,
                            favoriteIds = state.favoriteIds
                        ),
                        isLoading = false,
                        total = filtered.size
                    )
                }
            } catch (e: Exception) {
                if (currentGen != pageGeneration) return@launch
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        errorMessage = formatErrorMessage(
                            e,
                            hasCachedData = state.filteredRecipes.isNotEmpty()
                        )
                    )
                }
            }
        }
    }

    private fun syncBookmarksWithLoadedRecipes(
        loadedRecipes: List<Recipe>,
        favoriteIds: Set<Int>
    ): List<Recipe> {
        // Update savedRecipesMap with any newly loaded recipe details
        loadedRecipes.forEach { recipe ->
            if (recipe.id in favoriteIds) {
                savedRecipesMap[recipe.id] = recipe
            }
        }

        // Remove recipes that are no longer favorite
        savedRecipesMap.keys.retainAll(favoriteIds)

        // Return ALL favorite recipes in favoriteIds order, completely unfiltered
        return favoriteIds.mapNotNull { id -> savedRecipesMap[id] }
    }

    fun toggleFavorite(recipeId: Int) {
        _uiState.update { state ->
            val isCurrentlySaved = state.favoriteIds.contains(recipeId)
            val updatedIds = if (isCurrentlySaved) {
                state.favoriteIds - recipeId
            } else {
                state.favoriteIds + recipeId
            }

            if (isCurrentlySaved) {
                savedRecipesMap.remove(recipeId)
            } else {
                val recipeObj = state.recipes.find { it.id == recipeId }
                    ?: state.filteredRecipes.find { it.id == recipeId }
                    ?: state.topRatedRecipes.find { it.id == recipeId }
                    ?: state.bookmarkedRecipes.find { it.id == recipeId }
                    ?: savedRecipesMap[recipeId]
                if (recipeObj != null) {
                    savedRecipesMap[recipeId] = recipeObj
                }
            }

            favoritesStorage.saveFavoriteIds(updatedIds)
            favoritesStorage.saveSavedRecipes(savedRecipesMap)

            state.copy(
                favoriteIds = updatedIds,
                bookmarkedRecipes = updatedIds.mapNotNull { id -> savedRecipesMap[id] }
            )
        }
    }

    private fun applyClientSideFilters(
        items: List<Recipe>,
        difficulty: String,
        mealType: String,
        query: String = ""
    ): List<Recipe> {
        val trimmedQuery = query.trim()
        return items.filter { recipe ->
            val matchesQuery = trimmedQuery.isEmpty() ||
                    recipe.name.contains(trimmedQuery, ignoreCase = true)

            val matchesDifficulty = difficulty.isBlank() ||
                    difficulty.equals("All", ignoreCase = true) ||
                    difficulty.equals("All Levels", ignoreCase = true) ||
                    recipe.difficulty.equals(difficulty, ignoreCase = true)

            val matchesMeal = mealType.isBlank() ||
                    mealType.equals("All", ignoreCase = true) ||
                    mealType.equals("See All", ignoreCase = true) ||
                    recipe.mealType.any { it.equals(mealType, ignoreCase = true) }

            matchesQuery && matchesDifficulty && matchesMeal
        }
    }
}