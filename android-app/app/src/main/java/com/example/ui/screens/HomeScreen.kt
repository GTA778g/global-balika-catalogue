package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.model.CatalogLayoutConfig
import com.example.model.CatalogProduct
import com.example.model.UpcomingItem
import com.example.model.colorSwatchForName
import com.example.ui.CatalogUiState
import com.example.ui.PriceRangeFilter
import com.example.ui.UpdatePromptState
import com.example.ui.components.BrandLogo
import com.example.ui.components.CatalogImage
import com.example.ui.theme.LocalBrandPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  state: CatalogUiState,
  strings: AppStrings,
  onSearchChange: (String) -> Unit,
  onSelectFabric: (String?) -> Unit,
  onSelectSize: (String?) -> Unit,
  onSelectPriceRange: (PriceRangeFilter) -> Unit,
  onToggleNewOnly: () -> Unit,
  onClearFilters: () -> Unit,
  onRefresh: () -> Unit,
  onSelectLanguage: (AppLanguage) -> Unit,
  onOpenProduct: (CatalogProduct) -> Unit,
  onOpenCart: () -> Unit,
  onOpenFavorites: () -> Unit = {},
  onToggleFavorite: (String) -> Unit = {},
  onStartAppUpdate: () -> Unit = {},
  onDismissUpdate: () -> Unit = {},
  onOpenUnknownAppsSettings: () -> Unit = {},
  onResumeRecheckInstallPermission: () -> Unit = {},
) {
  val lifecycleOwner = LocalLifecycleOwner.current
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        onResumeRecheckInstallPermission()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  var previewUpcoming by remember { mutableStateOf<UpcomingItem?>(null) }
  var showFabricMenu by remember { mutableStateOf(false) }
  var showSizeMenu by remember { mutableStateOf(false) }
  var showPriceMenu by remember { mutableStateOf(false) }
  var showLangMenu by remember { mutableStateOf(false) }
  var showConnect by remember { mutableStateOf(false) }
  val context = androidx.compose.ui.platform.LocalContext.current

  val palette = LocalBrandPalette.current
  val hasActiveFilters =
    state.searchQuery.isNotBlank() ||
      state.selectedFabric != null ||
      state.selectedSize != null ||
      state.priceRange != PriceRangeFilter.ALL ||
      state.newOnly

  Scaffold(
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    bottomBar = {
      AnimatedVisibility(
        visible = state.cartItems.isNotEmpty(),
        enter = slideInVertically(tween(260)) { fullHeight -> fullHeight } + fadeIn(tween(200)),
        exit = slideOutVertically(tween(200)) { fullHeight -> fullHeight } + fadeOut(tween(160)),
      ) {
        StickyCartBar(
          itemCount = state.cartItems.size,
          totalSets = state.totalCartSets,
          strings = strings,
          onOpenCart = onOpenCart,
        )
      }
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .background(MaterialTheme.colorScheme.background),
    ) {
      // Top Brand Header
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .background(
                Brush.verticalGradient(
                  listOf(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.07f),
                    MaterialTheme.colorScheme.surface,
                    MaterialTheme.colorScheme.surface,
                  ),
                )
              )
              .statusBarsPadding()
              .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier
                  .clip(RoundedCornerShape(16.dp))
                  .clickable { showConnect = true }
                  .testTag("brand_connect_button"),
            ) {
              BrandLogo(meta = state.meta)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = state.meta.brand.ifBlank { stringResource(R.string.app_name) },
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              val taglineText =
                state.meta.tagline.ifBlank { stringResource(R.string.brand_tagline_default) }
              Text(
                text = taglineText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            // Language switcher
            Box {
              IconButton(
                onClick = { showLangMenu = true },
                modifier = Modifier.testTag("language_button"),
              ) {
                Icon(
                  imageVector = Icons.Outlined.Language,
                  contentDescription = "Language",
                  tint = MaterialTheme.colorScheme.onSurface,
                )
              }
              DropdownMenu(
                expanded = showLangMenu,
                onDismissRequest = { showLangMenu = false },
              ) {
                DropdownMenuItem(
                  text = { Text("English") },
                  onClick = {
                    onSelectLanguage(AppLanguage.ENGLISH)
                    showLangMenu = false
                  },
                )
                DropdownMenuItem(
                  text = { Text("Hinglish") },
                  onClick = {
                    onSelectLanguage(AppLanguage.HINGLISH)
                    showLangMenu = false
                  },
                )
                DropdownMenuItem(
                  text = { Text("हिन्दी (Hindi)") },
                  onClick = {
                    onSelectLanguage(AppLanguage.HINDI)
                    showLangMenu = false
                  },
                )
              }
            }

            IconButton(
              onClick = onRefresh,
              modifier = Modifier.testTag("refresh_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Refresh,
                contentDescription = strings.refresh,
                tint = MaterialTheme.colorScheme.primary,
              )
            }

            IconButton(
              onClick = onOpenFavorites,
              modifier = Modifier.testTag("header_favorites_button"),
            ) {
              BadgedBox(
                badge = {
                  if (state.favoriteIds.isNotEmpty()) {
                    Badge(
                      containerColor = MaterialTheme.colorScheme.secondary,
                      contentColor = MaterialTheme.colorScheme.onSecondary,
                    ) { Text(text = state.favoriteIds.size.toString()) }
                  }
                },
              ) {
                Icon(
                  imageVector = if (state.favoriteIds.isNotEmpty()) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                  contentDescription = "Favorites",
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
            }

            IconButton(
              onClick = onOpenCart,
              modifier = Modifier.testTag("header_cart_button"),
            ) {
              BadgedBox(
                badge = {
                  if (state.totalCartSets > 0) {
                    Badge(
                      containerColor = MaterialTheme.colorScheme.primary,
                      contentColor = MaterialTheme.colorScheme.onPrimary,
                    ) {
                      Text(text = state.totalCartSets.toString())
                    }
                  }
                },
              ) {
                Icon(
                  imageVector = Icons.Outlined.ShoppingBag,
                  contentDescription = strings.viewCart,
                  tint = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Live / Offline status chip + last updated timestamp + count
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              val chipBg =
                if (state.isOffline) palette.offlineChipContainer else palette.liveChipContainer
              val chipFg =
                if (state.isOffline) palette.offlineChipContent else palette.liveChipContent

              Surface(
                shape = RoundedCornerShape(50),
                color = chipBg,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = if (state.isOffline) Icons.Outlined.CloudOff else Icons.Outlined.Wifi,
                    contentDescription = null,
                    tint = chipFg,
                    modifier = Modifier.size(14.dp),
                  )
                  Text(
                    text = if (state.isOffline) strings.offlineChip else strings.liveCatalogue,
                    style = MaterialTheme.typography.labelSmall,
                    color = chipFg,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }

              if (state.isOffline) {
                Surface(
                  onClick = onRefresh,
                  shape = RoundedCornerShape(50),
                  color = MaterialTheme.colorScheme.primaryContainer,
                  modifier = Modifier.testTag("offline_retry_button"),
                ) {
                  Text(
                    text = strings.retry,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
              }

              if (state.lastUpdatedLabel.isNotBlank()) {
                Text(
                  text = "${strings.updatedLabel}: ${state.lastUpdatedLabel}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            if (state.allProducts.isNotEmpty()) {
              Text(
                text = strings.designsCount(state.filteredProducts.size),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
      }

      GoldShimmerDivider()

      AnimatedVisibility(
        visible = state.updatePrompt.shouldShowBanner,
        enter = fadeIn(tween(220)) + slideInVertically(tween(260)) { height -> -height / 4 },
        exit = fadeOut(tween(160)) + slideOutVertically(tween(200)) { height -> -height / 6 },
      ) {
        UpdateAvailableBanner(
          prompt = state.updatePrompt,
          strings = strings,
          onUpdateClick = onStartAppUpdate,
          onDismissClick = onDismissUpdate,
          onOpenSettingsClick = onOpenUnknownAppsSettings,
        )
      }

      when {
        state.isInitialLoading && state.allProducts.isEmpty() -> {
          Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
              Text(
                text = strings.loadingCatalogue,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        state.errorMessage != null && state.allProducts.isEmpty() -> {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(24.dp),
            contentAlignment = Alignment.Center,
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(12.dp),
              modifier = Modifier.widthIn(max = 420.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp),
              )
              Text(
                text = strings.errorLoadingTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
              )
              Text(
                text = state.errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Button(
                onClick = onRefresh,
                modifier = Modifier.testTag("retry_catalogue_button"),
              ) {
                Text(strings.retry)
              }
            }
          }
        }

        else -> {
          val layout = state.meta.layout
          val gridColumns =
            when (layout.resolvedGridColumns()) {
              1 -> GridCells.Fixed(1)
              3 -> GridCells.Fixed(3)
              else -> GridCells.Adaptive(minSize = 165.dp)
            }
          PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize(),
          ) {
            LazyVerticalGrid(
              columns = gridColumns,
              contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 28.dp),
              horizontalArrangement = Arrangement.spacedBy(if (layout.isCompactCard()) 8.dp else 12.dp),
              verticalArrangement = Arrangement.spacedBy(if (layout.isCompactCard()) 10.dp else 14.dp),
              modifier = Modifier.fillMaxSize(),
            ) {
              // Search & Filter controls
              item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                      Text(
                        text = strings.searchHint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    },
                    leadingIcon = {
                      Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = stringResource(R.string.cd_search),
                      )
                    },
                    trailingIcon = {
                      if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                          Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.cd_clear_search),
                          )
                        }
                      }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors =
                      OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                      ),
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .testTag("search_input"),
                  )

                  // Filter Chips Row
                  Row(
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    FilterChip(
                      selected = state.newOnly,
                      onClick = onToggleNewOnly,
                      label = { Text(strings.newOnly) },
                      leadingIcon = {
                        Icon(
                          imageVector = Icons.Outlined.AutoAwesome,
                          contentDescription = null,
                          modifier = Modifier.size(16.dp),
                        )
                      },
                      modifier = Modifier.testTag("filter_new_chip"),
                    )

                    // Fabric Dropdown Chip
                    Box {
                      FilterChip(
                        selected = state.selectedFabric != null,
                        onClick = { showFabricMenu = true },
                        label = {
                          Text(state.selectedFabric ?: strings.allFabrics)
                        },
                        leadingIcon = {
                          Icon(
                            imageVector = Icons.Outlined.FilterList,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                          )
                        },
                        modifier = Modifier.testTag("filter_fabric_chip"),
                      )
                      DropdownMenu(
                        expanded = showFabricMenu,
                        onDismissRequest = { showFabricMenu = false },
                      ) {
                        DropdownMenuItem(
                          text = { Text(strings.allFabrics) },
                          onClick = {
                            onSelectFabric(null)
                            showFabricMenu = false
                          },
                        )
                        state.availableFabrics.forEach { fabric ->
                          DropdownMenuItem(
                            text = { Text(fabric) },
                            onClick = {
                              onSelectFabric(fabric)
                              showFabricMenu = false
                            },
                          )
                        }
                      }
                    }

                    // Size Dropdown Chip
                    Box {
                      FilterChip(
                        selected = state.selectedSize != null,
                        onClick = { showSizeMenu = true },
                        label = {
                          Text(state.selectedSize ?: strings.allSizes)
                        },
                        modifier = Modifier.testTag("filter_size_chip"),
                      )
                      DropdownMenu(
                        expanded = showSizeMenu,
                        onDismissRequest = { showSizeMenu = false },
                      ) {
                        DropdownMenuItem(
                          text = { Text(strings.allSizes) },
                          onClick = {
                            onSelectSize(null)
                            showSizeMenu = false
                          },
                        )
                        state.availableSizes.forEach { size ->
                          DropdownMenuItem(
                            text = { Text(size) },
                            onClick = {
                              onSelectSize(size)
                              showSizeMenu = false
                            },
                          )
                        }
                      }
                    }

                    // Price Range Dropdown Chip
                    Box {
                      val priceLabel =
                        when (state.priceRange) {
                          PriceRangeFilter.ALL -> strings.priceAll
                          PriceRangeFilter.UNDER_1000 -> strings.priceUnder1000
                          PriceRangeFilter.BETWEEN_1000_2000 -> strings.price1000To2000
                          PriceRangeFilter.ABOVE_2000 -> strings.priceAbove2000
                        }
                      FilterChip(
                        selected = state.priceRange != PriceRangeFilter.ALL,
                        onClick = { showPriceMenu = true },
                        label = { Text(priceLabel) },
                        colors =
                          FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                          ),
                        modifier = Modifier.testTag("filter_price_chip"),
                      )
                      DropdownMenu(
                        expanded = showPriceMenu,
                        onDismissRequest = { showPriceMenu = false },
                      ) {
                        DropdownMenuItem(
                          text = { Text(strings.priceAll) },
                          onClick = {
                            onSelectPriceRange(PriceRangeFilter.ALL)
                            showPriceMenu = false
                          },
                        )
                        DropdownMenuItem(
                          text = { Text(strings.priceUnder1000) },
                          onClick = {
                            onSelectPriceRange(PriceRangeFilter.UNDER_1000)
                            showPriceMenu = false
                          },
                        )
                        DropdownMenuItem(
                          text = { Text(strings.price1000To2000) },
                          onClick = {
                            onSelectPriceRange(PriceRangeFilter.BETWEEN_1000_2000)
                            showPriceMenu = false
                          },
                        )
                        DropdownMenuItem(
                          text = { Text(strings.priceAbove2000) },
                          onClick = {
                            onSelectPriceRange(PriceRangeFilter.ABOVE_2000)
                            showPriceMenu = false
                          },
                        )
                      }
                    }

                    if (hasActiveFilters) {
                      TextButton(
                        onClick = onClearFilters,
                        modifier = Modifier.testTag("clear_filters_button"),
                      ) {
                        Text(strings.clearFilters)
                      }
                    }
                  }
                }
              }

              val sectionOrder = layout.resolvedSectionOrder()
              sectionOrder.forEach { section ->
                when (section) {
                  "catalogue" -> {
                    if (state.filteredProducts.isEmpty()) {
                      item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(
                          modifier =
                            Modifier
                              .fillMaxWidth()
                              .padding(vertical = 40.dp, horizontal = 16.dp),
                          horizontalAlignment = Alignment.CenterHorizontally,
                          verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                          Text(
                            text = strings.noResultsTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                          )
                          Text(
                            text = strings.noResultsSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                          if (hasActiveFilters) {
                            OutlinedButton(onClick = onClearFilters) {
                              Text(strings.clearFilters)
                            }
                          }
                        }
                      }
                    } else {
                      itemsIndexed(
                        items = state.filteredProducts,
                        key = { idx, product -> "${product.id}_$idx" },
                      ) { _, product ->
                        ProductGridCard(
                          product = product,
                          layout = layout,
                          newBadgeText = strings.newBadge,
                          isFavorite = state.favoriteIds.contains(product.id),
                          onClick = { onOpenProduct(product) },
                          onToggleFavorite = { onToggleFavorite(product.id) },
                        )
                      }
                    }
                  }
                  "upcoming" -> {
                    if (layout.showUpcoming && state.upcomingItems.isNotEmpty()) {
                      item(span = { GridItemSpan(maxLineSpan) }) {
                        UpcomingSection(
                          items = state.upcomingItems,
                          strings = strings,
                          onTapItem = { previewUpcoming = it },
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
    }
  }

  previewUpcoming?.let { item ->
    UpcomingPreviewDialog(
      item = item,
      onDismiss = { previewUpcoming = null },
    )
  }

  if (showConnect) {
    ConnectPopup(
      meta = state.meta,
      onDismiss = { showConnect = false },
      onOpenUrl = { url ->
        runCatching {
          context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)))
        }.onFailure {
          android.widget.Toast.makeText(context, "Could not open link", android.widget.Toast.LENGTH_SHORT).show()
        }
      },
      onOpenWhatsApp = { number, name ->
        val digits = number.filter { it.isDigit() }
        val phone = when {
          digits.length == 10 -> "91$digits"
          digits.length == 11 && digits.startsWith("0") -> "91${digits.drop(1)}"
          else -> digits
        }
        if (phone.isBlank()) {
          android.widget.Toast.makeText(context, "Number not available", android.widget.Toast.LENGTH_SHORT).show()
        } else {
          val text = java.net.URLEncoder.encode("Hello $name, mujhe Global Balika catalogue se order karna hai.", "UTF-8")
          val url = "https://wa.me/$phone?text=$text"
          runCatching {
            context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url)))
          }.onFailure {
            android.widget.Toast.makeText(context, "WhatsApp not available", android.widget.Toast.LENGTH_SHORT).show()
          }
        }
      },
    )
  }
}

@Composable
private fun ConnectPopup(
  meta: com.example.model.CatalogMeta,
  onDismiss: () -> Unit,
  onOpenUrl: (String) -> Unit,
  onOpenWhatsApp: (number: String, name: String) -> Unit,
) {
  val palette = LocalBrandPalette.current
  val instaUrl = "https://www.instagram.com/globalbalika/?utm_source=ig_web_button_share_sheet"
  val fbUrl = "https://www.facebook.com/profile.php?id=61578072204866"
  val salesmen = meta.team.ifEmpty {
    if (meta.whatsapp.isNotBlank()) listOf(com.example.model.TeamMember(name = meta.brand.ifBlank { "Sales" }, number = meta.whatsapp))
    else emptyList()
  }

  Dialog(onDismissRequest = onDismiss) {
    val infinite = rememberInfiniteTransition(label = "connect_glow")
    val glow by infinite.animateFloat(
      initialValue = 0.7f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
      label = "glow",
    )
    val spin by infinite.animateFloat(
      initialValue = -2f,
      targetValue = 2f,
      animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Reverse),
      label = "spin",
    )

    Surface(
      shape = RoundedCornerShape(28.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 6.dp,
      border = BorderStroke(1.5.dp, palette.goldAccent.copy(alpha = glow)),
      modifier = Modifier
        .fillMaxWidth()
        .graphicsLayer { rotationZ = spin * 0.25f },
    ) {
      Column(
        modifier = Modifier
          .background(
            Brush.verticalGradient(
              listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                MaterialTheme.colorScheme.surface,
                palette.goldAccent.copy(alpha = 0.08f),
              )
            )
          )
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Connect with Global Balika",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Order / follow / message — ek jagah",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Outlined.Close, contentDescription = "Close")
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          ConnectSocialCard(
            label = "Instagram",
            iconRes = com.example.R.drawable.ic_instagram,
            bg = Color(0xFFFCE4EC),
            iconBg = Color.White,
            modifier = Modifier.weight(1f),
            onClick = { onOpenUrl(instaUrl) },
          )
          ConnectSocialCard(
            label = "Facebook",
            iconRes = com.example.R.drawable.ic_facebook,
            bg = Color(0xFFE7F0FF),
            iconBg = Color.White,
            modifier = Modifier.weight(1f),
            onClick = { onOpenUrl(fbUrl) },
          )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Text(
          text = "WhatsApp Salesman",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "Kisi bhi salesman ko direct WhatsApp message karein",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (salesmen.isEmpty()) {
          Text(
            text = "Salesman number abhi available nahi hai.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            salesmen.forEachIndexed { index, member ->
              val pulse = rememberInfiniteTransition(label = "wa_$index")
              val scale by pulse.animateFloat(
                initialValue = 1f,
                targetValue = 1.02f,
                animationSpec = infiniteRepeatable(tween(700 + (index * 120), easing = LinearEasing), RepeatMode.Reverse),
                label = "pulse_$index",
              )
              Surface(
                onClick = { onOpenWhatsApp(member.number, member.name) },
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF25D366).copy(alpha = 0.10f),
                border = BorderStroke(1.dp, Color(0xFF25D366).copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth().graphicsLayer { scaleX = scale; scaleY = scale },
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(44.dp)) {
                    androidx.compose.foundation.Image(
                      painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.ic_whatsapp),
                      contentDescription = "WhatsApp",
                      modifier = Modifier.padding(2.dp).size(40.dp),
                    )
                  }
                  Spacer(Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(member.name.ifBlank { "Salesman ${index + 1}" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(member.number, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                  Text("Chat", color = Color(0xFF128C7E), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ConnectSocialCard(
  label: String,
  iconRes: Int,
  bg: Color,
  iconBg: Color,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  val interaction = remember { MutableInteractionSource() }
  val pressed by interaction.collectIsPressedAsState()
  val scale by animateFloatAsState(if (pressed) 0.94f else 1f, label = "social_scale")
  Surface(
    onClick = onClick,
    interactionSource = interaction,
    shape = RoundedCornerShape(20.dp),
    color = bg,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
    modifier = modifier.graphicsLayer { scaleX = scale; scaleY = scale },
  ) {
    Column(
      modifier = Modifier.padding(vertical = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(shape = CircleShape, color = iconBg, shadowElevation = 2.dp, modifier = Modifier.size(58.dp)) {
        androidx.compose.foundation.Image(
          painter = androidx.compose.ui.res.painterResource(id = iconRes),
          contentDescription = label,
          modifier = Modifier.padding(4.dp).fillMaxSize(),
        )
      }
      Text(label, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
    }
  }
}

@Composable
private fun UpdateAvailableBanner(
  prompt: UpdatePromptState,
  strings: AppStrings,
  onUpdateClick: () -> Unit,
  onDismissClick: () -> Unit,
  onOpenSettingsClick: () -> Unit,
) {
  val remote = prompt.remoteVersion ?: return
  Card(
    shape = RoundedCornerShape(16.dp),
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
      ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier =
      Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 8.dp)
        .testTag("update_available_banner"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.SystemUpdate,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
        Column(modifier = Modifier.weight(1f)) {
          val versionTag =
            if (remote.versionName.isNotBlank()) "v${remote.versionName}"
            else "v${remote.versionCode}"
          Text(
            text = "${strings.updateAvailable} ($versionTag)",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            fontWeight = FontWeight.Bold,
          )
          if (remote.changelog.isNotBlank()) {
            Text(
              text = remote.changelog,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
            )
          }
        }
      }

      if (prompt.isDownloading) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          if (prompt.downloadPercent > 0) {
            LinearProgressIndicator(
              progress = { prompt.downloadPercent / 100f },
              modifier = Modifier.fillMaxWidth(),
            )
          } else {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
          }
          Text(
            text = strings.downloadingUpdate(prompt.downloadPercent),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
          )
        }
      }

      if (prompt.needsUnknownAppsPermission) {
        Text(
          text = "${strings.allowUnknownAppsTitle}: ${strings.allowUnknownAppsBody}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }

      prompt.errorMessage?.let { err ->
        Text(
          text = err,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.error,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TextButton(
          onClick = onDismissClick,
          enabled = !prompt.isDownloading,
          modifier = Modifier.testTag("update_later_button"),
        ) {
          Text(strings.laterButton)
        }
        Spacer(modifier = Modifier.width(8.dp))
        if (prompt.needsUnknownAppsPermission) {
          Button(
            onClick = onOpenSettingsClick,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("update_open_settings_button"),
          ) {
            Text(strings.openSettingsButton)
          }
        } else {
          Button(
            onClick = onUpdateClick,
            enabled = !prompt.isDownloading,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("update_now_button"),
          ) {
            Text(
              if (prompt.readyApkFile != null) strings.installUpdateButton
              else strings.updateButton,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ProductGridCard(
  product: CatalogProduct,
  layout: CatalogLayoutConfig,
  newBadgeText: String,
  isFavorite: Boolean = false,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit = {},
) {
  val palette = LocalBrandPalette.current
  val visibleColors = remember(product.id, product.colors) { product.visibleColors() }
  val isCompact = layout.isCompactCard()
  val imageRatio = if (isCompact) 0.85f else 0.75f
  val contentPadH = if (isCompact) 9.dp else 12.dp
  val contentPadV = if (isCompact) 7.dp else 10.dp
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val cardScale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.975f else 1f,
      animationSpec = tween(120),
      label = "product_card_press",
    )

  Card(
    onClick = onClick,
    interactionSource = interactionSource,
    shape = RoundedCornerShape(if (isCompact) 14.dp else 18.dp),
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
      ),
    border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.42f)),
    modifier =
      Modifier
        .fillMaxWidth()
        .graphicsLayer {
          scaleX = cardScale
          scaleY = cardScale
        }
        .testTag("product_card_${product.id}"),
  ) {
    Column {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .aspectRatio(imageRatio)
            .clip(RoundedCornerShape(topStart = if (isCompact) 14.dp else 18.dp, topEnd = if (isCompact) 14.dp else 18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer),
      ) {
        CatalogImage(
          url = product.primaryPhoto(),
          contentDescription = product.displayName(),
          contentScale = ContentScale.Fit,
          alignment = product.focusAlignment(),
          modifier = Modifier.fillMaxSize(),
        )

        if (product.isNew) {
          Surface(
            color = palette.newBadgeContainer,
            shape = RoundedCornerShape(50),
            modifier =
              Modifier
                .align(Alignment.TopStart)
                .padding(8.dp),
          ) {
            Text(
              text = newBadgeText,
              style = MaterialTheme.typography.labelSmall,
              color = palette.newBadgeContent,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }

        Surface(
          onClick = onToggleFavorite,
          shape = CircleShape,
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
          shadowElevation = 2.dp,
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(8.dp)
            .size(32.dp),
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(
              imageVector = if (isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = "Favorite",
              tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      Column(
        modifier = Modifier.padding(horizontal = contentPadH, vertical = contentPadV),
        verticalArrangement = Arrangement.spacedBy(if (isCompact) 2.dp else 4.dp),
      ) {
        Text(
          text = product.displayName(),
          style = if (isCompact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        if (layout.showPrice || (layout.showSizes && product.cleanSizes().isNotBlank())) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (layout.showPrice) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                  text = product.formattedPrice(),
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.Bold,
                )
                val mrp = product.formattedMrp()
                val disc = product.discountPercent()
                if (mrp.isNotBlank() && disc > 0) {
                  Text(
                    text = mrp,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough,
                  )
                  Text(
                    text = "$disc% off",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            } else {
              Spacer(modifier = Modifier.width(1.dp))
            }

            if (layout.showSizes && product.cleanSizes().isNotBlank()) {
              Text(
                text = product.cleanSizes(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
              )
            }
          }
        }

        if (layout.showFabric && product.cleanFabric().isNotBlank()) {
          Text(
            text = product.cleanFabric(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        if (visibleColors.isNotEmpty()) {
          Spacer(modifier = Modifier.height(2.dp))
          Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            visibleColors.forEach { color ->
              Box(
                modifier =
                  Modifier
                    .size(if (isCompact) 11.dp else 14.dp)
                    .clip(CircleShape)
                    .background(colorSwatchForName(color.cleanName()))
                    .border(
                      1.dp,
                      MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                      CircleShape,
                    ),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun UpcomingSection(
  items: List<UpcomingItem>,
  strings: AppStrings,
  onTapItem: (UpcomingItem) -> Unit,
) {
  val palette = LocalBrandPalette.current
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .padding(top = 14.dp, bottom = 8.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

    Column(modifier = Modifier.padding(top = 6.dp)) {
      Text(
        text = strings.comingSoonTitle,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = strings.comingSoonSubtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      itemsIndexed(items, key = { idx, item -> "${item.id}_$idx" }) { _, upcoming ->
        Card(
          onClick = { onTapItem(upcoming) },
          shape = RoundedCornerShape(16.dp),
          colors =
            CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
          border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.45f)),
          modifier =
            Modifier
              .width(156.dp)
              .testTag("upcoming_card_${upcoming.id}"),
        ) {
          Column {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .aspectRatio(0.8f),
            ) {
              CatalogImage(
                url = upcoming.safePhotos().firstOrNull(),
                contentDescription = upcoming.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
              Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.88f),
                shape = RoundedCornerShape(50),
                modifier =
                  Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp),
              ) {
                Text(
                  text = upcoming.name.ifBlank { strings.comingSoonTitle },
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun UpcomingPreviewDialog(
  item: UpcomingItem,
  onDismiss: () -> Unit,
) {
  val photos = remember(item.id) { item.safePhotos() }
  val pagerState = rememberPagerState(pageCount = { maxOf(1, photos.size) })

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surface,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = item.name.ifBlank { "Coming Soon" },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
          )
          IconButton(onClick = onDismiss) {
            Icon(imageVector = Icons.Outlined.Close, contentDescription = "Close")
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalPager(
          state = pagerState,
          modifier =
            Modifier
              .fillMaxWidth()
              .aspectRatio(0.75f)
              .clip(RoundedCornerShape(16.dp))
              .background(MaterialTheme.colorScheme.surfaceContainer),
        ) { page ->
          CatalogImage(
            url = photos.getOrNull(page),
            contentDescription = item.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
          )
        }
      }
    }
  }
}

@Composable
private fun GoldShimmerDivider() {
  val palette = LocalBrandPalette.current
  val transition = rememberInfiniteTransition(label = "gold_line")
  val shift by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 2600, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "gold_line_shift",
    )
  val startX = shift * 1200f - 400f
  val brush =
    Brush.horizontalGradient(
      colors =
        listOf(
          palette.goldAccent.copy(alpha = 0.05f),
          palette.goldAccent.copy(alpha = 0.9f),
          palette.goldAccent.copy(alpha = 0.05f),
        ),
      startX = startX,
      endX = startX + 420f,
    )
  Box(
    modifier =
      Modifier
        .fillMaxWidth()
        .height(2.dp)
        .background(brush),
  )
}

@Composable
private fun StickyCartBar(
  itemCount: Int,
  totalSets: Int,
  strings: AppStrings,
  onOpenCart: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.primary,
    contentColor = MaterialTheme.colorScheme.onPrimary,
    tonalElevation = 6.dp,
    modifier =
      Modifier
        .fillMaxWidth()
        .clickable(onClick = onOpenCart)
        .testTag("sticky_view_cart_button"),
  ) {
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 18.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.ShoppingBag,
          contentDescription = null,
        )
        Column {
          Text(
            text = "${strings.totalSets}: $totalSets",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "$itemCount ${if (itemCount == 1) "style" else "styles"} selected",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.onPrimary,
        contentColor = MaterialTheme.colorScheme.primary,
      ) {
        Text(
          text = strings.viewCart,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
      }
    }
  }
}
