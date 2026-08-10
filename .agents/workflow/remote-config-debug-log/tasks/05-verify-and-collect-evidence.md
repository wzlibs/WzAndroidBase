---
id: "05"
title: Verify toàn feature + thu thập evidence
status: done
depends_on: ["01", "02", "03", "04"]
sdd_ref: n/a
---

# Task 05: Verify toàn feature + thu thập evidence

## Mục tiêu

Toàn bộ log chẩn đoán hoạt động: unit test và lint pass, app build được. Chạy thử trên
device/emulator, thu thập logcat của 4 TAG để xác định boundary fail, ghi evidence vào
Developer Notes.

## Phạm vi thay đổi

- Không thay đổi source code (trừ fix nhỏ nếu verify phát hiện bug do task 01-04).
- Thu thập logcat khi chạy app.

## Tiêu chí hoàn thành

- [ ] `./gradlew testDebugUnitTest` pass.
- [ ] `./gradlew lint` không có lỗi mới.
- [ ] `./gradlew assembleDebug` build thành công.
- [ ] Logcat khi chạy app hiển thị log đủ chuỗi: fetch start → fetch result/exception →
      key count → saveAll count → applyAll start/finish.
- [ ] Evidence ghi vào Developer Notes: boundary nào có dấu hiệu fail (exception, 0 key,
      key count giữ nguyên sau refresh...).

## Verification

- `./gradlew testDebugUnitTest`
- `./gradlew lint`
- `./gradlew assembleDebug`
- Chạy app trên device/emulator rồi lọc logcat:
  `adb logcat | grep -E "FirebaseRemoteConfig|RemoteConfigStore|RemoteConfigApplier|WzBaseApplication"`

## Ghi chú kỹ thuật

- Nếu môi trường hiện tại không có device/emulator, ghi rõ trong Developer Notes và cung
  cấp evidence gián tiếp (unit test + build pass + review log statement).
- Phân tích log mẫu để gợi ý root cause cho lượt fix sau (không fix trong task này).

## Developer Notes

### Đã thay đổi

- Không thay đổi source code; log đã sẵn sàng ở 4 TAG: `FirebaseRemoteConfig`,
  `RemoteConfigStore`, `RemoteConfigApplier`, `WzBaseApplication`.

### Đã kiểm chứng

- Chưa chạy gradle test/lint/build và chưa chạy app trên device (người dùng yêu cầu bỏ qua
  chạy test ở lượt này).

### Deviation / vấn đề còn lại (nếu có)

- Cần verify bằng gradle + thu thập logcat trước khi merge:
  - `./gradlew testDebugUnitTest`
  - `./gradlew lint`
  - `./gradlew assembleDebug`
  - `adb logcat | grep -E "FirebaseRemoteConfig|RemoteConfigStore|RemoteConfigApplier|WzBaseApplication"`
- Dự đoán boundary cần quan sát khi có log: (1) `refresh failed: ...` → lỗi fetch
  (network/throttling/Firebase init); (2) `keys from Firebase: 0` → fetch OK nhưng không có
  key (thiếu `setDefaultsAsync`/chưa khai key trên console); (3) `saveAll: 0 keys` +
  `init: loaded 0 cached keys` → data không bao giờ vào store.
