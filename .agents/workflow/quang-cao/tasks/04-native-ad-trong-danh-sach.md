---
id: "04"
title: "Native ad xen giữa danh sách nội dung"
status: done
depends_on:
  - "02"
  - "03"
sdd_ref: docs/sdd/quang-cao.md#4-cách-hoạt-động
---

# Task 04: Native ad xen giữa danh sách nội dung

## Mục tiêu

Màn hình danh sách nội dung mẫu (task 03) hiển thị quảng cáo native xen giữa các mục nội dung
theo một khoảng đều đặn, không thay thế hay che khuất mục nội dung thật; tự ẩn khi bị chặn bởi
premium/công tắc quảng cáo từ xa — cùng cơ chế gate đã dùng cho Banner ở task 02.

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/app/WzBaseApplication.kt` — thêm `loadWhen`/`showWhen` (tái
  dùng field `adServeGate` đã inject ở task 02) vào block `native(AdPlacements.NATIVE) { ... }`
  trong `initializeAdFlow()`.
- `app/src/main/java/com/wz/base/feature/contentlist/ContentListRow.kt` (hoặc file chứa sealed
  type đã tạo ở task 03) — thêm case đại diện cho hàng native ad.
- `app/src/main/java/com/wz/base/feature/contentlist/ContentListViewModel.kt` — chèn hàng native
  ad vào danh sách hiển thị theo khoảng đều đặn (không đổi dữ liệu nội dung gốc, chỉ đổi danh
  sách hiển thị).
- `app/src/main/java/com/wz/base/feature/contentlist/ContentListAdapter.kt` — thêm view type thứ
  2 (`getItemViewType`), `ViewHolder` mới bọc `com.adflow.core.nativead.AdFlowNativeAdView`.
- `app/src/main/res/layout/item_content_native_ad.xml` — layout mới (chỉ cần chứa
  `AdFlowNativeAdView` với `app:adflowPlacementId="native"`).

Không viết `NativeAdRenderer` tuỳ biến (xem Ghi chú kỹ thuật) — dùng renderer mặc định của
`adflow-admob`.

## Tiêu chí hoàn thành

- [ ] Khi cuộn danh sách, quảng cáo native xuất hiện xen giữa các mục nội dung sau một khoảng đều
      đặn (ví dụ mỗi N mục — N cụ thể do developer chọn, ghi rõ trong Developer Notes).
- [ ] Hàng native ad không thay thế mục nội dung thật (mục nội dung ở vị trí đó vẫn hiển thị đầy
      đủ, native ad là hàng chèn thêm).
- [ ] Khi native ad chưa tải xong/tải lỗi/bị chặn: hàng đó tự collapse (không chiếm chỗ trống
      giữa danh sách — hành vi mặc định `AdFlowNativeAdView.autoCollapse`).
- [ ] Khi người dùng đang premium HOẶC công tắc quảng cáo từ xa đang tắt: không có native ad nào
      được tải cho placement này (`loadWhen` trả `false`).
- [ ] `./gradlew testDebugUnitTest lintDebug` không phát sinh fail mới so với trước task.

## Verification

- `./gradlew testDebugUnitTest`
- `./gradlew ktlintCheck detekt lintDebug`
- Kiểm tra thủ công (ad unit test AdMob): cuộn danh sách thấy native ad xen giữa; giả lập
  premium/tắt `ads_enabled` → không còn hàng native ad nào (hoặc hàng đó collapse về 0 chiều cao).

## Ghi chú kỹ thuật

- **Bắt buộc:** dùng đúng field `AdServeGate` đã inject ở task 02 cho `loadWhen`/`showWhen` của
  `native()` — không tạo instance/composition gate riêng.
- **Bắt buộc:** để `renderer = null` trong block `native(AdPlacements.NATIVE) { ... }` (dùng
  renderer mặc định của `adflow-admob`, ví dụ `DefaultMediumNativeAdRenderer`) — mục tiêu base
  project là chạy được ngay không cần tự vẽ UI native ad; app con có thể tự thay renderer sau
  này nếu cần thương hiệu riêng (ngoài phạm vi task này).
- `AdFlowNativeAdView` hỗ trợ nhiều view cùng bind 1 ad (không độc quyền như Banner) — không có
  rủi ro tranh chấp nếu RecyclerView tái sử dụng ViewHolder khi cuộn nhanh, nhưng vẫn nên gọi
  `reload()` khi ViewHolder bị recycle rồi bind lại (tuỳ chọn, không bắt buộc) nếu muốn ad luôn
  mới khi mục đó xuất hiện lại sau khi cuộn xa.
- Khoảng chèn native ad (N mục/1 ad): quyết định implementation, không phải acceptance criterion
  — chọn giá trị hợp lý (ví dụ 4-5) và không cần cấu hình được từ bên ngoài.

## Developer Notes

### Đã thay đổi

- `WzBaseApplication.kt`: thêm helper `internal fun nativeAdRule(adServeGate)` (cùng hình dạng
  `bannerAdRule` ở task 02) và gắn `loadWhen(rule)`/`showWhen(rule)` cho block `native(NATIVE)`,
  `renderer = null` để dùng renderer mặc định của `adflow-admob`.
- `ContentListRow.kt`: thêm case `data object NativeAd`.
- `ContentListViewModel.kt`: danh sách hiển thị được dựng qua `buildRows()` — giữ nguyên 12 item
  gốc, chèn hàng `NativeAd` sau mỗi 5 mục nội dung (`NATIVE_AD_INTERVAL = 5`, item 5 và 10 → 2 hàng
  ad, khoảng cách đều).
- `ContentListAdapter.kt`: thêm view type `NATIVE_AD_ITEM` + `NativeAdViewHolder` bọc
  `ItemContentNativeAdBinding`; khi bind lại gọi `nativeAdView.reload()` để ad mới sau khi
  RecyclerView tái sử dụng holder. `autoCollapse` giữ giá trị mặc định `true` của
  `AdFlowNativeAdView` (hàng tự collapse về 0 chiều cao khi chưa tải/bị chặn).
- `item_content_native_ad.xml`: layout mới, root `com.adflow.core.nativead.AdFlowNativeAdView` với
  `app:adflowPlacementId="native"`.
- Test: `ContentListViewModelTest` — test cũ đổi sang `filterIsInstance<ContentListRow.Item>()` (do
  danh sách giờ có thêm hàng NativeAd), thêm test khoảng cách đều (gap giữa 2 hàng ad bằng nhau,
  hàng ad không đứng vị trí đầu, không liền nhau, đủ 12 item). Test mới
  `ContentListNativeAdLayoutTest` — DOM-parse layout kiểm tra root view + placement id, test gate
  `nativeAdRule` allow/block.

### Đã kiểm chứng

- TDD RED: test compile fail (chưa có `nativeAdRule`, `ContentListRow.NativeAd`) trước khi
  implement, GREEN sau khi implement.
- `./gradlew testDebugUnitTest` — 134 tests (tăng 3 so với 131), 5 failure baseline cũ
  (BillingRepositoryImplTest ×2, PremiumViewModelTest ×3), không failure mới.
- `./gradlew ktlintCheck` — report main chỉ còn 6 file baseline, report test chỉ còn 2 file baseline
  (`AppModuleTest.kt`, `BillingRepositoryImplTest.kt`); không file nào thuộc task 04.
- `./gradlew detekt` — pass.
- `./gradlew lintDebug` — 6 error MissingTranslation baseline (strings.xml:20, 69-72, 74), không
  error mới; warning `NotifyDataSetChanged` ở `ContentListAdapter.kt` đã có từ task 03, không mới.

### Deviation / vấn đề còn lại (nếu có)

- Không có deviation trong phạm vi task. Kiểm tra thủ công (cuộn danh sách thấy native ad, giả lập
  premium/tắt `ads_enabled`) chưa thực hiện được trong môi trường này.

### Self-review (chế độ chạy liên tục)

- Áp dụng 3 bước kiểm tra của reviewer lên toàn bộ diff task 04: Phạm vi (mọi thay đổi đúng phạm vi
  khai báo), Tính đúng đắn (đạt Mục tiêu + Tiêu chí hoàn thành + 2 mục `**Bắt buộc:**` — dùng đúng
  field `adServeGate` đã inject, `renderer = null`), Kiểm chứng (mục "Đã kiểm chứng"). Đạt cả 3 →
  đặt `done` và commit task này.

## Review Feedback
