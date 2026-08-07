---
id: "02"
title: "Cache premium trên thiết bị (DataStore)"
status: done
depends_on: []
sdd_ref: docs/sdd/premium-sync.md#4-cách-hoạt-động
---

# Task 02: Cache premium trên thiết bị (DataStore)

## Mục tiêu

Tạo lớp lưu/đọc trạng thái premium đã xác định gần nhất trên thiết bị dùng Preferences
DataStore. Giá trị này dùng làm phương án dự phòng khi không thể đồng bộ với Google Play
(SDD §4: áp dụng ngay khi vào app, bị ghi đè khi đồng bộ thành công).

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/core/data/local/datastore/PremiumCacheStore.kt` — file mới:
  interface + implementation DataStore.
- `app/src/main/java/com/wz/base/core/data/local/datastore/PreferencesKeys.kt` — thêm key.
- `app/src/test/java/com/wz/base/core/data/local/datastore/PremiumCacheStoreTest.kt` — file mới.

Không sửa `BillingRepository`, không sửa `PremiumGate`/ads (task 03, 04), không sửa màn hình (task 05).

## Tiêu chí hoàn thành

- [ ] `PremiumCacheStore` có:
  - `suspend fun read(): Boolean?` — trả giá trị đã lưu, `null` nếu chưa từng lưu hoặc key thiếu.
  - `suspend fun write(value: Boolean)` — ghi đè giá trị cũ.
- [ ] Dùng chung `DataStore<Preferences>` instance hiện có (giống `SettingsRepository`,
      `PreferencesStore`), thêm key `PREMIUM_CACHED` vào `PreferencesKeys`.
- [ ] `read()` dung nạp `IOException` (DataStore lỗi) bằng cách trả `null` — giống mẫu
      `PreferencesStore` catch IOException.
- [ ] Unit test (dùng `PreferenceDataStoreFactory` tạo file tạm như `SettingsRepositoryTest`):
  - key chưa tồn tại → `read()` = `null`.
  - `write(true)` → `read()` = `true`.
  - `write(true)` rồi `write(false)` → `read()` = `false` (ghi đè).
  - giá trị persist qua nhiều instance `PremiumCacheStore` trên cùng một DataStore.
- [ ] `./gradlew testDebugUnitTest` xanh.

## Ghi chú kỹ thuật

- Không dùng `EncryptedStore` (không nhạy cảm — chỉ là cờ premium; nếu muốn mã hoá cần cân nhắc
  thêm, ngoài phạm vi task này).
- Model data như `SettingsRepository` (lưu `"true"`/`"false"` hoặc `booleanPreferencesKey` đều
  được, miễn `read()` trả `Boolean?`).
- Có thể đặt interface `PremiumCacheStore` + impl riêng để dễ fake trong test task 03, hoặc dùng
  class cụ thể như `SettingsRepository`; developer chọn theo mẫu sẵn có.

## Developer Notes

### Đã thay đổi

- **Mới: `app/src/main/java/com/wz/base/core/data/local/datastore/PremiumCacheStore.kt`** —
  interface `PremiumCacheStore` (`suspend fun read(): Boolean?`, `suspend fun write(value: Boolean)`)
  + impl `DefaultPremiumCacheStore` (`@Singleton @Inject constructor(DataStore<Preferences>)`).
  `read()` đọc key `PREMIUM_CACHED` với `.catch { IOException → emit(emptyPreferences()) }` rồi trả
  `Boolean?` (null khi chưa từng lưu hoặc key thiếu) — theo đúng mẫu `PreferencesStore`. `write()`
  ghi `"true"`/`"false"` như `SettingsRepository`. Chọn interface + impl để task 03 dễ fake cache
  trong unit test (architect cho phép chọn).
- **Sửa: `app/src/main/java/com/wz/base/core/data/local/datastore/PreferencesStore.kt`** — thêm
  `val PREMIUM_CACHED = stringPreferencesKey("premium_cached")` vào object `PreferencesKeys`
  (file chứa `PreferencesKeys` thực tế là `PreferencesStore.kt`; plan ghi tên `PreferencesKeys.kt`
  nhưng không có file riêng đó trong codebase).
- **Mới: `app/src/test/java/com/wz/base/core/data/local/datastore/PremiumCacheStoreTest.kt`** —
  4 test dùng `PreferenceDataStoreFactory` + file tạm như `SettingsRepositoryTest`: key chưa tồn
  tại → `read()` = null; `write(true)` → `read()` = true; ghi đè `true`→`false`; persist qua 2
  instance trên cùng DataStore.

### Đã kiểm chứng

- `./gradlew testDebugUnitTest --tests "com.wz.base.core.data.local.datastore.PremiumCacheStoreTest"`
  → xanh (4/4 pass).
- `./gradlew testDebugUnitTest` toàn bộ → vẫn đúng 5 test fail **có sẵn từ trước** (2
  `BillingRepositoryImplTest` + 3 `PremiumViewModelTest`), không thêm fail mới.
- `./gradlew ktlintCheck detekt` → không còn lỗi thuộc 2 file mới của task này (lỗi ktlint còn lại
  nằm trong `AppModuleTest.kt`, `BillingRepositoryImplTest.kt` — đều có sẵn từ trước). detekt pass.

### Lưu ý ngoài phạm vi (chưa sửa)

- Chưa thêm DI binding cho `PremiumCacheStore` (vd `@Binds` → `DefaultPremiumCacheStore` trong
  `DataStoreModule`) vì không nằm trong phạm vi task 02; cần bổ sung ở task 03/04 khi wire DI
  cho `CachedPremiumGate` — nếu không, Hilt chưa inject được `PremiumCacheStore` qua interface.

## Review Feedback

<!-- Để trống cho tới khi reviewer yêu cầu sửa. Nếu status chuyển thành
changes_requested, reviewer append vào đây: chính xác điều gì sai và cần sửa gì, để lượt
developer tiếp theo (có thể ở một phiên hoàn toàn khác) có đủ ngữ cảnh để hành động. -->
