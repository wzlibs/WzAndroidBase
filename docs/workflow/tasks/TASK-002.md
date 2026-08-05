# Task

## Basic Information

### Task ID

TASK-002

### Title

Migrate core infra độc lập: `core:network`, `core:database`, `core:analytics`, `core:billing`

### Type

refactor

### Priority

P1

### Sprint

SPRINT-002

### Status

DONE

### Assignee

Implementation Agent

---

# Objective

Di chuyển toàn bộ source, resource và cấu hình của 4 module `core:network`, `core:database`,
`core:analytics`, `core:billing` vào `app`, giữ nguyên hành vi và package name. 4 module này được
gộp chung một Task vì đều thuộc Wave 1 (chỉ `app` phụ thuộc, không phụ thuộc lẫn nhau), cùng dạng
"infra seam" ít rủi ro (không có UI, hiện chưa được feature nào import trực tiếp ngoài qua Hilt
optional binding).

---

# Background

Theo wave-plan ở TASK-001: `core:network`, `core:database`, `core:analytics`, `core:billing`
hiện chỉ có `app` khai `project(":...")` tới chúng → an toàn migrate ngay sau khi `app` đã được
chuẩn bị (TASK-001). Ghi chú riêng: `core:database`, `core:analytics` hiện không được import trực
tiếp ở bất kỳ Activity/ViewModel nào (chỉ tồn tại như hạ tầng đã scaffold theo spec Phase 1/3,
wiring qua Hilt) — không có nghĩa là dead code, phải giữ nguyên các binding.

---

# Scope

- Di chuyển source:
  - `core/network/src/main/java/com/wz/base/network/**` → `app/src/main/java/com/wz/base/network/**`
  - `core/database/src/main/java/com/wz/base/database/**` → `app/src/main/java/com/wz/base/database/**`
  - `core/analytics/src/main/java/com/wz/base/analytics/**` → `app/src/main/java/com/wz/base/analytics/**`
  - `core/billing/src/main/java/com/wz/base/billing/**` → `app/src/main/java/com/wz/base/billing/**`
  - Toàn bộ test tương ứng trong `src/test/java/...` của 4 module trên → `app/src/test/java/...`
- Merge `AndroidManifest.xml`: `core/database`, `core/analytics`, `core/billing` không có nội
  dung đặc biệt (manifest rỗng) — không cần merge gì. `core:network` cũng manifest rỗng.
- `app/build.gradle.kts`: xoá 4 dòng `implementation(project(":core:network"))`,
  `implementation(project(":core:database"))`, `implementation(project(":core:analytics"))`,
  `implementation(project(":core:billing"))`; thêm trực tiếp các dependency mà 4 module này từng
  khai (`retrofit-core`, `retrofit-converter-kotlinx-serialization`, `okhttp-core`,
  `okhttp-logging-interceptor`, `androidx-room-runtime`, `androidx-room-ktx`,
  `androidx-room-compiler` (ksp), `billing-library`) — kiểm tra kỹ trùng lặp với dependency `app`
  đã có sẵn trước khi thêm.
- Test dependency tương ứng (`okhttp-mockwebserver`, `androidx-room-testing`) thêm vào
  `testImplementation` của `app`.

---

# Out of Scope

- Không đụng tới `core:common`, `core:datastore`, `core:remote-config`, `core:ui`,
  `core:designsystem`, `core:update`, `core:ads`, bất kỳ `feature/*` nào.
- Không xoá module `core/network`, `core/database`, `core/analytics`, `core/billing` khỏi
  `settings.gradle.kts` — giữ nguyên để đối chiếu (chỉ không còn được `app` phụ thuộc).
- Không đổi API contract, database schema (Room `version = 1`, entity `UserProfileEntity`), event
  billing, business logic.
- Không refactor code, không đổi tên biến/hàm ngoài phạm vi bắt buộc để compile (xem mục 4 của
  TASK-001 — import `R`/`databinding` nếu áp dụng; 4 module này hiện không có resource XML nên
  rủi ro này không áp dụng cho Task này).

---

# Dependencies

- TASK-001 (phải DONE trước khi Task này chuyển READY).

---

# Acceptance Criteria

- Toàn bộ file `.kt` của 4 module đã có mặt (nguyên vẹn nội dung, chỉ đổi vị trí) trong
  `app/src/main/java/...` và `app/src/test/java/...`, package declaration giữ nguyên.
- `core/network`, `core/database`, `core/analytics`, `core/billing` không còn xuất hiện trong
  `app/build.gradle.kts` dưới dạng `project(...)`.
- `./gradlew clean assembleDebug` và `./gradlew check` PASS — không có lỗi duplicate class,
  không có lỗi unresolved reference.
- `./gradlew :app:testDebugUnitTest` chạy lại toàn bộ test cũ của 4 module (đã chuyển sang `app`)
  và PASS, số lượng test không giảm so với trước khi migrate.
- Hilt: `WzBaseApplication` vẫn compile và chạy được (dùng `EntitlementRepository` từ
  `core:billing` cũ) — kiểm tra bằng build + smoke test thủ công (cài app, mở app, không crash).
- Module `core/network`, `core/database`, `core/analytics`, `core/billing` **vẫn còn tồn tại
  trên đĩa** (không xoá thư mục), dù không còn được build cùng `app`.

---

# Implementation Notes

- Đây là 4 module không có resource XML và không có `AndroidManifest.xml` nội dung đặc biệt →
  rủi ro R-class/ViewBinding mô tả ở TASK-001 mục 4 KHÔNG áp dụng cho Task này.
- `core:database` dùng KSP (Room). Đảm bảo `app` đã có `id("wz.android.room")` từ TASK-001 trước
  khi thêm entity/dao vào `app` — nếu chưa, dừng lại, đó là dấu hiệu TASK-001 chưa DONE đúng.
- `core:network` dùng `wz.kotlin.serialization` — tương tự, đã chuẩn bị ở TASK-001.
- Khi gộp `com.wz.base.billing.EntitlementRepositoryImpl` (dùng `billing_library`) vào `app`,
  giữ nguyên `BillingProductConfig`/product ID — không đổi.
- Sau khi gộp, `app`'s Hilt component sẽ có thêm các `@Module` (`NetworkModule`, `DatabaseModule`,
  `BillingModule`) nằm cùng module Gradle với `AppModule` hiện có — không có xung đột vì tên class
  khác nhau và package khác nhau (`com.wz.base.network.di`, `com.wz.base.database.di`,
  `com.wz.base.billing.di` so với `com.wz.base.di`).

---

# Checklist

- [ ] Đọc toàn bộ Task.
- [ ] Tạo branch.
- [ ] Di chuyển source 4 module.
- [ ] Cập nhật `app/build.gradle.kts`.
- [ ] Build thành công.
- [ ] Test thành công.
- [ ] Commit code.
- [ ] Tạo Pull Request.

---

# Branch

refactor/task-002-migrate-core-infra

---

# Pull Request

pull-requests/PR-002/

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew check
```

---

# Deliverables

- Source code 4 module trong `app`.
- Test tương ứng trong `app/src/test`.
- `app/build.gradle.kts` cập nhật dependency trực tiếp.
- Implementation Report liệt kê danh sách file đã di chuyển.

---

# Risks

- Trùng dependency version giữa những gì `app` đã khai và những gì được thêm từ 4 module (vd. nếu
  `app` vô tình khai lại `okhttp-core` khác alias) — kiểm tra kỹ version catalog, chỉ dùng alias
  có sẵn trong `libs.versions.toml`.
- Room schema export (`exportSchema = true`) hiện chưa cấu hình `schemaDirectory` — giữ nguyên
  hành vi hiện tại (không thêm cấu hình mới), tránh vô tình "sửa luôn" ngoài phạm vi.
- Nếu quên xoá `implementation(project(":core:billing"))` (hoặc tương tự) trong khi source đã có
  cả 2 nơi → duplicate class. Phải xoá đồng thời với việc thêm source, không tách 2 bước.

---

# Rollback consideration

Revert PR-002: source 4 module cũ vẫn nguyên vẹn trên đĩa (module Gradle chưa xoá), chỉ cần revert
commit đổi `app/build.gradle.kts` + xoá source đã copy trong `app` để quay lại trạng thái multi-
module hoạt động bình thường.

---

# Implementation Report

Chỉ được cập nhật bởi Implementation Agent.

## Start Time

2026-08-05 11:20:00 (UTC+7)

## Completion Time

2026-08-05 11:50:00 (UTC+7)

## Branch

refactor/task-002-migrate-core-infra

## Commit

7245078 — refactor: migrate core network/database/analytics/billing into app (TASK-002)

## Build Result

PASS — `./gradlew clean assembleDebug` (BUILD SUCCESSFUL, 22s)

## Test Result

PASS — `./gradlew :app:testDebugUnitTest` (26 tests: 8 network ErrorMapper + 3 SafeApiCaller, 4 database, 1 analytics, 8 billing, 2 app LanguageSelection); `./gradlew check` PASS; `./gradlew testDebugUnitTest ktlintCheck detekt` PASS.

## Files Changed

Main source (12 file, `git mv` từ module cũ sang `app`):

- `app/src/main/java/com/wz/base/network/{ApiResponse,AuthInterceptor,ErrorMapper,NetworkConfig,SafeApiCaller}.kt`
- `app/src/main/java/com/wz/base/network/di/NetworkModule.kt`
- `app/src/main/java/com/wz/base/database/{AppDatabase,CacheRepository,UserProfile}.kt`
- `app/src/main/java/com/wz/base/database/di/DatabaseModule.kt`
- `app/src/main/java/com/wz/base/analytics/{AnalyticsTracker}.kt` + `di/AnalyticsOptionalModule.kt`
- `app/src/main/java/com/wz/base/billing/{BillingProductConfig,EntitlementRepository,EntitlementRepositoryImpl,EntitlementState}.kt`
- `app/src/main/java/com/wz/base/billing/di/BillingModule.kt`

Test source (7 file):

- `app/src/test/java/com/wz/base/network/{ErrorMapperTest,SafeApiCallerTest}.kt`
- `app/src/test/java/com/wz/base/database/DefaultCacheRepositoryTest.kt`
- `app/src/test/java/com/wz/base/analytics/NoOpAnalyticsTrackerTest.kt`
- `app/src/test/java/com/wz/base/billing/{EntitlementRepositoryImplTest,FakeBillingLibrary}.kt`

Gradle + docs:

- `app/build.gradle.kts` — xoá 4 dòng `implementation(project(":core:{network,database,analytics,billing}"))`; thêm `retrofit-core`, `retrofit-converter-kotlinx-serialization`, `okhttp-core`, `okhttp-logging-interceptor`, `kotlinx-coroutines-android`, `billing-library` (implementation); `okhttp-mockwebserver`, `androidx-room-testing` (testImplementation).
- `docs/workflow/tasks/TASK-002.md` — Status → IN_REVIEW, Implementation Report, History.
- `docs/workflow/pull-requests/PR-002/PR-002.md` — tạo mới.

## Implementation Notes

- Toàn bộ file di chuyển bằng `git mv` → nội dung nguyên vẹn, package declaration giữ nguyên, git
  nhận diện rename (R status). Không sửa bất kỳ dòng source nào.
- Room dependency (`room-runtime`, `room-ktx`, `room-compiler`/ksp) KHÔNG thêm trực tiếp vì đã được
  cung cấp bởi convention plugin `wz.android.room` (TASK-001 đã apply vào `app`). Xác minh:
  `WzAndroidRoomConventionPlugin` thêm đúng 3 dependency này. Tránh duplicate version.
- Hilt: `WzBaseApplication` import `com.wz.base.billing.EntitlementRepository` — sau migrate class
  nằm trong `app` package tương tự, compile + hiltJavaCompileDebug PASS (xác nhận DI graph hợp lệ).
- 4 module vẫn tồn tại trên đĩa (`build.gradle.kts` giữ nguyên, thư mục `src/` chỉ còn rỗng),
  `settings.gradle.kts` không đổi — đúng theo Out of Scope. `app` không còn khai `project(...)`
  tới 4 module này.
- 4 module không có `AndroidManifest.xml`/resource → không cần merge manifest, rủi ro R-class/
  ViewBinding (TASK-001 mục 4) không áp dụng.
- Smoke test thủ công (cài/mở app) không thể chạy trong môi trường CLI — đề nghị Planning Agent/
  người dùng xác nhận trên device; bằng chứng gián tiếp: build xanh + Hilt graph compile ok +
  unit test billing PASS.

## Discrepancy / Lưu ý cho Planning Agent

- Task doc (mục Implementation Notes) mô tả `DatabaseModule` ở package `com.wz.base.database.di`
  nhưng file thực tế khai `package com.wz.base.database` (đặt trong thư mục `di/`). Đây là trạng
  thái có sẵn từ trước migrate, không phải lỗi Task này tạo ra; giữ nguyên (không đổi package) vì
  nằm ngoài phạm vi. Không ảnh hưởng build (class `DatabaseModule` trong `com.wz.base.database`
  không xung đột `AppModule` trong `com.wz.base.di`).

---

# Review Result

APPROVED — xem `docs/workflow/pull-requests/PR-002/review-001.md` (Review #1, 2026-08-05 12:05).
Build/`check`/`:app:testDebugUnitTest` verify độc lập bởi Planning Agent: PASS (26 test, đếm lại
khớp báo cáo). RI-1 (Suggestion, mismatch package/thư mục `DatabaseModule` — pre-existing, ngoài
phạm vi Task) Accepted. RI-2 (Minor, History thiếu bước chuyển trạng thái) Fixed ngay dưới đây.

---

# Merge Result

MERGED — merge commit `cf1f423` vào `master`, 2026-08-05 12:10 (UTC+7). Chi tiết:
`docs/workflow/pull-requests/PR-002/merge-report.md`.

---

# History

TODO (2026-08-05, Planning Agent)

TODO → READY (2026-08-05, Planning Agent — TASK-001 MERGED/DONE)

READY → IN_PROGRESS (2026-08-05, Implementation Agent)

IN_PROGRESS → IN_REVIEW (2026-08-05, Implementation Agent)

IN_REVIEW → APPROVED (2026-08-05, Planning Agent — Review #1 APPROVED)

APPROVED → MERGED → DONE (2026-08-05, Planning Agent — merge commit `cf1f423`)

READY → IN_PROGRESS (2026-08-05, Implementation Agent)

IN_PROGRESS → IN_REVIEW (2026-08-05, Implementation Agent)
