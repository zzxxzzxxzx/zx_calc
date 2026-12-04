# Changelog

บันทึกประวัติการพัฒนาและฟีเจอร์ในแต่ละเวอร์ชันของแอป **zx_calc** (อ้างอิงเลขเวอร์ชันจาก `app/build.gradle.kts`)

## [1.2.0] - 2026-12-04 (`versionCode: 7`)

### Added
- **อัปเกรดระบบประวัติการคำนวณ (`HistoryScreen`, `HistoryHelper`, `CalculatorPreferences`)**
  - รองรับการปักหมุดรายการสำคัญ (`Pin`) ไว้ด้านบนสุดโดยไม่ถูกลบออกแม้รายการทั่วไปเกิน 50 รายการ พร้อมตัวเลือกเก็บรายการที่ปักหมุดเมื่อกดล้างประวัติ
  - แตะที่รายการประวัติหรือปุ่มโน้ตเพื่อเพิ่ม/แก้ไขโน้ตสั้นๆ กำกับรายการคำนวณ
  - เพิ่มปุ่มส่งออกประวัติการคำนวณเป็นไฟล์ `.csv` ผ่าน Android Share Sheet (`FileProvider`) โดยไม่ต้องขอสิทธิ์พื้นที่จัดเก็บ
- **เพิ่มความสามารถในเครื่องมือใช้งานจริง (`PracticalToolsEngine`, `PracticalToolsScreen`)**
  - **Discount & VAT Calculator:** รองรับส่วนลดซ้อนหลายชั้น (เช่น ลด 20% แล้วลดเพิ่มอีก 10%) พร้อมแสดงยอดรวมที่ประหยัดได้จริงและเปอร์เซ็นต์ลดสุทธิ
  - **Date Difference Calculator:** เพิ่มแท็บคำนวณระยะห่างระหว่างวันที่ด้วย Material 3 `DatePickerDialog` แสดงจำนวนวันทั้งหมด สัปดาห์ เดือน ปี และรองรับการบวก/ลบจำนวนวันจากวันที่เริ่มต้น
- **Home Screen Widget (`ZxCalcGlanceWidget`)**
  - วิดเจ็ตเครื่องคิดเลขบนหน้าจอหลักด้วย Jetpack Glance (`0–9`, `.`, `+`, `-`, `×`, `÷`, `%`, `⌫`, `C`, `=`) รองรับ Material You Dynamic Color (Android 12+) และสลับธีม Light/Dark อัตโนมัติ

### Changed & Tested
- ปรับปรุง `.github/workflows/android-apk.yml` ให้ดึงเฉพาะ commit ใหม่ตั้งแต่ tag ล่าสุดและบังคับรัน Unit Test ผ่านก่อนขั้นตอน build/release เสมอ
- เพิ่มชุดทดสอบ JUnit สำหรับ `UnitConverterEngine`, `PracticalToolsEngine`, `HistoryHelper` และ `WidgetCalculatorReducer` พร้อมปรับปรุง `contentDescription` และขนาดตัวอักษรขนาดใหญ่ทุกหน้าจอ

---

## [1.3.0] - 2026-12-04 (`versionCode: 8`)

### Changes
- feat: add Home Screen widget and advanced features (b111e1a)
- feat: redesign calculator UI and build APK on session branch (6f278bc)
- Add ExperimentalMaterial3Api annotation to PracticalToolsScreen (3d5f684)
- add features (54e441e)

## [1.1.3] - 2026-12-04 (`versionCode: 6`)

### Changed
- **ปรับโฉม UI ด้วย Material 3 (`CalculatorScreen`, `CalculatorDisplay`, `CalculatorButton`)**
  - เพิ่มแถบหัวข้อพร้อมโลโก้ `ZX CALC`, ป้ายระบุโหมดปัจจุบัน และปุ่มลัดทรงกลมสำหรับเปิด `History` และ `Settings`
  - ออกแบบพื้นที่แสดงผลการคำนวณเป็นการ์ดมุมโค้ง (`surfaceContainer`) พร้อมปุ่มแทรกค่าคำตอบล่าสุด (`Ans`) และตัวบอกวงเล็บที่ยังไม่ได้ปิด (`+N )`)
  - เปลี่ยนแถบสลับโหมดเป็นชิปแบบเลื่อนแนวนอน (`Calculator`, `Scientific`, `Converter`, `Programmer`, `Tools`) และปรับมุมปุ่มกดเป็น `RoundedCornerShape(18.dp)`

### Fixed
- แก้ไขการตั้งค่า `@OptIn(ExperimentalMaterial3Api::class)` ใน `PracticalToolsScreen` และแก้ไขปัญหาการคอมไพล์ในหน้าจอ UI ใหม่

---

## [1.1.2] - 2026-12-03 (`versionCode: 5`)

### Added
- **เครื่องมือคำนวณใช้ในชีวิตประจำวัน (`PracticalToolsEngine`, `PracticalToolsScreen`)**
  - **Discount & VAT Calculator:** คำนวณส่วนลด (ตัวเลือก 0%–50%) และภาษีมูลค่าเพิ่ม VAT (0%, 7%, 10%, 15%) รองรับทั้งโหมดบวก VAT เพิ่ม (Exclude) และถอด VAT ออกจากราคาที่รวมแล้ว (Inclusive) พร้อมปุ่มคัดลอกและส่งผลลัพธ์กลับเข้าเครื่องคิดเลข
  - **Split Bill Calculator:** คำนวณค่าทิป/ค่าบริการ (0%–20%), ยอดรวมสุทธิ และหารค่าใช้จ่ายต่อคน (1–99 คน) พร้อมปุ่มคัดลอกและส่งยอดต่อคนเข้าเครื่องคิดเลข

### Fixed
- ปรับแก้การนำเข้าและใช้งานคอมโพเนนต์ Material 3 ใน `PracticalToolsScreen` ให้สมบูรณ์

---

## [1.1.1] - 2026-12-03 (`versionCode: 4`)

### Added
- **โหมดโปรแกรมเมอร์ (`ProgrammerEngine`, `ProgrammerScreen`)**
  - แปลงค่าฐานเลข `HEX`, `DEC`, `OCT`, `BIN` พร้อมกันแบบเรียลไทม์ (รองรับเลขฐาน 2 แสดงผลแบบแบ่งกลุ่ม 4 บิต)
  - รองรับตัวดำเนินการระดับบิต (`AND`, `OR`, `XOR`, `NOT`, `<<`, `>>`), การสลับเครื่องหมาย (`±`) และปุ่มฐาน `0–F` ที่เปิด/ปิดการใช้งานตามฐานที่เลือก
- **การแปลงสกุลเงิน (`CurrencyRepository`, `ConversionCategory.CURRENCY`)**
  - รองรับการแปลง 16 สกุลเงินหลัก (เช่น `USD`, `THB`, `EUR`, `GBP`, `JPY`, `CNY`, `KRW`) พร้อมดึงอัตราแลกเปลี่ยนล่าสุดจาก Frankfurter API และแคชข้อมูลไว้ใช้งานออฟไลน์
- **ความสามารถเพิ่มเติมของเครื่องคิดเลข (`CalculatorEngine`, `CalculatorViewModel`, `HistoryScreen`)**
  - ปิดวงเล็บที่ค้างอยู่อัตโนมัติเมื่อกด `=`, รองรับการป้อนตัวเลขรูปแบบสัญกรณ์วิทยาศาสตร์ (`E`) และการแทนที่สมการเดิมจากประวัติ (`Replace`)

---

## [1.1.0] - 2026-12-03 (`versionCode: 3`)

### Added & Fixed
- เพิ่มขั้นตอนรัน Unit Test (`testDebugUnitTest`) ในระบบ CI และปรับปรุง `CalculatorEngine` ให้จัดการลำดับความสำคัญของเครื่องหมายลบนำหน้า (`-2^2`, `6÷-3`) และตัวเลขสัญกรณ์วิทยาศาสตร์ได้ถูกต้อง

---

## [1.0.1] - 2026-12-03 (`versionCode: 2`)

### Changed
- ตั้งค่าการปรับเพิ่ม `versionName` และ `versionCode` อัตโนมัติเมื่อมีการ push โค้ดขึ้น branch `main`

---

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
