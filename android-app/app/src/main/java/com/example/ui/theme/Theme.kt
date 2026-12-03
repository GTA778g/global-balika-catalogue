package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalBrandPalette = staticCompositionLocalOf { paletteFor(CatalogThemeStyle.BLUSH) }

private val GlobalBalikaShapes =
  Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun GlobalBalikaTheme(
  themeName: String = "blush",
  fontMode: String = "minimal",
  scalePercent: Int = 100,
  content: @Composable () -> Unit,
) {
  val style = CatalogThemeStyle.fromMeta(themeName)
  val palette = paletteFor(style)
  val typography = typographyFor(fontMode, scalePercent)

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        WindowCompat.getInsetsController(window, view).apply {
          isAppearanceLightStatusBars = !palette.isDark
          isAppearanceLightNavigationBars = !palette.isDark
        }
      }
    }
  }

  CompositionLocalProvider(LocalBrandPalette provides palette) {
    MaterialTheme(
      colorScheme = palette.colorScheme,
      typography = typography,
      shapes = GlobalBalikaShapes,
      content = content,
    )
  }
}
