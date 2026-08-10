---
id: "03"
title: Instrument RemoteConfigApplierDispatcher.applyAll()
status: done
depends_on: []
sdd_ref: n/a
---

# Task 03: Instrument `RemoteConfigApplierDispatcher.applyAll()`

## Mục tiêu

Mỗi lần `applyAll()` chạy (startup với cache, và sau refresh), hệ thống ghi log số lượng
applier được chạy và thời điểm bắt đầu/kết thúc, xác nhận bước apply không bị bỏ sót.

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/core/remoteconfig/RemoteConfigApplierDispatcher.kt`
- Không đổi logic dispatch.

## Tiêu chí hoàn thành

- [ ] `applyAll()` log số applier và thời điểm bắt đầu/kết thúc.

## Verification

- `./gradlew testDebugUnitTest --tests "com.wz.base.core.remoteconfig.*"`
- `./gradlew lint`

## Ghi chú kỹ thuật

- Thêm param `logger: Logger = LogcatLogger()` (default value — `RemoteConfigApplierDispatcherTest`
  khởi tạo bằng constructor không có logger).
- TAG: `"RemoteConfigApplier"`.
- Dùng `logger.i` cho start/finish.

## Developer Notes

### Đã thay đổi

- `RemoteConfigApplierDispatcher` thêm param `logger: Logger = LogcatLogger()` (default giữ
  `RemoteConfigApplierDispatcherTest` compile).
- `applyAll()` log start với số applier và finish.
- TAG `RemoteConfigApplier`.

### Đã kiểm chứng

- `./gradlew testDebugUnitTest --tests "com.wz.base.core.remoteconfig.*"` exit=0.

### Deviation / vấn đề còn lại (nếu có)

- Không có.
