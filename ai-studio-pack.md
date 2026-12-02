# GLOBAL BALIKA — Google AI Studio Build Pack

> **Yeh ek hi file poori app ke liye kaafi hai.** Ise Google AI Studio me upload karein, ya is file ka SECTION 1 prompt copy-paste karein. SECTION 3 me aaj ka poora live catalogue data hai.

---

## 0. Google AI Studio me kaise use karein

1. Google AI Studio kholein → **Build** / **Create app**.
2. Yeh file **GLOBAL-BALIKA-AI-STUDIO-PACK.md** upload karein.
3. Prompt me likhein: **"Read this entire file. Follow SECTION 1 exactly. Use SECTION 3 as the sample data. Generate the complete project."**
4. App generate hone ke baad **live data URL** already prompt me hai — products hardcode nahi honge.
5. App ko Firebase / Netlify / Vercel / GitHub Pages par free deploy karein.
6. Play Store ke liye PWA ko **Bubblewrap/TWA** ya **Capacitor** se wrap karein. AI Studio direct APK nahi deta.

**Kabhi na dein:** GitHub token, Drive folder/file IDs, photos folder, ya catalog-studio.html.

---

## 1. MASTER PROMPT

~~~text
Build a complete, production-ready mobile-first PWA called "Global Balika" — an elegant ethnic-wear wholesale catalogue.

TECH
- React + Vite + TypeScript, Tailwind CSS, no backend.
- No API keys, no secrets, no login, no Google Drive links.
- Keep dependencies minimal. Use native fetch, Web Share API, Canvas API.
- The app must work as a normal website and as an installable PWA on Android/iOS.

DATA SOURCE — the only source of truth
Fetch at launch:
https://gta778g.github.io/global-balika-catalogue/catalog-data.json

Use `fetch(url, { cache: "no-store" })` or `?v=Date.now()` so studio updates appear immediately.
If offline, show the last successfully cached copy and an "Offline" chip.

JSON contract:
{
  "version": 1,
  "generatedAt": "ISO date",
  "meta": {
    "brand": "Global Balika",
    "tagline": "",
    "whatsapp": "",
    "theme": "ivory | noir | blush | emerald | sand | midnight",
    "font": "classic | minimal | ...",
    "scale": 100,
    "lang": "english | hinglish | hindi",
    "logoOn": true,
    "logoSize": "sm | md | lg",
    "logo": "https://... or data:image/...",
    "team": [{ "name": "Aakash", "number": "+91 ..." }],
    "customFabrics": [],
    "customSizes": []
  },
  "products": [{
    "id": "pm...",
    "close": "https://.../close.webp",
    "full": "https://.../full.webp",
    "extra": ["https://.../0.webp"],
    "colors": [{ "name": "Green", "photo": "https://...", "photos": ["https://..."] }],
    "name": "GB 10569 CO",
    "price": "1650",
    "fabric": "Mul Chanderi",
    "sizes": "38 - 44",
    "side": "left",
    "fit": "cover",
    "focus": "center",
    "addedAt": 1796108659941,
    "isNew": false
  }],
  "upcoming": [{ "id": "upcoming-1", "name": "Coming soon", "photos": ["https://..."] }]
}

Never hardcode products or image URLs. The catalogue changes only through catalog-data.json.

SCREENS / FEATURES
1. Home
- Header: logo (or monogram if logo is empty), brand, tagline.
- Search by product name, price, fabric, size or code.
- Filters: fabric, size, price range. Use meta.customFabrics and meta.customSizes too.
- Product grid: main image, NEW badge when isNew, name, ₹ price, fabric, sizes, colour chips.
- Upcoming/Coming Soon must be a separate section, never mixed into the main grid.
- Show product count and a manual "Refresh catalogue" button.

2. Product detail
- Image carousel with close-up, full look and extra photos.
- Max 8 colours. Clicking a colour opens a carousel containing every photo of that colour.
- Colour selector, set quantity +/- (1–99), Add to cart.
- Use `object-fit: contain` for product photos, with focus position from `focus` (top/center/bottom).

3. Cart
- Items: product, colour, set count, remove, total sets.
- Compact WhatsApp order text. Exact rules:
  - Do NOT add "Total pieces", "Estimated value", "Catalogue:" or "Kripya..." lines.
  - Allowed extra lines only: `Colour - <name>` and `Set - <n>`.
  - Do NOT add a `Photo -` URL or any photo link line.
- Salesman chooser from meta.team. Remember the last choice in localStorage.
- "Send on WhatsApp" opens `https://wa.me/<digits>?text=<encoded text>`.

4. Sharing
- Product share image: 1080×1740 canvas, `contain` fit, with product photo, name, price, fabric, sizes and selected colour.
- Use the selected colour photo for salesman sharing.
- Use Web Share API with files when supported; otherwise download the image.
- Cart photo sharing:
  - 10 or fewer photos: share them individually in one action.
  - More than 10 photos: create 6-photo bundles and offer "Next batch".
  - Photo-share mode sends only photos/bundles, no separate text. Details must be printed on each photo.
- Never expose Drive folder IDs or drive.google.com/docs.google.com URLs.

5. PWA
- `manifest.webmanifest` with name, short_name, theme_color, background_color, display standalone, icons.
- Service worker: precache app shell; network-first for catalog-data.json; cache-first for images.
- Install prompt and iOS "Add to Home Screen" hint.
- Works offline with the last catalogue snapshot.

DESIGN
- Elegant ivory / maroon / gold palette; Cormorant Garamond headings + Jost body.
- Respect meta.theme and meta.font with CSS variables; support dark themes noir/midnight.
- Mobile-first, safe-area insets, sticky bottom cart bar, accessible buttons and alt text.
- Respect `prefers-reduced-motion`.
- No heavy animation libraries; use CSS transitions only.

LANGUAGE
- Support meta.lang: english, hinglish, hindi.
- Central i18n dictionary; fall back to English for missing keys.
- Keep WhatsApp text compact and natural.

PERFORMANCE
- Lazy-load images, skeleton placeholders, no layout shift.
- Cache data and images for offline use.
- No infinite re-render; memoize derived lists.
- Keep first load fast on a mid-range Android phone.

UPDATE FLOW — very important
- The app reads catalog-data.json at runtime. New products published from the studio must appear after refresh without rebuilding or redeploying the app.
- Do not bundle product data into the JS build.
- Add a visible "Live catalogue" indicator with last-updated time.

DELIVERABLES
- Complete project: package.json, vite config, src/, public/manifest.webmanifest, service worker, icons, README.
- README must include: local run, build, deploy to Firebase/Netlify/Vercel/GitHub Pages, and how to wrap the PWA for Play Store using Bubblewrap/TWA or Capacitor.

The complete sample catalogue JSON is included in SECTION 3 of this file. Use that JSON as the exact data shape. The live endpoint is the URL above.
~~~

---

## 2. DATA CONTRACT (short)

The app must fetch the live file at runtime:

~~~text
https://gta778g.github.io/global-balika-catalogue/catalog-data.json
~~~

Top-level keys:

- **meta** — brand, tagline, whatsapp, theme, font, scale, lang, logo, team, customFabrics, customSizes
- **products** — id, close, full, extra, colors, name, price, fabric, sizes, side, fit, focus, addedAt, isNew
- **upcoming** — id, name, photos

Image URLs are already WebP and served from Cloudflare. Use them directly. Never add Drive URLs.

---

## 3. catalog-data.json — FULL LIVE SAMPLE (49 products + 4 upcoming)

~~~json
{
  "version": 1,
  "app": "global-balika-catalogue",
  "generatedAt": "2026-12-02T05:12:30.711Z",
  "meta": {
    "brand": "Global Balika",
    "tagline": "",
    "whatsapp": "",
    "theme": "blush",
    "font": "minimal",
    "scale": 115,
    "lang": "english",
    "logoOn": true,
    "logoSize": "md",
    "logo": "data:image/jpeg;base64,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w/MXqh+m5wAAGxrnOAwAAAAAAAAAAAAAAAAAGQ9PIgKAAAAAeoY0DAAAAAAAAAAP/8QAAv/aAAwDAQACAAMAAAAhAAAAAAAAEIkcYww4ckgIAAAAAAAAAAAAAAAAc04AAAAAMIA0ooIAAAAAAAAAAAAEswAAAAAEEQwIAAQMEAAAAAAAAAAIcgAAAAQgwoAQUAAAQkkAAAAAAAAMYAAAAAAAo8kIE0EEAAAQkAAAAAAEcAAAAAEIsUIgowocYAAAAkkAAAAAk4AAAAEMAQEEMAcQ8AAAAAAgIAAAQ4AAAAAUokoAAUAkcYAAAAAAQIAAA8AAAAAAAAUMAE4QE0IAAAAAAAgAAU8AAAAAAAAAso4U0YIIAAAAAAAQIAAwAAAAAAAAAwk0kYYggAAAAAAAA8AcAAAAAAAAAAAQ08wscwIAAAAAAAQA8AAAAAAAAAAAAsIIwwMoAAAAAAAQMUE8UsMAIMMEEEE8cwwocAAAAAAAE8UUg88UUk4Y0wsg4As8MIAAAAAAAA88U0kcUUAsA4AswoUwgAAAAAAAAAowwUQMk8U4ogA8cMgAk8AE80AAAAAUAAMc4k4UMoIoAog0QUcAQEYAAAAAgAQ0gYAsYo4IkUM44QA4EM40AAAAEAAAwwwQwwQwwAswY8o8s40AAoAEEYgAAEgAAAAAAAsc4AAocQ8AAwAogwQAAAAwMAAAAAAAQccYw0ssIQwEc4wgAAAAQYEEEEAEccgAEIMMMMAMAEEgAAAAAAQAoEEIEoIYMg8s4E8w8g8QAAAAAAAAQY8wwwQwwwU04wwww00QAAAAAAAAAAAUkMAAUEAgQUAAAAUAAAAAAAAAAAAAAw4IM4QAAEsMMIwAAAAAAAAAAAAAAAAAc+8c8888ggAAAAAAAAAA/8QAAv/aAAwDAQACAAMAAAAQ88888888840s88Msc4888888888888888888888888884888sc08888888888888M8888884k840888M48888888888wM888888kw88sA888880888888888c8888888s8E04cww888808888888Y888888kY84cs40UM88888c88888k8888880ccwwoMcAM888888o888848888888MYYccw88088888888Y888Y888888888888Q4c48888888848888888888888oYIooU8U88888888U8s88888888888o0sYU888888888888Q888888888888sY08wY88888888s8k888888888888sIcoYEc88888888888IQQw8w008888gQ84MI8888888sAYscoc48oMUcoMoMo80M88888888s8s8c8Io8ko84o8k8088888888888o8E8o4k48M00AI4w8osE88kQ888884888Q800s0sUoYYkIk0o88U088888o8800oMMUU4Q8A8kEQkkwoYg88888088488888888Es8480g888Q008884c88sU8888888I40YY0Es8kw4wcUo88888Y4888888ok08c8sssccMs880888888Q00w80088w048480w0w0ws8888888swgQUwQcA0wokgg4AUoooc888888888c08888888800888884c88888888888Y88888c8ssE8888k888888888888888c888E8IE0840s88888888888888888g/8APPPPPIQPPPPPPPPPPP/EABQRAQAAAAAAAAAAAAAAAAAAAJD/2gAIAQIBAT8ASz//xAAZEQABBQAAAAAAAAAAAAAAAAABIDAxQZD/2gAIAQMBAT8A0ZNLEuf/xABLEAABAgQBBgcNBgUCBgMAAAABAgMABAUREhATISIxUQYgMjVBcXIUIzM0QEJQUmFzgZGxFTBTYoKhJCVjg8EWQ1RgssLR4TZEcP/aAAgBAQABPwLy+8XjRGiLf/k+ZczQcw6t7X9L02WTNTSGlHRDdGkkN4SjFpvcx3Mxmi1m04N0VOUEpNFCTotcelaZSzNkLJGbCtI6YlqbKyy8bSTfLVaW5NzDSk6BhsoxUKKZZnOoXiA5XpDCbXtBBGWhTaGH1IWdCx+/FWhK0KQpNwYqcuJeccQBYdHo+mzwlnbOC7SuUIekZKcaGqNmhQh+iTLZetpCRce2CCDYxQm5Zc1306w5A41afz06rVtg1fSFAm2syWCde+jJXqcE3mUdJ1hDSsDqFblCElKkhQOg8Wq01uYaW4lPfQPSEstKH21KvYK02hC0rSFJNwRFZt9nP9UJT0nYIpNULD1nnDm8MS85LzA704Dl2RMVxlYfZwECxTiinUYzSM6tWFHRDvB1oqRm12HTE1QH0Ycwce+H5V9g2cbKfQzOazqM7yL60Hg/KqbJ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",
    "team": [
      {
        "name": "Aakash",
        "number": "+91 78508 39212"
      },
      {
        "name": "Surendra",
        "number": "+91 90248 66218"
      },
      {
        "name": "Virendra",
        "number": "+91 92570 36398"
      },
      {
        "name": "Harsh",
        "number": "+91 96606 28808"
      }
    ],
    "customFabrics": [],
    "customSizes": []
  },
  "products": [
    {
      "id": "pmx4cpzolpyt8",
      "close": "https://gb-photos.global-balika.workers.dev/pmx4cpzolpyt8/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx4cpzolpyt8/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmx4cpzolpyt8/0.webp",
        "https://gb-photos.global-balika.workers.dev/pmx4cpzolpyt8/1.webp"
      ],
      "colors": [
        {
          "name": "Green",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx4cpzolpyt8/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx4cpzolpyt8/color-0.webp"
        },
        {
          "name": "Pink",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx4cpzolpyt8/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx4cpzolpyt8/color-1.webp"
        }
      ],
      "name": "GB 10569 CO",
      "price": "1650",
      "fabric": "Mul Chanderi",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796108659941,
      "isNew": false
    },
    {
      "id": "pmx4ayreco060",
      "close": "https://gb-photos.global-balika.workers.dev/pmx4ayreco060/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx4ayreco060/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmx4ayreco060/0.webp",
        "https://gb-photos.global-balika.workers.dev/pmx4ayreco060/1.webp",
        "https://gb-photos.global-balika.workers.dev/pmx4ayreco060/2.webp",
        "https://gb-photos.global-balika.workers.dev/pmx4ayreco060/3.webp",
        ""
      ],
      "colors": [
        {
          "name": "Rani",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx4ayreco060/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx4ayreco060/color-0.webp"
        },
        {
          "name": "Blue",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx4ayreco060/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx4ayreco060/color-1.webp"
        },
        {
          "name": "Purple",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx4ayreco060/color-2.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx4ayreco060/color-2.webp"
        }
      ],
      "name": "GB-11041 3PC",
      "price": "715",
      "fabric": "Cotton",
      "sizes": "40 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796105709876,
      "isNew": true
    },
    {
      "id": "pmx4as1uqnbsu",
      "close": "https://gb-photos.global-balika.workers.dev/pmx4as1uqnbsu/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx4as1uqnbsu/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmx4as1uqnbsu/0.webp",
        "https://gb-photos.global-balika.workers.dev/pmx4as1uqnbsu/1.webp",
        "https://gb-photos.global-balika.workers.dev/pmx4as1uqnbsu/2.webp",
        "https://gb-photos.global-balika.workers.dev/pmx4as1uqnbsu/3.webp",
        "https://gb-photos.global-balika.workers.dev/pmx4as1uqnbsu/4.webp",
        "https://gb-photos.global-balika.workers.dev/pmx4as1uqnbsu/5.webp",
        "https://gb-photos.global-balika.workers.dev/pmx4as1uqnbsu/6.webp"
      ],
      "colors": [
        {
          "name": "Black",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx4as1uqnbsu/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx4as1uqnbsu/color-0.webp"
        },
        {
          "name": "Blue",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx4as1uqnbsu/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx4as1uqnbsu/color-1.webp"
        },
        {
          "name": "Maroon",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx4as1uqnbsu/color-2.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx4as1uqnbsu/color-2.webp"
        }
      ],
      "name": "GB-11040 3PC",
      "price": "715",
      "fabric": "Cotton",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796105396834,
      "isNew": true
    },
    {
      "id": "pmx4aowhnbj9s",
      "close": "https://gb-photos.global-balika.workers.dev/pmx4aowhnbj9s/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx4aowhnbj9s/full.webp",
      "extra": [
        ""
      ],
      "colors": [
        {
          "name": "Pink",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx4aowhnbj9s/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx4aowhnbj9s/color-0.webp"
        }
      ],
      "name": "GB-11081 3PM",
      "price": "2195",
      "fabric": "Crepe",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796105249915,
      "isNew": true
    },
    {
      "id": "pmx4amqhmjdd3",
      "close": "https://gb-photos.global-balika.workers.dev/pmx4amqhmjdd3/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx4amqhmjdd3/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Black",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx4amqhmjdd3/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx4amqhmjdd3/color-0.webp"
        }
      ],
      "name": "GB-10973 3PM",
      "price": "1995",
      "fabric": "Crepe",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796105148826,
      "isNew": true
    },
    {
      "id": "pmx4a8e0ppqnh",
      "close": "https://gb-photos.global-balika.workers.dev/pmx4a8e0ppqnh/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx4a8e0ppqnh/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Yellow",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx4a8e0ppqnh/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx4a8e0ppqnh/color-0.webp"
        }
      ],
      "name": "GB-10972 3PM",
      "price": "1995",
      "fabric": "Crepe",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796104479481,
      "isNew": true
    },
    {
      "id": "pmx4a3e814ob5",
      "close": "https://gb-photos.global-balika.workers.dev/pmx4a3e814ob5/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx4a3e814ob5/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Beige",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx4a3e814ob5/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx4a3e814ob5/color-0.webp"
        }
      ],
      "name": "GB-10991 3PM",
      "price": "2195",
      "fabric": "Crepe",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796104246465,
      "isNew": true
    },
    {
      "id": "pmx4a136x3lzu",
      "close": "https://gb-photos.global-balika.workers.dev/pmx4a136x3lzu/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx4a136x3lzu/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Blue",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx4a136x3lzu/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx4a136x3lzu/color-0.webp"
        }
      ],
      "name": "GB-10992 3PM",
      "price": "2095",
      "fabric": "Crepe",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796104138857,
      "isNew": true
    },
    {
      "id": "pmx49xtt5cs2n",
      "close": "https://gb-photos.global-balika.workers.dev/pmx49xtt5cs2n/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx49xtt5cs2n/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmx49xtt5cs2n/0.webp",
        "https://gb-photos.global-balika.workers.dev/pmx49xtt5cs2n/1.webp",
        "https://gb-photos.global-balika.workers.dev/pmx49xtt5cs2n/2.webp",
        "https://gb-photos.global-balika.workers.dev/pmx49xtt5cs2n/3.webp"
      ],
      "colors": [
        {
          "name": "Yellow",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx49xtt5cs2n/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx49xtt5cs2n/color-0.webp"
        },
        {
          "name": "Brown ",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx49xtt5cs2n/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx49xtt5cs2n/color-1.webp"
        },
        {
          "name": "Maroon",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx49xtt5cs2n/color-2.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx49xtt5cs2n/color-2.webp"
        }
      ],
      "name": "GB-11079 3PM",
      "price": "1950",
      "fabric": "Pure Muslin",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796103986729,
      "isNew": true
    },
    {
      "id": "pmx49vvwpzeid",
      "close": "https://gb-photos.global-balika.workers.dev/pmx49vvwpzeid/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx49vvwpzeid/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Teal Blue",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx49vvwpzeid/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx49vvwpzeid/color-0.webp"
        }
      ],
      "name": "GB 10760 3PM",
      "price": "1925",
      "fabric": "Crepe",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796103896137,
      "isNew": true
    },
    {
      "id": "pmx49lqgo2wji",
      "close": "https://gb-photos.global-balika.workers.dev/pmx49lqgo2wji/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx49lqgo2wji/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Maroon",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx49lqgo2wji/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx49lqgo2wji/color-0.webp"
        }
      ],
      "name": "GB-11080 3PM",
      "price": "2095",
      "fabric": "Crepe",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796103422520,
      "isNew": true
    },
    {
      "id": "pmx315x0kd19s",
      "close": "https://gb-photos.global-balika.workers.dev/pmx315x0kd19s/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx315x0kd19s/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmx315x0kd19s/0.webp",
        "https://gb-photos.global-balika.workers.dev/pmx315x0kd19s/1.webp"
      ],
      "colors": [
        {
          "name": "Red",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx315x0kd19s/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx315x0kd19s/color-0.webp"
        },
        {
          "name": "Yellow",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx315x0kd19s/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx315x0kd19s/color-1.webp"
        }
      ],
      "name": "GB 10848 3PC",
      "price": "850",
      "fabric": "Cotton",
      "sizes": "38 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796028781412,
      "isNew": true
    },
    {
      "id": "pmx314bl4dqpt",
      "close": "https://gb-photos.global-balika.workers.dev/pmx314bl4dqpt/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx314bl4dqpt/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Pink",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx314bl4dqpt/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx314bl4dqpt/color-0.webp"
        }
      ],
      "name": "GB 10844 3PM",
      "price": "1895",
      "fabric": "Gajji Silk",
      "sizes": "40 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796028706984,
      "isNew": true
    },
    {
      "id": "pmx312150mf33",
      "close": "https://gb-photos.global-balika.workers.dev/pmx312150mf33/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx312150mf33/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Red",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx312150mf33/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx312150mf33/color-0.webp"
        }
      ],
      "name": "GB-10846 3PM",
      "price": "1695",
      "fabric": "Gajji Silk",
      "sizes": "40 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796028600132,
      "isNew": true
    },
    {
      "id": "pmx30z0655n8n",
      "close": "https://gb-photos.global-balika.workers.dev/pmx30z0655n8n/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx30z0655n8n/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Red",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx30z0655n8n/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx30z0655n8n/color-0.webp"
        }
      ],
      "name": "GB 10845 3MP",
      "price": "1895",
      "fabric": "Gajji Silk",
      "sizes": "40 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796028458910,
      "isNew": true
    },
    {
      "id": "pmx30xia48fmc",
      "close": "https://gb-photos.global-balika.workers.dev/pmx30xia48fmc/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx30xia48fmc/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Blue",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx30xia48fmc/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx30xia48fmc/color-0.webp"
        }
      ],
      "name": "GB 10868 3PM",
      "price": "2095",
      "fabric": "Russian Silk",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796028389068,
      "isNew": true
    },
    {
      "id": "pmx30n62rrwnf",
      "close": "https://gb-photos.global-balika.workers.dev/pmx30n62rrwnf/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx30n62rrwnf/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Coffee",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx30n62rrwnf/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx30n62rrwnf/color-0.webp"
        }
      ],
      "name": "GB 10870 AK",
      "price": "2295",
      "fabric": "Chinnon",
      "sizes": "40 -46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796027906691,
      "isNew": true
    },
    {
      "id": "pmx305esskg0b",
      "close": "https://gb-photos.global-balika.workers.dev/pmx305esskg0b/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx305esskg0b/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Black",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx305esskg0b/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx305esskg0b/color-0.webp"
        }
      ],
      "name": "GB 10916 FS",
      "price": "1495",
      "fabric": "Crepe",
      "sizes": "40 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796027078188,
      "isNew": true
    },
    {
      "id": "pmx303w14c9pn",
      "close": "https://gb-photos.global-balika.workers.dev/pmx303w14c9pn/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx303w14c9pn/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Cream",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx303w14c9pn/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx303w14c9pn/color-0.webp"
        }
      ],
      "name": "GB-10891 3PM",
      "price": "1750",
      "fabric": "Gajji Silk",
      "sizes": "40 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796027007208,
      "isNew": true
    },
    {
      "id": "pmx2zy2icjs0t",
      "close": "https://gb-photos.global-balika.workers.dev/pmx2zy2icjs0t/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx2zy2icjs0t/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmx2zy2icjs0t/0.webp"
      ],
      "colors": [
        {
          "name": "Cream",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx2zy2icjs0t/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx2zy2icjs0t/color-0.webp"
        }
      ],
      "name": "GB-10892 3PM",
      "price": "1750",
      "fabric": "Gajji Silk",
      "sizes": "40 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796026735668,
      "isNew": true
    },
    {
      "id": "pmx2zcyi1y1k9",
      "close": "https://gb-photos.global-balika.workers.dev/pmx2zcyi1y1k9/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx2zcyi1y1k9/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Purple",
          "photos": [],
          "photo": ""
        }
      ],
      "name": "GB 9264 CO",
      "price": "1525",
      "fabric": "Russian Silk",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796025750697,
      "isNew": true
    },
    {
      "id": "pmx2zbmpl3967",
      "close": "https://gb-photos.global-balika.workers.dev/pmx2zbmpl3967/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx2zbmpl3967/full.webp",
      "extra": [],
      "colors": [],
      "name": "GB 10929 KT",
      "price": "1425",
      "fabric": "Crepe",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796025688761,
      "isNew": true
    },
    {
      "id": "pmx2z9pzt059h",
      "close": "https://gb-photos.global-balika.workers.dev/pmx2z9pzt059h/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx2z9pzt059h/full.webp",
      "extra": [],
      "colors": [],
      "name": "GB 10934 KT",
      "price": "1425",
      "fabric": "Crepe",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796025599705,
      "isNew": true
    },
    {
      "id": "pmx2yn335hgcy",
      "close": "https://gb-photos.global-balika.workers.dev/pmx2yn335hgcy/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx2yn335hgcy/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Black",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx2yn335hgcy/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx2yn335hgcy/color-0.webp"
        }
      ],
      "name": "GB-10934 3PM",
      "price": "2095",
      "fabric": "Crepe",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796024543585,
      "isNew": true
    },
    {
      "id": "pmx2ycz0h3tvt",
      "close": "https://gb-photos.global-balika.workers.dev/pmx2ycz0h3tvt/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx2ycz0h3tvt/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Red",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx2ycz0h3tvt/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx2ycz0h3tvt/color-0.webp"
        }
      ],
      "name": "GB 10935 CO",
      "price": "1275",
      "fabric": "Pure Muslin",
      "sizes": "38 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796024071745,
      "isNew": true
    },
    {
      "id": "pmx2y9vk0oygt",
      "close": "https://gb-photos.global-balika.workers.dev/pmx2y9vk0oygt/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx2y9vk0oygt/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Beige",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx2y9vk0oygt/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx2y9vk0oygt/color-0.webp"
        }
      ],
      "name": "GB-11014 AK",
      "price": "2875",
      "fabric": "Shimmer Jacquard",
      "sizes": "38 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796023927296,
      "isNew": true
    },
    {
      "id": "pmx2y6neolve7",
      "close": "https://gb-photos.global-balika.workers.dev/pmx2y6neolve7/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx2y6neolve7/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Pink",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx2y6neolve7/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx2y6neolve7/color-0.webp"
        }
      ],
      "name": "GB 11013 AK",
      "price": "2875",
      "fabric": "Shimmer Jacquard",
      "sizes": "38 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796023776768,
      "isNew": true
    },
    {
      "id": "pmx2xus8fez81",
      "close": "https://gb-photos.global-balika.workers.dev/pmx2xus8fez81/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx2xus8fez81/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmx2xus8fez81/0.webp",
        "https://gb-photos.global-balika.workers.dev/pmx2xus8fez81/1.webp"
      ],
      "colors": [
        {
          "name": "Rani",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx2xus8fez81/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx2xus8fez81/color-0.webp"
        },
        {
          "name": "Red",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx2xus8fez81/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx2xus8fez81/color-1.webp"
        }
      ],
      "name": "GB 11028 3PF",
      "price": "2095",
      "fabric": "Georgette ",
      "sizes": "40 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1796023223151,
      "isNew": true
    },
    {
      "id": "pmx09xoukzyjr",
      "close": "https://gb-photos.global-balika.workers.dev/pmx09xoukzyjr/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx09xoukzyjr/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Brown",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx09xoukzyjr/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx09xoukzyjr/color-0.webp"
        }
      ],
      "name": "GB 10925 Co",
      "price": "1335",
      "fabric": "Glass Tissu",
      "sizes": "38 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795862115596,
      "isNew": true
    },
    {
      "id": "pmx09u1w42b1z",
      "close": "https://gb-photos.global-balika.workers.dev/pmx09u1w42b1z/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx09u1w42b1z/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Coffee",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx09u1w42b1z/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx09u1w42b1z/color-0.webp"
        },
        {
          "name": "Purple",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx09u1w42b1z/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx09u1w42b1z/color-1.webp"
        }
      ],
      "name": "",
      "price": "715",
      "fabric": "Cotton",
      "sizes": "40 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795861945876,
      "isNew": true
    },
    {
      "id": "pmx09ofb0bf4w",
      "close": "https://gb-photos.global-balika.workers.dev/pmx09ofb0bf4w/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx09ofb0bf4w/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Black",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx09ofb0bf4w/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx09ofb0bf4w/color-0.webp"
        },
        {
          "name": "Blue",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx09ofb0bf4w/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx09ofb0bf4w/color-1.webp"
        }
      ],
      "name": "GB 11029 3PC",
      "price": "670",
      "fabric": "Cotton",
      "sizes": "40 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795861683324,
      "isNew": true
    },
    {
      "id": "pmx09klsspavw",
      "close": "https://gb-photos.global-balika.workers.dev/pmx09klsspavw/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx09klsspavw/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmx09klsspavw/0.webp"
      ],
      "colors": [
        {
          "name": "Blue",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx09klsspavw/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx09klsspavw/color-0.webp"
        },
        {
          "name": "Green",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx09klsspavw/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx09klsspavw/color-1.webp"
        },
        {
          "name": "Pink",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx09klsspavw/color-2.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx09klsspavw/color-2.webp"
        }
      ],
      "name": "GB 11030 3PC",
      "price": "735",
      "fabric": "Cotton",
      "sizes": "40 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795861505116,
      "isNew": true
    },
    {
      "id": "pmx09b8u3ydfi",
      "close": "https://gb-photos.global-balika.workers.dev/pmx09b8u3ydfi/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx09b8u3ydfi/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmx09b8u3ydfi/0.webp"
      ],
      "colors": [
        {
          "name": "Green",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx09b8u3ydfi/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx09b8u3ydfi/color-0.webp"
        },
        {
          "name": "Purple",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx09b8u3ydfi/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx09b8u3ydfi/color-1.webp"
        },
        {
          "name": "Rani",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx09b8u3ydfi/color-2.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx09b8u3ydfi/color-2.webp"
        }
      ],
      "name": "GB 11031 3PC",
      "price": "715",
      "fabric": "Cotton",
      "sizes": "40 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795861068411,
      "isNew": true
    },
    {
      "id": "pmx094y5nhlo3",
      "close": "https://gb-photos.global-balika.workers.dev/pmx094y5nhlo3/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx094y5nhlo3/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmx094y5nhlo3/0.webp"
      ],
      "colors": [
        {
          "name": "Blue",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx094y5nhlo3/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx094y5nhlo3/color-0.webp"
        },
        {
          "name": "Rani",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx094y5nhlo3/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx094y5nhlo3/color-1.webp"
        },
        {
          "name": "Rust",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx094y5nhlo3/color-2.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx094y5nhlo3/color-2.webp"
        }
      ],
      "name": "GB 11032 3PC",
      "price": "680",
      "fabric": "Cotton",
      "sizes": "40 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795860774635,
      "isNew": true
    },
    {
      "id": "pmx08nehsqdwm",
      "close": "https://gb-photos.global-balika.workers.dev/pmx08nehsqdwm/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmx08nehsqdwm/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Green",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx08nehsqdwm/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx08nehsqdwm/color-0.webp"
        },
        {
          "name": "Yellow",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmx08nehsqdwm/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmx08nehsqdwm/color-1.webp"
        }
      ],
      "name": "GB 11033 3PC",
      "price": "735",
      "fabric": "Cotoon",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795859956000,
      "isNew": true
    },
    {
      "id": "pmwyvtq2dg8hc",
      "close": "https://gb-photos.global-balika.workers.dev/pmwyvtq2dg8hc/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmwyvtq2dg8hc/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmwyvtq2dg8hc/0.webp",
        "https://gb-photos.global-balika.workers.dev/pmwyvtq2dg8hc/1.webp"
      ],
      "colors": [
        {
          "name": "Pink",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwyvtq2dg8hc/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwyvtq2dg8hc/color-0.webp"
        },
        {
          "name": "Blue",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwyvtq2dg8hc/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwyvtq2dg8hc/color-1.webp"
        }
      ],
      "name": "GB 9592 FS",
      "price": "1425",
      "fabric": "Cotton",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795777949749,
      "isNew": true
    },
    {
      "id": "pmwyv2lh04tx1",
      "close": "https://gb-photos.global-balika.workers.dev/pmwyv2lh04tx1/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmwyv2lh04tx1/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmwyv2lh04tx1/0.webp",
        "https://gb-photos.global-balika.workers.dev/pmwyv2lh04tx1/1.webp",
        "https://gb-photos.global-balika.workers.dev/pmwyv2lh04tx1/2.webp",
        ""
      ],
      "colors": [
        {
          "name": "Green",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwyv2lh04tx1/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwyv2lh04tx1/color-0.webp"
        },
        {
          "name": "Coffee",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwyv2lh04tx1/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwyv2lh04tx1/color-1.webp"
        }
      ],
      "name": "GB 11018 3PC",
      "price": "785",
      "fabric": "Cotton",
      "sizes": "40 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795776684084,
      "isNew": true
    },
    {
      "id": "pmwyukijudvee",
      "close": "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/0.webp",
        "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/1.webp",
        "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/2.webp",
        "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/3.webp",
        "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/4.webp",
        "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/5.webp",
        "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/6.webp",
        "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/7.webp",
        "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/8.webp",
        "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/9.webp"
      ],
      "colors": [
        {
          "name": "Black ",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/color-0.webp"
        },
        {
          "name": "Blue",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/color-1.webp"
        },
        {
          "name": "Rani",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/color-2.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/color-2.webp"
        },
        {
          "name": "Rust",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/color-3.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/color-3.webp"
        },
        {
          "name": "Coffee",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/color-4.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/color-4.webp"
        },
        {
          "name": "Yellow",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/color-5.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwyukijudvee/color-5.webp"
        }
      ],
      "name": "GB 11015 3PC",
      "price": "715",
      "fabric": "Cotton",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795775840490,
      "isNew": true
    },
    {
      "id": "pmwypq1cr45hc",
      "close": "https://gb-photos.global-balika.workers.dev/pmwypq1cr45hc/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmwypq1cr45hc/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmwypq1cr45hc/0.webp",
        "https://gb-photos.global-balika.workers.dev/pmwypq1cr45hc/1.webp"
      ],
      "colors": [
        {
          "name": "Blue ",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwypq1cr45hc/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwypq1cr45hc/color-0.webp"
        },
        {
          "name": "Coffee",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwypq1cr45hc/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwypq1cr45hc/color-1.webp"
        },
        {
          "name": "Green",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwypq1cr45hc/color-2.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwypq1cr45hc/color-2.webp"
        },
        {
          "name": "Wine",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwypq1cr45hc/color-3.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwypq1cr45hc/color-3.webp"
        }
      ],
      "name": "GB 11017 3PC",
      "price": "785",
      "fabric": "Cotton",
      "sizes": "40 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795767700059,
      "isNew": true
    },
    {
      "id": "pmwypii63dnz8",
      "close": "https://gb-photos.global-balika.workers.dev/pmwypii63dnz8/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmwypii63dnz8/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmwypii63dnz8/0.webp"
      ],
      "colors": [
        {
          "name": "Blue",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwypii63dnz8/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwypii63dnz8/color-0.webp"
        },
        {
          "name": "Coffee",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwypii63dnz8/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwypii63dnz8/color-1.webp"
        },
        {
          "name": "Maroon",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwypii63dnz8/color-2.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwypii63dnz8/color-2.webp"
        }
      ],
      "name": "GB 11016 3PC",
      "price": "725",
      "fabric": "Cotton",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795767348603,
      "isNew": true
    },
    {
      "id": "pmwynljdbiuto",
      "close": "https://gb-photos.global-balika.workers.dev/pmwynljdbiuto/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmwynljdbiuto/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmwynljdbiuto/0.webp",
        "https://gb-photos.global-balika.workers.dev/pmwynljdbiuto/1.webp"
      ],
      "colors": [
        {
          "name": "Cream",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwynljdbiuto/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwynljdbiuto/color-0.webp"
        },
        {
          "name": "Pink",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwynljdbiuto/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwynljdbiuto/color-1.webp"
        }
      ],
      "name": "GB 10967 CO",
      "price": "2395",
      "fabric": "Upada Silk",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795764130895,
      "isNew": true
    },
    {
      "id": "pmwylp7qkg9at",
      "close": "https://gb-photos.global-balika.workers.dev/pmwylp7qkg9at/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmwylp7qkg9at/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmwylp7qkg9at/0.webp",
        "https://gb-photos.global-balika.workers.dev/pmwylp7qkg9at/1.webp",
        "https://gb-photos.global-balika.workers.dev/pmwylp7qkg9at/2.webp",
        "https://gb-photos.global-balika.workers.dev/pmwylp7qkg9at/3.webp"
      ],
      "colors": [
        {
          "name": "Forzy",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwylp7qkg9at/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwylp7qkg9at/color-0.webp"
        },
        {
          "name": "Mustard",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwylp7qkg9at/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwylp7qkg9at/color-1.webp"
        },
        {
          "name": "Pink",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwylp7qkg9at/color-2.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwylp7qkg9at/color-2.webp"
        }
      ],
      "name": "",
      "price": "1395",
      "fabric": "Cotton",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795760943212,
      "isNew": true
    },
    {
      "id": "pmwylmrgcvoi4",
      "close": "https://gb-photos.global-balika.workers.dev/pmwylmrgcvoi4/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmwylmrgcvoi4/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmwylmrgcvoi4/0.webp",
        "https://gb-photos.global-balika.workers.dev/pmwylmrgcvoi4/1.webp",
        "https://gb-photos.global-balika.workers.dev/pmwylmrgcvoi4/2.webp",
        "https://gb-photos.global-balika.workers.dev/pmwylmrgcvoi4/3.webp"
      ],
      "colors": [
        {
          "name": "Peach",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwylmrgcvoi4/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwylmrgcvoi4/color-0.webp"
        },
        {
          "name": "Green",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwylmrgcvoi4/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwylmrgcvoi4/color-1.webp"
        },
        {
          "name": "Blure",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwylmrgcvoi4/color-2.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwylmrgcvoi4/color-2.webp"
        }
      ],
      "name": "",
      "price": "1795",
      "fabric": "Mul Chanderi ",
      "sizes": "38 -44 ",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795760828796,
      "isNew": true
    },
    {
      "id": "pmwylktd0sc7y",
      "close": "https://gb-photos.global-balika.workers.dev/pmwylktd0sc7y/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmwylktd0sc7y/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Yellow",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwylktd0sc7y/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwylktd0sc7y/color-0.webp"
        }
      ],
      "name": "GB 9890 CO",
      "price": "2395",
      "fabric": "H O Silk",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795760737956,
      "isNew": true
    },
    {
      "id": "pmwop426z99g8",
      "close": "https://gb-photos.global-balika.workers.dev/pmwop426z99g8/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmwop426z99g8/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmwop426z99g8/0.webp",
        "https://gb-photos.global-balika.workers.dev/pmwop426z99g8/1.webp",
        "https://gb-photos.global-balika.workers.dev/pmwop426z99g8/2.webp",
        "https://gb-photos.global-balika.workers.dev/pmwop426z99g8/3.webp",
        "https://gb-photos.global-balika.workers.dev/pmwop426z99g8/4.webp",
        "https://gb-photos.global-balika.workers.dev/pmwop426z99g8/5.webp",
        "https://gb-photos.global-balika.workers.dev/pmwop426z99g8/6.webp"
      ],
      "colors": [
        {
          "name": "Yellow",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwop426z99g8/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwop426z99g8/color-0.webp"
        },
        {
          "name": "Red",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwop426z99g8/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwop426z99g8/color-1.webp"
        },
        {
          "name": "Browne ",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwop426z99g8/color-2.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwop426z99g8/color-2.webp"
        }
      ],
      "name": "",
      "price": "₹1350",
      "fabric": "Cotton",
      "sizes": "40 – 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795163947436,
      "isNew": true
    },
    {
      "id": "pmwop7o5ku42k",
      "close": "https://gb-photos.global-balika.workers.dev/pmwop7o5ku42k/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmwop7o5ku42k/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmwop7o5ku42k/0.webp",
        "https://gb-photos.global-balika.workers.dev/pmwop7o5ku42k/1.webp"
      ],
      "colors": [
        {
          "name": "Green",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwop7o5ku42k/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwop7o5ku42k/color-0.webp"
        },
        {
          "name": "Yellow",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwop7o5ku42k/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwop7o5ku42k/color-1.webp"
        }
      ],
      "name": "",
      "price": "1325",
      "fabric": "Cotton",
      "sizes": "40 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795250347436,
      "isNew": true
    },
    {
      "id": "pmwop81zsgom1",
      "close": "https://gb-photos.global-balika.workers.dev/pmwop81zsgom1/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmwop81zsgom1/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmwop81zsgom1/0.webp",
        "https://gb-photos.global-balika.workers.dev/pmwop81zsgom1/1.webp"
      ],
      "colors": [
        {
          "name": "Green",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwop81zsgom1/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwop81zsgom1/color-0.webp"
        },
        {
          "name": "Pink",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwop81zsgom1/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwop81zsgom1/color-1.webp"
        }
      ],
      "name": "GB 9729 FS",
      "price": "2425",
      "fabric": "Russian Silk ",
      "sizes": "38 - 46",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795336747436,
      "isNew": true
    },
    {
      "id": "pmwop8g7kcn3k",
      "close": "https://gb-photos.global-balika.workers.dev/pmwop8g7kcn3k/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmwop8g7kcn3k/full.webp",
      "extra": [
        "https://gb-photos.global-balika.workers.dev/pmwop8g7kcn3k/0.webp",
        "https://gb-photos.global-balika.workers.dev/pmwop8g7kcn3k/1.webp"
      ],
      "colors": [
        {
          "name": "Pink ",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwop8g7kcn3k/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwop8g7kcn3k/color-0.webp"
        },
        {
          "name": "Blue",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwop8g7kcn3k/color-1.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwop8g7kcn3k/color-1.webp"
        }
      ],
      "name": "GB 10828 CO",
      "price": "1125",
      "fabric": "Pure Muslin",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795423147436,
      "isNew": true
    },
    {
      "id": "pmwop8r9ssqzc",
      "close": "https://gb-photos.global-balika.workers.dev/pmwop8r9ssqzc/close.webp",
      "full": "https://gb-photos.global-balika.workers.dev/pmwop8r9ssqzc/full.webp",
      "extra": [],
      "colors": [
        {
          "name": "Bule",
          "photos": [
            "https://gb-photos.global-balika.workers.dev/pmwop8r9ssqzc/color-0.webp"
          ],
          "photo": "https://gb-photos.global-balika.workers.dev/pmwop8r9ssqzc/color-0.webp"
        }
      ],
      "name": "GB 9887 CO",
      "price": "2395",
      "fabric": "H O Silk",
      "sizes": "38 - 44",
      "side": "left",
      "fit": "cover",
      "focus": "center",
      "addedAt": 1795509547436,
      "isNew": false
    }
  ],
  "upcoming": [
    {
      "id": "upcoming-1",
      "name": "Comming soon..",
      "photos": [
        "https://gb-photos.global-balika.workers.dev/pmx4ardhgoon5/up-0.webp"
      ]
    },
    {
      "id": "upcoming-2",
      "name": "Comming soon..",
      "photos": [
        "https://gb-photos.global-balika.workers.dev/pmx0ac0hhz7n2/up-0.webp"
      ]
    },
    {
      "id": "upcoming-3",
      "name": "Comming soon..",
      "photos": [
        "https://gb-photos.global-balika.workers.dev/pmx0aborx4yz9/up-0.webp"
      ]
    },
    {
      "id": "upcoming-4",
      "name": "Comming soon..",
      "photos": [
        "https://gb-photos.global-balika.workers.dev/pmwynsj9j7ane/up-0.webp"
      ]
    }
  ]
}
~~~

---

## 4. Starter public/manifest.webmanifest

~~~json
{
  "name": "Global Balika",
  "short_name": "Global Balika",
  "description": "Global Balika ethnic-wear wholesale catalogue",
  "start_url": "/",
  "scope": "/",
  "display": "standalone",
  "orientation": "portrait",
  "background_color": "#fbf7f0",
  "theme_color": "#4a1220",
  "lang": "en",
  "icons": [
    {
      "src": "/icons/icon-192.png",
      "sizes": "192x192",
      "type": "image/png",
      "purpose": "any maskable"
    },
    {
      "src": "/icons/icon-512.png",
      "sizes": "512x512",
      "type": "image/png",
      "purpose": "any maskable"
    }
  ]
}
~~~

Generate matching 192×192 and 512×512 icons. Use the brand monogram if no logo file is available.

---

## 5. Starter public/service-worker.js

~~~js
const DATA_URL = "https://gta778g.github.io/global-balika-catalogue/catalog-data.json";
const SHELL_CACHE = "gb-shell-v1";
const DATA_CACHE = "gb-data-v1";
const IMAGE_CACHE = "gb-images-v1";

self.addEventListener("install", (event) => {
  event.waitUntil(
    caches.open(SHELL_CACHE).then((cache) => cache.addAll(["/", "/index.html", "/manifest.webmanifest"]))
  );
  self.skipWaiting();
});

self.addEventListener("activate", (event) => {
  event.waitUntil(self.clients.claim());
});

self.addEventListener("fetch", (event) => {
  const req = event.request;
  if (req.method !== "GET") return;

  if (req.url.startsWith(DATA_URL)) {
    event.respondWith(
      fetch(req, { cache: "no-store" })
        .then((res) => {
          const copy = res.clone();
          caches.open(DATA_CACHE).then((cache) => cache.put(req, copy));
          return res;
        })
        .catch(() => caches.match(req))
    );
    return;
  }

  if (req.destination === "image") {
    event.respondWith(
      caches.match(req).then((hit) => hit || fetch(req).then((res) => {
        const copy = res.clone();
        caches.open(IMAGE_CACHE).then((cache) => cache.put(req, copy));
        return res;
      }))
    );
    return;
  }

  event.respondWith(
    caches.match(req).then((hit) => hit || fetch(req).then((res) => {
      const copy = res.clone();
      caches.open(SHELL_CACHE).then((cache) => cache.put(req, copy));
      return res;
    }))
  );
});
~~~

Register it in the app entry:

~~~ts
if ("serviceWorker" in navigator) {
  window.addEventListener("load", () => {
    navigator.serviceWorker.register("/service-worker.js").catch(() => {});
  });
}
~~~

---

## 6. Final checklist before accepting AI Studio output

- [ ] Product data comes only from catalog-data.json; nothing hardcoded.
- [ ] Refresh button + pull-to-refresh update the catalogue.
- [ ] Search works on name, price, fabric, size and product code.
- [ ] Fabric/size filters include meta.customFabrics and meta.customSizes.
- [ ] Upcoming/Coming Soon is separate from the main grid.
- [ ] Max 8 colours; clicking a colour opens all its photos.
- [ ] Cart uses Set (not Qty), max 99 per colour.
- [ ] WhatsApp text has no Total pieces, Estimated value, Catalogue:, Kripya... or Photo - line.
- [ ] Only allowed extra lines: Colour - <name> and Set - <n>.
- [ ] Product share canvas is 1080×1740 with contain fit and selected colour.
- [ ] Cart photo share: 10 or fewer individual, more than 10 six-photo bundles + Next batch.
- [ ] No Drive IDs or drive.google.com / docs.google.com links.
- [ ] PWA manifest + service worker + offline fallback work.
- [ ] Mobile-first, safe-area, accessible, reduced-motion respected.
- [ ] README includes local run, deploy, and TWA/Capacitor wrapping steps.

---

## 7. Update flow — sabse important

~~~text
Studio Publish
   ├── index.html          → customer website
   ├── catalog-data.json   → app + website live data
   └── photos/...          → Cloudflare / GitHub images
~~~

- Studio ka **Publish** button catalog-data.json automatically update karta hai.
- App refresh par naya data dikhata hai — **app rebuild/redeploy nahi chahiye**.
- Sirf app ka UI/code badle to naya AI Studio export/deploy karein.
- Customer website aur app dono ka data same rehta hai.

---

## 8. WhatsApp group automation — expectation

App **WhatsApp groups automatically read nahi kar sakti**. Official WhatsApp Business API groups support nahi karta; personal automation ban risk + always-on server maangta hai. Studio me safe route: photos select + captions paste → preview → product add. App me bhi isi tarah ka manual import rakhein, automatic group scraping nahi.
