package com.example.recipeexplorerapp.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import android.content.res.Configuration
import androidx.compose.ui.platform.LocalConfiguration
import com.example.recipeexplorerapp.R

val AmberHeaderGold = Color(0xFFE5A110)
val AmberButtonGold = Color(0xFF7A0C0C)
val AmberSoftTint = Color(0xFFFDF3DC)
val OffWhiteCanvas = Color(0xFFFFFFFF)
val PureCardWhite = Color(0xFFFFFFFF)
val SoftPillGray = Color(0xFFF5F2EC)
val CharcoalInk = Color(0xFF1F1A18)
val WarmSlateGray = Color(0xFF6E6259)
val StarYellow = Color(0xFFE5A110)

val GoogleSansFontFamily = FontFamily(
    Font(R.font.google_sans_regular, weight = FontWeight.Normal),
    Font(R.font.google_sans_medium, weight = FontWeight.Medium),
    Font(R.font.google_sans_bold, weight = FontWeight.Bold)
)

private val BaseTypography = Typography()

val GoogleSansTypography = Typography(
    displayLarge = BaseTypography.displayLarge.copy(fontFamily = GoogleSansFontFamily),
    displayMedium = BaseTypography.displayMedium.copy(fontFamily = GoogleSansFontFamily),
    displaySmall = BaseTypography.displaySmall.copy(fontFamily = GoogleSansFontFamily),
    headlineLarge = BaseTypography.headlineLarge.copy(fontFamily = GoogleSansFontFamily),
    headlineMedium = BaseTypography.headlineMedium.copy(fontFamily = GoogleSansFontFamily),
    headlineSmall = BaseTypography.headlineSmall.copy(fontFamily = GoogleSansFontFamily),
    titleLarge = BaseTypography.titleLarge.copy(fontFamily = GoogleSansFontFamily),
    titleMedium = BaseTypography.titleMedium.copy(fontFamily = GoogleSansFontFamily),
    titleSmall = BaseTypography.titleSmall.copy(fontFamily = GoogleSansFontFamily),
    bodyLarge = BaseTypography.bodyLarge.copy(fontFamily = GoogleSansFontFamily),
    bodyMedium = BaseTypography.bodyMedium.copy(fontFamily = GoogleSansFontFamily),
    bodySmall = BaseTypography.bodySmall.copy(fontFamily = GoogleSansFontFamily),
    labelLarge = BaseTypography.labelLarge.copy(fontFamily = GoogleSansFontFamily),
    labelMedium = BaseTypography.labelMedium.copy(fontFamily = GoogleSansFontFamily),
    labelSmall = BaseTypography.labelSmall.copy(fontFamily = GoogleSansFontFamily)
)

private val AmberRecipeColorScheme = lightColorScheme(
    primary = AmberHeaderGold,
    onPrimary = Color.White,
    primaryContainer = AmberSoftTint,
    onPrimaryContainer = CharcoalInk,
    secondary = AmberButtonGold,
    onSecondary = Color.White,
    secondaryContainer = SoftPillGray,
    onSecondaryContainer = AmberButtonGold,
    background = OffWhiteCanvas,
    onBackground = CharcoalInk,
    surface = OffWhiteCanvas,
    onSurface = CharcoalInk,
    surfaceVariant = SoftPillGray,
    onSurfaceVariant = WarmSlateGray
)

@Composable
fun RecipeExplorerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AmberRecipeColorScheme,
        typography = GoogleSansTypography,
        content = content
    )
}

fun responsivePadding(screenWidth: Dp): Dp = when {
    screenWidth >= 840.dp -> 28.dp
    screenWidth >= 600.dp -> 20.dp
    else -> 16.dp
}

fun responsiveGridColumns(screenWidth: Dp): Int = when {
    screenWidth >= 900.dp -> 4
    screenWidth >= 600.dp -> 3
    else -> 2
}


@Composable
fun isLandscapeOrientation(): Boolean {
    return LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
}