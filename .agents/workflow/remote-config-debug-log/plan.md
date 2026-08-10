# Plan: Thêm log chẩn đoán Remote Config

## Mục tiêu

Chẩn đoán lý do `refresh()` Remote Config không mang data về bằng cách thêm log tại từng
component boundary (fetch → store → applier → app startup). Sau 1 lần chạy thực tế, dựa vào
log để xác định thành phần fail rồi mới fix root cause.

## Tham chiếu SDD

- Không có (task debug kỹ thuật, ngoài pipeline analyst).

## Phạm vi kỹ thuật

- Toàn bộ package `app/src/main/java/com/wz/base/core/remoteconfig/` + `WzBaseApplication.kt`.
- Dùng `Logger` (LogcatLogger) có sẵn từ `com.wz.base.core.common` — Hilt cung cấp sẵn qua
  `CommonModule`; network đã dùng pattern này (`SafeApiCaller`).
- Điểm mù hiện tại: `FirebaseRemoteConfig.refresh()` catch nuốt im lặng mọi exception;
  `setDefaultsAsync` chưa từng được gọi → `getKeysByPrefix("")` có thể rỗng dù fetch thành công.
- Chỉ thêm log chẩn đoán; không sửa logic fetch/save, không thêm `setDefaultsAsync` (fix root
  cause sẽ là task sau khi có evidence).

## Rủi ro / câu hỏi còn mở

- Firebase RC fetch throttling (~5 lần/giờ/device ở dev) sẽ gây exception dù config đúng —
  log phải ghi rõ message exception để phân biệt.
- Sau khi có evidence: giữ log error-level vĩnh viễn (silent catch là bug), log verbose
  chỉ cho debug build nếu cần.
- `RemoteConfigApplierDispatcherTest`, `SharedPreferencesRemoteConfigStoreTest` dùng constructor
  cũ → các param Logger mới phải có default value để test không vỡ.

## Danh sách Task

| id | title | depends_on |
|---|---|---|
| 01 | Instrument `FirebaseRemoteConfig.refresh()` | — |
| 02 | Instrument `SharedPreferencesRemoteConfigStore.saveAll()` | — |
| 03 | Instrument `RemoteConfigApplierDispatcher.applyAll()` | — |
| 04 | Instrument `WzBaseApplication` startup | — |
| 05 | Verify toàn feature + thu thập evidence | 01, 02, 03, 04 |
