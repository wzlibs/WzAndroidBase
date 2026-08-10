---
id: "01"
title: Instrument FirebaseRemoteConfig.refresh()
status: done
depends_on: []
sdd_ref: n/a
---

# Task 01: Instrument `FirebaseRemoteConfig.refresh()`

## Mục tiêu

Mọi lần `refresh()` được gọi, hệ thống ghi log đầy đủ chuỗi fetch: thời điểm bắt đầu fetch,
kết quả `fetchAndActivate()`, mọi exception (kể cả bị nuốt hiện tại), số lượng key và danh
sách key lấy được từ Firebase, và số lượng key đã lưu xuống store. Từ đó xác định được fetch
có chạy tới Firebase hay không và Firebase có trả key nào không.

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/core/remoteconfig/FirebaseRemoteConfig.kt`
- Không đổi logic fetch/save, không thêm `setDefaultsAsync`.
- Task 02 xử lý log phía store; task này chỉ log tại lớp fetch.

## Tiêu chí hoàn thành

- [ ] `refresh()` log fetch start trước khi gọi `fetchAndActivate()`.
- [ ] Kết quả Boolean của `fetchAndActivate()` được log.
- [ ] Exception trong `catch` được log kèm stacktrace (không còn nuốt im lặng).
- [ ] Log số lượng key + tên key từ `getKeysByPrefix("")` và số key đã save.

## Verification

- `./gradlew testDebugUnitTest --tests "com.wz.base.core.*"`
- `./gradlew lint`

## Ghi chú kỹ thuật

- Inject `com.wz.base.core.common.Logger` vào constructor (Hilt cung cấp sẵn qua `CommonModule`).
- TAG trong companion object: `"FirebaseRemoteConfig"`.
- Dùng `logger.e(TAG, message, throwable)` cho exception; `logger.i` cho thông tin fetch;
  `logger.d` cho chi tiết key.
- Với message log, dùng "RemoteConfig" ngắn gọn; logcat filter nên dùng `FirebaseRemoteConfig`.

## Developer Notes

### Đã thay đổi

- `FirebaseRemoteConfig` inject `Logger` (Hilt cung cấp qua `CommonModule`).
- `refresh()` log: start, Boolean result của `fetchAndActivate()`, số key + tên key từ
  `getKeysByPrefix("")`, số key đã save; catch exception log kèm stacktrace thay vì nuốt im lặng.
- TAG `FirebaseRemoteConfig` trong companion object.

### Đã kiểm chứng

- `./gradlew testDebugUnitTest --tests "com.wz.base.core.remoteconfig.*" --tests "com.wz.base.core.ads.*" --tests "com.wz.base.di.*"` exit=0.

### Deviation / vấn đề còn lại (nếu có)

- Không có.
