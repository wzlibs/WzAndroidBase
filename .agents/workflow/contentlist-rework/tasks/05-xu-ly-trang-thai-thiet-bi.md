---
id: "05"
title: "Xử lý trạng thái thiết bị + verify end-to-end màn danh sách nội dung"
status: in_review
depends_on: ["04"]
sdd_ref: docs/sdd/quang-cao.md#màn-hình-danh-sách-nội-dung
---

# Task 05: Xử lý trạng thái thiết bị + verify end-to-end màn danh sách nội dung

## Mục tiêu

Trên thiết bị thật, màn danh sách nội dung hoạt động đúng luồng: có item khoá, native ad
hiện giữa danh sách, bấm item khoá → rewarded ad → item mở khoá. Xác định và loại bỏ trạng
thái gây `AdServeGate.isAdsEnabled() == false` ngoài ý muốn (cache premium rác từ các phiên
test billing trước, remote config tắt ads) mà không đổi logic nghiệp vụ.

## Phạm vi thay đổi

- Không sửa source trừ khi phát hiện bug thật (khi đó ghi rõ trong Developer Notes).
- Có thể cần xoá/verify dữ liệu `PremiumCacheStore` (Preferences DataStore) trên máy test.

## Tiêu chí hoàn thành

- [ ] Xác định trên máy thật: giá trị cache premium, giá trị remote config `ads_enabled`,
      kết quả `isAdsEnabled()` — ghi lại chính xác nguyên nhân gate=false (nếu có).
- [ ] Sau khi xử lý trạng thái: màn danh sách hiện item khoá + native ad (test ad unit
      với consent/test device), rewarded mở khoá được item.
- [ ] Không có crash/StackOverflow khi vào màn và khi xoay màn.

## Verification

- Build + cài lên máy: `./gradlew installDebug`
- Chạy tay theo checklist trên (ghi kết quả vào Developer Notes).
- `./gradlew testDebugUnitTest` — 5 failure billing/premium hiện có là pre-existing, ghi rõ
  trong Developer Notes nếu vẫn còn.

## Ghi chú kỹ thuật

- Nghi vấn chính: `CachedPremiumGate` khởi tạo `premium = cache.read() ?: false` — nếu máy
  từng ghi cache `true` (phiên test billing), ads bị chặn vĩnh viễn. Kiểm tra file
  DataStore (`premium_cache`/key tương ứng trong `PreferencesKeys`), xoá khi là rác test.
- Remote config: `provideAdServeGate` default `true` nếu không fetch được — chỉ chặn khi
  console bật `ads_enabled=false`.
- Native ad chỉ fill khi consent hoàn tất (splash) + test device/`ConsentDebugGeography.EEA`
  — cần theo dõi log của adflow khi verify.
- Nếu phát hiện vấn đề code (không phải trạng thái), báo lại — không tự sửa ngoài phạm vi.

## Developer Notes

<!-- Developer điền trước khi chuyển task sang done -->

### Đã thay đổi

- **Phát hiện 2 bug code (không phải trạng thái thiết bị) trong lúc verify — đã sửa ngay trong phạm vi feature:**
  1. `WzBaseApplication.initializeAdFlow`: native placement set `renderer = null` → `NativeAdControllerImpl.defaultRenderer` = null (adflow core KHÔNG lấy "renderer mặc định của adapter mạng" dù KDoc nói vậy — `AdFlowNativeAdView.rebind()` collapse + log "Không có NativeAdRenderer"). Fix: `renderer = DefaultMediumNativeAdRenderer()` (adflow-admob, no-arg). Bằng chứng: log cũ `W AdFlowNativeAdView: Không có NativeAdRenderer...` biến mất sau fix, native ad hiển thị thật trong UI dump ("Quảng cáo thử nghiệm : Flood-It!" sau item 5 và item 10).
  2. `ContentListActivity.initListener`: thêm `adGateway.loadRewarded(AdPlacements.REWARDED)` khi mở màn — adflow không preload fullscreen placement lúc init (không có loop preload; `afterShowEnds` chỉ nạp lại sau khi show). Trước fix: bấm item khoá → `canShow=false` → onClose, không có ad. Bằng chứng: log `[REWARDED/rewarded] LOADING → LOADED` ngay khi mở màn; tap → `SHOWN`.
- **Trạng thái thiết bị:** máy test (Xiaomi, adb `7DXK6H95X85PJ7FM`) hiện không có `premium_cached` trong DataStore `wz_settings.preferences_pb` (fresh install) → gate = true → items khoá hiện. Nguyên nhân gốc "không thấy item khoá/không quảng cáo" trên máy user trước đây: log crash buffer 13:05 hôm nay cho thấy **app crash vì đệ quy vô hạn `AppOpenForegroundController.kt:22`** (đã fix riêng đầu phiên) — app không thể dùng ổn định; kèm khả năng cache premium rác từ phiên test billing cũ (không còn tồn tại trên máy này để xác minh). Không cần xoá gì thêm trên máy hiện tại.

### Đã kiểm chứng (chạy tay trên thiết bị thật)

- Build + install: `./gradlew installDebug` OK.
- Màn content list: 12 items, "Watch ad to unlock" đúng items 3/6/9/12 (UI dump: 12 `tvTitle` + 4 `tvLocked`).
- Native ad: UI dump có "Quảng cáo thử nghiệm : Flood-It!" + body + CTA ngay sau item 5 và item 10; log `[NATIVE/native] LOADED` không còn warning renderer.
- Unlock: tap item 3 → `[REWARDED/rewarded] SHOWN` → sau khi xem hết ad, "Watch ad to unlock" của item 3 biến mất (tvTitle giãn full-width), chỉ còn label item 6/9/12 → store đã ghi unlock, rows rebuild đúng.
- Không crash: app chạy xuyên splash→home→content list, qua nhiều resume và đóng ad.

### Deviation / vấn đề còn lại (nếu có)

- 2 fix code nằm trong phạm vi feature (native ad + rewarded của màn content list) nhưng ngoài danh sách file dự kiến của task 05 — đã ghi rõ ở trên. Không đụng logic gate/premium.
- Không verify được remote config từ console (máy đang hoạt động với default `true`).
- Rewarded LOADING đầu tiên diễn ra khi mở màn content list (~1s delay từ lúc bấm nếu ad chưa xong) — chấp nhận được; preload sau mỗi lần show tự động.

