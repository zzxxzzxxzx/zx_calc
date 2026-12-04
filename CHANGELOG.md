# Changelog

บันทึกประวัติการพัฒนาและฟีเจอร์ในแต่ละเวอร์ชันของแอป **zx_calc** (อ้างอิงเลขเวอร์ชันจาก `app/build.gradle.kts`)

## [Unreleased]

- เตรียมเพิ่มฟีเจอร์และการปรับปรุงในเวอร์ชันถัดไป

---

## [1.1.3] - 2026-12-04 (`versionCode: 6`)

### Changes
- feat: redesign calculator UI and build APK on session branch (6f278bc)
- Add ExperimentalMaterial3Api annotation to PracticalToolsScreen (3d5f684)
- add features (54e441e)

## [1.1.2] - 2026-12-03 (`versionCode: 5`)

### Changes
- Add ExperimentalMaterial3Api annotation to PracticalToolsScreen (3d5f684)
- add features (54e441e)

## [1.1.1] - 2026-12-03 (`versionCode: 4`)

### Changes
- add features (54e441e)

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
