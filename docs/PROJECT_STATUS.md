# WzAndroidBase — Project Status

_Cập nhật lần cuối: 2026-08-04. File này là điểm bắt đầu cho phiên làm việc tiếp theo — đọc file này trước khi làm gì khác._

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

## Trạng thái: ĐANG TRIỂN KHAI — Phase 0 XONG

Source cũ (Compose) đã bị xoá hoàn toàn. Repo là skeleton mới theo spec, build xanh từ clean checkout.

### Phase 0 — Scaffolding — ✅ XONG (2026-08-04)
- [x] Xoá source cũ (app/core/build-logic/billing-library/docs-superpowers), init lại `WzBaseProject`/`com.wz.base`.
- [x] `gradle/libs.versions.toml` + `build-logic` convention plugins (`wz.android.library`, `wz.android.application`, `wz.android.hilt`, `wz.android.room`, `wz.kotlin.serialization`).
- [x] Toàn bộ module skeleton tồn tại: `:app`, `:core:common/designsystem/ui/network/datastore/database/ads/billing`, `:feature:splash/onboarding/auth/home/settings`.
- [x] Version catalog pinned, không có "latest".
- [x] `./gradlew clean assembleDebug check` xanh từ clean checkout.
- [x] ktlint + detekt + lint xanh (wired vào `check` cho mọi module Android).
- [x] README.md + AGENTS.md cho clone-and-rename workflow.
- [x] Ads dùng **adflow**, Billing dùng **billing_library** — cả 2 resolve từ JitPack, verify qua dependency report.

Ghi chú AGP 9: `CommonExtension` member bị `@HiddenInDefinition` — convention plugins phải cấu hình qua
`LibraryExtension`/`ApplicationExtension` concrete. Kotlin dùng built-in của AGP 9 (không apply
`org.jetbrains.kotlin.android`).

## Kế hoạch triển khai (theo spec §9)

| Phase | Nội dung | Trạng thái |
|---|---|---|
| P0 | Scaffolding: xoá source cũ, dựng Gradle/`build-logic`/`libs.versions.toml`, skeleton build xanh | ✅ **XONG** |
| P1 | Core + kiến trúc: `core:common`, `core:designsystem`, `core:ui`, `core:network`, `core:datastore`, `core:database` | Chưa bắt đầu |
| P2 | Chức năng phổ biến: splash, onboarding, auth, home, settings, theme/locale, error UX | Chưa bắt đầu |
| P3 | Third-party: analytics, crash, remote-config + kill-switch, update, rate, billing, ads, FCM | Chưa bắt đầu |
| P4 | Quality & Release: test đầy đủ, CI, R8, signing, AAB | Chưa bắt đầu |

## Git

- Remote: `origin` = `git@github.com:wzlibs/WzAndroidBase.git`, nhánh `master`.
- Submodule `billing-library/` đã gỡ khỏi git (thay bằng dependency JitPack).
