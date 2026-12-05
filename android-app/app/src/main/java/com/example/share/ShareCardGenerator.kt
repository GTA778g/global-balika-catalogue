package com.example.share

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.util.Base64
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.drawable.toBitmap
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.example.R
import com.example.data.CatalogRepository
import com.example.model.CartItem
import com.example.model.CatalogMeta
import com.example.model.CatalogProduct
import com.example.model.ProductColor
import com.example.model.colorSwatchForName
import com.example.model.isSafeImageUrl
import com.example.ui.theme.BrandPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.util.Locale

object ShareCardGenerator {

  private const val CARD_WIDTH = 1080
  private const val CARD_HEIGHT = 1740

  // Share cards are exported above screen resolution so salesmen can pinch-zoom
  // WhatsApp photos without the fabric/print turning into mush. Bundle sheets stay
  // at 1080px per card to keep memory use safe on low-RAM Android phones.
  private const val SINGLE_CARD_OUTPUT_SCALE = 1.3333334f
  private const val BUNDLE_CARD_OUTPUT_SCALE = 1f
  private const val SHARE_JPEG_QUALITY = 96

  fun buildWhatsAppOrderText(items: List<CartItem>): String {
    return items.joinToString("\n\n") { item ->
      buildString {
        append(item.productName)
        append("\nColour - ")
        append(item.colorName)
        append("\nSet - ")
        append(item.sets)
      }
    }
  }

  fun openWhatsAppOrder(
    context: Context,
    phoneDigits: String,
    items: List<CartItem>,
  ): Boolean {
    if (phoneDigits.isBlank() || items.isEmpty()) return false
    val text = buildWhatsAppOrderText(items)
    val encoded = URLEncoder.encode(text, "UTF-8").replace("+", "%20")
    val url = "https://wa.me/$phoneDigits?text=$encoded"
    val intent =
      Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return try {
      context.startActivity(intent)
      true
    } catch (_: Exception) {
      false
    }
  }

  suspend fun generateProductCardUri(
    context: Context,
    meta: CatalogMeta,
    palette: BrandPalette,
    product: CatalogProduct,
    selectedColor: ProductColor?,
  ): Uri? =
    withContext(Dispatchers.IO) {
      val photoUrl = product.primaryPhotoForColor(selectedColor)
      val colorName = selectedColor?.cleanName()
        ?: product.visibleColors().firstOrNull()?.cleanName()
        ?: "Standard"

      renderAndSaveCard(
        context = context,
        meta = meta,
        palette = palette,
        fileName = "gb_${product.id}_${System.currentTimeMillis()}.jpg",
        photoUrl = photoUrl,
        focus = product.focus,
        title = product.displayName(),
        price = product.formattedPrice(),
        fabric = product.cleanFabric(),
        sizes = product.cleanSizes(),
        colorName = colorName,
        sets = null,
      )
    }

  suspend fun generateCartItemCardUri(
    context: Context,
    meta: CatalogMeta,
    palette: BrandPalette,
    item: CartItem,
    index: Int,
  ): Uri? =
    withContext(Dispatchers.IO) {
      renderAndSaveCard(
        context = context,
        meta = meta,
        palette = palette,
        fileName = "gb_cart_${index}_${item.productId}_${System.currentTimeMillis()}.jpg",
        photoUrl = item.photoUrl,
        focus = item.focus,
        title = item.productName,
        price = item.priceFormatted,
        fabric = item.fabric,
        sizes = item.sizes,
        colorName = item.colorName,
        sets = item.sets,
      )
    }

  /**
   * Website-parity hybrid bundle: when the cart has more than 10 designs, six full-size
   * 1080×1740 detail cards are packed into one 2×3 photo sheet at native card resolution.
   * The old half-resolution bundle was the main source of blurry WhatsApp photos.
   */
  suspend fun generateCartBundleUri(
    context: Context,
    meta: CatalogMeta,
    palette: BrandPalette,
    items: List<CartItem>,
    bundleIndex: Int,
    bundleTotal: Int,
  ): Uri? =
    withContext(Dispatchers.IO) {
      if (items.isEmpty()) return@withContext null

      val columns = 2
      val gap = 14
      val pad = 22
      val header = 78
      val rows = (items.size + columns - 1) / columns
      val bundleWidth = columns * CARD_WIDTH + (columns - 1) * gap + pad * 2
      val bundleHeight = header + rows * CARD_HEIGHT + (rows - 1) * gap + pad

      val bundle = Bitmap.createBitmap(bundleWidth, bundleHeight, Bitmap.Config.ARGB_8888)
      try {
        val canvas = Canvas(bundle)
        canvas.drawColor(palette.cardCanvasBackground)

        val outerBorder =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = palette.cardCanvasAccent
            alpha = 110
          }
        canvas.drawRoundRect(
          RectF(8f, 8f, bundleWidth - 8f, bundleHeight - 8f),
          28f,
          28f,
          outerBorder,
        )

        val serifTypeface =
          ResourcesCompat.getFont(context, R.font.cormorant_garamond) ?: Typeface.SERIF
        val sansTypeface =
          ResourcesCompat.getFont(context, R.font.jost) ?: Typeface.SANS_SERIF

        val brand = meta.brand.ifBlank { "Global Balika" }
        val headerPaint =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(serifTypeface, Typeface.BOLD)
            textSize = 48f
            color = palette.cardCanvasPrimaryText
          }
        canvas.drawText(
          truncateText("$brand — Photo Bundle", headerPaint, bundleWidth - pad * 2 - 180f),
          pad.toFloat(),
          56f,
          headerPaint,
        )

        val pagePaint =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = sansTypeface
            textSize = 36f
            textAlign = Paint.Align.RIGHT
            color = palette.cardCanvasMutedText
          }
        canvas.drawText(
          "${bundleIndex + 1} / $bundleTotal",
          (bundleWidth - pad).toFloat(),
          56f,
          pagePaint,
        )

        val cardFramePaint =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = palette.cardCanvasAccent
            alpha = 90
          }
        val cardBitmapPaint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)

        items.forEachIndexed { index, item ->
          val cardBitmap =
            renderCardBitmap(
              context = context,
              meta = meta,
              palette = palette,
              photoUrl = item.photoUrl,
              focus = item.focus,
              title = item.productName,
              price = item.priceFormatted,
              fabric = item.fabric,
              sizes = item.sizes,
              colorName = item.colorName,
              sets = item.sets,
              outputScale = BUNDLE_CARD_OUTPUT_SCALE,
            )
          if (cardBitmap != null) {
            try {
              val column = index % columns
              val row = index / columns
              val left = (pad + column * (CARD_WIDTH + gap)).toFloat()
              val top = (header + row * (CARD_HEIGHT + gap)).toFloat()
              val destination =
                RectF(left, top, left + CARD_WIDTH.toFloat(), top + CARD_HEIGHT.toFloat())
              canvas.drawBitmap(cardBitmap, null, destination, cardBitmapPaint)
              canvas.drawRoundRect(destination, 8f, 8f, cardFramePaint)
            } finally {
              if (!cardBitmap.isRecycled) cardBitmap.recycle()
            }
          }
        }

        val outDir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val cutoff = System.currentTimeMillis() - 3_600_000L
        outDir.listFiles()?.forEach { old ->
          if (old.lastModified() < cutoff) {
            old.delete()
          }
        }
        val outFile =
          File(outDir, "gb_bundle_${bundleIndex + 1}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(outFile).use { fos ->
          bundle.compress(Bitmap.CompressFormat.JPEG, SHARE_JPEG_QUALITY, fos)
        }

        FileProvider.getUriForFile(
          context,
          "${context.packageName}.fileprovider",
          outFile,
        )
      } finally {
        if (!bundle.isRecycled) bundle.recycle()
      }
    }

  fun shareSingleImageUri(context: Context, uri: Uri, title: String): Boolean {
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "image/jpeg"
        putExtra(Intent.EXTRA_STREAM, uri)
        clipData = ClipData.newRawUri("image", uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    val chooser =
      Intent.createChooser(intent, title).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return try {
      context.startActivity(chooser)
      true
    } catch (_: Exception) {
      false
    }
  }

  fun shareMultipleImageUris(context: Context, uris: List<Uri>, title: String): Boolean {
    if (uris.isEmpty()) return false
    if (uris.size == 1) {
      return shareSingleImageUri(context, uris.first(), title)
    }
    val clip = ClipData.newRawUri("images", uris.first())
    uris.drop(1).forEach { uri -> clip.addItem(ClipData.Item(uri)) }
    val intent =
      Intent(Intent.ACTION_SEND_MULTIPLE).apply {
        type = "image/jpeg"
        putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
        clipData = clip
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    val chooser =
      Intent.createChooser(intent, title).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return try {
      context.startActivity(chooser)
      true
    } catch (_: Exception) {
      false
    }
  }

  private suspend fun renderCardBitmap(
    context: Context,
    meta: CatalogMeta,
    palette: BrandPalette,
    photoUrl: String?,
    focus: String,
    title: String,
    price: String,
    fabric: String,
    sizes: String,
    colorName: String,
    sets: Int?,
    outputScale: Float = SINGLE_CARD_OUTPUT_SCALE,
  ): Bitmap? {
    val productBmp = loadSoftwareBitmap(context, photoUrl)
    val logoBmp = loadLogoBitmap(context, meta)

    val safeScale = outputScale.coerceIn(1f, 2f)
    val bitmap =
      Bitmap.createBitmap(
        (CARD_WIDTH * safeScale).roundToInt(),
        (CARD_HEIGHT * safeScale).roundToInt(),
        Bitmap.Config.ARGB_8888,
      )
    val canvas = Canvas(bitmap)
    canvas.scale(safeScale, safeScale)

    // 1. Background
    canvas.drawColor(palette.cardCanvasBackground)

    // 2. Subtle outer editorial hairline border
    val borderPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = palette.cardCanvasAccent
        alpha = 110
      }
    canvas.drawRoundRect(RectF(28f, 28f, CARD_WIDTH - 28f, CARD_HEIGHT - 28f), 28f, 28f, borderPaint)

    val serifTypeface =
      ResourcesCompat.getFont(context, R.font.cormorant_garamond) ?: Typeface.SERIF
    val sansTypeface =
      ResourcesCompat.getFont(context, R.font.jost) ?: Typeface.SANS_SERIF

    // 3. Header with logo & brand name
    val headerTop = 58f
    var textStartX = 72f
    if (meta.logoOn && logoBmp != null) {
      val logoSize = 92f
      val logoRect = RectF(72f, headerTop, 72f + logoSize, headerTop + logoSize)
      val clipPath =
        android.graphics.Path().apply {
          addOval(logoRect, android.graphics.Path.Direction.CW)
        }
      canvas.save()
      canvas.clipPath(clipPath)
      canvas.drawBitmap(logoBmp, null, logoRect, Paint(Paint.FILTER_BITMAP_FLAG))
      canvas.restore()
      textStartX = 72f + logoSize + 24f
    }

    val brandPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(serifTypeface, Typeface.BOLD)
        textSize = 52f
        color = palette.cardCanvasPrimaryText
      }
    val brandText = meta.brand.ifBlank { "Global Balika" }
    canvas.drawText(brandText, textStartX, headerTop + 62f, brandPaint)

    val dividerPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 2f
        color = palette.cardCanvasAccent
        alpha = 90
      }
    canvas.drawLine(72f, 174f, CARD_WIDTH - 72f, 174f, dividerPaint)

    // 4. Photo frame using strict "contain" fit + focus alignment
    val photoFrame = RectF(68f, 198f, CARD_WIDTH - 68f, 1300f)
    val frameBgPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = if (palette.isDark) 0xFF1D181B.toInt() else 0xFFFFFFFF.toInt()
      }
    canvas.drawRoundRect(photoFrame, 24f, 24f, frameBgPaint)

    if (productBmp != null && productBmp.width > 0 && productBmp.height > 0) {
      val frameW = photoFrame.width() - 24f
      val frameH = photoFrame.height() - 24f
      val scale = minOf(frameW / productBmp.width.toFloat(), frameH / productBmp.height.toFloat())
      val dstW = productBmp.width * scale
      val dstH = productBmp.height * scale
      val dstLeft = photoFrame.left + 12f + (frameW - dstW) / 2f
      val dstTop =
        when (focus.trim().lowercase(Locale.ROOT)) {
          "top" -> photoFrame.top + 12f
          "bottom" -> photoFrame.bottom - 12f - dstH
          else -> photoFrame.top + 12f + (frameH - dstH) / 2f
        }
      val dstRect = RectF(dstLeft, dstTop, dstLeft + dstW, dstTop + dstH)
      val clip =
        android.graphics.Path().apply {
          addRoundRect(photoFrame, 24f, 24f, android.graphics.Path.Direction.CW)
        }
      canvas.save()
      canvas.clipPath(clip)
      canvas.drawBitmap(productBmp, null, dstRect, Paint(Paint.FILTER_BITMAP_FLAG))
      canvas.restore()
    } else {
      val placeholderPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          typeface = sansTypeface
          textSize = 34f
          textAlign = Paint.Align.CENTER
          color = palette.cardCanvasMutedText
        }
      canvas.drawText(
        "Photo preview unavailable",
        photoFrame.centerX(),
        photoFrame.centerY(),
        placeholderPaint,
      )
    }

    // 5. Bottom editorial details block
    val titlePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(serifTypeface, Typeface.BOLD)
        textSize = 58f
        color = palette.cardCanvasPrimaryText
      }
    canvas.drawText(truncateText(title, titlePaint, CARD_WIDTH - 144f), 72f, 1384f, titlePaint)

    val pricePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(sansTypeface, Typeface.BOLD)
        textSize = 48f
        color = palette.cardCanvasAccent
      }
    canvas.drawText(price, 72f, 1456f, pricePaint)

    val detailPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = sansTypeface
        textSize = 34f
        color = palette.cardCanvasMutedText
      }
    val specParts =
      listOfNotNull(
        fabric.takeIf { it.isNotBlank() }?.let { "Fabric: $it" },
        sizes.takeIf { it.isNotBlank() }?.let { "Sizes: $it" },
      )
    if (specParts.isNotEmpty()) {
      canvas.drawText(
        truncateText(specParts.joinToString("   •   "), detailPaint, CARD_WIDTH - 144f),
        72f,
        1520f,
        detailPaint,
      )
    }

    // Selected Colour swatch + label (+ Set count when sharing from Cart)
    val swatchCenterY = 1586f
    val swatchPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        val c = colorSwatchForName(colorName)
        color =
          android.graphics.Color.argb(
            255,
            (c.red * 255).toInt(),
            (c.green * 255).toInt(),
            (c.blue * 255).toInt(),
          )
      }
    val swatchBorderPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = palette.cardCanvasAccent
      }
    canvas.drawCircle(90f, swatchCenterY - 10f, 18f, swatchPaint)
    canvas.drawCircle(90f, swatchCenterY - 10f, 18f, swatchBorderPaint)

    val colorTextPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(sansTypeface, Typeface.BOLD)
        textSize = 36f
        color = palette.cardCanvasPrimaryText
      }
    val colorAndSetLabel =
      if (sets != null) {
        "Colour - $colorName   •   Set - $sets"
      } else {
        "Colour - $colorName"
      }
    canvas.drawText(
      truncateText(colorAndSetLabel, colorTextPaint, CARD_WIDTH - 190f),
      126f,
      swatchCenterY,
      colorTextPaint,
    )

    // Subtle footer line
    val footerPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = sansTypeface
        textSize = 26f
        color = palette.cardCanvasMutedText
        alpha = 180
      }
    canvas.drawText(brandText.uppercase(Locale.ROOT), 72f, 1672f, footerPaint)

    return bitmap
  }

  private suspend fun renderAndSaveCard(
    context: Context,
    meta: CatalogMeta,
    palette: BrandPalette,
    fileName: String,
    photoUrl: String?,
    focus: String,
    title: String,
    price: String,
    fabric: String,
    sizes: String,
    colorName: String,
    sets: Int?,
  ): Uri? {
    val bitmap =
      renderCardBitmap(
        context = context,
        meta = meta,
        palette = palette,
        photoUrl = photoUrl,
        focus = focus,
        title = title,
        price = price,
        fabric = fabric,
        sizes = sizes,
        colorName = colorName,
        sets = sets,
      ) ?: return null

    return try {
      val outDir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
      val cutoff = System.currentTimeMillis() - 3_600_000L
      outDir.listFiles()?.forEach { old ->
        if (old.lastModified() < cutoff) {
          old.delete()
        }
      }
      val outFile = File(outDir, fileName)
      FileOutputStream(outFile).use { fos ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, SHARE_JPEG_QUALITY, fos)
      }
      FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    } finally {
      if (!bitmap.isRecycled) bitmap.recycle()
    }
  }

  private fun truncateText(text: String, paint: Paint, maxWidth: Float): String {
    if (paint.measureText(text) <= maxWidth) return text
    var end = text.length
    while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
      end--
    }
    return text.substring(0, end) + "…"
  }

  private suspend fun loadSoftwareBitmap(context: Context, url: String?): Bitmap? {
    if (!isSafeImageUrl(url)) return null
    val trimmed = url!!.trim()
    if (trimmed.startsWith("data:image/", ignoreCase = true)) {
      return decodeBase64Bitmap(trimmed)
    }
    return try {
      val loader = CatalogRepository.getImageLoader(context)
      val request =
        ImageRequest.Builder(context)
          .data(trimmed)
          .allowHardware(false)
          .build()
      val result = loader.execute(request)
      if (result is SuccessResult) {
        result.drawable.toBitmap()
      } else {
        null
      }
    } catch (_: Exception) {
      null
    }
  }

  private suspend fun loadLogoBitmap(context: Context, meta: CatalogMeta): Bitmap? {
    val logo = meta.logo.trim()
    if (logo.startsWith("data:image/", ignoreCase = true)) {
      decodeBase64Bitmap(logo)?.let { return it }
    } else if (isSafeImageUrl(logo)) {
      loadSoftwareBitmap(context, logo)?.let { return it }
    }
    return BitmapFactory.decodeResource(context.resources, R.drawable.gb_brand_logo)
  }

  fun decodeBase64Bitmap(dataUri: String): Bitmap? {
    return try {
      val commaIdx = dataUri.indexOf("base64,")
      if (commaIdx == -1) return null
      val b64 = dataUri.substring(commaIdx + 7)
      val bytes = Base64.decode(b64, Base64.DEFAULT)
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (_: Exception) {
      null
    }
  }
}
