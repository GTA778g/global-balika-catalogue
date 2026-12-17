package com.example.model

import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import com.squareup.moshi.JsonClass
import java.text.NumberFormat
import java.util.Locale

@JsonClass(generateAdapter = true)
data class CatalogResponse(
  val version: Int = 1,
  val app: String = "",
  val generatedAt: String = "",
  val meta: CatalogMeta = CatalogMeta(),
  val products: List<CatalogProduct> = emptyList(),
  val upcoming: List<UpcomingItem> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class CatalogLayoutConfig(
  val gridColumns: Int = 2,
  val cardStyle: String = "editorial",
  val showUpcoming: Boolean = true,
  val showPrice: Boolean = true,
  val showFabric: Boolean = true,
  val showSizes: Boolean = true,
  val sectionOrder: List<String> = listOf("catalogue", "upcoming"),
  val logoSize: String = "",
  val defaultLanguage: String = "",
) {
  fun resolvedGridColumns(): Int = if (gridColumns in 1..3) gridColumns else 2

  fun isCompactCard(): Boolean = cardStyle.trim().lowercase(Locale.ROOT) == "compact"

  fun resolvedSectionOrder(): List<String> {
    val valid =
      sectionOrder
        .map { it.trim().lowercase(Locale.ROOT) }
        .filter { it == "catalogue" || it == "upcoming" }
        .distinct()
    return if (valid.isNotEmpty()) valid else listOf("catalogue", "upcoming")
  }
}

@JsonClass(generateAdapter = true)
data class CatalogMeta(
  val brand: String = "Global Balika",
  val tagline: String = "",
  val whatsapp: String = "",
  val theme: String = "blush",
  val font: String = "classic",
  val scale: Int = 100,
  val lang: String = "english",
  val logoOn: Boolean = true,
  val logoSize: String = "md",
  val logo: String = "",
  val team: List<TeamMember> = emptyList(),
  val customFabrics: List<String> = emptyList(),
  val customSizes: List<String> = emptyList(),
  val layout: CatalogLayoutConfig = CatalogLayoutConfig(),
) {
  fun effectiveLogoSize(): String {
    val fromLayout = layout.logoSize.trim().lowercase(Locale.ROOT)
    val candidate =
      if (fromLayout in listOf("sm", "md", "lg")) fromLayout
      else logoSize.trim().lowercase(Locale.ROOT)
    return if (candidate in listOf("sm", "md", "lg")) candidate else "md"
  }

  fun effectiveLangRaw(): String {
    val fromLayout = layout.defaultLanguage.trim().lowercase(Locale.ROOT)
    return if (fromLayout in listOf("english", "hinglish", "hindi")) fromLayout else lang
  }
}

@JsonClass(generateAdapter = true)
data class AppVersionInfo(
  val versionCode: Int = 0,
  val versionName: String = "",
  val apkUrl: String = "",
  val sha256: String = "",
  val changelog: String = "",
) {
  fun isSafeApkUrl(): Boolean {
    val trimmed = apkUrl.trim()
    val lower = trimmed.lowercase(Locale.ROOT)
    if (trimmed.isEmpty()) return false
    if (
      lower.contains("drive.google.com") ||
        lower.contains("docs.google.com") ||
        lower.contains("drive.usercontent.google.com") ||
        lower.contains("lh3.googleusercontent.com/d/")
    ) {
      return false
    }
    return lower.startsWith("https://") || lower.startsWith("http://")
  }

  fun isNewerThan(currentVersionCode: Int): Boolean {
    return versionCode > currentVersionCode && isSafeApkUrl()
  }
}

@JsonClass(generateAdapter = true)
data class TeamMember(
  val name: String = "",
  val number: String = "",
) {
  fun cleanDigits(): String {
    val digits = number.filter { it.isDigit() }
    return when {
      digits.length == 10 -> "91$digits"
      digits.length == 11 && digits.startsWith("0") -> "91${digits.drop(1)}"
      else -> digits
    }
  }
}

@JsonClass(generateAdapter = true)
data class ProductColor(
  val name: String = "",
  val photos: List<String> = emptyList(),
  val photo: String = "",
) {
  fun cleanName(): String = name.trim().ifBlank { "Standard" }

  fun allPhotos(): List<String> {
    return (photos + listOf(photo))
      .map { it.trim() }
      .filter { isSafeImageUrl(it) }
      .distinct()
  }
}

@JsonClass(generateAdapter = true)
data class CatalogProduct(
  val id: String = "",
  val close: String = "",
  val full: String = "",
  val extra: List<String> = emptyList(),
  val colors: List<ProductColor> = emptyList(),
  val name: String = "",
  val price: String = "",
  val mrp: String = "",
  val fabric: String = "",
  val sizes: String = "",
  val side: String = "left",
  val fit: String = "cover",
  val focus: String = "center",
  val addedAt: Long = 0L,
  val isNew: Boolean = false,
) {
  fun displayName(): String {
    val trimmed = name.trim()
    return if (trimmed.isNotEmpty()) trimmed else "GB-${id.takeLast(5).uppercase(Locale.ROOT)}"
  }

  fun cleanFabric(): String = fabric.replace(Regex("\\s+"), " ").trim()

  fun cleanSizes(): String =
    sizes
      .replace(Regex("\\s*[-–—]\\s*"), " - ")
      .replace(Regex("\\s+"), " ")
      .trim()

  fun numericPrice(): Int {
    val digits = price.filter { it.isDigit() }
    return digits.toIntOrNull() ?: 0
  }

  fun numericMrp(): Int {
    val digits = mrp.filter { it.isDigit() }
    return digits.toIntOrNull() ?: 0
  }

  fun discountPercent(): Int {
    val p = numericPrice()
    val m = numericMrp()
    if (m <= 0 || p <= 0 || p >= m) return 0
    return (((m - p) * 100f) / m).toInt()
  }

  fun formattedMrp(): String {
    val num = numericMrp()
    if (num <= 0) return ""
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${formatter.format(num)}"
  }

  fun formattedPrice(): String {
    val num = numericPrice()
    return if (num > 0) {
      val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
      "₹${formatter.format(num)}"
    } else {
      val cleaned = price.trim()
      if (cleaned.startsWith("₹")) cleaned else if (cleaned.isNotEmpty()) "₹$cleaned" else "₹—"
    }
  }

  fun visibleColors(): List<ProductColor> = colors.take(8)

  fun primaryPhoto(): String? {
    return galleryPhotos().firstOrNull()
  }

  fun galleryPhotos(): List<String> {
    // Website order: first uploaded `close` slot, then `full`, then extras.
    // Keeping this order also keeps the app cover photo identical to the web catalogue.
    val base = listOf(close, full) + extra
    val filtered = base.map { it.trim() }.filter { isSafeImageUrl(it) }.distinct()
    if (filtered.isNotEmpty()) return filtered
    return colors.flatMap { it.allPhotos() }.distinct()
  }

  fun photosForColor(color: ProductColor?): List<String> {
    if (color == null) return galleryPhotos()
    val colorSpecific = color.allPhotos()
    return if (colorSpecific.isNotEmpty()) colorSpecific else galleryPhotos()
  }

  fun primaryPhotoForColor(color: ProductColor?): String? {
    return photosForColor(color).firstOrNull() ?: primaryPhoto()
  }

  fun focusAlignment(): Alignment {
    return when (focus.trim().lowercase(Locale.ROOT)) {
      "top" -> Alignment.TopCenter
      "bottom" -> Alignment.BottomCenter
      else -> Alignment.Center
    }
  }
}

@JsonClass(generateAdapter = true)
data class UpcomingItem(
  val id: String = "",
  val name: String = "",
  val photos: List<String> = emptyList(),
) {
  fun safePhotos(): List<String> = photos.map { it.trim() }.filter { isSafeImageUrl(it) }.distinct()
}

@JsonClass(generateAdapter = true)
data class CartItem(
  val productId: String,
  val productName: String,
  val priceFormatted: String,
  val fabric: String,
  val sizes: String,
  val colorName: String,
  val photoUrl: String,
  val focus: String = "center",
  val sets: Int = 1,
)

fun isSafeImageUrl(url: String?): Boolean {
  if (url.isNullOrBlank()) return false
  val lower = url.trim().lowercase(Locale.ROOT)
  if (
    lower.contains("drive.google.com") ||
      lower.contains("docs.google.com") ||
      lower.contains("drive.usercontent.google.com") ||
      lower.contains("lh3.googleusercontent.com/d/")
  ) {
    return false
  }
  return lower.startsWith("https://") || lower.startsWith("http://") || lower.startsWith("data:image/")
}

fun colorSwatchForName(name: String): Color {
  val n = name.trim().lowercase(Locale.ROOT)
  return when {
    n.contains("rani") || n.contains("magenta") -> Color(0xFFC2185B)
    n.contains("maroon") || n.contains("wine") -> Color(0xFF6A1B2E)
    n.contains("red") -> Color(0xFFB71C1C)
    n.contains("pink") -> Color(0xFFE97B9B)
    n.contains("peach") -> Color(0xFFF2A68D)
    n.contains("teal") -> Color(0xFF006D77)
    n.contains("forzy") || n.contains("firozi") || n.contains("turq") -> Color(0xFF1AA7B8)
    n.contains("blue") || n.contains("bule") || n.contains("blure") -> Color(0xFF28558F)
    n.contains("green") -> Color(0xFF2E6F40)
    n.contains("mustard") -> Color(0xFFD49B27)
    n.contains("yellow") -> Color(0xFFE6B832)
    n.contains("rust") || n.contains("orange") -> Color(0xFFB85428)
    n.contains("coffee") || n.contains("brown") || n.contains("browne") -> Color(0xFF6D4534)
    n.contains("purple") || n.contains("lavender") -> Color(0xFF6B3FA0)
    n.contains("beige") -> Color(0xFFD8C6A8)
    n.contains("cream") || n.contains("ivory") || n.contains("white") -> Color(0xFFF3EBDD)
    n.contains("black") -> Color(0xFF1E1E1E)
    else -> Color(0xFF8D6E63)
  }
}
