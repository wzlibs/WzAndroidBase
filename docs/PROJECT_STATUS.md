# WzAndroidBase — Project Status

_Cập nhật lần cuối: 2026-08-03. File này là điểm bắt đầu cho phiên làm việc tiếp theo — đọc file này trước khi làm gì khác._

## Mục tiêu dự án

Xây dựng một **Android Native Base Architecture template** để tái sử dụng cho mọi dự án Android tương lai (không phải một app hoàn chỉnh). Tham khảo chính từ project `m69-iptv` nhưng thiết kế lại sạch hơn. Tích hợp sẵn 2 thư viện nội bộ: **adflow** (quảng cáo) và **billing_library** (mua trong ứng dụng).

Tài liệu gốc:
- Spec kiến trúc đầy đủ: `docs/superpowers/specs/2026-08-03-android-base-architecture-design.md`
- Quy trình làm việc: viết spec → viết implementation plan (`docs/superpowers/plans/`) → thực thi qua `subagent-driven-development` (worktree cô lập, TDD từng task, review từng task, review toàn nhánh, merge).

## Đã hoàn thành (trên `master`, đã push lên `origin`)

### Module đã có
| Module | Trạng thái |
|---|---|
| `:core:common` | Xong, đã review kỹ. `UiState`, `AppError`, `UiEvent`, `BaseViewModel`, `DispatcherProvider`, `Logger`/`LogcatLogger`, `Navigator`/`NavTarget`, `ConnectivityMonitor`, `LocaleProvider` (mồ côi), `AdServingPolicy` (mới chuyển từ `:core:ads` sang). |
| `:core:testing` | Xong phần cơ bản. `FakeNavigator`, `MainDispatcherRule`. Còn thiếu `FakeAdGateway`, Hilt test-runner base (xem backlog). |
| `:core:network` | Xong, đã review + fix. Retrofit/OkHttp/kotlinx.serialization, `safeApiCall`, `TokenProvider`/`AuthInterceptor`, `NetworkFactory`, `NetworkMonitor`/`NetworkAvailabilityTracker`, Hilt `NetworkModule`. |
| `:core:datastore` | Xong, đã review + fix (xử lý `IOException`). `DataStoreConfig`, `PreferencesStore`, Hilt `DataStoreModule`. |
| `:core:ui` | Xong phần chính, đã review + fix (inset padding, `implementation`→`api`). `BaseActivity`/`BaseFragment`, `ConnectivityDelegate`, `PermissionDelegate`, `BindingListAdapter`. **Chưa có `LocaleDelegate`. Chưa có test nào.** |
| `:core:designsystem` | Xong phần chính, đã review + fix (`EventEffect` lifecycle bug, `implementation`→`api`). `AppTheme`, `ScreenScaffold`, `collectAsUiState()`, `EventEffect()`, `Feedback.kt`. **Chưa có test nào.** |
| `:core:ads` | Có, đã review + fix (Hilt module riêng, `AdServingPolicy` optional binding). `AdGatedNavigator`, gọi `AdFlow.initialize{}` trong `WzBaseApplication`. **Chưa có `AdGateway` seam thật, chỉ hỗ trợ interstitial, chưa có `:ads-compose`.** |
| `:app` | Showcase hybrid View+Compose (`ViewShowcaseActivity`, `ComposeShowcaseActivity`). **`ViewShowcaseActivity` chưa dùng Hilt DI nhất quán với bản Compose (xem backlog).** |
| `:billing` | **CHƯA CÓ** — đây là việc tiếp theo cần làm (xem bên dưới). |
| `:core:database` | Chưa có (chưa cấp thiết). |

### Đã review chất lượng + fix (rất quan trọng — đọc kỹ)

Có 1 tình huống bất thường: trong lúc phiên này đang thực thi plan `:core:network` trên 1 worktree riêng, **một phiên/agent khác đã làm việc song song trực tiếp trên `master`** và tự triển khai phần lớn spec (network/datastore/ui/designsystem/ads/Hilt/showcase) — không qua quy trình TDD+review nghiêm ngặt. Khi phát hiện, đã:
1. Bỏ worktree cũ của phiên này (đã lệch nhánh, bản trên master đầy đủ hơn).
2. Chạy review chất lượng đầy đủ (`superpowers:requesting-code-review`, model mạnh nhất) trên toàn bộ 13 commit đó.
3. Fix 2 vòng: 4 Critical + 5 Important "rẻ" (vòng 1), rồi 2 Important + 2 Minor phát sinh từ chính fix vòng 1 (vòng 2, phát hiện qua re-review).
4. Merge vào `master`, push lên `origin`.

**Chi tiết đầy đủ những gì đã sửa và những gì cố tình để lại**: `docs/superpowers/plans/2026-08-03-master-quality-review-backlog.md` — **đọc file này trước khi động vào `:core:ui`, `:core:designsystem`, `:core:ads`, hoặc `:app`'s showcase**, vì nó liệt kê rõ các vấn đề đã biết chưa sửa (ví dụ: `AdGatedNavigator` có thể crash nếu gọi placement chưa đăng ký — sẽ phải xử lý cùng lúc làm `:billing`).

### ⚠️ Lưu ý về file plan cũ không còn khớp thực tế

`docs/superpowers/plans/2026-08-04-core-network.md` mô tả kế hoạch `:core:network` viết cho **worktree đã bị bỏ** của phiên này (5 commit, đã `discard_changes` khi dọn worktree). Bản `:core:network` **thực tế trên `master` là một implementation độc lập khác** (do phiên song song viết), có thêm Hilt wiring mà bản trong plan đó cố tình chưa làm. File plan này **không mô tả đúng code hiện tại** — cân nhắc xoá hoặc đánh dấu "superseded" nếu gây nhầm lẫn, nhưng chưa xử lý gì với nó ở phiên này.

## Việc tiếp theo: `:billing`

Theo plan đã thống nhất với user, bước kế tiếp là xây `:billing` module:
- Tích hợp `billing_library` (`github.com/wzlibs/billing_library`, không có local clone — cần fetch source qua GitHub API như đã làm khi viết spec, lấy interface `BillingLibrary`/`GooglePlayBillingLibrary`, `AdjustIapTracker`).
- `EntitlementRepository`/`EntitlementState` (`StateFlow` làm nguồn sự thật duy nhất) theo spec §13.
- Nối `AdServingPolicy` (đã ở `:core:common`, đã là optional binding qua `@BindsOptionalOf`) với entitlement thật — hiện `WzBaseApplication` đang dùng `AllowAllAdServingPolicy` làm fallback mặc định, `:billing` sẽ cung cấp binding thật thay thế.
- Product ID cấu hình per-app, giống cách `NetworkConfig`/`DataStoreConfig` đã làm.
- **Chưa bắt đầu viết plan/code cho phần này** — cần quay lại quy trình `writing-plans` → `subagent-driven-development` (worktree riêng) như các module trước.

Sau `:billing`, thứ tự backlog gợi ý (xem chi tiết trong file backlog): hoàn thiện `AdGateway` seam (I4), đồng bộ hoá 2 showcase Activity (I3), backfill test cho `:core:ui`/`:core:designsystem` (I6/I8), convention plugin Hilt/Compose (I11).

## Git

- Remote: `origin` = `git@github.com:wzlibs/WzAndroidBase.git`, nhánh `master`, đã đồng bộ (không có commit nào trên local chưa push).
- Không dùng branch riêng cho main line — các plan lớn chạy trên worktree tạm (`.claude/worktrees/`, gitignored) rồi merge fast-forward vào `master` sau khi review sạch.
