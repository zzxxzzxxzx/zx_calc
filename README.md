# ZX Calc

A modern Android calculator app built with **Kotlin**, **Jetpack Compose**, and **Material 3 Expressive Motion**.

- **Current Version:** `v1.4.0` (`versionCode: 11`)
- **Min SDK:** Android 7.0 (API 24) · **Target / Compile SDK:** API 36
- **Repository:** [zzxxzzxxzx/zx_calc](https://github.com/zzxxzzxxzx/zx_calc)

---

## Features

### 1. Calculator & Scientific Mode
- Exact **`BigDecimal`** evaluation for basic arithmetic (`+`, `-`, `×`, `÷`, `%`, unary `-`) to eliminate floating-point drift (e.g. `0.1 + 0.2 = 0.3`).
- Full scientific engine: `sin`, `cos`, `tan`, `asin`, `acos`, `atan`, `ln`, `log`, `√`, `cbrt`, `abs`, `!`, `^`, `π`, `e`, with `DEG` / `RAD` toggle and memory (`M+`, `M-`, `MR`, `MC`).
- **Real-time preview**, **cursor editing** (tap to adjust cursor mid-expression), and **clipboard paste/copy**.
- **Adaptive Landscape / Tablet Layout:** automatically places the scientific keypad beside the main keypad on screens `>= 600dp`.

### 2. Programmer Mode
- Simultaneous live conversion across **`HEX`**, **`DEC`**, **`OCT`**, and **`BIN`**.
- Selectable bit widths: **`8-bit`**, **`16-bit`**, **`32-bit`**, and **`64-bit`**.
- Bitwise operations: `AND`, `OR`, `XOR`, `NOT`, `<<`, `>>`, plus integer arithmetic.

### 3. Unit & Currency Converter
- **Currency Converter:** online exchange rates via `open.er-api.com` with offline caching (`THB`, `USD`, `EUR`, `JPY`, `GBP`, `CNY`, `KRW`, `SGD`, `HKD`, `AUD`) and manual refresh.
- **9 Conversion Categories:** Currency, Length, Mass, Temperature, Area (including Thai land units **ไร่ / งาน / ตร.วา**), Volume, Speed, Data, and Time.
- One-tap unit swap and direct value transfer to/from the calculator.

### 4. Everyday Tools
- **VAT 7%** (exclusive & inclusive toggle)
- **Discount** calculator
- **Bill Split** with tip/service charge
- **Loan / Installment** monthly payment & total interest
- **Date Difference** (`YYYY-MM-DD` day/week/month breakdown)

### 5. Smart History
- Powered by **Jetpack DataStore Preferences** (up to 200 saved items).
- Search by formula, result, or custom note.
- Pin important calculations, attach short notes, copy, reuse result/formula, or swipe left to delete individual entries.

### 6. Material 3 Expressive Animations & Theming
- Centralized motion tokens (`ZxMotion.kt`) with spring physics.
- **Tactile Shape Morphing** keys (pill-to-squircle on press + spring bounce + haptic feedback).
- **Rolling Number Ticker** for live previews, results, and converter values.
- **Error Shake** animation on invalid math expressions.
- **Shared-Axis Screen & Mode Transitions** and smooth animated color transitions across **4 display modes** (`System`, `Light`, `Dark`, `AMOLED black`) and **9 color themes** (including Material You Dynamic Color).

### 7. Android System Integration
- **Home Screen Widget (`ZxCalcWidgetProvider`):** shows your latest calculation and opens the app on tap.
- **Quick Settings Tile (`ZxCalcTileService`):** launch ZX Calc directly from the Android notification shade.

---

## Tech Stack

- **Language:** Kotlin 2.2
- **UI:** Jetpack Compose + Material 3 (`androidx.compose.material3`)
- **State & Storage:** MVVM (`StateFlow`), Coroutines, Jetpack DataStore Preferences
- **Testing:** JUnit 4, Robolectric, Compose UI Test
- **CI/CD:** GitHub Actions (`.github/workflows/android-apk.yml` for Debug Pre-releases on `main`, `.github/workflows/release-apk.yml` for Stable Release APKs on `v*` tags)

---

## Build & Test

```bash
# Run unit tests
./gradlew :app:testDebugUnitTest

# Build Debug APK
./gradlew :app:assembleDebug

# Build Release APK (with R8 minification enabled)
./gradlew :app:assembleRelease
```

---

## Changelog

See [CHANGELOG.md](CHANGELOG.md) for full version history.
