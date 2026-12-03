package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import java.util.Locale

val CormorantGaramondFamily = FontFamily(Font(R.font.cormorant_garamond, FontWeight.Normal))
val JostFamily = FontFamily(Font(R.font.jost, FontWeight.Normal))

fun typographyFor(fontMode: String?, scalePercent: Int): Typography {
  val isClassic = fontMode?.trim()?.lowercase(Locale.ROOT) != "minimal"
  val headingFont = if (isClassic) CormorantGaramondFamily else CormorantGaramondFamily
  val titleFont = if (isClassic) CormorantGaramondFamily else JostFamily
  val bodyFont = JostFamily

  val factor = (scalePercent.coerceIn(90, 120) / 100f).coerceIn(0.95f, 1.08f)

  return Typography(
    displayLarge =
      TextStyle(
        fontFamily = headingFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = (36 * factor).sp,
        lineHeight = (42 * factor).sp,
        letterSpacing = (-0.3).sp,
      ),
    headlineLarge =
      TextStyle(
        fontFamily = headingFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = (28 * factor).sp,
        lineHeight = (34 * factor).sp,
      ),
    headlineMedium =
      TextStyle(
        fontFamily = headingFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = (24 * factor).sp,
        lineHeight = (30 * factor).sp,
      ),
    titleLarge =
      TextStyle(
        fontFamily = titleFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = (20 * factor).sp,
        lineHeight = (26 * factor).sp,
      ),
    titleMedium =
      TextStyle(
        fontFamily = titleFont,
        fontWeight = FontWeight.Medium,
        fontSize = (16 * factor).sp,
        lineHeight = (22 * factor).sp,
        letterSpacing = 0.1.sp,
      ),
    titleSmall =
      TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = (14 * factor).sp,
        lineHeight = (20 * factor).sp,
        letterSpacing = 0.1.sp,
      ),
    bodyLarge =
      TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = (15 * factor).sp,
        lineHeight = (22 * factor).sp,
      ),
    bodyMedium =
      TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = (13.5 * factor).sp,
        lineHeight = (19 * factor).sp,
      ),
    bodySmall =
      TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = (12 * factor).sp,
        lineHeight = (16 * factor).sp,
      ),
    labelLarge =
      TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = (13.5 * factor).sp,
        lineHeight = (18 * factor).sp,
        letterSpacing = 0.25.sp,
      ),
    labelMedium =
      TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = (12 * factor).sp,
        lineHeight = (16 * factor).sp,
        letterSpacing = 0.4.sp,
      ),
    labelSmall =
      TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = (10.5 * factor).sp,
        lineHeight = (14 * factor).sp,
        letterSpacing = 0.5.sp,
      ),
  )
}
