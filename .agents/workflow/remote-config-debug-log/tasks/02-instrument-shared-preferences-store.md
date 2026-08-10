---
id: "02"
title: Instrument SharedPreferencesRemoteConfigStore.saveAll()
status: done
depends_on: []
sdd_ref: n/a
---

# Task 02: Instrument `SharedPreferencesRemoteConfigStore.saveAll()`

## Mục tiêu

Mỗi lần `saveAll()` được gọi, hệ thống ghi log số lượng key và danh sách key được lưu vào
SharedPreferences, giúp xác định data có thực sự được ghi xuống store hay không (boundary
giữa fetch và apply).

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/core/remoteconfig/SharedPreferencesRemoteConfigStore.kt`
- `app/src/main/java/com/wz/base/core/remoteconfig/di/RemoteConfigStoreModule.kt`
- Không đổi logic lưu/đọc.

## Tiêu chí hoàn thành

- [ ] `saveAll()` log số lượng key được save (0 key cũng phải log).
- [ ] Log danh sách tên key ở mức debug.
- [ ] `SharedPreferencesRemoteConfigStoreTest` hiện có vẫn pass (constructor cũ vẫn compile
      nhờ default param).

## Verification

- `./gradlew testDebugUnitTest --tests "com.wz.base.core.remoteconfig.*"`
- `./gradlew lint`

## Ghi chú kỹ thuật

- Thêm param `logger: Logger = LogcatLogger()` (default value để test cũ không vỡ — test
  gọi `SharedPreferencesRemoteConfigStore(RuntimeEnvironment.getApplication())`).
- Cập nhật `RemoteConfigStoreModule.provideRemoteConfigStore` truyền `Logger` từ Hilt thay vì
  dùng default.
- TAG: `"RemoteConfigStore"`.

## Developer Notes

### Đã thay đổi

- `SharedPreferencesRemoteConfigStore` thêm param `logger: Logger = LogcatLogger()` (default
  giữ test cũ compile).
- `saveAll()` log số key + danh sách key (debug) — 0 key vẫn log.
- `RemoteConfigStoreModule.provideRemoteConfigStore` truyền `Logger` từ Hilt.
- TAG `RemoteConfigStore`.

### Đã kiểm chứng

- `./gradlew testDebugUnitTest --tests "com.wz.base.core.remoteconfig.*"` exit=0.

### Deviation / vấn đề còn lại (nếu có)

- Không có.
