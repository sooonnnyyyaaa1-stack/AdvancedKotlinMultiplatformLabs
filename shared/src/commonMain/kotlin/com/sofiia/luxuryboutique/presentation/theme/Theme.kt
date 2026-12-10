package com.sofiia.luxuryboutique.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Onyx,
    onPrimary = Ivory,
    primaryContainer = GoldContainerLight,
    onPrimaryContainer = OnGoldContainerLight,
    secondary = GoldDeep,
    onSecondary = Ivory,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = OnGoldContainerLight,
    tertiary = GoldDeep,
    background = Ivory,
    onBackground = Onyx,
    surface = Ivory,
    onSurface = Onyx,
    surfaceVariant = IvoryDeep,
    onSurfaceVariant = Graphite,
    surfaceContainer = IvoryDeep,
    outline = OutlineLight,
    outlineVariant = OutlineLight,
    error = Garnet,
)

private val DarkColors = darkColorScheme(
    primary = Champagne,
    onPrimary = Night,
    primaryContainer = ChampagneContainer,
    onPrimaryContainer = OnChampagneContainer,
    secondary = Champagne,
    onSecondary = Night,
    secondaryContainer = ChampagneContainer,
    onSecondaryContainer = OnChampagneContainer,
    tertiary = Champagne,
    background = Night,
    onBackground = Pearl,
    surface = NightSurface,
    onSurface = Pearl,
    surfaceVariant = NightSurfaceHigh,
    onSurfaceVariant = Smoke,
    surfaceContainer = NightSurfaceHigh,
    outline = OutlineDark,
    outlineVariant = OutlineDark,
    error = GarnetLight,
)

private val BoutiqueShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(16.dp),
)

@Composable
fun BoutiqueTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = BoutiqueTypography(),
        shapes = BoutiqueShapes,
        content = content
    )
}
