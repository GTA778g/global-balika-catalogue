# Global Balika — Android Catalogue App

Native Kotlin + Jetpack Compose wholesale ethnic-wear catalogue app for **Global Balika**.

## Live Data Source

The app fetches live product, upcoming collection, theme, team, and language configuration at launch and on refresh from:

`https://gta778g.github.io/global-balika-catalogue/catalog-data.json`

- Uses cache-busted network requests (`?v=<timestamp>`, `Cache-Control: no-store`) so studio updates appear immediately without rebuilding or redeploying the APK.
- Caches the latest catalogue snapshot on-device and caches WebP images via Coil for offline browsing with an **Offline** indicator chip.

## Features

- **Home Catalogue**: Brand logo & header, live/offline indicator with last-updated timestamp, pull-to-refresh + manual refresh, search (name, price, fabric, size, code, colour), fabric/size/price/new-arrivals filters (including `meta.customFabrics` and `meta.customSizes`), responsive product grid, and a separate **Upcoming Collection** section.
- **Product Detail**: `ContentScale.Fit` (`contain`) photo carousel with `close`, `full`, and `extra` views aligned via `focus`, up to 8 colours where tapping any colour opens a carousel of all photos for that colour, `Set` stepper (`1–99`), Add to Cart, and **1080×1740** look-card PNG generation & sharing.
- **Cart & WhatsApp Ordering**: Set quantity adjustment, persisted salesman chooser from `meta.team`, compact WhatsApp order text (`Colour - <name>` and `Set - <n>`), and batch **1080×1740** photo-card sharing (`<=10` in one share action, `>10` in 6-photo batches with Next/Previous batch).
- **Dynamic Branding & i18n**: Adapts to `meta.theme` (`ivory`, `blush`, `emerald`, `sand`, `noir`, `midnight`), `meta.font`, `meta.scale`, and `meta.lang` (`english`, `hinglish`, `hindi`) with Cormorant Garamond & Jost typography.

## Local Build & Tests

```bash
gradle assembleDebug
gradle :app:testDebugUnitTest
```
