package com.example.ui.components

import android.animation.ValueAnimator
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.CatalogRepository
import com.example.model.isSafeImageUrl

@Composable
fun CatalogImage(
  url: String?,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Crop,
  alignment: Alignment = Alignment.Center,
) {
  val context = LocalContext.current
  val imageLoader = remember(context) { CatalogRepository.getImageLoader(context) }

  if (!isSafeImageUrl(url)) {
    ImagePlaceholderFallback(modifier = modifier)
    return
  }

  SubcomposeAsyncImage(
    model =
      remember(url) {
        ImageRequest.Builder(context)
          .data(url)
          .crossfade(true)
          .build()
      },
    imageLoader = imageLoader,
    contentDescription = contentDescription,
    contentScale = contentScale,
    alignment = alignment,
    modifier = modifier,
    loading = {
      ShimmerBox(modifier = Modifier.fillMaxSize())
    },
    error = {
      ImagePlaceholderFallback(modifier = Modifier.fillMaxSize())
    },
  )
}

@Composable
fun ShimmerBox(modifier: Modifier = Modifier) {
  val baseColor = MaterialTheme.colorScheme.surfaceContainer
  val highlightColor = MaterialTheme.colorScheme.surfaceContainerHigh
  val animatorsEnabled = remember { ValueAnimator.areAnimatorsEnabled() }

  if (!animatorsEnabled) {
    Box(modifier = modifier.background(baseColor))
    return
  }

  val transition = rememberInfiniteTransition(label = "shimmer")
  val shift by transition.animateFloat(
    initialValue = 0f,
    targetValue = 900f,
    animationSpec =
      infiniteRepeatable(
        animation = tween(durationMillis = 1200, easing = LinearEasing),
        repeatMode = RepeatMode.Restart,
      ),
    label = "shimmer_offset",
  )

  val brush =
    Brush.linearGradient(
      colors = listOf(baseColor, highlightColor, baseColor),
      start = Offset(shift - 300f, 0f),
      end = Offset(shift, 300f),
    )
  Box(modifier = modifier.background(brush))
}

@Composable
private fun ImagePlaceholderFallback(modifier: Modifier = Modifier) {
  Box(
    modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainer),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = Icons.Outlined.Checkroom,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
      modifier = Modifier.size(36.dp),
    )
  }
}
