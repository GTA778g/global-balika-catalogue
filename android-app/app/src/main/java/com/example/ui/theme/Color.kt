package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import java.util.Locale

data class BrandPalette(
  val colorScheme: ColorScheme,
  val isDark: Boolean,
  val goldAccent: Color,
  val newBadgeContainer: Color,
  val newBadgeContent: Color,
  val liveChipContainer: Color,
  val liveChipContent: Color,
  val offlineChipContainer: Color,
  val offlineChipContent: Color,
  val cardCanvasBackground: Int,
  val cardCanvasPrimaryText: Int,
  val cardCanvasAccent: Int,
  val cardCanvasMutedText: Int,
)

enum class CatalogThemeStyle {
  IVORY,
  BLUSH,
  EMERALD,
  SAND,
  NOIR,
  MIDNIGHT;

  companion object {
    fun fromMeta(raw: String?): CatalogThemeStyle {
      return when (raw?.trim()?.lowercase(Locale.ROOT)) {
        "ivory" -> IVORY
        "emerald" -> EMERALD
        "sand" -> SAND
        "noir" -> NOIR
        "midnight" -> MIDNIGHT
        else -> BLUSH
      }
    }
  }
}

private val IvoryLightScheme =
  lightColorScheme(
    primary = Color(0xFF4A1220),
    onPrimary = Color(0xFFFBF7F0),
    primaryContainer = Color(0xFFF3E2D8),
    onPrimaryContainer = Color(0xFF340A15),
    secondary = Color(0xFF9C7222),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF3E7CE),
    onSecondaryContainer = Color(0xFF3E2B07),
    tertiary = Color(0xFF7B4A3D),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFFBF7F0),
    onBackground = Color(0xFF231819),
    surface = Color(0xFFFBF7F0),
    onSurface = Color(0xFF231819),
    surfaceVariant = Color(0xFFF2EAE0),
    onSurfaceVariant = Color(0xFF5D4C4E),
    surfaceContainerLow = Color(0xFFF7F1E7),
    surfaceContainer = Color(0xFFF3EBDF),
    surfaceContainerHigh = Color(0xFFEDE3D4),
    outline = Color(0xFFD6C8B8),
    outlineVariant = Color(0xFFE7DDD0),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
  )

private val BlushLightScheme =
  lightColorScheme(
    primary = Color(0xFF5E1729),
    onPrimary = Color(0xFFFFF8F8),
    primaryContainer = Color(0xFFF8DDE2),
    onPrimaryContainer = Color(0xFF3E0A17),
    secondary = Color(0xFFA7783C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF6E9DB),
    onSecondaryContainer = Color(0xFF442C10),
    tertiary = Color(0xFF8C4A5B),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFFDF6F6),
    onBackground = Color(0xFF28191D),
    surface = Color(0xFFFDF6F6),
    onSurface = Color(0xFF28191D),
    surfaceVariant = Color(0xFFF6E8EA),
    onSurfaceVariant = Color(0xFF664E53),
    surfaceContainerLow = Color(0xFFFAF0F1),
    surfaceContainer = Color(0xFFF6E8EA),
    surfaceContainerHigh = Color(0xFFF0DCE0),
    outline = Color(0xFFDFC7CC),
    outlineVariant = Color(0xFFEDDADF),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
  )

private val EmeraldLightScheme =
  lightColorScheme(
    primary = Color(0xFF10493B),
    onPrimary = Color(0xFFF7FAF8),
    primaryContainer = Color(0xFFD3EAE1),
    onPrimaryContainer = Color(0xFF072B22),
    secondary = Color(0xFFB1842B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF4EAD2),
    onSecondaryContainer = Color(0xFF3D2C08),
    tertiary = Color(0xFF3E6356),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF6F9F6),
    onBackground = Color(0xFF16221E),
    surface = Color(0xFFF6F9F6),
    onSurface = Color(0xFF16221E),
    surfaceVariant = Color(0xFFE7EFEA),
    onSurfaceVariant = Color(0xFF485A53),
    surfaceContainerLow = Color(0xFFEFF4F0),
    surfaceContainer = Color(0xFFE8EFEA),
    surfaceContainerHigh = Color(0xFFDFEAE3),
    outline = Color(0xFFC2D2C9),
    outlineVariant = Color(0xFFD8E5DD),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
  )

private val SandLightScheme =
  lightColorScheme(
    primary = Color(0xFF5D3122),
    onPrimary = Color(0xFFFBF7F1),
    primaryContainer = Color(0xFFEEDCD2),
    onPrimaryContainer = Color(0xFF391B10),
    secondary = Color(0xFFA97B30),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF2E6D0),
    onSecondaryContainer = Color(0xFF3E2A0B),
    tertiary = Color(0xFF7D5A44),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFFAF5EC),
    onBackground = Color(0xFF271D16),
    surface = Color(0xFFFAF5EC),
    onSurface = Color(0xFF271D16),
    surfaceVariant = Color(0xFFF0E6D7),
    onSurfaceVariant = Color(0xFF5F5043),
    surfaceContainerLow = Color(0xFFF5EDE0),
    surfaceContainer = Color(0xFFEFE4D4),
    surfaceContainerHigh = Color(0xFFE8DAC6),
    outline = Color(0xFFD5C4AD),
    outlineVariant = Color(0xFFE6D9C7),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
  )

private val NoirDarkScheme =
  darkColorScheme(
    primary = Color(0xFFE5C486),
    onPrimary = Color(0xFF2A1E0B),
    primaryContainer = Color(0xFF4B1E29),
    onPrimaryContainer = Color(0xFFF9E5E9),
    secondary = Color(0xFFD5A96C),
    onSecondary = Color(0xFF28190A),
    secondaryContainer = Color(0xFF342820),
    onSecondaryContainer = Color(0xFFF3E2CB),
    tertiary = Color(0xFFC89BA4),
    onTertiary = Color(0xFF2E151B),
    background = Color(0xFF120F10),
    onBackground = Color(0xFFF4ECE3),
    surface = Color(0xFF120F10),
    onSurface = Color(0xFFF4ECE3),
    surfaceVariant = Color(0xFF221B1E),
    onSurfaceVariant = Color(0xFFC9B9BE),
    surfaceContainerLow = Color(0xFF191416),
    surfaceContainer = Color(0xFF211A1D),
    surfaceContainerHigh = Color(0xFF2A2225),
    outline = Color(0xFF473A3E),
    outlineVariant = Color(0xFF32282B),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
  )

private val MidnightDarkScheme =
  darkColorScheme(
    primary = Color(0xFFDDBB72),
    onPrimary = Color(0xFF231906),
    primaryContainer = Color(0xFF233252),
    onPrimaryContainer = Color(0xFFE5ECFA),
    secondary = Color(0xFFAEC3EB),
    onSecondary = Color(0xFF121F38),
    secondaryContainer = Color(0xFF1D2A45),
    onSecondaryContainer = Color(0xFFDCE6FA),
    tertiary = Color(0xFFD0A9B8),
    onTertiary = Color(0xFF2B1620),
    background = Color(0xFF0C1220),
    onBackground = Color(0xFFEDF1FA),
    surface = Color(0xFF0C1220),
    onSurface = Color(0xFFEDF1FA),
    surfaceVariant = Color(0xFF19233A),
    onSurfaceVariant = Color(0xFFB4C0DA),
    surfaceContainerLow = Color(0xFF121A2E),
    surfaceContainer = Color(0xFF18223A),
    surfaceContainerHigh = Color(0xFF202C49),
    outline = Color(0xFF35456B),
    outlineVariant = Color(0xFF253250),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
  )

fun paletteFor(style: CatalogThemeStyle): BrandPalette {
  return when (style) {
    CatalogThemeStyle.IVORY ->
      BrandPalette(
        colorScheme = IvoryLightScheme,
        isDark = false,
        goldAccent = Color(0xFFB38728),
        newBadgeContainer = Color(0xFF4A1220),
        newBadgeContent = Color(0xFFFBF7F0),
        liveChipContainer = Color(0xFFE4EFE6),
        liveChipContent = Color(0xFF1B5E34),
        offlineChipContainer = Color(0xFFFBE9E7),
        offlineChipContent = Color(0xFF9E2A2B),
        cardCanvasBackground = 0xFFFBF7F0.toInt(),
        cardCanvasPrimaryText = 0xFF4A1220.toInt(),
        cardCanvasAccent = 0xFFB38728.toInt(),
        cardCanvasMutedText = 0xFF5D4C4E.toInt(),
      )
    CatalogThemeStyle.BLUSH ->
      BrandPalette(
        colorScheme = BlushLightScheme,
        isDark = false,
        goldAccent = Color(0xFFB38246),
        newBadgeContainer = Color(0xFF5E1729),
        newBadgeContent = Color(0xFFFFF8F8),
        liveChipContainer = Color(0xFFE6F0E8),
        liveChipContent = Color(0xFF1F5D37),
        offlineChipContainer = Color(0xFFFCE8E6),
        offlineChipContent = Color(0xFF9E2A2B),
        cardCanvasBackground = 0xFFFDF6F6.toInt(),
        cardCanvasPrimaryText = 0xFF5E1729.toInt(),
        cardCanvasAccent = 0xFFB38246.toInt(),
        cardCanvasMutedText = 0xFF664E53.toInt(),
      )
    CatalogThemeStyle.EMERALD ->
      BrandPalette(
        colorScheme = EmeraldLightScheme,
        isDark = false,
        goldAccent = Color(0xFFB1842B),
        newBadgeContainer = Color(0xFF10493B),
        newBadgeContent = Color(0xFFF7FAF8),
        liveChipContainer = Color(0xFFD9EFE4),
        liveChipContent = Color(0xFF0E4D3B),
        offlineChipContainer = Color(0xFFFCE8E6),
        offlineChipContent = Color(0xFF9E2A2B),
        cardCanvasBackground = 0xFFF6F9F6.toInt(),
        cardCanvasPrimaryText = 0xFF10493B.toInt(),
        cardCanvasAccent = 0xFFB1842B.toInt(),
        cardCanvasMutedText = 0xFF485A53.toInt(),
      )
    CatalogThemeStyle.SAND ->
      BrandPalette(
        colorScheme = SandLightScheme,
        isDark = false,
        goldAccent = Color(0xFFA97B30),
        newBadgeContainer = Color(0xFF5D3122),
        newBadgeContent = Color(0xFFFBF7F1),
        liveChipContainer = Color(0xFFE6EFE5),
        liveChipContent = Color(0xFF235C36),
        offlineChipContainer = Color(0xFFFCE8E6),
        offlineChipContent = Color(0xFF9E2A2B),
        cardCanvasBackground = 0xFFFAF5EC.toInt(),
        cardCanvasPrimaryText = 0xFF5D3122.toInt(),
        cardCanvasAccent = 0xFFA97B30.toInt(),
        cardCanvasMutedText = 0xFF5F5043.toInt(),
      )
    CatalogThemeStyle.NOIR ->
      BrandPalette(
        colorScheme = NoirDarkScheme,
        isDark = true,
        goldAccent = Color(0xFFE5C486),
        newBadgeContainer = Color(0xFFE5C486),
        newBadgeContent = Color(0xFF2A1E0B),
        liveChipContainer = Color(0xFF1B3325),
        liveChipContent = Color(0xFF9CD8B1),
        offlineChipContainer = Color(0xFF3E1D21),
        offlineChipContent = Color(0xFFF4B4B8),
        cardCanvasBackground = 0xFF141012.toInt(),
        cardCanvasPrimaryText = 0xFFF4ECE3.toInt(),
        cardCanvasAccent = 0xFFE5C486.toInt(),
        cardCanvasMutedText = 0xFFC9B9BE.toInt(),
      )
    CatalogThemeStyle.MIDNIGHT ->
      BrandPalette(
        colorScheme = MidnightDarkScheme,
        isDark = true,
        goldAccent = Color(0xFFDDBB72),
        newBadgeContainer = Color(0xFFDDBB72),
        newBadgeContent = Color(0xFF231906),
        liveChipContainer = Color(0xFF16322B),
        liveChipContent = Color(0xFF94DEC5),
        offlineChipContainer = Color(0xFF3D1E26),
        offlineChipContent = Color(0xFFF4B4B8),
        cardCanvasBackground = 0xFF0E1526.toInt(),
        cardCanvasPrimaryText = 0xFFEDF1FA.toInt(),
        cardCanvasAccent = 0xFFDDBB72.toInt(),
        cardCanvasMutedText = 0xFFB4C0DA.toInt(),
      )
  }
}
