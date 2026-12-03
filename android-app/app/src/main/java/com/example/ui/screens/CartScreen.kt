package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.AppStrings
import com.example.model.CartItem
import com.example.model.TeamMember
import com.example.model.colorSwatchForName
import com.example.share.ShareCardGenerator
import com.example.ui.CatalogUiState
import com.example.ui.components.CatalogImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
  state: CatalogUiState,
  strings: AppStrings,
  onBack: () -> Unit,
  onUpdateSets: (String, String, Int) -> Unit,
  onRemoveItem: (String, String) -> Unit,
  onClearCart: () -> Unit,
  onSelectSalesman: (TeamMember) -> Unit,
  onSendWhatsApp: () -> Unit,
  onSharePhotoBatch: () -> Unit,
  onNextBatch: () -> Unit,
  onPrevBatch: () -> Unit,
) {
  val orderPreview = remember(state.cartItems) { ShareCardGenerator.buildWhatsAppOrderText(state.cartItems) }

  Scaffold(
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "${strings.cartTitle} (${state.totalCartSets} ${strings.setLabel})",
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("cart_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
            )
          }
        },
        actions = {
          if (state.cartItems.isNotEmpty()) {
            TextButton(
              onClick = onClearCart,
              modifier = Modifier.testTag("clear_cart_button"),
            ) {
              Text(strings.clearCart)
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
      )
    },
  ) { innerPadding ->
    if (state.cartItems.isEmpty()) {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.widthIn(max = 400.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.ShoppingBag,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(56.dp),
          )
          Text(
            text = strings.emptyCartTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = strings.emptyCartSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Button(
            onClick = onBack,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.testTag("browse_catalogue_button"),
          ) {
            Text(strings.browseCatalogue)
          }
        }
      }
      return@Scaffold
    }

    LazyColumn(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .background(MaterialTheme.colorScheme.background),
      contentPadding =
        PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = 12.dp,
          bottom = 28.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      itemsIndexed(
        items = state.cartItems,
        key = { _, item -> "${item.productId}_${item.colorName}" },
      ) { index, item ->
        CartItemCard(
          item = item,
          index = index,
          showPrice = state.meta.layout.showPrice,
          strings = strings,
          onDecrement = {
            if (item.sets > 1) onUpdateSets(item.productId, item.colorName, item.sets - 1)
          },
          onIncrement = {
            if (item.sets < 99) onUpdateSets(item.productId, item.colorName, item.sets + 1)
          },
          onRemove = { onRemoveItem(item.productId, item.colorName) },
        )
      }

      // Total Sets Summary
      item {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.totalSets,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              fontWeight = FontWeight.SemiBold,
            )
            Text(
              text = state.totalCartSets.toString(),
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }

      // Salesman Chooser from meta.team
      if (state.meta.team.isNotEmpty() || state.meta.whatsapp.isNotBlank()) {
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = strings.chooseSalesman,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
              )

              val options =
                state.meta.team.ifEmpty {
                  listOf(TeamMember(name = state.meta.brand.ifBlank { "Sales" }, number = state.meta.whatsapp))
                }

              options.forEachIndexed { idx, member ->
                val isSelected =
                  state.selectedSalesman?.number == member.number &&
                    state.selectedSalesman?.name == member.name

                Surface(
                  onClick = { onSelectSalesman(member) },
                  shape = RoundedCornerShape(12.dp),
                  color =
                    if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    else MaterialTheme.colorScheme.surface,
                  border =
                    BorderStroke(
                      width = if (isSelected) 1.5.dp else 1.dp,
                      color =
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
                    ),
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .testTag("salesman_option_$idx"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    RadioButton(
                      selected = isSelected,
                      onClick = { onSelectSalesman(member) },
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                      Text(
                        text = member.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                      )
                      Text(
                        text = member.number,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Compact WhatsApp Order Preview + Send CTA
      item {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = strings.orderPreview,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.SemiBold,
            )

            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = orderPreview,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(12.dp),
              )
            }

            Button(
              onClick = onSendWhatsApp,
              shape = RoundedCornerShape(14.dp),
              modifier =
                Modifier
                  .fillMaxWidth()
                  .height(50.dp)
                  .testTag("send_whatsapp_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Outlined.Send,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(strings.sendOnWhatsApp)
            }
          }
        }
      }

      // Photo Share Cards (<=10 individual, >10 in 6-photo bundles + Next batch)
      item {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier =
            Modifier
              .fillMaxWidth()
              .navigationBarsPadding(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = strings.sharePhotoCards,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.SemiBold,
            )
            Text(
              text = strings.photoShareHint,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            val totalItems = state.cartItems.size
            if (totalItems <= 10) {
              OutlinedButton(
                onClick = onSharePhotoBatch,
                enabled = !state.isPreparingShare,
                shape = RoundedCornerShape(14.dp),
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("share_cart_photos_button"),
              ) {
                if (state.isPreparingShare) {
                  CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(strings.preparingShare)
                } else {
                  Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(strings.shareAllPhotos(totalItems))
                }
              }
            } else {
              val batchIdx = state.cartShareBatchIndex
              val totalBatches = state.totalCartShareBatches
              val start = batchIdx * 6
              val end = minOf(start + 6, totalItems)
              val batchCount = (end - start).coerceAtLeast(1)

              OutlinedButton(
                onClick = onSharePhotoBatch,
                enabled = !state.isPreparingShare,
                shape = RoundedCornerShape(14.dp),
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("share_cart_photos_button"),
              ) {
                if (state.isPreparingShare) {
                  CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(strings.preparingShare)
                } else {
                  Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(strings.shareBatchButton(batchIdx + 1, totalBatches, batchCount))
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                TextButton(
                  onClick = onPrevBatch,
                  enabled = batchIdx > 0 && !state.isPreparingShare,
                  modifier = Modifier.testTag("prev_batch_button"),
                ) {
                  Text(strings.prevBatch)
                }
                TextButton(
                  onClick = onNextBatch,
                  enabled = batchIdx < totalBatches - 1 && !state.isPreparingShare,
                  modifier = Modifier.testTag("next_batch_button"),
                ) {
                  Text(strings.nextBatch)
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
private fun CartItemCard(
  item: CartItem,
  index: Int,
  showPrice: Boolean,
  strings: AppStrings,
  onDecrement: () -> Unit,
  onIncrement: () -> Unit,
  onRemove: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      val focusAlign =
        when (item.focus.trim().lowercase()) {
          "top" -> Alignment.TopCenter
          "bottom" -> Alignment.BottomCenter
          else -> Alignment.Center
        }
      CatalogImage(
        url = item.photoUrl,
        contentDescription = item.productName,
        contentScale = ContentScale.Fit,
        alignment = focusAlign,
        modifier =
          Modifier
            .size(width = 72.dp, height = 94.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer),
      )

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = item.productName,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(colorSwatchForName(item.colorName))
                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
          )
          Text(
            text = "Colour - ${item.colorName}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        if (showPrice) {
          Text(
            text = item.priceFormatted,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
          )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(
            onClick = onDecrement,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .size(40.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.Remove,
                contentDescription = stringResource(R.string.cd_decrease_set),
                modifier = Modifier.size(16.dp),
              )
            }
          }

          Text(
            text = "${strings.setLabel} - ${item.sets}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp),
          )

          Surface(
            onClick = onIncrement,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .size(40.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(R.string.cd_increase_set),
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }
      }

      IconButton(
        onClick = onRemove,
        modifier = Modifier.testTag("remove_cart_item_$index"),
      ) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = stringResource(R.string.cd_remove_item),
          tint = MaterialTheme.colorScheme.error,
        )
      }
    }
  }
}
