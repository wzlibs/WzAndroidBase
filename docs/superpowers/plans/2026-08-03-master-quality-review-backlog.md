# Backlog từ đợt review chất lượng code (master @ d5e7e9b)

> **Cập nhật 2026-08-04**: spec gốc (`2026-08-03-android-base-architecture-design.md`) đã **xoá**, thay bằng spec v2 `docs/superpowers/specs/2026-08-04-base-app-architecture-design.md`. Backlog này được hấp thụ thành **Phase 0** của roadmap v2 (xem `docs/PROJECT_STATUS.md`). Các mục Important (I3/I4/I6/I8/I11) và Minor (NF-5/6/7/8) dưới đây vẫn còn nguyên giá trị.

Backlog gốc ghi theo yêu cầu kế hoạch audit spec `2026-08-03-...` (đã xoá) — các phần đã cố tình để lại, chưa xử lý trong đợt review+fix (2 round, xem git log `master` quanh commit `ee45147`).

## Đã fix trong đợt này (tham khảo)

4 Critical: `EventEffect` không lifecycle-aware, `NetworkMonitor` không reset state khi unregister, inset padding đè mất padding XML gốc, `implementation`/`api` leak tái diễn ở `:core:ui`/`:core:designsystem`/`:core:network`.
5 Important "rẻ": di chuyển `AdServingPolicy` sang `:core:common`, thêm Hilt module riêng cho `:core:ads` (dùng `@BindsOptionalOf` sau khi phát hiện binding cứng gây Dagger dependency cycle), sửa `AuthInterceptor` dùng `.header()` thay `.addHeader()`, redact header auth (kể cả tên header tùy chỉnh) khỏi debug log, xử lý `IOException` trong `PreferencesStore`.

## Đã fix ở plan `:billing`/`PremiumGate` (`docs/superpowers/plans/2026-08-04-billing-and-premiumgate.md`)

- **`:billing` module** — xong (`:core:billing`, `EntitlementRepository`/`EntitlementState`, wrap `billing_library` qua git submodule).
- **`AdServingPolicy` → `PremiumGate`** — đổi tên/đổi shape (bỏ `placementId` không dùng đến), `:core:billing` giờ cung cấp binding thật thay vì `AllowAllPremiumGate` mặc định.
- **I4 (một phần)** — đã fix phần crash cụ thể (bọc `runCatching` quanh `interstitialForPlacement`, fallback `continueNavigation()`). **AdGateway seam đầy đủ (rewarded/appOpen/banner/native) vẫn CHƯA làm** — xem mục I4 còn lại bên dưới.
- Known limitation mới phát sinh (chưa xử lý): `billing_library` huỷ `BillingResult` khi query purchases → query lỗi tạm thời không phân biệt được với "user không mua gì", có thể tụt hạng premium tạm thời + ghi đè sai cache offline. Xem `docs/PROJECT_STATUS.md` và comment `KNOWN LIMITATION` trong `EntitlementRepositoryImpl.kt`.

## Chưa làm — để lại có chủ đích

> **Cập nhật 2026-08-04**: toàn bộ mục Important (I3/I4/I6/I8/I11) và Minor (NF-5/6/7/8) dưới đây **đã xong** trong Phase 0 (`docs/superpowers/plans/2026-08-04-phase0-foundation-completion.md`). Gap #6 (`:core:database`) và gap #9 (naming `:core:ads`) đã được xử lý theo hướng "sửa spec" (spec v2). Backlog này chỉ còn giá trị lịch sử.

### Important (từ review gốc, người dùng chọn để lại)
- **I3** — `ViewShowcaseActivity` bỏ qua Hilt DI (không `@AndroidEntryPoint`, tự tạo `DefaultShowcaseRepository()`/navigator thủ công), không nhất quán với `ComposeShowcaseActivity`. `ShowcaseUiState` copy nói "shared state" nhưng thực ra 2 instance repository khác nhau.
- **I4 (phần còn lại)** — `AdGatedNavigator` đã có crash-guard (xem trên) nhưng vẫn chưa có `AdGateway` seam thật (default gọi thẳng `AdFlow::interstitial`), chỉ hỗ trợ interstitial — chưa hỗ trợ rewarded/appOpen/banner/native.
- **I6/I8** — `:core:ui` và `:core:designsystem` chưa có test nào; `:core:testing` còn thiếu `FakeAdGateway`, Hilt test-runner base — hiện `AdGatedNavigatorTest`/`ShowcaseViewModelTest` đang tự tay viết fake thay vì dùng chung.
- **I11** — Chưa có convention plugin riêng cho Hilt/Compose (`wzbase.android.hilt`, `wzbase.android.library.compose`) — hiện mỗi module tự lặp lại `alias(hilt.android)` + `ksp(hilt.compiler)`.

### Minor (từ 2 round review)
- **NF-5** — `reset()` khiến `isConnected` báo `false` suốt lúc app background (an toàn hơn báo `true` sai, nhưng vẫn chưa tối ưu — cân nhắc không unregister callback khi background thay vì reset).
- **NF-6** — Fix inset padding (C3) chưa xử lý `paddingStart`/`paddingEnd` (RTL) — nên dùng `ViewCompat.getPaddingStart/End` + `setPaddingRelative`, và có thể vẫn đọc padding trước khi view attach xong.
- **NF-7** — `:core:designsystem` phụ thuộc `foundation-layout` chỉ qua transitive tình cờ (`foundation → animation → foundation-layout`), nên khai `api` tường minh.
- **NF-8** — `PreferencesStore.set()/remove()` (ghi) vẫn chưa xử lý `IOException` giống đường đọc; `BaseActivity` có 1 no-op wrapper thừa; `EventEffectLogicTest` tự viết `Dispatchers.setMain` thay vì dùng `MainDispatcherRule` có sẵn ở `:core:testing`.
- Gap #6 (chưa có `:core:database`), gap #9 (module ads đặt ở `:core:ads` thay vì `:ads`/`:ads-compose` như spec — cân nhắc sửa spec cho khớp thực tế hoặc dời module).

## Thứ tự đề xuất xử lý tiếp

> **Cập nhật 2026-08-04**: thay bằng roadmap Phase 0–4 của spec v2 (`docs/superpowers/specs/2026-08-04-base-app-architecture-design.md` §15) — nội dung dưới đây giữ nguyên làm chi tiết của Phase 0.

1. ~~`:billing` module~~ — **xong**, xem `docs/superpowers/plans/2026-08-04-billing-and-premiumgate.md`.
2. I4 (AdGateway seam đầy đủ) — phần crash đã fix, còn lại rewarded/appOpen/banner/native.
3. I3 (đồng bộ hoá 2 showcase Activity).
4. I6/I8 (test cho `:core:ui`/`:core:designsystem`, hoàn thiện `:core:testing`).
5. I11 (convention plugin) — làm bất cứ lúc nào, không phụ thuộc gì.
6. NF-5/6/7/8 — dọn dẹp nhỏ, làm chung với các mục liên quan ở trên.
7. `:core:billing`'s known limitation (`billing_library` huỷ `BillingResult`) — cần sửa upstream (Phase 4 theo spec v2).
