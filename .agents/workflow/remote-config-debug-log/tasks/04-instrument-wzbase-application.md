---
id: "04"
title: Instrument WzBaseApplication startup
status: done
depends_on: []
sdd_ref: n/a
---

# Task 04: Instrument `WzBaseApplication` startup

## Mục tiêu

Tại tầng app, hệ thống ghi log số lượng key trong store khi apply cache lúc startup và sau
khi `refresh()` hoàn tất, xác nhận data có thay đổi sau fetch ở mức quan sát cuối cùng của
người dùng.

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/app/WzBaseApplication.kt`
- `app/src/main/java/com/wz/base/core/remoteconfig/SharedPreferencesRemoteConfigStore.kt`
  (chỉ thêm init log số key cache lúc khởi tạo — không đổi interface `RemoteConfigStore`).
- Chỉ thêm log, không đổi flow startup.

## Tiêu chí hoàn thành

- [ ] Log số lượng key trong store trước `applyAll` cache lúc startup.
- [ ] Log số lượng key trong store sau `refresh()` và trước `applyAll` lại.

## Verification

- `./gradlew lint`
- Build debug: `./gradlew assembleDebug`

## Ghi chú kỹ thuật

- Inject `Logger` vào `WzBaseApplication` (field injection — `@HiltAndroidApp` hỗ trợ).
- Log timeline tại app: trước `applyAll` cache, sau `refresh()` trước `applyAll` lại.
- Key count cache lúc startup lấy từ init log của store (constructor log số key nạp từ
  SharedPreferences) — tránh đổi interface `RemoteConfigStore` thêm API đếm key.
- TAG: `"WzBaseApplication"`; store init log dùng TAG `RemoteConfigStore` sẵn có.
- Không đổi interface public của `RemoteConfigStore`.

## Developer Notes

### Đã thay đổi

- `WzBaseApplication` inject `Logger` (field injection), log timeline: trước `applyAll` cache
  lúc startup và sau `refresh()` trước `applyAll` lại. TAG `WzBaseApplication`.
- `SharedPreferencesRemoteConfigStore` thêm init log số key cache nạp từ SharedPreferences
  (không đổi interface `RemoteConfigStore`).

### Đã kiểm chứng

- Chưa chạy gradle test/lint (người dùng yêu cầu bỏ qua chạy test).

### Deviation / vấn đề còn lại (nếu có)

- Bỏ qua verify bằng gradle theo yêu cầu; cần chạy `./gradlew testDebugUnitTest` +
  `./gradlew lint` + `./gradlew assembleDebug` trước khi merge.
