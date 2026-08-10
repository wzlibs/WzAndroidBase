---
id: "03"
title: "Bỏ reload() spam, để AdFlowNativeAdView tự load theo vòng đời"
status: in_review
depends_on: ["02"]
sdd_ref: docs/sdd/quang-cao.md#native-ad-trong-danh-sách
---

# Task 03: Bỏ reload() spam, để AdFlowNativeAdView tự load theo vòng đời

## Mục tiêu

Native ad trong danh sách không bị `forceReload()` mỗi lần bind: view tự load/bind/collapse
theo vòng đời attach (thiết kế của `AdFlowNativeAdView`), DiffUtil đảm bảo view chỉ rebind
khi row thực sự đổi — hết hiện tượng churn ad/flicker khi scroll hoặc khi rows cập nhật.

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/feature/contentlist/ContentListAdapter.kt` — `NativeAdViewHolder`.
- Không sửa adflow library; không đổi placement DSL trong `WzBaseApplication`.

## Tiêu chí hoàn thành

- [ ] Không còn lời gọi `nativeAdView.reload()` trong adapter (chỉ giữ lại nếu có lý do
      chính đáng ghi rõ trong Developer Notes).
- [ ] `NativeAdViewHolder` không làm gì ngoài giữ binding (hoặc tối thiểu cần thiết).

## Verification

- `./gradlew compileDebugKotlin`
- `./gradlew testDebugUnitTest --tests "com.wz.base.feature.contentlist.*"`
- Kiểm chứng runtime: xem Developer Notes task 05 (verify trên máy).

## Ghi chú kỹ thuật

- Cơ chế tự load: `AdFlowNativeAdView.onAttachedToWindow → start() → load + addListener`
  (replay rebind nếu ad đã sẵn sàng), `onDetachedFromWindow → stop()`; `autoCollapse` mặc
  định true → view ẩn đến khi có ad và hiện lại khi bind xong. Không cần gọi gì thêm.
- `reload()` tương đương `forceReload()` — chỉ dùng khi chủ động muốn fetch ad mới; bind
  lại theo chu kỳ RecyclerView không phải lý do hợp lệ.

## Developer Notes

<!-- Developer điền trước khi chuyển task sang done -->

### Đã thay đổi

- Được xử lý trong task 02: `ContentListAdapter` viết lại trên `BaseAdapter` đã xoá hẳn `NativeAdViewHolder` (không còn holder class), do đó lời gọi `nativeAdView.reload()` không còn tồn tại — native ad row giờ không làm gì trong `bind`, view tự load theo vòng đời attach (`onAttachedToWindow → start()` của `AdFlowNativeAdView`, autoCollapse=true mặc định).
- `grep reload` trên `feature/contentlist` → không còn match nào.

### Đã kiểm chứng

- `./gradlew compileDebugKotlin` → BUILD SUCCESSFUL; contentlist tests pass (8 tests).
- Runtime verify (ad hiện sau khi attach, không churn khi scroll): nằm ở task 05 (chạy máy thật).

### Deviation / vấn đề còn lại (nếu có)

- Không có. Việc bỏ reload diễn ra cùng lúc rewrite adapter (task 02) vì holder class là đơn vị thay đổi chung.

