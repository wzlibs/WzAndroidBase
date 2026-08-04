# WzAndroidBase — Project Status

_Cập nhật lần cuối: 2026-08-04. File này là điểm bắt đầu cho phiên làm việc tiếp theo — đọc file này trước khi làm gì khác._

## Mục tiêu dự án

Xây dựng một **hybrid base app**: vừa là Android Native Base **architecture template** (tái sử dụng cho mọi dự án Android tương lai), vừa là **battery-included starter** — app mẫu chạy được ngay với các tính năng dùng chung thật: Home, Settings (dark mode/locale), Onboarding, Paywall + Restore, ads thật (adflow), force-update dialog, rate/share/feedback, remote-config kill-switch, analytics/crash seam. Nguyên tắc **default-first**: mọi tính năng có default hoạt động được, app mới chỉ đổi nội dung + config. Tham khảo chính từ project `m69-iptv` nhưng thiết kế lại sạch hơn. Tích hợp sẵn 2 thư viện nội bộ: **adflow** (quảng cáo) và **billing_library** (mua trong ứng dụng).

Tài liệu gốc:
- Spec kiến trúc đầy đủ: `docs/superpowers/specs/2026-08-04-base-app-architecture-design.md` (**v2, thay thế spec `2026-08-03-...` đã xoá**)
- Quy trình làm việc: viết spec → viết implementation plan (`docs/superpowers/plans/`) → thực thi qua `subagent-driven-development` (worktree cô lập, TDD từng task, review từng task, review toàn nhánh, merge).

## Đã hoàn thành (trên `master`, đã push lên `origin`)

### Module đã có
| Module | Trạng thái |
|---|---|
| `:core:common` | Xong, đã review kỹ. `UiState`, `AppError`, `UiEvent`, `BaseViewModel`, `DispatcherProvider`, `Logger`/`LogcatLogger`, `Navigator`/`NavTarget`, `ConnectivityMonitor`, `LocaleProvider` (mồ côi), `PremiumGate`/`AllowAllPremiumGate` (đổi tên từ `AdServingPolicy`, xem dưới), `@ApplicationScope` CoroutineScope qualifier. |
| `:core:testing` | Xong phần cơ bản. `FakeNavigator`, `MainDispatcherRule`, `FakeEntitlementRepository`. Còn thiếu `FakeAdGateway`, Hilt test-runner base (xem backlog). |
| `:core:network` | Xong, đã review + fix. Retrofit/OkHttp/kotlinx.serialization, `safeApiCall`, `TokenProvider`/`AuthInterceptor`, `NetworkFactory`, `NetworkMonitor`/`NetworkAvailabilityTracker`, Hilt `NetworkModule`. |
| `:core:datastore` | Xong, đã review + fix (xử lý `IOException` phía `observe()` — **`set()` vẫn có thể throw `IOException` chưa bắt, xem ghi chú known-limitation bên dưới**). `DataStoreConfig`, `PreferencesStore`, Hilt `DataStoreModule`. |
| `:core:ui` | Xong phần chính, đã review + fix (inset padding, `implementation`→`api`). `BaseActivity`/`BaseFragment`, `ConnectivityDelegate`, `PermissionDelegate`, `BindingListAdapter`. **Chưa có `LocaleDelegate`. Chưa có test nào.** |
| `:core:designsystem` | Xong phần chính, đã review + fix (`EventEffect` lifecycle bug, `implementation`→`api`). `AppTheme`, `ScreenScaffold`, `collectAsUiState()`, `EventEffect()`, `Feedback.kt`. **Chưa có test nào.** |
| `:core:ads` | Xong, đã review + fix (Hilt module riêng, `PremiumGate` optional binding). `AdGatedNavigator` giờ có crash-guard (I4 một phần — xem backlog). **Vẫn chưa có `AdGateway` seam đầy đủ, chỉ hỗ trợ interstitial, chưa có `:ads-compose`.** |
| `:core:billing` | **Xong, đã review + fix.** `EntitlementRepository`/`EntitlementState`/`BillingProductConfig`, `EntitlementRepositoryImpl` (implement cả `EntitlementRepository` lẫn `PremiumGate` trên cùng 1 class), Hilt `di/BillingModule.kt`. Wrap `billing_library` (submodule `billing-library/`, xem "Git" bên dưới). **1 known limitation chưa xử lý — xem bên dưới.** |
| `:app` | Showcase hybrid View+Compose (`ViewShowcaseActivity`, `ComposeShowcaseActivity`). `WzBaseApplication` giờ gọi `entitlementRepository.connect()` khi khởi động và `loadWhen`/`showWhen` của ads đọc `PremiumGate.isPremiumBlocking()` thật thay vì always-allow. **`ViewShowcaseActivity` chưa dùng Hilt DI nhất quán với bản Compose (xem backlog). Chưa có UI billing (nút "Restore purchases", v.v.) trong showcase — cố tình để ngoài phạm vi.** |
| `:core:database` | Chưa có (chưa cấp thiết). |

### Đã review chất lượng + fix (rất quan trọng — đọc kỹ)

Có 1 tình huống bất thường: trong lúc phiên này đang thực thi plan `:core:network` trên 1 worktree riêng, **một phiên/agent khác đã làm việc song song trực tiếp trên `master`** và tự triển khai phần lớn spec (network/datastore/ui/designsystem/ads/Hilt/showcase) — không qua quy trình TDD+review nghiêm ngặt. Khi phát hiện, đã:
1. Bỏ worktree cũ của phiên này (đã lệch nhánh, bản trên master đầy đủ hơn).
2. Chạy review chất lượng đầy đủ (`superpowers:requesting-code-review`, model mạnh nhất) trên toàn bộ 13 commit đó.
3. Fix 2 vòng: 4 Critical + 5 Important "rẻ" (vòng 1), rồi 2 Important + 2 Minor phát sinh từ chính fix vòng 1 (vòng 2, phát hiện qua re-review).
4. Merge vào `master`, push lên `origin`.

**Chi tiết đầy đủ những gì đã sửa và những gì cố tình để lại**: `docs/superpowers/plans/2026-08-03-master-quality-review-backlog.md` — **đọc file này trước khi động vào `:core:ui`, `:core:designsystem`, `:core:ads`, hoặc `:app`'s showcase**. **Cần cập nhật file này**: I4 giờ đã xong phần crash-guard (xem plan `2026-08-04-billing-and-premiumgate.md`), chỉ còn thiếu AdGateway seam đầy đủ.

### ⚠️ Lưu ý về file plan cũ không còn khớp thực tế

`docs/superpowers/plans/2026-08-04-core-network.md` mô tả kế hoạch `:core:network` viết cho **worktree đã bị bỏ** của phiên này (5 commit, đã `discard_changes` khi dọn worktree). Bản `:core:network` **thực tế trên `master` là một implementation độc lập khác** (do phiên song song viết), có thêm Hilt wiring mà bản trong plan đó cố tình chưa làm. File plan này **không mô tả đúng code hiện tại** — cân nhắc xoá hoặc đánh dấu "superseded" nếu gây nhầm lẫn, vẫn chưa xử lý gì với nó.

### `:core:billing` — known limitation chưa xử lý

`billing_library` (bản upstream hiện tại) huỷ bỏ `BillingResult` khi query purchases (`GooglePlayBillingLibrary.fetchPurchases()`) — nên 1 query thất bại tạm thời (mất mạng, service timeout) và "user thực sự không mua gì" đều trả về list rỗng như nhau. `EntitlementRepositoryImpl.applyPurchases()` hiện coi list rỗng là "không premium" và ghi đè cache đã lưu — nghĩa là 1 subscriber thật có thể bị tụt hạng tạm thời (thấy lại ads) nếu query lỗi ngay lúc đó, và cache offline (lẽ ra để bảo vệ đúng lúc này) bị ghi đè sai. Đã ghi chú rõ trong code (`EntitlementRepositoryImpl.kt`, comment `KNOWN LIMITATION` phía trên chỗ tính `isPremium`) và trong plan (`docs/superpowers/plans/2026-08-04-billing-and-premiumgate.md`, mục "Known limitation, chưa xử lý"). **Cách sửa đúng cần sửa `billing_library` upstream để không huỷ `BillingResult` nữa** (tương tự cách đã sửa xung đột Kotlin plugin ở commit `6fe5d8f`) — chưa làm, để lại cho task sau.

## Việc tiếp theo (roadmap theo spec v2)

Spec v2 (`docs/superpowers/specs/2026-08-04-base-app-architecture-design.md`, §15) chia thành 5 phase. Backlog cũ (`docs/superpowers/plans/2026-08-03-master-quality-review-backlog.md`) được hấp thụ vào **Phase 0**.

- **Phase 0 — Hoàn thiện nền tảng** — **XONG** (thực thi qua `docs/superpowers/plans/2026-08-04-phase0-foundation-completion.md`, đã review toàn nhánh):
  - I4: `AdGateway` seam (5 format) + `AdFlowGateway` + Hilt binding + `AdGatedNavigator` dùng seam + `FakeAdGateway` ở `:core:testing`.
  - I3: `ViewShowcaseActivity` dùng Hilt (`@AndroidEntryPoint`, inject `Navigator`, `by viewModels()` Hilt), xoá `ShowcaseViewModelFactory`.
  - I6/I8: test `ConnectivityDelegate` (`:core:ui`), Hilt test-runner base (`HiltTestRunner` ở `:core:testing` + `HiltSmokeTest` ở `:app`), `EventEffectLogicTest` dọn dùng `MainDispatcherRule`.
  - I11: convention plugin `wzbase.android.hilt` + `wzbase.android.library.compose`, đã migrate toàn bộ module.
  - Minor NF-5/6/7/8 đã fix.
  - ⚠️ **Toolchain nâng cấp**: Kotlin `2.2.10 → 2.3.20`, KSP `2.2.10-2.0.2 → 2.3.2` (cần để fix `google/dagger#4049` — Hilt KSP không resolve được ViewBinding generic trên `@AndroidEntryPoint` class; bản toolchain cũ hơn không build được `ViewShowcaseActivity` Hilt hoá). Giữ plugin `kotlin-serialization` tường minh ở `:core:network`.
- **Phase 1 — App-level cơ bản** — **XONG** (thực thi qua `docs/superpowers/plans/2026-08-04-phase1-app-level-settings-onboarding.md`, đã review toàn nhánh):
  - `SettingsRepository`/`ThemeMode` (DataStore): themeMode, localeTag, onboardingSeen + `awaitLoaded()` prime lúc app start (fix cold-start race).
  - `feature/settings`: `SettingsActivity` (Compose, dark mode System/Light/Dark, locale System/vi/en + recreate, Rate/Share/Feedback).
  - `feature/onboarding`: `OnboardingActivity` (Get started / Skip).
  - `feature/home`: `HomeActivity` (launcher mới) + first-launch route sang Onboarding.
  - Locale: `LocaleResolver` + `LocaleProvider` binding + `LocaleDelegate` (`:core:ui`) + `LocaleAwareComponentActivity`; showcase screens cũng locale-aware.
  - Navigation: `AppTarget`/`AppNavigator`/`AppNavigationModule` (thay `ShowcaseTarget`/`IntentShowcaseNavigator`); không gated ad trước Onboarding.
- **Phase 2 — Paywall** — **XONG** (thực thi qua `docs/superpowers/plans/2026-08-04-phase2-paywall.md`, đã review toàn nhánh):
  - `feature/paywall`: `PaywallActivity` (Compose) + `PaywallViewModel` — hiển thị `EntitlementRepository.state` (Free/Unknown → Subscribe + Restore; Premium → tự đóng), `purchase()`/`restore()`; retry `connect()` khi mở mà state còn `Unknown` (fix purchase silent no-op).
  - Điều hướng: `AppTarget.Paywall` + `AppNavigator` + nút "Unlock premium" ở Home.
- **Phase 3 — Seam mới** — **XONG** (thực thi qua `docs/superpowers/plans/2026-08-04-phase3-seams.md`, đã review toàn nhánh):
  - `:core:remote-config`: `RemoteConfig` + `NoOpRemoteConfig` + `@BindsOptionalOf`; ads kill-switch đã wire vào `WzBaseApplication.loadWhen/showWhen` (`&& remoteConfig.isAdsEnabled()`), `refresh()` lúc start.
  - `:core:analytics`: `AnalyticsTracker` + `NoOpAnalyticsTracker` + `@BindsOptionalOf`.
  - `:core:update`: `UpdateInfo`/`UpdateChecker`/`NoOpUpdateChecker` + `@BindsOptionalOf`; `UpdateDialog` composable trong `:core:designsystem` (param thuần, không phụ thuộc `:core:update`).
  - Settings: "Check for updates" → `UpdateDialog` (mandatory = dưới min version; state giữ ở VM để sống sót qua recreate) hoặc "You're up to date".
- **Phase 4 — Mở rộng**: `:ads-compose`, fix `billing_library` upstream (BillingResult), các Minor còn lại.
- `:core:database` — chưa cấp thiết, ngoài phạm vi base v2.

## Git

- Remote: `origin` = `git@github.com:wzlibs/WzAndroidBase.git`, nhánh `master`.
- Không dùng branch riêng cho main line — các plan lớn chạy trên worktree tạm (`.claude/worktrees/`, gitignored) rồi merge fast-forward vào `master` sau khi review sạch.
- **Mới**: `billing-library/` là 1 **git submodule thật** (`.gitmodules`, trỏ `https://github.com/wzlibs/billing_library.git`) — clone repo này ở máy khác cần `git submodule update --init --recursive`. Cập nhật lib mới: `cd billing-library && git pull origin main && cd .. && git add billing-library && git commit`.
