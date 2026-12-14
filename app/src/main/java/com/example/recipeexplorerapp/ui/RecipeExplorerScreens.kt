package com.example.recipeexplorerapp.ui

import java.util.Locale
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.recipeexplorerapp.model.Recipe
import com.example.recipeexplorerapp.network.RecipeApiService
import com.example.recipeexplorerapp.viewmodel.RecipeUiState
import com.example.recipeexplorerapp.viewmodel.RecipeViewModel
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.rounded.Restaurant
import kotlinx.coroutines.launch


private data class MealCategoryChip(
    val label: String,
    val apiValue: String,
    val emoji: String? = null
)

private data class UserFeedbackItem(
    val stars: Int,
    val comment: String
)

private val SoftCreamCard = Color(0xFFFAF7F2)
private val SoftCardBorder = Color(0xFFE8DFD1)

@Composable
fun RecipeExplorerApp(viewModel: RecipeViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    var showLanding by rememberSaveable { mutableStateOf(true) }

    if (showLanding) {
        LandingScreen(
            onEnterHome = { showLanding = false }
        )
        return
    }

    val apiService = remember { RecipeApiService() }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedRecipeId by rememberSaveable { mutableStateOf<Int?>(null) }
    val userFeedbackMap = remember { mutableStateMapOf<Int, List<UserFeedbackItem>>() }

    val selectedRecipe = remember(
        selectedRecipeId,
        uiState.filteredRecipes,
        uiState.topRatedRecipes,
        uiState.recipes,
        uiState.bookmarkedRecipes
    ) {
        selectedRecipeId?.let { id ->
            uiState.filteredRecipes.find { it.id == id }
                ?: uiState.topRatedRecipes.find { it.id == id }
                ?: uiState.recipes.find { it.id == id }
                ?: uiState.bookmarkedRecipes.find { it.id == id }
        }
    }

    val homeListState = rememberLazyListState()
    val bookmarksListState = rememberLazyListState()
    var visibleBookmarksCount by rememberSaveable { mutableIntStateOf(10) }
    val coroutineScope = rememberCoroutineScope()
    var homeScrollToTopTrigger by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        containerColor = OffWhiteCanvas,
        bottomBar = {
            if (selectedRecipe == null) {
                FloatingBottomNavBar(
                    selectedTab = selectedTab,
                    onSelectTab = { tab ->
                        selectedTab = tab
                        if (tab == 0 && selectedRecipeId == null) {
                            homeScrollToTopTrigger++
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        if (selectedRecipe != null) {
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                FoodDetailsScreen(
                    recipe = selectedRecipe,
                    isFavorite = uiState.favoriteIds.contains(selectedRecipe.id),
                    apiService = apiService,
                    feedbackList = userFeedbackMap[selectedRecipe.id].orEmpty(),
                    onSubmitFeedback = { stars, comment ->
                        val existing = userFeedbackMap[selectedRecipe.id].orEmpty()
                        userFeedbackMap[selectedRecipe.id] =
                            listOf(UserFeedbackItem(stars, comment)) + existing
                    },
                    onToggleFavorite = { viewModel.toggleFavorite(selectedRecipe.id) },
                    onBack = { selectedRecipeId = null }
                )
            }
        } else {
            when (selectedTab) {
                0 -> HomeRecipesScreen(
                    uiState = uiState,
                    apiService = apiService,
                    onSearchQueryChanged = viewModel::onSearchQueryChanged,
                    onSearchSubmit = viewModel::searchRecipes,
                    onDifficultyChanged = viewModel::onDifficultyChanged,
                    onMealTypeChanged = viewModel::onMealTypeChanged,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onLoadMore = viewModel::loadMoreRecipes,
                    onRefresh = viewModel::refreshRecipes,
                    onRetry = viewModel::loadInitialRecipes,
                    onRecipeClick = { selectedRecipeId = it.id },
                    listState = homeListState,
                    scrollToTopTrigger = homeScrollToTopTrigger,
                    modifier = Modifier.padding(paddingValues = innerPadding)
                )

                1 -> BookmarksTabScreen(
                    bookmarkedRecipes = uiState.bookmarkedRecipes,
                    favoriteIds = uiState.favoriteIds,
                    apiService = apiService,
                    visibleCount = visibleBookmarksCount,
                    onLoadMore = { visibleBookmarksCount += 10 },
                    onToggleFavorite = viewModel::toggleFavorite,
                    onClearBookmarks = {
                        visibleBookmarksCount = 10
                        coroutineScope.launch {
                            bookmarksListState.scrollToItem(0)
                        }
                    },
                    onRecipeClick = { selectedRecipeId = it.id },
                    listState = bookmarksListState,
                    modifier = Modifier.padding(paddingValues = innerPadding)
                )
            }
        }
        if (selectedRecipe != null) {
            FoodDetailsScreen(
                recipe = selectedRecipe,
                isFavorite = uiState.favoriteIds.contains(selectedRecipe.id),
                apiService = apiService,
                feedbackList = userFeedbackMap[selectedRecipe.id].orEmpty(),
                onSubmitFeedback = { stars, comment ->
                    val existing = userFeedbackMap[selectedRecipe.id].orEmpty()
                    userFeedbackMap[selectedRecipe.id] =
                        listOf(UserFeedbackItem(stars, comment)) + existing
                },
                onToggleFavorite = { viewModel.toggleFavorite(recipeId = selectedRecipe.id) },
                onBack = { selectedRecipeId = null }
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeRecipesScreen(
    modifier: Modifier = Modifier,
    uiState: RecipeUiState,
    apiService: RecipeApiService,
    onSearchQueryChanged: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onDifficultyChanged: (String) -> Unit,
    onMealTypeChanged: (String) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onLoadMore: () -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onRecipeClick: (Recipe) -> Unit,
    listState: LazyListState,
    scrollToTopTrigger: Int = 0,
) {
    val mealChips = remember {
        listOf(
            MealCategoryChip("See All", "All", "📖"),
            MealCategoryChip("Breakfast", "Breakfast", "☕️"),
            MealCategoryChip("Lunch", "Lunch", "🥘"),
            MealCategoryChip("Dinner", "Dinner", "🍝"),
            MealCategoryChip("Appetizer", "Appetizer", "🥟"),
            MealCategoryChip("Side Dish", "Side Dish", "🥗"),
            MealCategoryChip("Snacks", "Snack", "🍪"),
            MealCategoryChip("Dessert", "Dessert", "🍰"),
            MealCategoryChip("Beverages", "Beverage", "🍹")
        )
    }

    val difficulties = listOf("All", "Easy", "Medium", "Hard")
    var showFilterSheet by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val hasActiveFilters = uiState.selectedMealType != "All" ||
            uiState.selectedDifficulty != "All" ||
            uiState.searchQuery.isNotBlank()

    //Display ONLY top-rated recipes (4.8-5.0) at TOP RATED PICK card
    val featuredRecipe = remember(
        uiState.topRatedRecipes,
        uiState.searchQuery,
        uiState.refreshKey
    ) {
        if (uiState.searchQuery.isBlank() && uiState.topRatedRecipes.isNotEmpty()) {
            val index = uiState.refreshKey % uiState.topRatedRecipes.size
            uiState.topRatedRecipes[index]
        } else {
            null
        }
    }

    LaunchedEffect(uiState.isRefreshing) {
        if (uiState.isRefreshing) {
            listState.scrollToItem(0)
        }
    }

    var lastScrollToTopTrigger by rememberSaveable { mutableIntStateOf(scrollToTopTrigger) }
    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger > lastScrollToTopTrigger) {
            lastScrollToTopTrigger = scrollToTopTrigger
            withFrameNanos { }
            listState.scrollToItem(index = 0)
        } else {
            lastScrollToTopTrigger = scrollToTopTrigger
        }
    }

    val dismissKeyboardOnScroll = remember(focusManager, keyboardController) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                }
                return Offset.Zero
            }
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = PureCardWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Filter Loaded Recipes",
                    style = typography.titleMedium,
                    fontWeight = Bold,
                    color = CharcoalInk
                )
                Text(
                    text = "Difficulty Level",
                    style = typography.labelLarge,
                    color = WarmSlateGray
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    difficulties.forEach { diff ->
                        FilterChip(
                            selected = uiState.selectedDifficulty == diff,
                            onClick = { onDifficultyChanged(diff) },
                            label = { Text(if (diff == "All") "All Levels" else diff) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberButtonGold,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                Text(
                    text = "Meal Type",
                    style = typography.labelLarge,
                    color = WarmSlateGray
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(mealChips) { chip ->
                        FilterChip(
                            selected = uiState.selectedMealType == chip.apiValue,
                            onClick = { onMealTypeChanged(chip.apiValue) },
                            label = { Text(chip.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberButtonGold,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
                Button(
                    onClick = { showFilterSheet = false },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberButtonGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Apply Filters", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(OffWhiteCanvas)
            .nestedScroll(dismissKeyboardOnScroll)
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                })
            }
    ) {
        val isLandscape = isLandscapeOrientation()
        val hPadding = responsivePadding(maxWidth)
        val columns = responsiveGridColumns(maxWidth)
        val cardRows = remember(uiState.filteredRecipes, columns) {
            uiState.filteredRecipes.chunked(columns)
        }

        val gridStartIndex = if (uiState.errorMessage != null) 5 else 4
        val rowsNeededForMoreThanTen = ((10 + columns - 1) / columns).coerceAtLeast(1)
        val showScrollToTop by remember(listState, gridStartIndex, rowsNeededForMoreThanTen, uiState.filteredRecipes.size) {
            derivedStateOf {
                val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                val visibleGridRows = (lastVisibleIndex - gridStartIndex + 1).coerceAtLeast(0)
                val visibleRecipeCount = visibleGridRows * columns
                uiState.filteredRecipes.size > 10 && visibleRecipeCount > 10
            }
        }

        HomeRefreshWrapper(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // 1. Top Header & Search bar
                item(key = "top_header") {
                    Surface(
                        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    brush = Brush.verticalGradient(
                                        0.0f to AmberHeaderGold,
                                        0.55f to lerp(AmberHeaderGold, AmberButtonGold, 0.45f),
                                        1.0f to AmberButtonGold
                                    )
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            0.0f to Color.White.copy(alpha = 0.08f),
                                            0.5f to Color.Transparent,
                                            1.0f to Color.Black.copy(alpha = 0.08f)
                                        )
                                    )
                            )

                            Box(
                                modifier = Modifier
                                    .size(150.dp)
                                    .align(Alignment.TopEnd)
                                    .offset(x = 38.dp, y = (-32).dp)
                                    .background(Color.White.copy(alpha = 0.10f), CircleShape)
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = hPadding,
                                        vertical = if (isLandscape) 12.dp else 18.dp
                                    )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = Color(0xFF4A1912),
                                        shape = CircleShape,
                                        shadowElevation = 3.dp,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .border(
                                                width = 1.dp,
                                                color = Color(0xFFFFECB3).copy(alpha = 0.45f),
                                                shape = CircleShape
                                            )
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Restaurant,
                                                contentDescription = "Food Icon",
                                                tint = Color(0xFFFFF8E7),
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Welcome! 👋",
                                            style = typography.titleSmall,
                                            fontWeight = Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = if (uiState.isOfflineData) "Offline Mode" else "Masturah",
                                            style = typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.88f)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(if (isLandscape) 8.dp else 14.dp))

                                Text(
                                    text = "Craving something good?\nLet’s pick today’s recipe.",
                                    style = typography.titleLarge,
                                    fontWeight = Bold,
                                    color = Color.White
                                )

                                Spacer(modifier = Modifier.height(if (isLandscape) 10.dp else 14.dp))

                                Surface(
                                    shape = RoundedCornerShape(50.dp),
                                    color = PureCardWhite,
                                    shadowElevation = 4.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = uiState.searchQuery,
                                        onValueChange = onSearchQueryChanged,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(50.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = PureCardWhite,
                                            unfocusedContainerColor = PureCardWhite,
                                            focusedBorderColor = Color.Transparent,
                                            unfocusedBorderColor = Color.Transparent
                                        ),
                                        placeholder = {
                                            Text(
                                                text = "Search recipe (e.g. margherita)",
                                                style = typography.bodyMedium,
                                                color = WarmSlateGray
                                            )
                                        },
                                        leadingIcon = {
                                            IconButton(onClick = onSearchSubmit) {
                                                Icon(
                                                    imageVector = Icons.Filled.Search,
                                                    contentDescription = "Search",
                                                    tint = AmberHeaderGold
                                                )
                                            }
                                        },
                                        trailingIcon = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                if (uiState.searchQuery.isNotEmpty()) {
                                                    IconButton(onClick = { onSearchQueryChanged("") }) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Clear,
                                                            contentDescription = "Clear",
                                                            tint = WarmSlateGray
                                                        )
                                                    }
                                                }
                                                IconButton(onClick = { showFilterSheet = true }) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Tune,
                                                        contentDescription = "Filter",
                                                        tint = CharcoalInk
                                                    )
                                                }
                                            }
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                        keyboardActions = KeyboardActions(
                                            onSearch = {
                                                focusManager.clearFocus()
                                                keyboardController?.hide()
                                                onSearchSubmit()
                                            }
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Meal category chips
                item(key = "meal_chips") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = hPadding),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(mealChips) { chip ->
                            val selected = uiState.selectedMealType == chip.apiValue
                            Surface(
                                color = if (selected) AmberButtonGold else PureCardWhite,
                                shape = RoundedCornerShape(50.dp),
                                shadowElevation = if (selected) 2.dp else 0.dp,
                                modifier = Modifier
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) AmberButtonGold else WarmSlateGray.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(50.dp)
                                    )
                                    .clickable { onMealTypeChanged(chip.apiValue) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    if (chip.emoji != null) {
                                        Text(
                                            text = chip.emoji,
                                            fontSize = 14.sp
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = chip.label,
                                        style = typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) Color.White else CharcoalInk
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Difficulty chips with level indicators
                item(key = "difficulty_chips") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = hPadding),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(difficulties) { diff ->
                            val selected = uiState.selectedDifficulty == diff
                            val dotColor = when (diff) {
                                "Easy" -> Color(0xFF2E7D32)
                                "Medium" -> Color(0xFFEF6C00)
                                "Hard" -> Color(0xFFC62828)
                                else -> AmberHeaderGold
                            }
                            Surface(
                                color = if (selected) AmberButtonGold else Color(0xFFFFF8E1), // Soft yellow when unselected
                                shape = RoundedCornerShape(size = 50.dp),
                                modifier = Modifier
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) AmberButtonGold else Color(0xFFFFECB3),
                                        shape = RoundedCornerShape(size = 50.dp)
                                    )
                                    .clickable { onDifficultyChanged(diff) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .background(
                                                color = if (selected) Color.White else dotColor,
                                                shape = CircleShape
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (diff == "All") "All Levels" else diff,
                                        style = typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) Color.White else CharcoalInk
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Error banner message
                if (uiState.errorMessage != null) {
                    item(key = "error_banner") {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = PureCardWhite),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = hPadding)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ErrorOutline,
                                    contentDescription = null,
                                    tint = AmberHeaderGold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = uiState.errorMessage,
                                    style = typography.bodySmall,
                                    color = CharcoalInk,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = onRetry,
                                    colors = ButtonDefaults.buttonColors(containerColor = AmberButtonGold)
                                ) {
                                    Text("Retry")
                                }
                            }
                        }
                    }
                }

                // 5. Recipe list section
                when {
                    (uiState.isLoading || uiState.isRefreshing) && uiState.recipes.isEmpty() -> {
                        item(key = "recipe_list_loading") {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 280.dp)
                                    .padding(vertical = 48.dp)
                            ) {
                                CircularProgressIndicator(color = AmberHeaderGold)
                            }
                        }
                    }

                    uiState.filteredRecipes.isEmpty() -> {
                        item(key = "empty_state") {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = hPadding, vertical = 48.dp)
                            ) {
                                Text(
                                    text = "No recipes found for these filters.",
                                    style = typography.bodyMedium,
                                    color = WarmSlateGray
                                )
                                if (hasActiveFilters) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    OutlinedButton(
                                        onClick = {
                                            onSearchQueryChanged("")
                                            onMealTypeChanged("All")
                                            onDifficultyChanged("All")
                                        },
                                        shape = RoundedCornerShape(50.dp),
                                        border = BorderStroke(1.dp, AmberButtonGold)
                                    ) {
                                        Text("Reset Filters", color = AmberButtonGold, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        if (featuredRecipe != null && !hasActiveFilters) {
                            item(key = "featured_spotlight_${uiState.refreshKey}") {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = PureCardWhite,
                                    shadowElevation = 3.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = hPadding)
                                        .border(
                                            width = 1.dp,
                                            color = AmberButtonGold.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                        .clickable { onRecipeClick(featuredRecipe) }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(10.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = AmberSoftTint,
                                            modifier = Modifier.size(78.dp)
                                        ) {
                                            RecipeImage(
                                                imageUrl = featuredRecipe.image,
                                                contentDescription = featuredRecipe.name,
                                                apiService = apiService,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = "TOP RATED PICK",
                                                    style = typography.labelSmall,
                                                    fontWeight = Bold,
                                                    color = AmberHeaderGold
                                                )

                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = AmberSoftTint
                                                ) {
                                                    Text(
                                                        text = "★ ${featuredRecipe.rating}",
                                                        style = typography.labelSmall,
                                                        fontWeight = Bold,
                                                        color = CharcoalInk,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(3.dp))

                                            Text(
                                                text = featuredRecipe.name,
                                                style = typography.titleSmall,
                                                fontWeight = Bold,
                                                color = CharcoalInk,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Spacer(modifier = Modifier.height(2.dp))

                                            Text(
                                                text = "${featuredRecipe.prepTimeMinutes + featuredRecipe.cookTimeMinutes} mins • ${featuredRecipe.caloriesPerServing} cal",
                                                style = typography.bodySmall,
                                                color = WarmSlateGray,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = WarmSlateGray,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "section_heading") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = hPadding),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (uiState.searchQuery.isNotBlank()) {
                                        "Search Results (${uiState.filteredRecipes.size})"
                                    } else {
                                        "Discover Recipes"
                                    },
                                    style = typography.titleMedium,
                                    fontWeight = Bold,
                                    color = CharcoalInk
                                )
                                if (hasActiveFilters) {
                                    val totalCount = if (uiState.total > 0) uiState.total else uiState.filteredRecipes.size
                                    Text(
                                        text = "$totalCount found",
                                        style = typography.labelMedium,
                                        color = WarmSlateGray
                                    )
                                }
                            }
                        }

                        items(
                            items = cardRows,
                            key = { row -> row.joinToString(separator = "-") { it.id.toString() } }
                        ) { rowItems ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = hPadding),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEachIndexed { _, recipe ->
                                    val cardHeight = if (isLandscape) 180.dp else 225.dp

                                    PhotoOverlayRecipeCard(
                                        recipe = recipe,
                                        isFavorite = uiState.favoriteIds.contains(recipe.id),
                                        apiService = apiService,
                                        cardHeight = cardHeight,
                                        onToggleFavorite = { onToggleFavorite(recipe.id) },
                                        onClick = { onRecipeClick(recipe) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(times = columns - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        if (uiState.searchQuery.isBlank() &&
                            (uiState.total == 0 || uiState.recipes.size < uiState.total)
                        ) {
                            item(key = "load_more") {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = hPadding, vertical = 8.dp)
                                ) {
                                    if (uiState.isLoadingMore) {
                                        CircularProgressIndicator(color = AmberHeaderGold)
                                    } else {
                                        OutlinedButton(
                                            onClick = onLoadMore,
                                            shape = RoundedCornerShape(50.dp),
                                            border = BorderStroke(1.dp, AmberButtonGold),
                                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
                                        ) {
                                            Text(
                                                text = "Load More",
                                                color = AmberButtonGold,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Scroll to top button (shown when recipeList > 10)
        AnimatedVisibility(
            visible = showScrollToTop,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = hPadding, bottom = 92.dp)
        ) {
            Surface(
                color = AmberButtonGold,
                shape = CircleShape,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .size(46.dp)
                    .clickable {
                        coroutineScope.launch {
                            listState.animateScrollToItem(0)
                        }
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowUp,
                        contentDescription = "Scroll to top",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PhotoOverlayRecipeCard(
    recipe: Recipe,
    isFavorite: Boolean,
    apiService: RecipeApiService,
    cardHeight: Dp,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalMinutes = recipe.prepTimeMinutes + recipe.cookTimeMinutes

    Box(
        modifier = modifier
            .height(cardHeight)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        RecipeImage(
            imageUrl = recipe.image,
            contentDescription = recipe.name,
            apiService = apiService,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.08f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.78f)
                        )
                    )
                )
        )

        Surface(
            color = Color.Black.copy(alpha = 0.45f),
            shape = RoundedCornerShape(50.dp),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = StarYellow,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = String.format(Locale.US, "%.1f", recipe.rating),
                    style = typography.labelSmall,
                    fontWeight = Bold,
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Surface(
            color = Color.Black.copy(alpha = 0.35f),
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .size(32.dp)
                .clickable(onClick = onToggleFavorite)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isFavorite) {
                        Icons.Filled.Favorite
                    } else {
                        Icons.Outlined.FavoriteBorder
                    },
                    contentDescription = "Favorite",
                    tint = if (isFavorite) Color(0xFFFF3B30) else Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = recipe.name,
                style = typography.titleSmall,
                fontWeight = Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "$totalMinutes mins",
                        style = typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${recipe.caloriesPerServing} cal",
                        style = typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun FoodDetailsScreen(
    recipe: Recipe,
    isFavorite: Boolean,
    apiService: RecipeApiService,
    feedbackList: List<UserFeedbackItem>,
    onSubmitFeedback: (Int, String) -> Unit,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit
) {
    var ingredientsExpanded by remember { mutableStateOf(true) }
    var directionsExpanded by remember { mutableStateOf(true) }
    var userStars by remember { mutableIntStateOf(5) }
    var userComment by remember { mutableStateOf("") }
    val totalMinutes = recipe.prepTimeMinutes + recipe.cookTimeMinutes

    val isLandscape = isLandscapeOrientation()
    val topBarVerticalPadding = if (isLandscape) 8.dp else 12.dp
    val recipeImageHeight = if (isLandscape) 175.dp else 230.dp

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        containerColor = OffWhiteCanvas,
        modifier = Modifier.pointerInput(Unit) {
            detectTapGestures(onTap = {
                focusManager.clearFocus()
                keyboardController?.hide()
            })
        },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = topBarVerticalPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = PureCardWhite,
                    shape = CircleShape,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .size(38.dp)
                        .clickable(onClick = onBack)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Back",
                            tint = CharcoalInk
                        )
                    }
                }

                Text(
                    text = "Food Details",
                    style = typography.titleMedium,
                    fontWeight = Bold,
                    color = CharcoalInk
                )

                Surface(
                    color = PureCardWhite,
                    shape = CircleShape,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .size(38.dp)
                        .clickable(onClick = onToggleFavorite)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isFavorite) {
                                Icons.Filled.Favorite
                            } else {
                                Icons.Outlined.FavoriteBorder
                            },
                            contentDescription = "Bookmark",
                            tint = Color(0xFFD32F2F),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .padding(innerPadding)
                .imePadding() // Shrinks viewport cleanly when keyboard opens
                .fillMaxSize()
        ) {
            val hPadding = responsivePadding(maxWidth)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = hPadding, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(if (isLandscape) 10.dp else 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = recipe.name,
                        style = typography.titleLarge,
                        fontWeight = Bold,
                        color = CharcoalInk,
                        modifier = Modifier.weight(1f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = StarYellow,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${String.format(Locale.US, "%.1f", recipe.rating)} (${recipe.reviewCount + feedbackList.size})",
                            style = typography.titleSmall,
                            fontWeight = Bold,
                            color = CharcoalInk
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    DetailMetaBadge(Icons.Filled.Schedule, "$totalMinutes mins")
                    DetailMetaBadge(Icons.Filled.Restaurant, recipe.difficulty)
                    DetailMetaBadge(Icons.Filled.LocalFireDepartment, "${recipe.caloriesPerServing} cal")
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(recipeImageHeight)
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    RecipeImage(
                        imageUrl = recipe.image,
                        contentDescription = recipe.name,
                        apiService = apiService,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        color = Color.Black.copy(alpha = 0.35f),
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .size(36.dp)
                            .clickable(onClick = onToggleFavorite)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isFavorite) {
                                    Icons.Filled.Favorite
                                } else {
                                    Icons.Outlined.FavoriteBorder
                                },
                                contentDescription = "Bookmark",
                                tint = if (isFavorite) Color(0xFFFF3B30) else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (recipe.cuisine.isNotBlank()) {
                        Surface(
                            color = AmberSoftTint,
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Text(
                                text = recipe.cuisine,
                                style = typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = AmberHeaderGold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                    recipe.mealType.forEach { meal ->
                        Surface(
                            color = SoftPillGray,
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Text(
                                text = meal,
                                style = typography.labelMedium,
                                color = CharcoalInk,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // 1. Servings / Cook / Preparation card
                Surface(
                    color = SoftCreamCard,
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, SoftCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SummaryStatColumn("Servings", "${recipe.servings}")
                        SummaryStatColumn("Cook", "${recipe.cookTimeMinutes} mins")
                        SummaryStatColumn("Preparation", "${recipe.prepTimeMinutes} mins")
                    }
                }

                // 2. Ingredients card
                Surface(
                    color = SoftCreamCard,
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, SoftCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { ingredientsExpanded = !ingredientsExpanded },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Ingredients (${recipe.ingredients.size})",
                                style = typography.titleMedium,
                                fontWeight = Bold,
                                color = CharcoalInk
                            )
                            Icon(
                                imageVector = if (ingredientsExpanded) {
                                    Icons.Filled.KeyboardArrowUp
                                } else {
                                    Icons.Filled.KeyboardArrowDown
                                },
                                contentDescription = null,
                                tint = WarmSlateGray
                            )
                        }
                        AnimatedVisibility(visible = ingredientsExpanded) {
                            Column(
                                modifier = Modifier.padding(top = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                recipe.ingredients.forEach { item ->
                                    Text(
                                        text = "• $item",
                                        style = typography.bodyMedium,
                                        color = CharcoalInk
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Cooking Steps card
                Surface(
                    color = SoftCreamCard,
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, SoftCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { directionsExpanded = !directionsExpanded },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Cooking Steps",
                                style = typography.titleMedium,
                                fontWeight = Bold,
                                color = CharcoalInk
                            )
                            Icon(
                                imageVector = if (directionsExpanded) {
                                    Icons.Filled.KeyboardArrowUp
                                } else {
                                    Icons.Filled.KeyboardArrowDown
                                },
                                contentDescription = null,
                                tint = WarmSlateGray
                            )
                        }
                        AnimatedVisibility(visible = directionsExpanded) {
                            Column(
                                modifier = Modifier.padding(top = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                recipe.instructions.forEachIndexed { idx, step ->
                                    Text(
                                        text = "${idx + 1}. $step",
                                        style = typography.bodyMedium,
                                        color = CharcoalInk
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Feedback card
                Surface(
                    color = SoftCreamCard,
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, SoftCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .bringIntoViewRequester(bringIntoViewRequester)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "How was this recipe?",
                            style = typography.titleMedium,
                            fontWeight = Bold,
                            color = CharcoalInk
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            (1..5).forEach { starIndex ->
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "$starIndex stars",
                                    tint = if (starIndex <= userStars) StarYellow else SoftPillGray,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clickable { userStars = starIndex }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = userComment,
                            onValueChange = { userComment = it },
                            placeholder = { Text("Write your cooking feedback...") },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = PureCardWhite,
                                unfocusedContainerColor = PureCardWhite,
                                focusedBorderColor = AmberHeaderGold,
                                unfocusedBorderColor = SoftCardBorder
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusEvent { focusState ->
                                    if (focusState.isFocused) {
                                        coroutineScope.launch {
                                            bringIntoViewRequester.bringIntoView()
                                        }
                                    }
                                }
                        )
                        Button(
                            onClick = {
                                val text = userComment.trim()
                                if (text.isNotEmpty()) {
                                    onSubmitFeedback(userStars, text)
                                    userComment = ""
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                }
                            },
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AmberButtonGold)
                        ) {
                            Text("Post Feedback", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }

                        if (feedbackList.isNotEmpty()) {
                            HorizontalDivider(color = SoftCardBorder)
                            feedbackList.forEach { entry ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "★ ${entry.stars}.0",
                                        style = typography.labelMedium,
                                        fontWeight = Bold,
                                        color = AmberHeaderGold
                                    )
                                    Text(
                                        text = entry.comment,
                                        style = typography.bodySmall,
                                        color = CharcoalInk
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun DetailMetaBadge(icon: ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = WarmSlateGray,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = typography.bodySmall,
            color = WarmSlateGray
        )
    }
}

@Composable
private fun SummaryStatColumn(title: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = title,
            style = typography.labelMedium,
            fontWeight = Bold,
            color = CharcoalInk
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = typography.bodySmall,
            color = WarmSlateGray
        )
    }
}

@Composable
fun CookingPullToRefreshIndicator(
    state: PullToRefreshState,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier
) {
    val visible = isRefreshing || state.distanceFraction > 0.02f
    val pullScale = 0.65f + (state.distanceFraction.coerceIn(0f, 1.2f) * 0.35f)
    val pullProgress = state.distanceFraction.coerceIn(0f, 1f)

    AnimatedVisibility(
        visible = visible,
        enter = scaleIn() + fadeIn(),
        exit = scaleOut() + fadeOut(),
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .padding(top = 12.dp)
                .size(56.dp)
                .shadow(elevation = 6.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(Color.White)
                .graphicsLayer {
                    scaleX = pullScale
                    scaleY = pullScale
                }
        ) {
            if (isRefreshing) {
                CircularProgressIndicator(
                    color = AmberButtonGold,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(28.dp)
                )
            } else {
                CircularProgressIndicator(
                    progress = { pullProgress },
                    color = AmberButtonGold,
                    trackColor = AmberButtonGold.copy(alpha = 0.2f),
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun HomeRefreshWrapper(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val pullState = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        state = pullState,
        modifier = modifier,
        indicator = {
            CookingPullToRefreshIndicator(
                state = pullState,
                isRefreshing = isRefreshing,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    ) {
        content()
    }
}

@Composable
private fun BookmarksTabScreen(
    modifier: Modifier = Modifier,
    bookmarkedRecipes: List<Recipe>,
    favoriteIds: Set<Int>,
    apiService: RecipeApiService,
    visibleCount: Int,
    onLoadMore: () -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onClearBookmarks: () -> Unit = {},
    onRecipeClick: (Recipe) -> Unit,
    listState: LazyListState,
) {
    val isLandscape = isLandscapeOrientation()
    var showClearDialog by rememberSaveable { mutableStateOf(false) }

    val visibleBookmarks = remember(bookmarkedRecipes, visibleCount) {
        bookmarkedRecipes.take(visibleCount)
    }
    val hasMoreBookmarks = visibleBookmarks.size < bookmarkedRecipes.size

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = {
                Text(
                    text = "Remove all bookmarks?",
                    style = typography.titleMedium,
                    fontWeight = Bold
                )
            },
            text = {
                Text(
                    text = "This will remove all ${bookmarkedRecipes.size} saved recipes from your bookmarks.",
                    style = typography.bodyMedium
                )
            },
            confirmButton = {
                OutlinedButton(
                    onClick = {
                        showClearDialog = false
                        bookmarkedRecipes.forEach { recipe ->
                            if (favoriteIds.contains(recipe.id)) {
                                onToggleFavorite(recipe.id)
                            }
                        }
                        onClearBookmarks()
                    },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.08f),
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Clear All",
                        style = typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showClearDialog = false },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, WarmSlateGray.copy(alpha = 0.4f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = CharcoalInk
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Cancel",
                        style = typography.labelLarge,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(OffWhiteCanvas)
    ) {
        val hPadding = responsivePadding(maxWidth)
        val columns = responsiveGridColumns(maxWidth)
        val rows = remember(visibleBookmarks, columns) {
            visibleBookmarks.chunked(columns)
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // Clean, compact gradient header banner
            Surface(
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    AmberHeaderGold,
                                    AmberButtonGold
                                )
                            )
                        )
                        .padding(horizontal = hPadding, vertical = 12.dp)
                ) {
                    Text(
                        text = "Bookmarks",
                        style = typography.titleLarge,
                        fontWeight = Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 48.dp)
                    )

                    if (bookmarkedRecipes.isNotEmpty()) {
                        Surface(
                            color = Color.White.copy(alpha = 0.18f),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(36.dp)
                                .align(Alignment.CenterEnd)
                        ) {
                            IconButton(
                                onClick = { showClearDialog = true },
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteSweep,
                                    contentDescription = "Clear all bookmarks",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (bookmarkedRecipes.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = AmberButtonGold.copy(alpha = 0.12f),
                        modifier = Modifier.size(84.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Surface(
                                shape = CircleShape,
                                color = PureCardWhite,
                                shadowElevation = 2.dp,
                                modifier = Modifier.size(60.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.BookmarkBorder,
                                        contentDescription = null,
                                        tint = AmberHeaderGold,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "No saved recipes yet",
                        style = typography.titleMedium,
                        fontWeight = Bold,
                        color = CharcoalInk
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Tap the heart icon on any recipe card to save your favourite meals here.",
                        style = typography.bodyMedium,
                        color = WarmSlateGray,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                }
            } else {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AmberSoftTint,
                    modifier = Modifier
                        .padding(horizontal = hPadding, vertical = 10.dp)
                        .border(
                            width = 1.dp,
                            color = AmberButtonGold.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(50)
                        )
                ) {
                    Text(
                        text = "${bookmarkedRecipes.size} saved ${if (bookmarkedRecipes.size == 1) "recipe" else "recipes"}",
                        style = typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = CharcoalInk,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(
                        start = hPadding,
                        end = hPadding,
                        top = 4.dp,
                        bottom = 104.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = rows,
                        key = { row -> row.joinToString("-") { it.id.toString() } }
                    ) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEachIndexed { _, recipe ->
                                val cardHeight = if (isLandscape) 180.dp else 225.dp

                                PhotoOverlayRecipeCard(
                                    recipe = recipe,
                                    isFavorite = favoriteIds.contains(recipe.id),
                                    apiService = apiService,
                                    cardHeight = cardHeight,
                                    onToggleFavorite = { onToggleFavorite(recipe.id) },
                                    onClick = { onRecipeClick(recipe) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowItems.size < columns) {
                                repeat(columns - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    if (hasMoreBookmarks) {
                        item(key = "load_more_bookmarks") {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onLoadMore,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, AmberButtonGold),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = AmberButtonGold
                                    )
                                ) {
                                    Text(
                                        text = "Load More",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}