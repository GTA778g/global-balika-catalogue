package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.AppStrings
import com.example.model.CatalogLayoutConfig
import com.example.model.CatalogProduct
import com.example.model.ProductColor
import com.example.model.colorSwatchForName
import com.example.ui.components.CatalogImage
import com.example.ui.theme.LocalBrandPalette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductDetailScreen(
  product: CatalogProduct?,
  layout: CatalogLayoutConfig = CatalogLayoutConfig(),
  totalCartSets: Int,
  isPreparingShare: Boolean,
  strings: AppStrings,
  onBack: () -> Unit,
  onAddToCart: (CatalogProduct, ProductColor?, Int) -> Unit,
  onShareLook: (CatalogProduct, ProductColor?) -> Unit,
  onOpenCart: () -> Unit,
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
  var sets by remember(product.id) { mutableIntStateOf(1) }
  var activeColorCarousel by remember(product.id) { mutableStateOf<ProductColor?>(null) }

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
  val snackbarHostState = remember { SnackbarHostState() }
  val context = LocalContext.current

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
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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
                coroutineScope.launch {
                  val colourSuffix = addColor?.cleanName()?.let { " · $it" }.orEmpty()
                  val res =
                    snackbarHostState.showSnackbar(
                      message = "${strings.addedToCart}$colourSuffix (${sets} ${strings.setLabel})",
                      actionLabel = strings.viewCart,
                    )
                  if (res == SnackbarResult.ActionPerformed) {
                    onOpenCart()
                  }
                }
              },
              shape = RoundedCornerShape(14.dp),
              modifier =
                Modifier
                  .weight(1.1f)
                  .height(50.dp)
                  .testTag("add_to_cart_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.ShoppingBag,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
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
              modifier = Modifier.fillMaxSize(),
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
              Text(
                text = product.formattedPrice(),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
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
                  onClick = { activeColorCarousel = color },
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
                  onClick = { if (sets > 1) sets-- },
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
                  onClick = { if (sets < 99) sets++ },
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

  // Colour Photo Carousel Sheet (opens whenever a colour is clicked)
  activeColorCarousel?.let { tappedColor ->
    val colorPhotos = remember(product.id, tappedColor.cleanName()) { product.photosForColor(tappedColor) }
    val colorPagerState = rememberPagerState(pageCount = { maxOf(1, colorPhotos.size) })
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
      onDismissRequest = { activeColorCarousel = null },
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface,
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .navigationBarsPadding()
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(colorSwatchForName(tappedColor.cleanName()))
                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
          )
          Text(
            text = strings.colourPhotosTitle(tappedColor.cleanName()),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
          )
        }

        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .aspectRatio(0.82f)
              .clip(RoundedCornerShape(18.dp))
              .background(MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
          HorizontalPager(
            state = colorPagerState,
            modifier = Modifier.fillMaxSize(),
          ) { page ->
            CatalogImage(
              url = colorPhotos.getOrNull(page),
              contentDescription = "${product.displayName()} ${tappedColor.cleanName()}",
              contentScale = ContentScale.Fit,
              alignment = product.focusAlignment(),
              modifier = Modifier.fillMaxSize(),
            )
          }

          if (colorPhotos.size > 1) {
            Surface(
              color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
              shape = RoundedCornerShape(50),
              modifier =
                Modifier
                  .align(Alignment.BottomEnd)
                  .padding(12.dp),
            ) {
              Text(
                text = "${colorPagerState.currentPage + 1} / ${colorPhotos.size}",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
        }

        if (colorPhotos.size > 1) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            repeat(colorPhotos.size) { dotIdx ->
              val active = colorPagerState.currentPage == dotIdx
              val dotSize by
                animateDpAsState(
                  targetValue = if (active) 8.dp else 6.dp,
                  animationSpec = tween(180),
                  label = "colour_dot_size",
                )
              val dotColor by
                animateColorAsState(
                  targetValue =
                    if (active) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant,
                  animationSpec = tween(180),
                  label = "colour_dot_colour",
                )
              Box(
                modifier =
                  Modifier
                    .padding(horizontal = 3.dp)
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(dotColor),
              )
            }
          }
        }

        Button(
          onClick = {
            selectedColor = tappedColor
            colorConfirmed = true
            activeColorCarousel = null
          },
          shape = RoundedCornerShape(14.dp),
          modifier =
            Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("select_color_from_sheet_button"),
        ) {
          Text(strings.useThisColour)
        }
      }
    }
  }
}
