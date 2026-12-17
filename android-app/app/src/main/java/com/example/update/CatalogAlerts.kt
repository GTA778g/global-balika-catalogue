package com.example.update

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.CatalogRepository
import com.example.model.CatalogProduct
import kotlin.math.abs
import kotlin.math.roundToInt

object CatalogAlerts {
  private const val CHANNEL_ID = "gb_catalog_updates"
  private const val CHANNEL_NAME = "New products & offers"
  private const val CHANNEL_DESC = "Alerts when new products or discounts are added"

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      val existing = mgr.getNotificationChannel(CHANNEL_ID)
      if (existing == null) {
        mgr.createNotificationChannel(
          NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = CHANNEL_DESC
          }
        )
      }
    }
  }

  fun hasPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else true
  }

  fun checkAndNotify(context: Context, repository: CatalogRepository, products: List<CatalogProduct>) {
    if (products.isEmpty()) return
    ensureChannel(context)

    val currentIds = products.map { it.id }.toSet()
    val currentDiscounts = products.associate { p -> p.id to p.discountPercent() }

    val seeded = repository.wasAlertsSeeded()
    val seenIds = repository.loadSeenProductIds()
    val seenDiscounts = repository.loadSeenDiscounts()

    // First run: seed state without spamming notifications for the whole catalogue.
    if (!seeded) {
      repository.saveSeenProductIds(currentIds)
      repository.saveSeenDiscounts(currentDiscounts.filterValues { it > 0 })
      repository.markAlertsSeeded()
      return
    }

    if (!hasPermission(context)) {
      // Still update seen state? No - keep so we can notify when permission granted later.
      // But that would miss them. Better: update state only when we can actually notify OR
      // keep old state so next time after permission we notify. We'll keep old state.
      return
    }

    val newProducts = products.filter { it.id.isNotBlank() && !seenIds.contains(it.id) }
    val discounted = products.mapNotNull { p ->
      val pct = currentDiscounts[p.id] ?: 0
      val prev = seenDiscounts[p.id] ?: 0
      if (pct > 0 && pct != prev) Triple(p, pct, prev) else null
    }

    if (newProducts.isNotEmpty()) {
      notifyNewProducts(context, newProducts)
    }
    // Limit discount notifications to avoid spam (max 3 per refresh)
    discounted.take(3).forEach { (p, pct, _) ->
      notifyDiscount(context, p, pct)
    }

    // Persist latest state
    repository.saveSeenProductIds(currentIds)
    repository.saveSeenDiscounts(currentDiscounts.filterValues { it > 0 })
  }


  private fun notifyNewProducts(context: Context, newProducts: List<CatalogProduct>) {
    val count = newProducts.size
    val title = "Global Balika"
    val text = when {
      count == 1 -> "1 naya product add hua hai! Abhi dekhein ✨"
      count == 2 -> "2 naye products add hue hain! Fresh collection dekhein ✨"
      count <= 5 -> "$count naye products add hue hain! Aaj ki nayi variety dekhein 🌸"
      else -> "$count naye products add hue hain! Naya stock aa gaya hai, jaldi dekhein 🛍️"
    }
    val big = if (count == 1) {
      val p = newProducts.first()
      "${p.displayName()} ab catalogue me available hai. Tap karke dekhein."
    } else {
      val names = newProducts.take(4).joinToString(", ") { it.displayName() }
      val more = if (count > 4) " aur ${count - 4} aur" else ""
      "Naye products: $names$more"
    }
    post(context, 1001, title, text, big)
  }

  private fun notifyDiscount(context: Context, product: CatalogProduct, pct: Int) {
    val title = "Discount Alert 🔥"
    val text = "${product.displayName()} par $pct% discount! Best buy opportunity."
    val big = "${product.displayName()} ab $pct% discount par mil raha hai. Limited stock - abhi order karein."
    val id = 2000 + (abs(product.id.hashCode()) % 8000)
    post(context, id, title, text, big)
  }

  fun postPublic(context: Context, id: Int, title: String, text: String, bigText: String) {
    post(context, id, title, text, bigText)
  }

  private fun post(context: Context, id: Int, title: String, text: String, bigText: String) {
    val intent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val pi = PendingIntent.getActivity(
      context, id, intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val notif = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_notification)
      .setContentTitle(title)
      .setContentText(text)
      .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
      .setContentIntent(pi)
      .setAutoCancel(true)
      .setPriority(NotificationCompat.PRIORITY_DEFAULT)
      .build()
    try {
      NotificationManagerCompat.from(context).notify(id, notif)
    } catch (_: SecurityException) {
      // Permission missing
    }
  }
}
