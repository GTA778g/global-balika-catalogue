package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.i18n.AppStrings
import com.example.model.CatalogLayoutConfig
import com.example.model.CatalogProduct
import com.example.model.ProductColor
import com.example.model.colorSwatchForName
import com.example.ui.components.CatalogImage
import com.example.ui.theme.LocalBrandPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductDetailScreen(
  product: CatalogProduct?,
  layout: CatalogLayoutConfig = CatalogLayoutConfig(),
  totalCartSets: Int,
  isPreparingShare: Boolean,
  isFavorite: Boolean = false,
  strings: AppStrings,
  onBack: () -> Unit,
  onAddToCart: (CatalogProduct, ProductColor?, Int) -> Unit,
  onShareLook: (CatalogProduct, ProductColor?) -> Unit,
  onOpenCart: () -> Unit,
  onToggleFavorite: () -> Unit = {},
) {
  if (product == null) {
    Scaffold(
      topBar = {
        TopAppBar(
          title = { Text(stringResource(R.string.app_name)) },
          navigationIcon = {
            IconButton(onClick = onBack) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
          },
        )
      },
    ) { padding ->
      Box(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentAlignment = Alignment.Center,
      ) {
        Text(strings.noResultsTitle, style = MaterialTheme.typography.titleMedium)
      }
    }
    return
  }

  val palette = LocalBrandPalette.current
  val visibleColors = remember(product.id) { product.visibleColors() }
  var selectedColor by remember(product.id) { mutableStateOf(visibleColors.firstOrNull()) }
  var colorConfirmed by remember(product.id) { mutableStateOf(false) }
  // Website parity: every colour keeps its own set count. Changing colour never carries
  // the previous colour's quantity into the new colour.
  var setsByColor by remember(product.id) { mutableStateOf<Map<String, Int>>(emptyMap()) }
  var zoomPhoto by remember(product.id) { mutableStateOf<String?>(null) }
  val selectedColorKey = selectedColor?.cleanName() ?: "Standard"
  val sets = setsByColor[selectedColorKey] ?: 1

  // Add-to-cart confirmation is visual only: no snackbar, no extra copy.
  var addBurstTick by remember(product.id) { mutableIntStateOf(0) }
  var showAddedCheck by remember(product.id) { mutableStateOf(false) }
  val addButtonScale = remember(product.id) { Animatable(1f) }
  val burstScale = remember(product.id) { Animatable(0.7f) }
  val burstAlpha = remember(product.id) { Animatable(0f) }
  val addButtonColor by
    animateColorAsState(
      targetValue =
        if (showAddedCheck) palette.goldAccent else MaterialTheme.colorScheme.primary,
      animationSpec = tween(260),
      label = "add_button_color",
    )
  val addContentColor by
    animateColorAsState(
      targetValue =
        if (showAddedCheck) Color(0xFF2A1E0B) else MaterialTheme.colorScheme.onPrimary,
      animationSpec = tween(260),
      label = "add_button_content_color",
    )
  val haptics = LocalHapticFeedback.current

  LaunchedEffect(addBurstTick) {
    if (addBurstTick == 0) return@LaunchedEffect
    showAddedCheck = true
    launch {
      addButtonScale.snapTo(0.94f)
      addButtonScale.animateTo(
        1.055f,
        spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessMedium,
        ),
      )
      addButtonScale.animateTo(
        1f,
        spring(
          dampingRatio = Spring.DampingRatioNoBouncy,
          stiffness = Spring.StiffnessMediumLow,
        ),
      )
    }
    launch {
      burstScale.snapTo(0.55f)
      burstAlpha.snapTo(0.62f)
      burstScale.animateTo(1.9f, tween(430))
      burstAlpha.animateTo(0f, tween(430))
    }
    delay(850)
    showAddedCheck = false
  }

  val baseGalleryPhotos = remember(product.id) { product.galleryPhotos() }
  val selectedColorPhotos =
    remember(product.id, selectedColor?.cleanName()) {
      selectedColor?.let { product.photosForColor(it) }.orEmpty()
    }
  val galleryPhotos =
    remember(baseGalleryPhotos, selectedColorPhotos) {
      (baseGalleryPhotos + selectedColorPhotos).distinct()
    }

  val pagerState = rememberPagerState(pageCount = { maxOf(1, galleryPhotos.size) })
  val coroutineScope = rememberCoroutineScope()

  LaunchedEffect(selectedColor?.cleanName(), colorConfirmed) {
    if (!colorConfirmed) return@LaunchedEffect
    val targetPhoto =
      selectedColor?.let { product.photosForColor(it).firstOrNull() } ?: return@LaunchedEffect
    val targetIndex = galleryPhotos.indexOf(targetPhoto)
    if (targetIndex >= 0 && targetIndex != pagerState.currentPage) {
      pagerState.animateScrollToPage(targetIndex)
    }
  }

  Scaffold(
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = product.displayName(),
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("detail_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
            )
          }
        },
        actions = {
          IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier.testTag("detail_favorite_button"),
          ) {
            Icon(
              imageVector = if (isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = "Favorite",
              tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
          }
          IconButton(
            onClick = { onShareLook(product, selectedColor) },
            enabled = !isPreparingShare,
            modifier = Modifier.testTag("detail_share_top_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Share,
              contentDescription = strings.shareLook,
            )
          }
          IconButton(
            onClick = onOpenCart,
            modifier = Modifier.testTag("detail_cart_button"),
          ) {
            BadgedBox(
              badge = {
                if (totalCartSets > 0) {
                  Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                  ) {
                    Text(totalCartSets.toString())
                  }
                }
              },
            ) {
              Icon(
                imageVector = Icons.Outlined.ShoppingBag,
                contentDescription = strings.viewCart,
              )
            }
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
          ),
      )
    },
    bottomBar = {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column {
          HorizontalDivider(color = palette.goldAccent.copy(alpha = 0.55f))
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedButton(
              onClick = { onShareLook(product, selectedColor) },
              enabled = !isPreparingShare,
              shape = RoundedCornerShape(14.dp),
              modifier =
                Modifier
                  .weight(0.9f)
                  .height(50.dp)
                  .testTag("share_look_button"),
            ) {
              if (isPreparingShare) {
                CircularProgressIndicator(
                  strokeWidth = 2.dp,
                  modifier = Modifier.size(18.dp),
                )
              } else {
                Icon(
                  imageVector = Icons.Outlined.Share,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
              }
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (isPreparingShare) strings.preparingShare else strings.shareLook,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            Button(
              onClick = {
                val addColor = selectedColor ?: visibleColors.firstOrNull()
                onAddToCart(product, addColor, sets)
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                addBurstTick++
              },
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = addButtonColor,
                  contentColor = addContentColor,
                ),
              modifier =
                Modifier
                  .weight(1.1f)
                  .height(50.dp)
                  .graphicsLayer {
                    scaleX = addButtonScale.value
                    scaleY = addButtonScale.value
                  }
                  .testTag("add_to_cart_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                // Expanding gold ripple behind the icon; the label itself never changes.
                Box(
                  modifier =
                    Modifier
                      .size(38.dp)
                      .graphicsLayer {
                        scaleX = burstScale.value
                        scaleY = burstScale.value
                        alpha = burstAlpha.value
                      }
                      .background(palette.goldAccent.copy(alpha = 0.32f), CircleShape),
                )
                Row(
                  horizontalArrangement = Arrangement.Center,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  AnimatedContent(
                    targetState = showAddedCheck,
                    transitionSpec = {
                      (fadeIn(tween(120)) + scaleIn(initialScale = 0.55f))
                        .togetherWith(fadeOut(tween(90)) + scaleOut(targetScale = 0.7f))
                    },
                    label = "add_to_cart_icon",
                  ) { added ->
                    Icon(
                      imageVector = if (added) Icons.Filled.Check else Icons.Outlined.ShoppingBag,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = strings.addToCart,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .background(MaterialTheme.colorScheme.background),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp)
            .padding(bottom = 24.dp),
      ) {
        // Main Photo Carousel — uses ContentScale.Fit ("contain") + product.focusAlignment()
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 12.dp)
              .aspectRatio(0.78f)
              .clip(RoundedCornerShape(22.dp))
              .background(MaterialTheme.colorScheme.surfaceContainerLow)
              .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
        ) {
          HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
          ) { page ->
            CatalogImage(
              url = galleryPhotos.getOrNull(page),
              contentDescription = "${product.displayName()} ${page + 1}",
              contentScale = ContentScale.Fit,
              alignment = product.focusAlignment(),
              modifier =
                Modifier
                  .fillMaxSize()
                  .clickable { galleryPhotos.getOrNull(page)?.let { zoomPhoto = it } },
            )
          }

          if (product.isNew) {
            Surface(
              color = palette.newBadgeContainer,
              shape = RoundedCornerShape(50),
              modifier =
                Modifier
                  .align(Alignment.TopStart)
                  .padding(12.dp),
            ) {
              Text(
                text = strings.newBadge,
                style = MaterialTheme.typography.labelSmall,
                color = palette.newBadgeContent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }

          if (galleryPhotos.size > 1) {
            Surface(
              color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
              shape = RoundedCornerShape(50),
              modifier =
                Modifier
                  .align(Alignment.BottomEnd)
                  .padding(12.dp),
            ) {
              Text(
                text = "${pagerState.currentPage + 1} / ${galleryPhotos.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
        }

        // Thumbnail strip
        if (galleryPhotos.size > 1) {
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            itemsIndexed(galleryPhotos) { index, url ->
              val isSelected = pagerState.currentPage == index
              Box(
                modifier =
                  Modifier
                    .size(width = 58.dp, height = 74.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(
                      width = if (isSelected) 2.dp else 1.dp,
                      color =
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
                      shape = RoundedCornerShape(10.dp),
                    )
                    .clickable {
                      coroutineScope.launch { pagerState.animateScrollToPage(index) }
                    },
              ) {
                CatalogImage(
                  url = url,
                  contentDescription = null,
                  contentScale = ContentScale.Crop,
                  alignment = product.focusAlignment(),
                  modifier = Modifier.fillMaxSize(),
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Product Title, Price & Specs
        Column(
          modifier = Modifier.padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
          ) {
            Text(
              text = product.displayName(),
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground,
              modifier = Modifier.weight(1f),
            )
            if (layout.showPrice) {
              Spacer(modifier = Modifier.width(12.dp))
              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = product.formattedPrice(),
                  style = MaterialTheme.typography.headlineSmall,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.Bold,
                )
                val mrp = product.formattedMrp()
                val disc = product.discountPercent()
                if (mrp.isNotBlank() && disc > 0) {
                  Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = mrp,
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough,
                    )
                    Text(
                      text = "$disc% OFF",
                      style = MaterialTheme.typography.labelMedium,
                      color = Color(0xFF2E7D32),
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }
            }
          }

          if ((layout.showFabric && product.cleanFabric().isNotBlank()) ||
            (layout.showSizes && product.cleanSizes().isNotBlank())
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              if (layout.showFabric && product.cleanFabric().isNotBlank()) {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = MaterialTheme.colorScheme.surfaceContainer,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                  Text(
                    text = "${strings.fabricLabel}: ${product.cleanFabric()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                  )
                }
              }
              if (layout.showSizes && product.cleanSizes().isNotBlank()) {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = MaterialTheme.colorScheme.surfaceContainer,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                  Text(
                    text = "${strings.sizesLabel}: ${product.cleanSizes()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                  )
                }
              }
            }
          }

          HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(vertical = 4.dp),
          )

          // Colour Selector (Max 8 colours) — clicking opens a carousel of all photos of that colour
          if (visibleColors.isNotEmpty()) {
            Text(
              text = strings.selectColour,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onBackground,
              fontWeight = FontWeight.SemiBold,
            )

            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              visibleColors.forEachIndexed { idx, color ->
                val isSelected = selectedColor?.cleanName() == color.cleanName()
                val photoCount = color.allPhotos().size
                val chipContainer by
                  animateColorAsState(
                    targetValue =
                      if (isSelected) MaterialTheme.colorScheme.primaryContainer
                      else MaterialTheme.colorScheme.surfaceContainerLow,
                    animationSpec = tween(220),
                    label = "colour_chip_bg",
                  )
                val chipBorder by
                  animateColorAsState(
                    targetValue =
                      if (isSelected) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.outline,
                    animationSpec = tween(220),
                    label = "colour_chip_border",
                  )
                val chipBorderWidth by
                  animateDpAsState(
                    targetValue = if (isSelected) 2.dp else 1.dp,
                    animationSpec = tween(180),
                    label = "colour_chip_width",
                  )
                Surface(
                  onClick = {
                    selectedColor = color
                    colorConfirmed = true
                  },
                  shape = RoundedCornerShape(50),
                  color = chipContainer,
                  border = BorderStroke(chipBorderWidth, chipBorder),
                  modifier =
                    Modifier
                      .minimumInteractiveComponentSize()
                      .testTag("color_chip_$idx"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Box(
                      modifier =
                        Modifier
                          .size(16.dp)
                          .clip(CircleShape)
                          .background(colorSwatchForName(color.cleanName()))
                          .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                    )
                    Text(
                      text = color.cleanName(),
                      style = MaterialTheme.typography.labelLarge,
                      color =
                        if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurface,
                    )
                    if (photoCount > 0) {
                      Icon(
                        imageVector = Icons.Outlined.Collections,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(4.dp))

          // Set Quantity Stepper (1 - 99)
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text(
                  text = strings.setLabel,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "1 – 99",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Surface(
                  onClick = {
                    if (sets > 1) setsByColor = setsByColor + (selectedColorKey to sets - 1)
                  },
                  shape = CircleShape,
                  color = MaterialTheme.colorScheme.surface,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                  modifier =
                    Modifier
                      .size(48.dp)
                      .testTag("set_minus_button"),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.Filled.Remove,
                      contentDescription = stringResource(R.string.cd_decrease_set),
                    )
                  }
                }

                Text(
                  text = sets.toString(),
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 12.dp),
                )

                Surface(
                  onClick = {
                    if (sets < 99) setsByColor = setsByColor + (selectedColorKey to sets + 1)
                  },
                  shape = CircleShape,
                  color = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                  modifier =
                    Modifier
                      .size(48.dp)
                      .testTag("set_plus_button"),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.Filled.Add,
                      contentDescription = stringResource(R.string.cd_increase_set),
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


  zoomPhoto?.let { url ->
    ZoomablePhotoDialog(
      photoUrl = url,
      title = product.displayName(),
      onDismiss = { zoomPhoto = null },
    )
  }
}

@Composable
private fun ZoomablePhotoDialog(
  photoUrl: String,
  title: String,
  onDismiss: () -> Unit,
) {
  var scale by remember(photoUrl) { mutableStateOf(1f) }
  var offset by remember(photoUrl) { mutableStateOf(Offset.Zero) }

  Dialog(
    onDismissRequest = onDismiss,
    properties =
      DialogProperties(
        usePlatformDefaultWidth = false,
        decorFitsSystemWindows = false,
      ),
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(Color(0xFF0C0908))
          .pointerInput(photoUrl) {
            detectTapGestures(
              onDoubleTap = {
                if (scale > 1.01f) {
                  scale = 1f
                  offset = Offset.Zero
                } else {
                  scale = 2.5f
                }
              },
            )
          },
    ) {
      CatalogImage(
        url = photoUrl,
        contentDescription = title,
        contentScale = ContentScale.Fit,
        modifier =
          Modifier
            .fillMaxSize()
            .graphicsLayer {
              scaleX = scale
              scaleY = scale
              translationX = offset.x
              translationY = offset.y
            }
            .pointerInput(photoUrl) {
              detectTransformGestures { _, pan, zoom, _ ->
                val nextScale = (scale * zoom).coerceIn(1f, 5f)
                if (nextScale <= 1.001f) {
                  scale = 1f
                  offset = Offset.Zero
                } else {
                  val maxX = size.width * (nextScale - 1f) / 2f
                  val maxY = size.height * (nextScale - 1f) / 2f
                  scale = nextScale
                  offset =
                    Offset(
                      x = (offset.x + pan.x).coerceIn(-maxX, maxX),
                      y = (offset.y + pan.y).coerceIn(-maxY, maxY),
                    )
                }
              }
            },
      )

      IconButton(
        onClick = onDismiss,
        modifier =
          Modifier
            .align(Alignment.TopEnd)
            .padding(16.dp)
            .background(Color.Black.copy(alpha = 0.46f), CircleShape),
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = "Close",
          tint = Color.White,
        )
      }

      Surface(
        color = Color.Black.copy(alpha = 0.5f),
        shape = RoundedCornerShape(50),
        modifier =
          Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 28.dp),
      ) {
        Text(
          text = "Pinch to zoom · double tap",
          style = MaterialTheme.typography.labelMedium,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
        )
      }
    }
  }
}
