# WzAndroidBase — Project Status

_Cập nhật lần cuối: 2026-08-05. File này là điểm bắt đầu cho phiên làm việc tiếp theo — đọc file này trước khi làm gì khác._

## Single-module migration hoàn tất — verified (2026-08-05)

Toàn bộ đợt refactor multi-module → single-module đã **hoàn tất và được xác nhận bởi TASK-012**
(kiểm tra toàn diện cuối cùng):

- `./gradlew clean check` PASS — ktlint + detekt + lint + 78 unit test (21 class).
- `./gradlew testDebugUnitTest` / `lintDebug` / `ktlintCheck` / `detekt` / `assembleDebug` PASS.
- `./gradlew bundleRelease` PASS — AAB **9.6 MB** (nhỏ hơn một chút so với ~10.9 MB ghi trước đây,
  do R8/minify hoạt động hiệu quả hơn khi toàn bộ code nằm trong 1 module — không bất thường).
- `applicationId` = `com.wz.base`, `versionCode` = `1`, `versionName` = `1.0` — không đổi.
- `settings.gradle.kts` chỉ còn `include(":app")`; không còn thư mục `core/*`/`feature/*`.
- Smoke test thủ công trên device (luồng splash → ad → language → onboarding → home → settings +
  billing connect, back button không quay lại Splash) cần Planning Agent/người dùng xác nhận cuối
  cùng trên device/emulator trước khi đóng đợt.

## Trạng thái kiến trúc hiện tại: SINGLE-MODULE

**2026-08-05: Đã hoàn tất đợt refactor multi-module → single-module (`app`).** Toàn bộ source của 15
module cũ (`core/*`, `feature/*`) đã được migrate vào `app/src/main/java/com/wz/base/...` theo
ADR-001 (`docs/workflow/DECISIONS.md`). Các module Gradle cũ đã bị xoá khỏi repo và
`settings.gradle.kts` chỉ còn `include(":app")`. Xem chi tiết workflow/backlog ở `docs/workflow/`
(TASK-001 → TASK-011).

Lưu ý khi đọc các mục bên dưới: nội dung mô tả theo module (`:core:common`, `:feature:splash`, ...)
là lịch sử — code thực tế giờ nằm trong `app` theo đúng package name cũ
(`com.wz.base.common`, `com.wz.base.feature.splash`, ...).

## Nguồn chân lý duy nhất

**Spec chính thức: `docs/BASE_PROJECT_SPEC.md`** — spec-driven development, tự chứa 100%, mọi quyết định/version/module/luồng/tiêu chí chấp nhận nằm trong đó. Người/AI nhận task **không phải hỏi lại** — đọc spec là làm được.

Quyết định đã chốt:
- Tên/package: `WzBaseProject` / `com.wz.base`.
- UI: **XML + ViewBinding** (bỏ Compose). Kiến trúc MVVM + Clean, multi-module.
- Code & comment: **Tiếng Anh**.
- SDK: min 24 / target 37 / compile 37, JDK 21, Gradle 9.4.1, AGP 9.2.1, Kotlin 2.3.20.
- Third-party: seam + cài SDK thật (Firebase, Crashlytics, AdMob, FCM, Billing, In-App Review).
- **Ads: dùng lib nội bộ `adflow`** (JitPack, đã public).
- **Billing: dùng lib nội bộ `billing_library`** (JitPack, đã public bản đầu).
- Source cũ: **xoá hết, làm mới hoàn toàn**.

## Thư viện nội bộ (JitPack)

| Lib | Coordinate | Trạng thái |
|---|---|---|
| **adflow** (ads) | `com.github.wzlibs.adflow:core` + `:admob:v1.0.0-alpha05` | ✅ Đã public |
| **billing_library** (billing) | `com.github.wzlibs:billing_library:v1.0.0` | ✅ Đã public (2026-08-04) |

`billing_library` đã public bản đầu: thêm settings.gradle.kts + wrapper + maven-publish + jitpack.yml,
tag `v1.0.0`. RELEASING.md trong repo đó hướng dẫn bump version cho các bản sau.
`billing-library/` submodule cũ trong repo này đã **gỡ khỏi git trong Phase 0** — thay bằng dependency
JitPack `com.github.wzlibs:billing_library:v1.0.0`.

## Trạng thái: ĐANG TRIỂN KHAI — Phase 0–4 XONG

Source cũ (Compose) đã bị xoá hoàn toàn. Repo là skeleton mới theo spec, build xanh từ clean checkout.

### Phase 0 — Scaffolding — ✅ XONG (2026-08-04)
- [x] Xoá source cũ (app/core/build-logic/billing-library/docs-superpowers), init lại `WzBaseProject`/`com.wz.base`.
- [x] `gradle/libs.versions.toml` + `build-logic` convention plugins (`wz.android.library`, `wz.android.application`, `wz.android.hilt`, `wz.android.room`, `wz.kotlin.serialization`).
- [x] Toàn bộ module skeleton tồn tại: `:app`, `:core:common/designsystem/ui/network/datastore/database/ads/billing`, `:feature:splash/onboarding/home/settings`.
- [x] Version catalog pinned, không có "latest".
- [x] `./gradlew clean assembleDebug check` xanh từ clean checkout.
- [x] ktlint + detekt + lint xanh (wired vào `check` cho mọi module Android).
- [x] README.md + AGENTS.md cho clone-and-rename workflow.
- [x] Ads dùng **adflow**, Billing dùng **billing_library** — cả 2 resolve từ JitPack, verify qua dependency report.

Ghi chú AGP 9: `CommonExtension` member bị `@HiddenInDefinition` — convention plugins phải cấu hình qua
`LibraryExtension`/`ApplicationExtension` concrete. Kotlin dùng built-in của AGP 9 (không apply
`org.jetbrains.kotlin.android`).

### Phase 1 — Core + kiến trúc — ✅ XONG (2026-08-04)
- [x] `:core:common`: `ApiResult`, `AppError`, `UiState`/`UiEvent`, `BaseViewModel`, `DispatcherProvider`, `Logger`/`LogcatLogger`, `ConnectivityMonitor`, `@ApplicationScope`, `TokenProvider`/`RefreshAuthenticator` (interfaces dùng chung), Hilt `CommonModule`. Unit test: ApiResult/AppError/BaseViewModel/DispatcherProvider.
- [x] `:core:designsystem`: `colors.xml` + `values-night`, `dimens.xml`, `themes.xml` (Material3, DayNight), layouts `view_loading`/`view_empty`/`view_error`, `strings.xml`.
- [x] `:core:ui`: `BaseActivity`/`BaseFragment` (ViewBinding, one-shot events, back handling), `BaseAdapter` (ListAdapter + DiffUtil), `LoadingDialog`, `SnackbarHelper`, `collectWhenStarted`. Unit test BaseAdapter (Robolectric).
- [x] `:core:network`: `ApiResponse<T>` envelope, `ErrorMapper` (network/timeout/server/auth/business), `SafeApiCaller`, `AuthInterceptor` (Bearer + single-flight refresh, optional bindings), `NetworkConfig`, Hilt `NetworkModule`. Unit test: ErrorMapper, SafeApiCaller.
- [x] `:core:datastore`: `DataStoreConfig`, `PreferencesStore` (IO-tolerant reads), `EncryptedStore` (Security-Crypto 1.1.0), `AuthPreferences` (session + TokenProvider/RefreshAuthenticator impl), Hilt `DataStoreModule`. Unit test PreferencesStore.
- [x] `:core:database`: `AppDatabase` (Room, version 1 + MIGRATIONS), `UserProfileEntity` + `UserProfileDao` mẫu, `CacheRepository`/`DefaultCacheRepository` pattern, Hilt `DatabaseModule`. Unit test CacheRepository.
- [x] Hilt wiring end-to-end trong `:app` (app build xanh, Hilt KSP pass).
- [x] Dependency direction giữ đúng: core chỉ phụ thuộc common + JitPack libs.
- [x] `config/detekt/detekt.yml`: nới lỏng `TooGenericExceptionCaught`/`ReturnCount`/`SpreadOperator`/`InvalidPackageDeclaration` (pattern Android/network chuẩn).

**Ghi chú thiết kế:** `TokenProvider`/`RefreshAuthenticator` đặt ở `:core:common` (lá dùng chung) thay vì
`:core:network` — tránh phụ thuộc chéo datastore→network; network/datastore cùng implement/consume qua common.
`AuthInterceptor` dùng `@BindsOptionalOf` — app không có auth vẫn chạy bình thường.

### Phase 2 — Chức năng phổ biến — ✅ XONG (2026-08-04)
- [x] `feature:splash`: `SplashActivity` (core-splashscreen 1.0.1) + `SplashViewModel`, routing theo §5.1 (onboarding → home). Unit test: SplashRoutingTest.
- [x] `feature:onboarding`: ViewPager2 3 trang + Skip/Get started, persist `onboarding_done`, route sang Home. Unit test: OnboardingViewModelTest (Mockito).
- [x] `feature:home`: `HomeActivity` + Navigation Component (3 tabs placeholder), toolbar menu Settings, `HomeViewModel` (open Settings). Unit test: HomeViewModelTest.
- [x] `feature:settings`: `SettingsActivity`/`SettingsViewModel` — theme (System/Light/Dark) áp ngay + persist, locale (System/en/vi) qua `LocaleDelegate`, version, rate/terms/privacy placeholder. Unit test: SettingsViewModelTest.
- [x] `:core:ui` `LocaleDelegate`: runtime locale switch qua `AppCompatDelegate.setApplicationLocales`.
- [x] `values-vi` strings cho settings (minh hoạ đa ngôn ngữ).
- [x] `:app` wiring: `WzBaseApplication` (@HiltAndroidApp + apply theme lúc start), `AppNavigator` (NavTarget → Activity, clear back stack), `AppModule` (binds Navigator). SplashActivity là launcher.
- [x] `./gradlew clean check assembleDebug` xanh.
- [x] **Không có tài khoản/login**: app chạy thẳng splash → onboarding → home; API public gọi trực tiếp qua `:core:network` (token optional nếu backend cần).

### Phase 3 — Third-party (seams + NoOp defaults) — ✅ XONG (2026-08-04)
- [x] `:core:remote-config`: `RemoteConfig` seam (get/observe/refresh) + `NoOpRemoteConfig`, `@BindsOptionalOf`.
- [x] `:core:analytics`: `AnalyticsTracker` seam (`logEvent`/`setUserId`/`logScreenView`) + `NoOpAnalyticsTracker`, `@BindsOptionalOf`.
- [x] `:core:update`: `UpdateChecker` seam + `UpdateStatus` (Required/Available/UpToDate) + `NoOpUpdateChecker`, `@BindsOptionalOf`.
- [x] `:core:ads`: `AdGateway` seam (interstitial/state) + `AdFlowGateway` trên **adflow** (`AdMobNetwork`, test app ID), gate bởi `PremiumGate` (optional) + Remote Config `ads_enabled` kill-switch. Test: shouldServe logic.
- [x] `:core:billing`: `EntitlementRepository` seam + `EntitlementRepositoryImpl` trên **billing_library** (connect/query/purchase/restore), `PremiumGate` impl (premium = product thuộc `premiumProductIds`), `BillingProductConfig`, Hilt `BillingModule`. Test: FakeBillingLibrary + 7 cases.
- [x] `PremiumGate`: optional ở ads (`@BindsOptionalOf`, fallback AllowAll) để tránh xung đột khi billing bind.
- [x] `:app` wiring: `WzBaseApplication` khởi tạo AdFlow + refresh Remote Config + connect billing + recordLaunch.
- [x] Settings "Check for updates" → dialog force/optional theo `UpdateStatus`.
- [x] Settings "Rate this app" → throttled theo launch count (5 lần, hiện 1 lần duy nhất).
- [x] `google-services.json.example` + README hướng dẫn Firebase (Analytics/Crashlytics/FCM/Remote Config thật) — **chưa gắn SDK Firebase vì cần key thật** (secrets policy §7.5); app mới thêm key là bật được.

## Kế hoạch triển khai (theo spec §9)

| Phase | Nội dung | Trạng thái |
|---|---|---|
| P0 | Scaffolding: xoá source cũ, dựng Gradle/`build-logic`/`libs.versions.toml`, skeleton build xanh | ✅ **XONG** |
| P1 | Core + kiến trúc: `core:common`, `core:designsystem`, `core:ui`, `core:network`, `core:datastore`, `core:database` | ✅ **XONG** |
| P2 | Chức năng phổ biến: splash, onboarding, home, settings, theme/locale, error UX (không có tài khoản) | ✅ **XONG** |
| P3 | Third-party: seams (remote-config, analytics, update) + ads (adflow) + billing (billing_library) + kill-switch + rate/update UI | ✅ **XONG** |
| P4 | Quality & Release: R8, signing, resConfigs, AAB | ✅ **XONG** |

### Phase 4 — Quality & Release — ✅ XONG (2026-08-04)
- [x] Signing qua `keystore.properties` (git-ignored) + `keystore.properties.example`; release dùng signingConfig nếu file tồn tại.
- [x] R8 rules (`app/proguard-rules.pro`): kotlinx-serialization, Retrofit, OkHttp, Hilt, adflow/AdMob/billing (consumer rules).
- [x] `resConfigs("en", "vi")` — chỉ giữ 2 locale.
- [x] `bundleRelease` xanh (10.9 MB AAB, minify + shrink).
- [x] `./gradlew clean check` xanh toàn bộ.
- [x] README: clone → rename → configure → release; README có hướng dẫn Firebase.

**Backlog (chưa làm, ngoài phạm vi base v1):** instrumented tests trên device (chưa có device local), upload mapping.txt lên Crashlytics khi có key thật, FCM/Crashlytics SDK thật (cần google-services.json). **Không hỗ trợ CI/CD** — build/release chạy thủ công local.

**Next task:** (trống — hết backlog base v1; các mục backlog ở trên là tuỳ chọn khi có key/device).

**Đã làm thêm (2026-08-04):** Splash + interstitial ads theo spec §5.5 — `AdPlacements` (core:ads), khai 5 placement + test ID trong `WzBaseApplication.initializeAdFlow()`, `SplashViewModel` (load + chờ tối thiểu 5s, show trong 5–8s, navigate lúc 8s nếu không có ad, đợi đóng ad rồi navigate), `SplashActivity` show qua `AdGateway`, `AdFlowGateway.showInterstitial` gọi `onClose` khi không ready (tránh kẹt). Unit test: SplashViewModelTest (7 cases, FakeAdGateway).

## Git

- Remote: `origin` = `git@github.com:wzlibs/WzAndroidBase.git`, nhánh `master`.
- Submodule `billing-library/` đã gỡ khỏi git (thay bằng dependency JitPack).

## Thay đổi sau base v1

### Luồng startup bổ sung màn chọn ngôn ngữ (2026-08-05)
- Luồng mới: `Splash → (chưa onboard) → LanguageSelection → Onboarding → Home`; đã onboard → `Splash → Home`.
- `NavTarget.LanguageSelection` (core:common) + mapping trong `AppNavigator`.
- Màn `LanguageSelectionActivity`/`LanguageSelectionViewModel` đặt trong `:app` (`com.wz.base.language`), theo định hướng gom dần code về `:app`.
- **Data-driven**: màn chọn ngôn ngữ render từ `LanguageCatalog.languages` (`Language(code, label)`). Người kế thừa base chỉ cần sửa list này là chạy được, không viết lại UI. UI: header title + nút Next, RecyclerView item có nhãn, chọn 1 → Next → persist `locale_tag` + navigate Onboarding.
- Lựa chọn mặc định: item đầu list (System); áp qua `LocaleDelegate.apply` + `SettingsRepository`.
- Routing dùng `onboarding_done` làm cổng (không thêm cờ riêng) — user cũ đã onboard không bị hỏi lại.
- `:app` gom luôn các fragment placeholder của Home thành 1 màn đơn (không tab/BottomNav): `HomeActivity` chỉ còn toolbar + Settings.
