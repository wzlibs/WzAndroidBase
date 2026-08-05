# TASK-009: Migrate `core:remote-config` + `core:designsystem`

Priority: P1 · Depends on: TASK-006, TASK-008

---

# Objective

Di chuyển toàn bộ source/test của `core:remote-config` và toàn bộ resource của
`core:designsystem` vào `app`, giữ nguyên hành vi `RemoteConfig` seam và toàn bộ theme/màu/kích
thước dùng chung. Mở đầu Wave 3 (2 module chỉ còn `app` phụ thuộc sau khi `core:ads`/`core:ui`
migrate ở TASK-008/006 — xem wave-plan TASK-001 mục 1).

---

# Scope

- Di chuyển source + test `core:remote-config` vào `app`.
- Di chuyển resource `core:designsystem` (không có code Kotlin) thẳng vào `app/src/main/res/`:
  `colors.xml`, `values-night/colors.xml`, `dimens.xml`, `themes.xml` (định nghĩa `Theme.WzBase`
  — lần đầu `app` có các file này riêng, xác nhận không trùng tên với resource đã có), 4 string
  `wz_loading`/`wz_empty`/`wz_error`/`wz_retry`, 3 layout `view_loading`/`view_empty`/`view_error`.
  Không tạo package `designsystem/` trong `app/src/main/java/` (module resource-only).
- `app/build.gradle.kts`: xoá 2 dòng `project(...)`.

---

# Out of Scope

- Không migrate `core:common` (TASK-010).
- Không đổi màu sắc, dimens, theme attribute nào.
- Không xoá module cũ khỏi `settings.gradle.kts`.

---

# Acceptance Criteria

- Build/test PASS.
- Toàn bộ UI (theme sáng/tối, màu Material3) hiển thị y hệt trước khi migrate.
- `RemoteConfig.refresh()` vẫn được gọi đúng lúc trong `WzBaseApplication.onCreate()`.
- Không còn `project(":core:remote-config")`/`project(":core:designsystem")` trong
  `app/build.gradle.kts`. Module cũ vẫn còn trên đĩa.

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew check
```

Thủ công: kiểm tra theme sáng/tối trên toàn bộ màn hình, xác nhận không có màu/kích thước lệch.

---

# Risks

Lần đầu `app` sở hữu `themes.xml` riêng — rủi ro theme không áp dụng đúng do merge sai `parent`
style hoặc thiếu attribute; so sánh side-by-side với bản trước migrate.

---

# Log

### 2026-08-05 — Implementation Agent — Implemented
- Commit: 8533b48 (branch `refactor/task-009-migrate-remote-config-designsystem`)
- Build: PASS (`./gradlew clean assembleDebug`)
- Test: PASS (62 tests — 5 NoOpRemoteConfig mới, cộng 57 trước đó; `./gradlew check`, ktlint,
  detekt đều PASS)
- Notes:
  - Di chuyển `core:remote-config` (2 main + 1 test) và toàn bộ resource `core:designsystem`
    (7 file: colors/dimens/themes/values-night + 3 layout view_*) bằng `git mv`, giữ nguyên nội
    dung.
  - 4 string designsystem (`wz_loading`/`wz_empty`/`wz_error`/`wz_retry`) merge vào app
    `values/strings.xml` với `translatable="false"` (module không có `values-vi`, tránh lint
    `MissingTranslation` — pattern TASK-003/005).
  - **Sửa import bắt buộc:** `LoadingDialog.kt` (đã ở app từ TASK-006) import
    `com.wz.base.designsystem.R` → đổi thành `com.wz.base.R` vì R-class của designsystem không còn
    tồn tại sau khi resource merge vào app (rủi ro R-class, TASK-001 §4).
  - `app/build.gradle.kts`: xoá `project(":core:designsystem")`, `project(":core:remote-config")`.
    `material`/`appcompat` đã có sẵn ở app; coroutines-core qua `kotlinx-coroutines-android`.
  - Không có resource nào trùng tên với app hiện có (đã so sánh colors/dimens/strings/layout).
  - Không còn module/core nào khác reference `com.wz.base.designsystem.R` hoặc
    `com.wz.base.remoteconfig` (đã grep).
  - 2 module cũ còn trên đĩa (chỉ còn `build.gradle.kts`), `settings.gradle.kts` không đổi.
  - Smoke test thủ công (theme sáng/tối toàn app) không chạy được trong CLI — cần xác nhận trên
    device/emulator.

### 2026-08-05 — Planning Agent — Reviewed
- Verify độc lập: build PASS (`clean assembleDebug`, 14s), `check` PASS (37s), unit test PASS
  (62 test, đếm lại khớp báo cáo).
- Diff đối chiếu với branch: đúng 16 file (2 main + 1 test `core:remote-config` rename thuần; 7
  resource `core:designsystem` rename thuần; `app/build.gradle.kts` -2 dòng; `values/strings.xml`
  +4 dòng `translatable="false"`; `LoadingDialog.kt` sửa đúng 1 import
  `com.wz.base.designsystem.R` → `com.wz.base.R`) — khớp 100% báo cáo.
- Lint: xác nhận riêng không còn `MissingTranslation` trong report. `android:theme="@style/Theme.WzBase"`
  trong manifest vẫn resolve đúng. Grep xác nhận không còn reference `com.wz.base.designsystem`/
  `com.wz.base.remoteconfig` nào trong `core/*` còn lại. `settings.gradle.kts` không đổi.
- `RemoteConfig.refresh()` vẫn được gọi đúng trong `WzBaseApplication.onCreate()` (package không
  đổi, chỉ vị trí vật lý).
- Smoke test thủ công trên device thật (`7DXK6H95X85PJ7FM`): `pm clear` + mở từ launcher, chờ qua
  splash → LanguageSelection, theme dark mode render đúng (nền `wz_background`, accent tím
  `wz_primary_container` khớp `values-night/colors.xml` vừa migrate), không crash, UI không lệch
  màu/kích thước so với trước migrate (xác nhận qua screenshot).
- Findings: không có.
- Verdict: APPROVED.

### 2026-08-05 — Planning Agent — Merged
- Merge commit: `git merge --no-ff` (branch tạo sau đợt tái cấu trúc workflow nên không có rủi ro
  hồi sinh tài liệu cũ như TASK-008 — merge trực tiếp bình thường).
- Notes: Wave 3 hoàn tất (TASK-009 là task cuối). TASK-010 (`core:common`, module cuối cùng của
  toàn bộ đợt migrate) nay đủ điều kiện.
