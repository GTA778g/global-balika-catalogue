package com.example.data

import android.content.Context
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.model.CartItem
import com.example.model.CatalogLayoutConfig
import com.example.model.CatalogResponse
import com.squareup.moshi.FromJson
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.Moshi
import com.squareup.moshi.ToJson
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.CacheControl
import okhttp3.OkHttpClient
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.lang.reflect.Type
import java.util.concurrent.TimeUnit

data class CatalogLoadResult(
  val catalog: CatalogResponse,
  val isOffline: Boolean,
  val lastFetchedAtMillis: Long,
)

private object NullSafeStringAdapter {
  @FromJson
  fun fromJson(reader: JsonReader): String {
    return if (reader.peek() == JsonReader.Token.NULL) {
      reader.nextNull<Any?>()
      ""
    } else {
      reader.nextString()
    }
  }

  @ToJson
  fun toJson(writer: JsonWriter, value: String) {
    writer.value(value)
  }
}

private object NullSafeListAdapterFactory : JsonAdapter.Factory {
  override fun create(
    type: Type,
    annotations: MutableSet<out Annotation>,
    moshi: Moshi,
  ): JsonAdapter<*>? {
    val rawType = Types.getRawType(type)
    if (rawType != List::class.java || annotations.isNotEmpty()) return null
    val delegate = moshi.nextAdapter<List<Any?>>(this, type, annotations)
    return object : JsonAdapter<List<Any?>>() {
      override fun fromJson(reader: JsonReader): List<Any?> {
        if (reader.peek() == JsonReader.Token.NULL) {
          reader.nextNull<Any?>()
          return emptyList()
        }
        return delegate.fromJson(reader) ?: emptyList()
      }

      override fun toJson(writer: JsonWriter, value: List<Any?>?) {
        delegate.toJson(writer, value ?: emptyList())
      }
    }
  }
}

private object NullSafeLayoutConfigAdapterFactory : JsonAdapter.Factory {
  override fun create(
    type: Type,
    annotations: MutableSet<out Annotation>,
    moshi: Moshi,
  ): JsonAdapter<*>? {
    if (Types.getRawType(type) != CatalogLayoutConfig::class.java || annotations.isNotEmpty()) {
      return null
    }
    val delegate = moshi.nextAdapter<CatalogLayoutConfig>(this, type, annotations)
    return object : JsonAdapter<CatalogLayoutConfig>() {
      override fun fromJson(reader: JsonReader): CatalogLayoutConfig {
        if (reader.peek() == JsonReader.Token.NULL) {
          reader.nextNull<Any?>()
          return CatalogLayoutConfig()
        }
        return delegate.fromJson(reader) ?: CatalogLayoutConfig()
      }

      override fun toJson(writer: JsonWriter, value: CatalogLayoutConfig?) {
        delegate.toJson(writer, value ?: CatalogLayoutConfig())
      }
    }
  }
}

class CatalogRepository(private val context: Context) {

  companion object {
    const val CATALOG_URL =
      "https://gta778g.github.io/global-balika-catalogue/catalog-data.json"
    const val SUPABASE_URL = "https://felfgibbnyfblbytluvm.supabase.co"
    const val SUPABASE_ANON_KEY = "sb_publishable_-YXk9RxWRByOvqp3frH-2g_pWVC3x0k"
    private const val CACHE_FILE_NAME = "catalog_cache.json"
    private const val PREFS_NAME = "global_balika_prefs"
    private const val KEY_LAST_FETCHED = "last_fetched_millis"
    private const val KEY_CART_JSON = "cart_items_json"
    private const val KEY_SALESMAN_NAME = "last_salesman_name"
    private const val KEY_SALESMAN_NUMBER = "last_salesman_number"
    private const val KEY_FAVORITE_IDS = "favorite_product_ids"
    private const val KEY_SEEN_PRODUCT_IDS = "seen_product_ids_v1"
    private const val KEY_SEEN_DISCOUNTS = "seen_product_discounts_v1"
    private const val KEY_ALERTS_SEEDED = "catalog_alerts_seeded_v1"
    private const val KEY_LAST_UPDATE_PROMPT_VERSION = "last_update_prompt_version_code"

    fun buildSafeMoshi(): Moshi {
      return Moshi.Builder()
        .add(NullSafeStringAdapter)
        .add(NullSafeListAdapterFactory)
        .add(NullSafeLayoutConfigAdapterFactory)
        .addLast(KotlinJsonAdapterFactory())
        .build()
    }

    @Volatile
    private var sharedImageLoader: ImageLoader? = null

    fun getImageLoader(context: Context): ImageLoader {
      return sharedImageLoader
        ?: synchronized(this) {
          sharedImageLoader
            ?: ImageLoader.Builder(context.applicationContext)
              .memoryCache {
                MemoryCache.Builder(context.applicationContext)
                  .maxSizePercent(0.25)
                  .build()
              }
              .diskCache {
                DiskCache.Builder()
                  .directory(File(context.applicationContext.cacheDir, "gb_image_cache"))
                  .maxSizeBytes(150L * 1024L * 1024L)
                  .build()
              }
              .crossfade(true)
              .respectCacheHeaders(false)
              .build()
              .also { sharedImageLoader = it }
        }
    }
  }

  private val moshi: Moshi = buildSafeMoshi()

  private val catalogAdapter = moshi.adapter(CatalogResponse::class.java)
  private val cartListType = Types.newParameterizedType(List::class.java, CartItem::class.java)
  private val cartAdapter = moshi.adapter<List<CartItem>>(cartListType)

  private val httpClient: OkHttpClient =
    OkHttpClient.Builder()
      .connectTimeout(15, TimeUnit.SECONDS)
      .readTimeout(25, TimeUnit.SECONDS)
      .build()

  private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
  private val cacheFile = File(context.applicationContext.filesDir, CACHE_FILE_NAME)

  suspend fun fetchCatalogue(forceNetwork: Boolean = true): Result<CatalogLoadResult> =
    withContext(Dispatchers.IO) {
      if (forceNetwork) {
        val networkResult = fetchFromNetwork()
        if (networkResult != null) {
          return@withContext Result.success(networkResult)
        }
      }

      val cached = loadFromDiskCache()
      if (cached != null) {
        return@withContext Result.success(
          CatalogLoadResult(
            catalog = cached.first,
            isOffline = true,
            lastFetchedAtMillis = cached.second,
          )
        )
      }

      if (!forceNetwork) {
        val retryNetwork = fetchFromNetwork()
        if (retryNetwork != null) {
          return@withContext Result.success(retryNetwork)
        }
      }

      Result.failure(IllegalStateException("No network connection and no cached catalogue available."))
    }

  private fun unwrapCatalogJson(body: String): String? {
    val trimmed = body.trim()
    if (trimmed.isEmpty()) return null
    return try {
      val root = JSONObject(trimmed)
      if (!root.has("data")) return trimmed
      when (val data = root.opt("data")) {
        is JSONObject -> data.toString()
        is String -> data
        else -> trimmed
      }
    } catch (_: Exception) {
      trimmed
    }
  }

  private fun fetchFromUrl(url: String, headers: Map<String, String> = emptyMap(), postBody: String? = null): CatalogLoadResult? {
    return try {
      val builder = Request.Builder()
        .url(url)
        .cacheControl(CacheControl.FORCE_NETWORK)
        .header("Cache-Control", "no-cache, no-store")
        .header("Pragma", "no-cache")
      headers.forEach { (k, v) -> builder.header(k, v) }
      if (postBody != null) {
        builder.post(postBody.toRequestBody("application/json".toMediaType()))
      }
      httpClient.newCall(builder.build()).execute().use { response ->
        if (!response.isSuccessful) return null
        val body = response.body?.string() ?: return null
        val catalogJson = unwrapCatalogJson(body) ?: return null
        val parsed = catalogAdapter.fromJson(catalogJson) ?: return null
        val now = System.currentTimeMillis()
        saveToDiskCache(catalogJson, now)
        CatalogLoadResult(
          catalog = parsed,
          isOffline = false,
          lastFetchedAtMillis = now,
        )
      }
    } catch (_: Exception) {
      null
    }
  }

  private fun fetchFromNetwork(): CatalogLoadResult? {
    // Prefer Supabase (real-time sync). Fall back to published GitHub JSON.
    val supabase = fetchFromUrl(
      url = "$SUPABASE_URL/rest/v1/rpc/gb_get_catalog",
      headers = mapOf(
        "apikey" to SUPABASE_ANON_KEY,
        "Authorization" to "Bearer $SUPABASE_ANON_KEY",
        "Content-Type" to "application/json",
      ),
      postBody = "{}",
    )
    if (supabase != null) return supabase

    val bustUrl = "$CATALOG_URL?v=${System.currentTimeMillis()}"
    return fetchFromUrl(bustUrl)
  }

  private fun saveToDiskCache(rawJson: String, timestampMillis: Long) {
    try {
      val tmpFile = File(cacheFile.parentFile, "${CACHE_FILE_NAME}.tmp")
      tmpFile.writeText(rawJson, Charsets.UTF_8)
      tmpFile.renameTo(cacheFile)
      prefs.edit().putLong(KEY_LAST_FETCHED, timestampMillis).apply()
    } catch (_: Exception) {
      // Best-effort cache write
    }
  }

  fun loadCachedSync(): CatalogLoadResult? {
    val cached = loadFromDiskCache() ?: return null
    return CatalogLoadResult(
      catalog = cached.first,
      isOffline = true,
      lastFetchedAtMillis = cached.second,
    )
  }

  private fun loadFromDiskCache(): Pair<CatalogResponse, Long>? {
    return try {
      if (!cacheFile.exists()) return null
      val raw = cacheFile.readText(Charsets.UTF_8)
      val parsed = catalogAdapter.fromJson(raw) ?: return null
      val ts = prefs.getLong(KEY_LAST_FETCHED, cacheFile.lastModified())
      parsed to ts
    } catch (_: Exception) {
      null
    }
  }

  fun loadCart(): List<CartItem> {
    return try {
      val raw = prefs.getString(KEY_CART_JSON, null) ?: return emptyList()
      cartAdapter.fromJson(raw) ?: emptyList()
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun saveCart(items: List<CartItem>) {
    try {
      val json = cartAdapter.toJson(items)
      prefs.edit().putString(KEY_CART_JSON, json).apply()
    } catch (_: Exception) {
      // Ignore serialization error
    }
  }

  fun loadSavedSalesman(): Pair<String, String>? {
    val name = prefs.getString(KEY_SALESMAN_NAME, null)
    val number = prefs.getString(KEY_SALESMAN_NUMBER, null)
    if (name.isNullOrBlank() || number.isNullOrBlank()) return null
    return name to number
  }

  fun saveSalesman(name: String, number: String) {
    prefs.edit()
      .putString(KEY_SALESMAN_NAME, name)
      .putString(KEY_SALESMAN_NUMBER, number)
      .apply()
  }

  fun loadFavoriteIds(): Set<String> {
    return try {
      val raw = prefs.getString(KEY_FAVORITE_IDS, null) ?: return emptySet()
      val type = Types.newParameterizedType(List::class.java, String::class.java)
      val adapter = moshi.adapter<List<String>>(type)
      (adapter.fromJson(raw) ?: emptyList()).toSet()
    } catch (_: Exception) {
      emptySet()
    }
  }

  fun saveFavoriteIds(ids: Set<String>) {
    try {
      val type = Types.newParameterizedType(List::class.java, String::class.java)
      val adapter = moshi.adapter<List<String>>(type)
      prefs.edit().putString(KEY_FAVORITE_IDS, adapter.toJson(ids.toList())).apply()
    } catch (_: Exception) {
    }
  }

  fun loadSeenProductIds(): Set<String> {
    return prefs.getStringSet(KEY_SEEN_PRODUCT_IDS, emptySet())?.toSet() ?: emptySet()
  }

  fun saveSeenProductIds(ids: Set<String>) {
    prefs.edit().putStringSet(KEY_SEEN_PRODUCT_IDS, ids).apply()
  }

  fun loadSeenDiscounts(): Map<String, Int> {
    return try {
      val raw = prefs.getString(KEY_SEEN_DISCOUNTS, null) ?: return emptyMap()
      val type = Types.newParameterizedType(Map::class.java, String::class.java, Integer::class.java)
      val adapter = moshi.adapter<Map<String, Int>>(type)
      adapter.fromJson(raw) ?: emptyMap()
    } catch (_: Exception) {
      // Fallback: try simple json
      try {
        val raw = prefs.getString(KEY_SEEN_DISCOUNTS, null) ?: return emptyMap()
        val obj = org.json.JSONObject(raw)
        obj.keys().asSequence().associateWith { obj.optInt(it, 0) }
      } catch (_: Exception) { emptyMap() }
    }
  }

  fun saveSeenDiscounts(map: Map<String, Int>) {
    try {
      val obj = org.json.JSONObject()
      map.forEach { (k, v) -> obj.put(k, v) }
      prefs.edit().putString(KEY_SEEN_DISCOUNTS, obj.toString()).apply()
    } catch (_: Exception) {
    }
  }

  fun wasAlertsSeeded(): Boolean = prefs.getBoolean(KEY_ALERTS_SEEDED, false)
  fun markAlertsSeeded() { prefs.edit().putBoolean(KEY_ALERTS_SEEDED, true).apply() }

  fun lastPromptedUpdateVersion(): Int = prefs.getInt(KEY_LAST_UPDATE_PROMPT_VERSION, 0)

  fun markUpdatePrompted(versionCode: Int) {
    prefs.edit().putInt(KEY_LAST_UPDATE_PROMPT_VERSION, versionCode).apply()
  }
}
