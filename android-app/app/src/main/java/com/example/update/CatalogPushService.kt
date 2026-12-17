package com.example.update

import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class CatalogPushService : FirebaseMessagingService() {

  override fun onNewToken(token: String) {
    super.onNewToken(token)
    // Subscribe to the broadcast topic so server can notify all installs.
    FirebaseMessaging.getInstance().subscribeToTopic(TOPIC_ALL)
  }

  override fun onMessageReceived(message: RemoteMessage) {
    super.onMessageReceived(message)
    CatalogAlerts.ensureChannel(this)

    val title = message.notification?.title
      ?: message.data["title"]
      ?: "Global Balika"
    val body = message.notification?.body
      ?: message.data["body"]
      ?: "Naya update aaya hai. Catalogue dekhein."
    val type = message.data["type"].orEmpty()

    // Use a stable ID for "new products" so duplicates collapse; unique for discounts.
    val id = when (type) {
      "new_products" -> 5001
      "discount" -> 5002 + (message.data["productId"].orEmpty().hashCode() and 0x7fffffff) % 3000
      else -> 5000 + ((System.currentTimeMillis() / 60000L) % 1000).toInt()
    }
    Log.d("CatalogPushService", "FCM received type=$type id=$id")
    CatalogAlerts.postPublic(this, id, title, body, body)
  }

  companion object {
    const val TOPIC_ALL = "catalog_updates"

    fun subscribeDefault() {
      runCatching {
        FirebaseMessaging.getInstance().subscribeToTopic(TOPIC_ALL)
      }
    }
  }
}
