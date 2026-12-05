# Global Balika — Android Catalogue App

Native Kotlin + Jetpack Compose wholesale ethnic-wear catalogue app for **Global Balika**.

## Live Data Source

The app fetches live product, upcoming collection, theme, team, and language configuration at launch and on refresh from:

`https://gta778g.github.io/global-balika-catalogue/catalog-data.json`

- Uses cache-busted network requests (`?v=<timestamp>`, `Cache-Control: no-store`) so studio updates appear immediately without rebuilding or redeploying the APK.
- Caches the latest catalogue snapshot on-device and caches WebP images via Coil for offline browsing with an **Offline** indicator chip.

## Features

- **Home Catalogue**: Brand logo & header, live/offline indicator with last-updated timestamp, pull-to-refresh + manual refresh, search (name, price, fabric, size, code, colour), fabric/size/price/new-arrivals filters (including `meta.customFabrics` and `meta.customSizes`), responsive product grid, and a separate **Upcoming Collection** section.
- **Product Detail**: `ContentScale.Fit` (`contain`) photo carousel in website order (`close`, `full`, `extra`) aligned via `focus`, tap-to-open full-screen pinch/double-tap zoom, up to 8 colours where selecting a colour immediately updates the gallery, per-colour `Set` stepper (`1–99`), Add to Cart, and **1440×2320** high-resolution look-card JPEG generation & sharing.
- **Cart & WhatsApp Ordering**: Set quantity adjustment, persisted salesman chooser from `meta.team`, compact WhatsApp order text (`Colour - <name>` and `Set - <n>`), and full-resolution photo-card sharing (`<=10` as high-resolution individual cards, `>10` as full-size 6-photo bundles — all bundles are prepared and handed to one share sheet at once).
- **Dynamic Branding & i18n**: Adapts to `meta.theme` (`ivory`, `blush`, `emerald`, `sand`, `noir`, `midnight`), `meta.font`, `meta.scale`, and `meta.lang` (`english`, `hinglish`, `hindi`) with Cormorant Garamond & Jost typography.

## Local Build & Tests

```bash
gradle assembleDebug
gradle :app:testDebugUnitTest
```
