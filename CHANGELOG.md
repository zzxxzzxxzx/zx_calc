# Changelog

บันทึกประวัติการพัฒนาและฟีเจอร์ในแต่ละเวอร์ชันของแอป **zx_calc** (อ้างอิงเลขเวอร์ชันจาก `app/build.gradle.kts`)

## [Unreleased]

- เตรียมเพิ่มฟีเจอร์และการปรับปรุงในเวอร์ชันถัดไป

---

## [1.5.0] - 2026-12-21 (`versionCode: 12`)

### Added & Redesigned
- **ออกแบบ UI ใหม่ทั้งแอปด้วย Material 3 Expressive เต็มรูปแบบ**
  - **`Color`, `Theme`, `Type`, `ZxMotion`:** ขยาย `ColorScheme` ครบทุกโทนรวมถึง `tertiary` / `surfaceContainerLowest..Highest` / `inverseSurface`, เพิ่ม `ZxShapes`, Full-palette liquid color morph ตอนเปลี่ยนธีม/โหมดมืด และเพิ่ม spring/flip/icon-morph motion tokens
  - **`ZxAnimatedComponents`:** เพิ่ม `StaggeredEntrance`, `BouncyIconButton`, `AnimatedCopyButton`, `AmbientM3HeroCard` (พร้อมแสง aurora และ pulse wave), `RollingDigitsText` และ `AnimatedBreakdownBar`
- **หน้าจอหลักและการนำทาง (`CalculatorScreen`, `CalculatorDisplay`, `CalculatorButton`, `ScientificKeypad`)**
  - เปลี่ยนเป็น **M3 `NavigationBar`** (มือถือ) และ **`NavigationRail`** (จอ `>= 600dp`), `TopAppBar` พร้อมปุ่มสลับโหมดสีเร็ว (Auto/Light/Dark/AMOLED), badge ประวัติแบบเด้ง และ custom expressive `Snackbar`
  - หน้าจอแสดงผลแบบ `AmbientM3HeroCard` พร้อม syntax highlighting, `RollingDigitsText`, ปุ่ม `DEG`/`RAD` & `M` กดได้ และอนิเมชันกดปุ่มแบบ shape morphing (pill ↔ squircle)
- **ตัวแปลงหน่วย (`UnitConverterScreen`)**
  - เปลี่ยน Dropdown เป็น **M3 `ModalBottomSheet`** พร้อม symbol avatar, `ElevatedCard`, `FilterChip` เด้ง, ปุ่มสลับหน่วยหมุน 180° + scale pulse และไอคอนรีเฟรชค่าเงินหมุนต่อเนื่อง
- **โหมดโปรแกรมเมอร์ (`ProgrammerScreen`)**
  - ใช้ `SingleChoiceSegmentedButtonRow` เลือกขนาดบิต, เพิ่ม **Binary Bit-Grid Visualizer** พับเก็บได้พร้อมอนิเมชันรายบิต และปุ่มคัดลอกแยกแต่ละฐานเลข
- **โหมดเครื่องมือประจำวัน (`EverydayScreen`)**
  - เพิ่ม preset `AssistChip`, **M3 `Slider`** สำหรับส่วนลด, stepper `-`/`+` สำหรับหารบิล, **M3 `DatePickerDialog`** สำหรับ Date Diff และ `AnimatedBreakdownBar` แสดงสัดส่วน
- **ประวัติและตั้งค่า (`HistoryScreen`, `SettingsScreen`)**
  - ใช้ `LargeTopAppBar` ยุบขยายได้ตามการเลื่อน, search bar ทรง pill, กรอง All/Pinned, การ์ดประวัติแบบโค้งพร้อม swipe-to-delete ไอคอนขยายได้, การ์ด **Live Theme Preview** และ swatch ธีมวงกลม 3 โทนสไตล์ Pixel พร้อมแสดงเวอร์ชันจาก `BuildConfig.VERSION_NAME`

### Fixed
- แก้ receiver scope ambiguity ของ `AnimatedVisibility` และ compiler warnings ในไฟล์ UI

## [1.4.0] - 2026-12-17 (`versionCode: 11`)

### Changed & Improved
- **ปรับจูน Material 3 Expressive Animations ให้ลื่นไหลขึ้น (`ZxMotion`, `CalculatorButton`, `Theme`)**
  - เปลี่ยนการสเกลปุ่มเป็น GPU-accelerated `graphicsLayer` ลด overhead จาก relayout/recomposition
  - ปรับค่า spring stiffness / damping และ duration ให้ตอบสนองคมขึ้น รองรับหน้าจอ 60/90/120Hz
- **เพิ่มความคมชัดของสีและ UI Contrast (`Color`, `Theme`, `EverydayScreen`)**
  - ปรับคอนทราสต์สีตัวอักษร ปุ่ม และพื้นผิวให้ชัดเจนขึ้นทุกโหมดธีม
- **ลบค่าตัวอย่างที่ hardcode ออก (`CalculatorModels`, `UnitConverterModels`, `EverydayScreen`)**
  - ช่องกรอกในโหมด Everyday (VAT, ส่วนลด, หารบิล, ผ่อนชำระ) เริ่มต้นเป็นค่าว่างพร้อม placeholder และ Date Diff ใช้วันที่ปัจจุบันอัตโนมัติ
  - ตัวแปลงหน่วยเริ่มต้นที่ค่า `0` แทนค่าตัวอย่างที่ fix ไว้
- **เพิ่มระบบออก Stable Release APK อัตโนมัติ (`.github/workflows/release-apk.yml`)**
  - รัน Unit Tests และ build Release APK (เปิด R8 minification) พร้อมเผยแพร่ GitHub Release แบบ Stable เมื่อ push tag `v*`

### Fixed
- แก้ receiver scope ของ `AnimatedVisibility` ใน `CalculatorDisplay` และปรับ animated properties ใน `Theme.kt`

## [1.3.1] - 2026-12-17 (`versionCode: 10`)

### Changes
- chore: set versionCode to 9 for v1.3.0 (dfcf66d)
- ci: respect manual version bumps and skip duplicate CHANGELOG entries (24ca9eb)
- chore: bump version to v1.3.0 (versionCode 4) (afa0f13)
- feat: add M3 expressive animations, programmer & everyday modes, currency, BigDecimal, DataStore, widget & QS tile (d5b998d)

## [1.3.0] - 2026-12-17 (`versionCode: 9`)

### Added
- **Material 3 Expressive Animations (`ZxMotion`, `CalculatorButton`, `CalculatorDisplay`, `Theme.kt`)**
  - เพิ่ม spring motion tokens, ปุ่มเปลี่ยนทรงแบบ shape morphing, rolling number ticker, error shake และอนิเมชันสลับสีธีม/หน้าจอ
- **โหมดโปรแกรมเมอร์ (`ProgrammerScreen`, `ProgrammerEngine`)**
  - รองรับเลขฐาน `HEX / DEC / OCT / BIN`, ขนาดบิต `8 / 16 / 32 / 64-bit` และ Bitwise (`AND`, `OR`, `XOR`, `NOT`, `<<`, `>>`)
- **โหมดเครื่องมือประจำวัน (`EverydayScreen`, `EverydayEngine`)**
  - คำนวณ VAT 7%, ส่วนลด, หารบิลพร้อมทิป, ผ่อนชำระ/ดอกเบี้ย และนับจำนวนวัน (Date Diff)
- **ตัวแปลงสกุลเงินและหน่วยที่ดินไทย (`UnitConverterModels`, `CurrencyRateRepository`)**
  - เพิ่มหมวด Currency ดึงอัตราแลกเปลี่ยนออนไลน์พร้อมแคชออฟไลน์ และเพิ่มหน่วย `ไร่ / งาน / ตร.วา`
- **อัปเกรดเครื่องคิดเลข ประวัติ และฟีเจอร์ Android**
  - ใช้ `BigDecimal` สำหรับคำนวณพื้นฐาน (`+`, `-`, `×`, `÷`, `%`), รองรับ Cursor Editing และ Paste
  - หน้าประวัติรองรับค้นหา, ปักหมุด, แนบโน้ต และปัดเพื่อลบทีละรายการ
  - รองรับเลย์เอาต์แนวนอน/แท็บเล็ตอัตโนมัติ (`>= 600dp`), Home Screen Widget (`ZxCalcWidgetProvider`) และ Quick Settings Tile (`ZxCalcTileService`)

### Changed
- ย้ายการจัดเก็บการตั้งค่า ประวัติ (สูงสุด 200 รายการ) และแคชอัตราแลกเปลี่ยนไปใช้ **Jetpack DataStore Preferences** (`CalculatorPreferences`)
- เปิด `isMinifyEnabled = true` (R8) ใน release build และเพิ่มสิทธิ์ `INTERNET` สำหรับดึงอัตราแลกเปลี่ยน
- เพิ่มเอกสาร `README.md` สรุปฟีเจอร์ โครงสร้าง และวิธี build/test ของโปรเจกต์

### Tests
- เพิ่ม unit tests สำหรับความแม่นยำ `BigDecimal`, หน่วยที่ดินไทย (`ไร่/งาน/ตร.วา`), `ProgrammerEngine` และ `EverydayEngine` (`NewEnginesTest.kt`)

## [1.1.0] - 2026-12-03 (`versionCode: 3`)

### Changes
- feat: run unit tests in CI and ship CalculatorEngine fixes (b4658ab)

## [1.0.1] - 2026-12-03 (`versionCode: 2`)

### Changes
- Auto-bump app version on push to main (a453bec)

## [1.0] - 2026-12-03 (`versionCode: 1`)

### Added
- **เครื่องคิดเลขพื้นฐานและวิทยาศาสตร์ (`CalculatorEngine`, `CalculatorScreen`)**
  - รองรับการคำนวณพื้นฐาน พร้อมแสดงผลลัพธ์แบบเรียลไทม์ (`evaluatePreview`)
  - รองรับฟังก์ชันทางวิทยาศาสตร์ (`sin`, `cos`, `tan`, `asin`, `acos`, `atan`, `ln`, `log`, `sqrt`, `cbrt`, `abs`, `!`, `^`, `π`, `e`, `%`)
  - รองรับการสลับโหมดมุม `DEG` / `RAD` และหน่วยความจำเครื่องคิดเลข
- **ตัวแปลงหน่วย (`UnitConverterEngine`, `UnitConverterScreen`)**
  - รองรับการแปลงหน่วยหลายหมวดหมู่ (เช่น Length, Mass และหมวดอื่นๆ) พร้อมแสดงสูตรเทียบหน่วย
- **ประวัติการคำนวณ (`HistoryScreen`, `CalculatorPreferences`)**
  - บันทึกประวัติการคำนวณอัตโนมัติ (สูงสุด 50 รายการ) และสามารถเรียกดูหรือล้างประวัติได้
- **การปรับแต่งหน้าตาและการตั้งค่า (`SettingsScreen`, `Theme.kt`)**
  - พัฒนาด้วย Jetpack Compose + Material 3
  - รองรับโหมดแสดงผล 4 แบบ: `System default`, `Light mode`, `Dark mode`, `AMOLED black`
  - รองรับธีมสี 9 แบบ (เช่น `Electric Blue`, `Cyan Wave`, `Indigo Blue`, `Emerald`, `Violet`, `Amber`, `Coral`, `Crimson`, `Dynamic M3`)
  - รองรับการเปิด/ปิดระบบสั่น (Haptic feedback)
- **ระบบ Build อัตโนมัติ (`.github/workflows/android-apk.yml`)**
  - ตั้งค่า GitHub Actions build Debug APK อัตโนมัติเมื่อ push ลง `main` หรือสั่งรันผ่าน `workflow_dispatch`
  - อัปโหลดไฟล์ APK ทั้งใน Artifacts และ GitHub Releases พร้อมระบุเลขเวอร์ชันอัตโนมัติ
