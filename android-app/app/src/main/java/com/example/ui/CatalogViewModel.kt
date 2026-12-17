package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.CatalogRepository
import com.example.i18n.AppLanguage
import com.example.model.AppVersionInfo
import com.example.model.CartItem
import com.example.model.CatalogMeta
import com.example.model.CatalogProduct
import com.example.model.CatalogResponse
import com.example.model.ProductColor
import com.example.model.TeamMember
import com.example.model.UpcomingItem
import com.example.share.ShareCardGenerator
import com.example.ui.theme.BrandPalette
import com.example.ui.theme.CatalogThemeStyle
import com.example.ui.theme.paletteFor
import com.example.update.ApkDownloadProgress
import com.example.update.AppUpdateManager
import com.example.update.CatalogAlerts
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class PriceRangeFilter {
  ALL,
  UNDER_1000,
  BETWEEN_1000_2000,
  ABOVE_2000,
}

data class UpdatePromptState(
  val remoteVersion: AppVersionInfo? = null,
  val isDismissed: Boolean = false,
  val isDownloading: Boolean = false,
  val downloadPercent: Int = 0,
  val readyApkFile: File? = null,
  val needsUnknownAppsPermission: Boolean = false,
  val errorMessage: String? = null,
) {
  val shouldShowBanner: Boolean
    get() = remoteVersion != null && !isDismissed
}

data class CatalogUiState(
  val isInitialLoading: Boolean = true,
  val isRefreshing: Boolean = false,
  val isOffline: Boolean = false,
  val errorMessage: String? = null,
  val lastUpdatedLabel: String = "",
  val meta: CatalogMeta = CatalogMeta(),
  val allProducts: List<CatalogProduct> = emptyList(),
  val filteredProducts: List<CatalogProduct> = emptyList(),
  val upcomingItems: List<UpcomingItem> = emptyList(),
  val availableFabrics: List<String> = emptyList(),
  val availableSizes: List<String> = emptyList(),
  val searchQuery: String = "",
  val selectedFabric: String? = null,
  val selectedSize: String? = null,
  val priceRange: PriceRangeFilter = PriceRangeFilter.ALL,
  val newOnly: Boolean = false,
  val cartItems: List<CartItem> = emptyList(),
  val totalCartSets: Int = 0,
  val selectedSalesman: TeamMember? = null,
  val languageOverride: AppLanguage? = null,
  val isPreparingShare: Boolean = false,
  val cartShareBatchIndex: Int = 0,
  val toastMessage: String? = null,
  val updatePrompt: UpdatePromptState = UpdatePromptState(),
  val favoriteIds: Set<String> = emptySet(),
) {
  val activeLanguage: AppLanguage
    get() = languageOverride ?: AppLanguage.fromMeta(meta.effectiveLangRaw())

  val totalCartShareBatches: Int
    get() =
      if (cartItems.size <= 10) {
        if (cartItems.isEmpty()) 0 else 1
      } else {
        (cartItems.size + 5) / 6
      }
}

class CatalogViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = CatalogRepository(application)
  private val updateManager = AppUpdateManager(application)

  private data class FilterCriteria(
    val query: String,
    val fabric: String?,
    val size: String?,
    val priceRange: PriceRangeFilter,
    val newOnly: Boolean,
  )

  private val catalogFlow = MutableStateFlow(CatalogResponse())
  private val loadingFlow = MutableStateFlow(true)
  private val refreshingFlow = MutableStateFlow(false)
  private val offlineFlow = MutableStateFlow(false)
  private val errorFlow = MutableStateFlow<String?>(null)
  private val lastUpdatedMillisFlow = MutableStateFlow(0L)

  private val filtersFlow =
    MutableStateFlow(
      FilterCriteria(
        query = "",
        fabric = null,
        size = null,
        priceRange = PriceRangeFilter.ALL,
        newOnly = false,
      )
    )

  private val cartFlow = MutableStateFlow(repository.loadCart())
  private val selectedSalesmanFlow = MutableStateFlow<TeamMember?>(null)
  private val languageOverrideFlow = MutableStateFlow<AppLanguage?>(null)
  private val preparingShareFlow = MutableStateFlow(false)
  private val cartShareBatchIndexFlow = MutableStateFlow(0)
  private val toastFlow = MutableStateFlow<String?>(null)
  private val updatePromptFlow = MutableStateFlow(UpdatePromptState())
  private val favoriteIdsFlow = MutableStateFlow(repository.loadFavoriteIds())

  val uiState: StateFlow<CatalogUiState> =
    combine(
      catalogFlow,
      loadingFlow,
      refreshingFlow,
      offlineFlow,
      errorFlow,
      lastUpdatedMillisFlow,
      filtersFlow,
      cartFlow,
      selectedSalesmanFlow,
      languageOverrideFlow,
      preparingShareFlow,
      cartShareBatchIndexFlow,
      toastFlow,
      updatePromptFlow,
      favoriteIdsFlow,
    ) { values ->
      val catalog = values[0] as CatalogResponse
      val isInitialLoading = values[1] as Boolean
      val isRefreshing = values[2] as Boolean
      val isOffline = values[3] as Boolean
      val errorMessage = values[4] as String?
      val lastUpdatedMillis = values[5] as Long
      val filters = values[6] as FilterCriteria
      val cartItems = values[7] as List<CartItem>
      val selectedSalesman = values[8] as TeamMember?
      val languageOverride = values[9] as AppLanguage?
      val isPreparingShare = values[10] as Boolean
      val batchIndex = values[11] as Int
      val toast = values[12] as String?
      val updatePrompt = values[13] as UpdatePromptState
      val favoriteIds = values[14] as Set<String>

      val fabrics =
        (catalog.products.map { it.cleanFabric() } + catalog.meta.customFabrics.map { it.trim() })
          .filter { it.isNotBlank() }
          .distinct()
          .sorted()

      val sizes =
        (catalog.products.map { it.cleanSizes() } + catalog.meta.customSizes.map { it.trim() })
          .filter { it.isNotBlank() }
          .distinct()
          .sorted()

      val filtered = applyFilters(catalog.products, filters)
      val formattedTime = formatTimestamp(lastUpdatedMillis)

      val activeSalesman =
        selectedSalesman
          ?: resolveDefaultSalesman(catalog.meta)

      CatalogUiState(
        isInitialLoading = isInitialLoading,
        isRefreshing = isRefreshing,
        isOffline = isOffline,
        errorMessage = errorMessage,
        lastUpdatedLabel = formattedTime,
        meta = catalog.meta,
        allProducts = catalog.products,
        filteredProducts = filtered,
        upcomingItems = catalog.upcoming,
        availableFabrics = fabrics,
        availableSizes = sizes,
        searchQuery = filters.query,
        selectedFabric = filters.fabric,
        selectedSize = filters.size,
        priceRange = filters.priceRange,
        newOnly = filters.newOnly,
        cartItems = cartItems,
        totalCartSets = cartItems.sumOf { it.sets },
        selectedSalesman = activeSalesman,
        languageOverride = languageOverride,
        isPreparingShare = isPreparingShare,
        cartShareBatchIndex = batchIndex,
        toastMessage = toast,
        updatePrompt = updatePrompt,
        favoriteIds = favoriteIds,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = CatalogUiState(),
    )

  init {
    loadInitialCatalogue()
    checkForAppUpdate()
  }

  private fun checkForAppUpdate(force: Boolean = false) {
    viewModelScope.launch {
      val remote = updateManager.fetchLatestVersion() ?: return@launch
      val alreadyDismissed = remote.versionCode == repository.lastPromptedUpdateVersion()
      if (
        remote.isNewerThan(BuildConfig.VERSION_CODE) &&
        (force || !alreadyDismissed)
      ) {
        updatePromptFlow.update {
          it.copy(
            remoteVersion = remote,
            isDismissed = false,
            errorMessage = null,
          )
        }
      }
    }
  }

  /** Manual refresh re-checks updates so a dismissed version can still be found again. */
  fun checkForAppUpdateManually() {
    checkForAppUpdate(force = true)
  }

  fun dismissUpdatePrompt() {
    updatePromptFlow.value.remoteVersion?.let { repository.markUpdatePrompted(it.versionCode) }
    updatePromptFlow.update { it.copy(isDismissed = true) }
  }

  fun startAppUpdate() {
    val current = updatePromptFlow.value
    val remote = current.remoteVersion ?: return
    if (current.isDownloading) return

    val readyFile = current.readyApkFile
    if (readyFile != null && readyFile.exists()) {
      proceedToInstall(readyFile)
      return
    }

    viewModelScope.launch {
      updatePromptFlow.update {
        it.copy(
          isDownloading = true,
          downloadPercent = 0,
          errorMessage = null,
          needsUnknownAppsPermission = false,
        )
      }
      updateManager.downloadApk(remote).collect { progress ->
        when (progress) {
          is ApkDownloadProgress.Downloading -> {
            updatePromptFlow.update {
              it.copy(isDownloading = true, downloadPercent = progress.percent)
            }
          }
          is ApkDownloadProgress.ReadyToInstall -> {
            updatePromptFlow.update {
              it.copy(
                isDownloading = false,
                downloadPercent = 100,
                readyApkFile = progress.apkFile,
                errorMessage = null,
              )
            }
            proceedToInstall(progress.apkFile)
          }
          is ApkDownloadProgress.Failed -> {
            updatePromptFlow.update {
              it.copy(
                isDownloading = false,
                errorMessage = progress.reason,
              )
            }
          }
        }
      }
    }
  }

  fun openUnknownAppsSettings() {
    val opened = updateManager.openUnknownAppSourcesSettings()
    if (!opened) {
      toastFlow.value = "Please enable Install unknown apps in Android Settings."
    }
  }

  fun recheckInstallPermissionAndLaunch() {
    val readyFile = updatePromptFlow.value.readyApkFile ?: return
    if (readyFile.exists() && updateManager.canRequestPackageInstalls()) {
      updatePromptFlow.update { it.copy(needsUnknownAppsPermission = false) }
      proceedToInstall(readyFile)
    }
  }

  private fun proceedToInstall(apkFile: File) {
    if (!updateManager.canRequestPackageInstalls()) {
      updatePromptFlow.update { it.copy(needsUnknownAppsPermission = true) }
      return
    }
    val launched = updateManager.launchApkInstaller(apkFile)
    if (!launched) {
      updatePromptFlow.update {
        it.copy(errorMessage = "Could not open Android package installer.")
      }
    }
  }

  private fun loadInitialCatalogue() {
    val cached = repository.loadCachedSync()
    if (cached != null) {
      catalogFlow.value = cached.catalog
      lastUpdatedMillisFlow.value = cached.lastFetchedAtMillis
      loadingFlow.value = false
    }
    refreshCatalogue(isUserPull = false)
  }

  fun refreshCatalogue(isUserPull: Boolean = true) {
    viewModelScope.launch {
      if (isUserPull) {
        refreshingFlow.value = true
      } else if (catalogFlow.value.products.isEmpty()) {
        loadingFlow.value = true
      }
      errorFlow.value = null

      val result = repository.fetchCatalogue(forceNetwork = true)
      result.fold(
        onSuccess = { loaded ->
          catalogFlow.value = loaded.catalog
          offlineFlow.value = loaded.isOffline
          lastUpdatedMillisFlow.value = loaded.lastFetchedAtMillis
          errorFlow.value = null
          selectedSalesmanFlow.value = resolveDefaultSalesman(loaded.catalog.meta)
          runCatching {
            CatalogAlerts.checkAndNotify(
              context = getApplication(),
              repository = repository,
              products = loaded.catalog.products,
            )
          }
        },
        onFailure = { err ->
          if (catalogFlow.value.products.isEmpty()) {
            errorFlow.value = err.message ?: "Unable to fetch catalogue"
          } else {
            offlineFlow.value = true
          }
        },
      )

      loadingFlow.value = false
      refreshingFlow.value = false
    }
  }

  fun updateSearchQuery(query: String) {
    filtersFlow.update { it.copy(query = query) }
  }

  fun selectFabric(fabric: String?) {
    filtersFlow.update { it.copy(fabric = if (it.fabric == fabric) null else fabric) }
  }

  fun selectSize(size: String?) {
    filtersFlow.update { it.copy(size = if (it.size == size) null else size) }
  }

  fun selectPriceRange(range: PriceRangeFilter) {
    filtersFlow.update { it.copy(priceRange = range) }
  }

  fun toggleNewOnly() {
    filtersFlow.update { it.copy(newOnly = !it.newOnly) }
  }

  fun clearFilters() {
    filtersFlow.value =
      FilterCriteria(
        query = "",
        fabric = null,
        size = null,
        priceRange = PriceRangeFilter.ALL,
        newOnly = false,
      )
  }

  fun setLanguage(language: AppLanguage) {
    languageOverrideFlow.value = language
  }

  fun getProductById(productId: String): CatalogProduct? {
    return catalogFlow.value.products.firstOrNull { it.id == productId }
  }

  fun isFavorite(productId: String): Boolean = favoriteIdsFlow.value.contains(productId)

  fun toggleFavorite(productId: String) {
    val next = favoriteIdsFlow.value.toMutableSet()
    val added = if (next.contains(productId)) { next.remove(productId); false } else { next.add(productId); true }
    favoriteIdsFlow.value = next
    repository.saveFavoriteIds(next)
    toastFlow.value = if (added) "Saved to favorites" else "Removed from favorites"
  }

  fun favoriteProducts(): List<CatalogProduct> {
    val ids = favoriteIdsFlow.value
    return catalogFlow.value.products.filter { ids.contains(it.id) }
  }

  fun addToCart(product: CatalogProduct, color: ProductColor?, setsToAdd: Int) {
    val cleanSets = setsToAdd.coerceIn(1, 99)
    val colorName = color?.cleanName()
      ?: product.visibleColors().firstOrNull()?.cleanName()
      ?: "Standard"
    val photoUrl = product.primaryPhotoForColor(color).orEmpty()

    val current = cartFlow.value.toMutableList()
    val existingIndex =
      current.indexOfFirst { it.productId == product.id && it.colorName.equals(colorName, ignoreCase = true) }

    if (existingIndex >= 0) {
      val existing = current[existingIndex]
      current[existingIndex] = existing.copy(sets = (existing.sets + cleanSets).coerceIn(1, 99))
    } else {
      current.add(
        CartItem(
          productId = product.id,
          productName = product.displayName(),
          priceFormatted = product.formattedPrice(),
          fabric = product.cleanFabric(),
          sizes = product.cleanSizes(),
          colorName = colorName,
          photoUrl = photoUrl,
          focus = product.focus,
          sets = cleanSets,
        )
      )
    }

    cartFlow.value = current
    cartShareBatchIndexFlow.value = 0
    repository.saveCart(current)
  }

  fun updateCartItemSets(productId: String, colorName: String, newSets: Int) {
    val clamped = newSets.coerceIn(1, 99)
    val updated =
      cartFlow.value.map { item ->
        if (item.productId == productId && item.colorName.equals(colorName, ignoreCase = true)) {
          item.copy(sets = clamped)
        } else {
          item
        }
      }
    cartFlow.value = updated
    repository.saveCart(updated)
  }

  fun removeFromCart(productId: String, colorName: String) {
    val updated =
      cartFlow.value.filterNot {
        it.productId == productId && it.colorName.equals(colorName, ignoreCase = true)
      }
    cartFlow.value = updated
    cartShareBatchIndexFlow.value = 0
    repository.saveCart(updated)
  }

  fun clearCart() {
    cartFlow.value = emptyList()
    cartShareBatchIndexFlow.value = 0
    repository.saveCart(emptyList())
  }

  fun selectSalesman(member: TeamMember) {
    selectedSalesmanFlow.value = member
    repository.saveSalesman(member.name, member.number)
  }

  fun nextCartShareBatch() {
    val total = uiState.value.totalCartShareBatches
    if (total > 1) {
      cartShareBatchIndexFlow.update { (it + 1).coerceAtMost(total - 1) }
    }
  }

  fun previousCartShareBatch() {
    cartShareBatchIndexFlow.update { (it - 1).coerceAtLeast(0) }
  }

  fun shareProductCard(context: Context, product: CatalogProduct, selectedColor: ProductColor?) {
    if (preparingShareFlow.value) return
    viewModelScope.launch {
      preparingShareFlow.value = true
      val meta = catalogFlow.value.meta
      val palette = activePalette(meta)
      val uri =
        ShareCardGenerator.generateProductCardUri(
          context = context,
          meta = meta,
          palette = palette,
          product = product,
          selectedColor = selectedColor,
        )
      preparingShareFlow.value = false
      if (uri != null) {
        val shared = ShareCardGenerator.shareSingleImageUri(context, uri, product.displayName())
        if (!shared) {
          toastFlow.value = "No app available to share image."
        }
      } else {
        toastFlow.value = "Could not render share card."
      }
    }
  }

  fun shareCurrentCartPhotoBatch(context: Context) {
    val items = cartFlow.value
    if (items.isEmpty() || preparingShareFlow.value) return

    val useBundles = items.size > 10
    val bundleTotal = if (useBundles) (items.size + 5) / 6 else 1

    viewModelScope.launch {
      preparingShareFlow.value = true
      val meta = catalogFlow.value.meta
      val palette = activePalette(meta)
      val uris = mutableListOf<Uri>()

      if (useBundles) {
        // Website parity: prepare every 6-photo bundle, then hand all bundle images
        // to one ACTION_SEND_MULTIPLE intent so the user does not return to the app
        // between bundles.
        for (bundleIndex in 0 until bundleTotal) {
          val start = bundleIndex * 6
          val end = minOf(start + 6, items.size)
          if (start >= end) continue
          ShareCardGenerator.generateCartBundleUri(
            context = context,
            meta = meta,
            palette = palette,
            items = items.subList(start, end),
            bundleIndex = bundleIndex,
            bundleTotal = bundleTotal,
          )?.let { uris.add(it) }
        }
      } else {
        items.forEachIndexed { idx, item ->
          val uri =
            ShareCardGenerator.generateCartItemCardUri(
              context = context,
              meta = meta,
              palette = palette,
              item = item,
              index = idx,
            )
          if (uri != null) uris.add(uri)
        }
      }

      preparingShareFlow.value = false
      if (uris.isNotEmpty()) {
        val shared =
          ShareCardGenerator.shareMultipleImageUris(context, uris, meta.brand.ifBlank { "Global Balika" })
        if (!shared) {
          toastFlow.value = "No app available to share photos."
        }
      } else {
        toastFlow.value = "Could not prepare photo cards."
      }
    }
  }

  fun consumeToast() {
    toastFlow.value = null
  }

  private fun activePalette(meta: CatalogMeta): BrandPalette {
    return paletteFor(CatalogThemeStyle.fromMeta(meta.theme))
  }

  private fun resolveDefaultSalesman(meta: CatalogMeta): TeamMember? {
    val saved = repository.loadSavedSalesman()
    val team = meta.team
    if (saved != null && team.isNotEmpty()) {
      team.firstOrNull { it.number == saved.second || it.name == saved.first }?.let { return it }
    }
    if (team.isNotEmpty()) return team.first()
    if (meta.whatsapp.isNotBlank()) return TeamMember(name = meta.brand.ifBlank { "Sales" }, number = meta.whatsapp)
    return null
  }

  private fun applyFilters(
    products: List<CatalogProduct>,
    criteria: FilterCriteria,
  ): List<CatalogProduct> {
    val q = criteria.query.trim().lowercase(Locale.ROOT)
    val qCompact = q.filter { it.isLetterOrDigit() }
    return products.filter { p ->
      val matchesQuery =
        if (q.isEmpty()) {
          true
        } else {
          val display = p.displayName().lowercase(Locale.ROOT)
          val rawName = p.name.lowercase(Locale.ROOT)
          val idLower = p.id.lowercase(Locale.ROOT)
          display.contains(q) ||
            rawName.contains(q) ||
            idLower.contains(q) ||
            (qCompact.isNotEmpty() &&
              (display.filter { it.isLetterOrDigit() }.contains(qCompact) ||
                rawName.filter { it.isLetterOrDigit() }.contains(qCompact))) ||
            p.cleanFabric().lowercase(Locale.ROOT).contains(q) ||
            p.cleanSizes().lowercase(Locale.ROOT).contains(q) ||
            p.price.lowercase(Locale.ROOT).contains(q) ||
            p.numericPrice().takeIf { it > 0 }?.toString()?.contains(q) == true ||
            p.formattedPrice().lowercase(Locale.ROOT).contains(q) ||
            p.colors.any { it.cleanName().lowercase(Locale.ROOT).contains(q) }
        }

      val matchesFabric =
        criteria.fabric == null || p.cleanFabric().equals(criteria.fabric, ignoreCase = true)

      val matchesSize =
        criteria.size == null || p.cleanSizes().equals(criteria.size, ignoreCase = true)

      val price = p.numericPrice()
      val matchesPrice =
        when (criteria.priceRange) {
          PriceRangeFilter.ALL -> true
          PriceRangeFilter.UNDER_1000 -> price in 1..999
          PriceRangeFilter.BETWEEN_1000_2000 -> price in 1000..2000
          PriceRangeFilter.ABOVE_2000 -> price > 2000
        }

      val matchesNew = !criteria.newOnly || p.isNew

      matchesQuery && matchesFabric && matchesSize && matchesPrice && matchesNew
    }
  }

  private fun formatTimestamp(millis: Long): String {
    if (millis <= 0L) return ""
    val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    return fmt.format(Date(millis))
  }
}
