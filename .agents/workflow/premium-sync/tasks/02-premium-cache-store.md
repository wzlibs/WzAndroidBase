---
id: "02"
title: "Cache premium trên thiết bị (DataStore)"
status: draft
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

<!-- Để trống bởi architect. Được developer điền khi nộp để review: tóm tắt những gì đã
thay đổi và cách kiểm chứng, để reviewer (hoặc một developer khác ở phiên sau) có đầy đủ
ngữ cảnh mà không cần lịch sử hội thoại. -->

## Review Feedback

<!-- Để trống cho tới khi reviewer yêu cầu sửa. Nếu status chuyển thành
changes_requested, reviewer append vào đây: chính xác điều gì sai và cần sửa gì, để lượt
developer tiếp theo (có thể ở một phiên hoàn toàn khác) có đủ ngữ cảnh để hành động. -->
