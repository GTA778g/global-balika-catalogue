package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.data.CatalogRepository
import com.example.model.CatalogMeta
import com.example.model.isSafeImageUrl
import com.example.share.ShareCardGenerator
import com.example.ui.theme.LocalBrandPalette
import java.util.Locale

@Composable
fun BrandLogo(
  meta: CatalogMeta,
  modifier: Modifier = Modifier,
) {
  if (!meta.logoOn) return

  val sizeDp: Dp =
    when (meta.effectiveLogoSize()) {
      "sm" -> 38.dp
      "lg" -> 56.dp
      else -> 46.dp
    }

  val palette = LocalBrandPalette.current
  val context = LocalContext.current
  val logoStr = meta.logo.trim()

  val decodedBitmap =
    remember(logoStr) {
      if (logoStr.startsWith("data:image/", ignoreCase = true)) {
        ShareCardGenerator.decodeBase64Bitmap(logoStr)?.asImageBitmap()
      } else {
        null
      }
    }

  Box(
    modifier =
      modifier
        .size(sizeDp)
        .clip(CircleShape)
        .border(1.5.dp, palette.goldAccent.copy(alpha = 0.7f), CircleShape)
        .background(MaterialTheme.colorScheme.surfaceContainer),
    contentAlignment = Alignment.Center,
  ) {
    when {
      decodedBitmap != null -> {
        Image(
          bitmap = decodedBitmap,
          contentDescription = stringResource(R.string.cd_brand_logo),
          contentScale = ContentScale.Crop,
          modifier = Modifier.matchParentSize(),
        )
      }
      isSafeImageUrl(logoStr) -> {
        SubcomposeAsyncImage(
          model = logoStr,
          imageLoader = remember(context) { CatalogRepository.getImageLoader(context) },
          contentDescription = stringResource(R.string.cd_brand_logo),
          contentScale = ContentScale.Crop,
          modifier = Modifier.matchParentSize(),
          error = {
            BrandMonogramOrAsset(meta.brand)
          },
        )
      }
      else -> {
        BrandMonogramOrAsset(meta.brand)
      }
    }
  }
}

@Composable
private fun BrandMonogramOrAsset(brand: String) {
  val initials =
    brand
      .trim()
      .split(" ")
      .filter { it.isNotBlank() }
      .take(2)
      .joinToString("") { it.first().uppercaseChar().toString() }
      .ifBlank { "GB" }

  if (brand.isBlank() || brand.contains("Global Balika", ignoreCase = true)) {
    Image(
      painter = painterResource(id = R.drawable.gb_brand_logo),
      contentDescription = stringResource(R.string.cd_brand_logo),
      contentScale = ContentScale.Crop,
      modifier = Modifier.size(56.dp),
    )
  } else {
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(MaterialTheme.colorScheme.primary),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = initials,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onPrimary,
      )
    }
  }
}
