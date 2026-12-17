package com.example.ui

import android.widget.Toast
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.i18n.stringsFor
import com.example.ui.screens.CartScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.theme.GlobalBalikaTheme
import java.net.URLDecoder
import java.net.URLEncoder

object Routes {
  const val HOME = "home"
  const val PRODUCT_DETAIL = "product/{productId}"
  const val CART = "cart"
  const val FAVORITES = "favorites"

  fun productDetail(productId: String): String {
    val encoded = URLEncoder.encode(productId, "UTF-8")
    return "product/$encoded"
  }
}

@Composable
fun GlobalBalikaApp(viewModel: CatalogViewModel = viewModel()) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val strings = stringsFor(state.activeLanguage)
  val context = LocalContext.current

  LaunchedEffect(state.toastMessage) {
    state.toastMessage?.let { msg ->
      Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
      viewModel.consumeToast()
    }
  }

  GlobalBalikaTheme(
    themeName = state.meta.theme,
    fontMode = state.meta.font,
    scalePercent = state.meta.scale,
  ) {
    val navController = rememberNavController()

    NavHost(
      navController = navController,
      startDestination = Routes.HOME,
      enterTransition = {
        fadeIn(tween(220)) + slideInHorizontally(tween(260)) { fullWidth -> fullWidth / 12 }
      },
      exitTransition = {
        fadeOut(tween(160)) + slideOutHorizontally(tween(220)) { fullWidth -> -fullWidth / 14 }
      },
      popEnterTransition = {
        fadeIn(tween(220)) + slideInHorizontally(tween(260)) { fullWidth -> -fullWidth / 12 }
      },
      popExitTransition = {
        fadeOut(tween(160)) + slideOutHorizontally(tween(220)) { fullWidth -> fullWidth / 14 }
      },
    ) {
      composable(Routes.HOME) {
        HomeScreen(
          state = state,
          strings = strings,
          onSearchChange = viewModel::updateSearchQuery,
          onSelectFabric = viewModel::selectFabric,
          onSelectSize = viewModel::selectSize,
          onSelectPriceRange = viewModel::selectPriceRange,
          onToggleNewOnly = viewModel::toggleNewOnly,
          onClearFilters = viewModel::clearFilters,
          onRefresh = { viewModel.refreshCatalogue(isUserPull = true) },
          onSelectLanguage = viewModel::setLanguage,
          onOpenProduct = { product ->
            navController.navigate(Routes.productDetail(product.id))
          },
          onOpenCart = { navController.navigate(Routes.CART) },
          onOpenFavorites = { navController.navigate(Routes.FAVORITES) },
          onToggleFavorite = viewModel::toggleFavorite,
          onStartAppUpdate = viewModel::startAppUpdate,
          onDismissUpdate = viewModel::dismissUpdatePrompt,
          onOpenUnknownAppsSettings = viewModel::openUnknownAppsSettings,
          onResumeRecheckInstallPermission = viewModel::recheckInstallPermissionAndLaunch,
        )
      }

      composable(
        route = Routes.PRODUCT_DETAIL,
        arguments = listOf(navArgument("productId") { type = NavType.StringType }),
      ) { backStackEntry ->
        val rawId = backStackEntry.arguments?.getString("productId").orEmpty()
        val productId = URLDecoder.decode(rawId, "UTF-8")
        val product = viewModel.getProductById(productId)

        ProductDetailScreen(
          product = product,
          layout = state.meta.layout,
          totalCartSets = state.totalCartSets,
          isPreparingShare = state.isPreparingShare,
          isFavorite = state.favoriteIds.contains(productId),
          strings = strings,
          onBack = { navController.popBackStack() },
          onAddToCart = viewModel::addToCart,
          onShareLook = { prod, color ->
            viewModel.shareProductCard(context, prod, color)
          },
          onOpenCart = { navController.navigate(Routes.CART) },
          onToggleFavorite = { viewModel.toggleFavorite(productId) },
        )
      }

      composable(Routes.CART) {
        CartScreen(
          state = state,
          strings = strings,
          onBack = { navController.popBackStack() },
          onUpdateSets = viewModel::updateCartItemSets,
          onRemoveItem = viewModel::removeFromCart,
          onClearCart = viewModel::clearCart,
          onSelectSalesman = viewModel::selectSalesman,
          onSharePhotoBatch = {
            viewModel.shareCurrentCartPhotoBatch(context)
          },
        )
      }

      composable(Routes.FAVORITES) {
        FavoritesScreen(
          state = state,
          strings = strings,
          onBack = { navController.popBackStack() },
          onOpenProduct = { product -> navController.navigate(Routes.productDetail(product.id)) },
          onToggleFavorite = viewModel::toggleFavorite,
          onOpenCart = { navController.navigate(Routes.CART) },
        )
      }
    }
  }
}
