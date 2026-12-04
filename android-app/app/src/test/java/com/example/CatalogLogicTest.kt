package com.example

import com.example.data.CatalogRepository
import com.example.i18n.AppLanguage
import com.example.i18n.stringsFor
import com.example.model.AppVersionInfo
import com.example.model.CartItem
import com.example.model.CatalogLayoutConfig
import com.example.model.CatalogMeta
import com.example.model.CatalogProduct
import com.example.model.CatalogResponse
import com.example.model.ProductColor
import com.example.model.TeamMember
import com.example.model.isSafeImageUrl
import com.example.share.ShareCardGenerator
import com.example.update.Sha256Verifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CatalogLogicTest {

  @Test
  fun `whatsapp order text omits forbidden lines and keeps compact format`() {
    val items =
      listOf(
        CartItem(
          productId = "pm1",
          productName = "GB-11041 3PC",
          priceFormatted = "₹715",
          fabric = "Cotton",
          sizes = "40 - 46",
          colorName = "Rani",
          photoUrl = "https://gb-photos.global-balika.workers.dev/pm1/color-0.webp",
          sets = 2,
        ),
        CartItem(
          productId = "pm2",
          productName = "GB 10569 CO",
          priceFormatted = "₹1,650",
          fabric = "Mul Chanderi",
          sizes = "38 - 44",
          colorName = "Green",
          photoUrl = "https://gb-photos.global-balika.workers.dev/pm2/color-0.webp",
          sets = 5,
        ),
      )

    val text = ShareCardGenerator.buildWhatsAppOrderText(items)

    assertTrue(text.contains("GB-11041 3PC\nColour - Rani\nSet - 2"))
    assertTrue(text.contains("GB 10569 CO\nColour - Green\nSet - 5"))
    assertFalse(text.contains("Total pieces"))
    assertFalse(text.contains("Estimated value"))
    assertFalse(text.contains("Catalogue:"))
    assertFalse(text.contains("Kripya"))
    assertFalse(text.contains("Photo -"))
    assertFalse(text.contains("https://"))
  }

  @Test
  fun `product helpers handle drive filtering, max 8 colors, and currency parsing`() {
    assertFalse(isSafeImageUrl("https://drive.google.com/file/d/abc/view"))
    assertFalse(isSafeImageUrl("https://docs.google.com/document/d/xyz"))
    assertFalse(isSafeImageUrl("https://drive.usercontent.google.com/download?id=123"))
    assertTrue(isSafeImageUrl("https://gb-photos.global-balika.workers.dev/p1/full.webp"))

    val manyColors = (1..12).map { ProductColor(name = "Color $it", photo = "https://example.com/$it.webp") }
    val product =
      CatalogProduct(
        id = "pmwop426z99g8",
        name = "",
        price = "₹1350",
        fabric = "Cotton ",
        sizes = "38 -44 ",
        extra = listOf("", "https://drive.google.com/bad", "https://example.com/extra.webp"),
        colors = manyColors,
      )

    assertEquals(8, product.visibleColors().size)
    assertEquals(1350, product.numericPrice())
    assertEquals("₹1,350", product.formattedPrice())
    assertEquals("GB-Z99G8", product.displayName())
    assertEquals("38 - 44", product.cleanSizes())
    assertEquals(listOf("https://example.com/extra.webp"), product.galleryPhotos())
  }

  @Test
  fun `gallery order matches website close full then extra`() {
    val product =
      CatalogProduct(
        id = "pm-order",
        close = "https://example.com/close.webp",
        full = "https://example.com/full.webp",
        extra = listOf("https://example.com/extra.webp"),
      )

    assertEquals(
      listOf(
        "https://example.com/close.webp",
        "https://example.com/full.webp",
        "https://example.com/extra.webp",
      ),
      product.galleryPhotos(),
    )
    assertEquals("https://example.com/close.webp", product.primaryPhoto())
  }

  @Test
  fun `multi photo colors return all safe color photos`() {
    val color =
      ProductColor(
        name = "Rani",
        photo = "https://gb-photos.global-balika.workers.dev/p1/color-0.webp",
        photos =
          listOf(
            "https://gb-photos.global-balika.workers.dev/p1/color-0.webp",
            "https://gb-photos.global-balika.workers.dev/p1/color-0-alt.webp",
            "https://drive.google.com/bad-link",
            "",
          ),
      )

    assertEquals(
      listOf(
        "https://gb-photos.global-balika.workers.dev/p1/color-0.webp",
        "https://gb-photos.global-balika.workers.dev/p1/color-0-alt.webp",
      ),
      color.allPhotos(),
    )
  }

  @Test
  fun `safe moshi parses live json including null fields without crashing`() {
    val json =
      """
      {
        "version": 1,
        "meta": {
          "brand": "Global Balika",
          "tagline": null,
          "theme": "blush",
          "font": "minimal",
          "scale": 115,
          "lang": "english",
          "team": [{ "name": "Aakash", "number": "+91 78508 39212" }],
          "customFabrics": null,
          "customSizes": ["36 - 42"],
          "layout": null
        },
        "products": [{
          "id": "pmx4cpzolpyt8",
          "close": "https://gb-photos.global-balika.workers.dev/pmx4cpzolpyt8/close.webp",
          "full": "https://gb-photos.global-balika.workers.dev/pmx4cpzolpyt8/full.webp",
          "extra": null,
          "colors": [{ "name": "Green", "photos": ["https://gb-photos.global-balika.workers.dev/pmx4cpzolpyt8/color-0.webp"] }],
          "name": "GB 10569 CO",
          "price": "1650",
          "fabric": "Mul Chanderi",
          "sizes": "38 - 44",
          "isNew": false
        }],
        "upcoming": [{ "id": "upcoming-1", "name": "Coming soon", "photos": ["https://gb-photos.global-balika.workers.dev/up.webp"] }]
      }
      """.trimIndent()

    val parsed = CatalogRepository.buildSafeMoshi().adapter(CatalogResponse::class.java).fromJson(json)!!
    assertEquals("Global Balika", parsed.meta.brand)
    assertEquals("", parsed.meta.tagline)
    assertEquals(emptyList<String>(), parsed.meta.customFabrics)
    assertEquals(listOf("36 - 42"), parsed.meta.customSizes)
    assertEquals(2, parsed.meta.layout.resolvedGridColumns())
    assertEquals(1, parsed.products.size)
    assertEquals(1, parsed.upcoming.size)
    assertEquals("917850839212", parsed.meta.team.first().cleanDigits())
    assertEquals("919024866218", TeamMember("Surendra", "09024866218").cleanDigits())
  }

  @Test
  fun `i18n dictionary supports english hinglish and hindi with fallback`() {
    assertEquals("Set", stringsFor(AppLanguage.ENGLISH).setLabel)
    assertEquals("Live catalogue", stringsFor(AppLanguage.HINGLISH).liveCatalogue)
    assertEquals("सेट", stringsFor(AppLanguage.HINDI).setLabel)
    assertEquals(AppLanguage.ENGLISH, AppLanguage.fromMeta("unknown-lang"))
  }

  @Test
  fun `app version parsing and comparison validate url and version code`() {
    val json =
      """
      {
        "versionCode": 3,
        "versionName": "1.2",
        "apkUrl": "https://github.com/GTA778g/global-balika-catalogue/releases/latest/download/app-debug.apk",
        "sha256": "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
        "changelog": "Layout improvements"
      }
      """.trimIndent()

    val info = CatalogRepository.buildSafeMoshi().adapter(AppVersionInfo::class.java).fromJson(json)!!
    assertEquals(3, info.versionCode)
    assertEquals("1.2", info.versionName)
    assertTrue(info.isNewerThan(2))
    assertFalse(info.isNewerThan(3))
    assertFalse(info.isNewerThan(4))

    val driveApk = info.copy(apkUrl = "https://drive.google.com/uc?id=123")
    assertFalse(driveApk.isSafeApkUrl())
    assertFalse(driveApk.isNewerThan(1))
  }

  @Test
  fun `layout config applies remote overrides and falls back safely on unknown values`() {
    val json =
      """
      {
        "gridColumns": 3,
        "cardStyle": "compact",
        "showUpcoming": false,
        "showPrice": false,
        "showFabric": true,
        "showSizes": false,
        "sectionOrder": ["upcoming", "catalogue"],
        "logoSize": "lg",
        "defaultLanguage": "hinglish"
      }
      """.trimIndent()

    val layout =
      CatalogRepository.buildSafeMoshi().adapter(CatalogLayoutConfig::class.java).fromJson(json)!!
    assertEquals(3, layout.resolvedGridColumns())
    assertTrue(layout.isCompactCard())
    assertFalse(layout.showUpcoming)
    assertFalse(layout.showPrice)
    assertEquals(listOf("upcoming", "catalogue"), layout.resolvedSectionOrder())

    val meta = CatalogMeta(logoSize = "sm", lang = "english", layout = layout)
    assertEquals("lg", meta.effectiveLogoSize())
    assertEquals("hinglish", meta.effectiveLangRaw())

    val invalid =
      CatalogLayoutConfig(
        gridColumns = 99,
        cardStyle = "unknown_mode",
        sectionOrder = listOf("bogus"),
        logoSize = "xl",
        defaultLanguage = "klingon",
      )
    assertEquals(2, invalid.resolvedGridColumns())
    assertFalse(invalid.isCompactCard())
    assertEquals(listOf("catalogue", "upcoming"), invalid.resolvedSectionOrder())

    val fallbackMeta = CatalogMeta(logoSize = "sm", lang = "hindi", layout = invalid)
    assertEquals("sm", fallbackMeta.effectiveLogoSize())
    assertEquals("hindi", fallbackMeta.effectiveLangRaw())
  }

  @Test
  fun `sha256 verifier accepts matching hash and rejects mismatch or malformed hex`() {
    val tempFile = File.createTempFile("gb_sha_test_", ".bin")
    try {
      tempFile.writeText("global-balika-apk-payload", Charsets.UTF_8)
      val actualSha = tempFile.inputStream().use { Sha256Verifier.computeSha256Hex(it) }

      assertTrue(Sha256Verifier.isValidExpectedHash(actualSha))
      assertTrue(Sha256Verifier.verifyFile(tempFile, actualSha))
      assertTrue(Sha256Verifier.verifyFile(tempFile, actualSha.uppercase()))
      assertTrue(Sha256Verifier.verifyFile(tempFile, ""))

      assertFalse(Sha256Verifier.isValidExpectedHash("not-a-valid-sha"))
      assertFalse(Sha256Verifier.verifyFile(tempFile, "not-a-valid-sha"))
      assertFalse(Sha256Verifier.verifyFile(tempFile, "0".repeat(64)))
    } finally {
      tempFile.delete()
    }
  }
}
