# Task

## Basic Information

### Task ID

TASK-004

### Title

Migrate `feature:settings`

### Type

refactor

### Priority

P1

### Sprint

SPRINT-004

### Status

DONE

### Assignee

Implementation Agent

---

# Objective

Di chuyển toàn bộ source, resource, manifest của `feature:settings` vào `app`, giữ nguyên hành vi
(theme switch, locale switch, rate app, check update, version display).

---

# Background

`feature:settings` thuộc Wave 1 (chỉ `app` phụ thuộc). Tách riêng khỏi TASK-003 vì
`feature:settings` còn phụ thuộc `core:update` (chưa migrate, vẫn giữ nguyên là module riêng ở
Task này — không sao) và có nhiều resource hơn (2 locale, adapter riêng) — tách để review gọn hơn.

---

# Scope

- Di chuyển source: `feature/settings/src/main/java/com/wz/base/feature/settings/**` →
  `app/src/main/java/com/wz/base/feature/settings/**`; test tương ứng → `app/src/test/java/...`.
- Di chuyển resource: `activity_settings.xml`, `item_settings_row.xml`,
  `values/strings.xml` (merge string, không trùng theo rà soát TASK-001),
  `values-vi/strings.xml` (merge vào `app/src/main/res/values-vi/strings.xml` — file này đã tồn
  tại ở `app` với 3 key `app_name`/`language_title`/`language_next`, merge thêm 19 key của
  settings, không trùng).
- Merge `AndroidManifest.xml`: thêm `<activity android:name=".feature.settings.SettingsActivity" android:exported="false" />`.
- Sửa import R/ViewBinding theo pattern ở TASK-001 mục 4 (áp dụng cho
  `SettingsActivity.kt`, `SettingsAdapter.kt`).
- `app/build.gradle.kts`: xoá `implementation(project(":feature:settings"))`. Giữ nguyên
  `implementation(project(":core:update"))` (chưa migrate ở Task này).

---

# Out of Scope

- Không migrate `core:update` (thuộc TASK-007, chạy sau khi Task này DONE).
- Không đổi theme mode logic, locale logic, `LocaleDelegate`, DataStore key
  (`theme_mode`, `locale_tag`, `launch_count`, `rate_prompted`).
- Không xoá module `feature/settings` khỏi `settings.gradle.kts`.

---

# Dependencies

- TASK-001 (DONE).

---

# Acceptance Criteria

- Build/test PASS.
- Mở Settings từ Home → đổi theme (System/Light/Dark) áp dụng ngay và persist sau khi restart app.
- Đổi ngôn ngữ (System/English/Tiếng Việt) áp dụng ngay.
- "Check for updates" hiển thị đúng dialog theo `UpdateStatus` (NoOp mặc định → "up to date").
- "Rate this app" throttle theo launch count như hiện tại (không đổi ngưỡng 5 lần).
- Version hiển thị đúng `versionName` (`1.0`).
- Không còn `project(":feature:settings")` trong `app/build.gradle.kts`; module cũ vẫn còn trên
  đĩa.

---

# Implementation Notes

- `values-vi/strings.xml` của `app` đã tồn tại (do màn LanguageSelection) — merge cẩn thận,
  không ghi đè, chỉ thêm entry mới của settings vào cuối file.
- `SettingsRepository` (đã ở `core:datastore`, chưa migrate ở Task này) — giữ nguyên
  `implementation(project(":core:datastore"))` trong `app`.

---

# Checklist

- [ ] Đọc toàn bộ Task.
- [ ] Tạo branch.
- [ ] Di chuyển source + resource.
- [ ] Merge AndroidManifest + values-vi/strings.xml.
- [ ] Sửa import R/ViewBinding.
- [ ] Cập nhật `app/build.gradle.kts`.
- [ ] Build thành công.
- [ ] Test thành công.
- [ ] Smoke test thủ công theme/locale/update/rate.
- [ ] Commit code.
- [ ] Tạo Pull Request.

---

# Branch

refactor/task-004-migrate-settings

---

# Pull Request

pull-requests/PR-004/

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew check
```

Thủ công: mở Settings, đổi theme + locale, kiểm tra persist sau khi kill/restart app.

---

# Deliverables

- Source + resource `feature:settings` trong `app`.
- `values-vi/strings.xml` gộp.
- Test tương ứng trong `app/src/test`.

---

# Risks

- Merge sai `values-vi/strings.xml` (ghi đè thay vì merge) làm mất bản dịch màn LanguageSelection
  — kiểm tra diff kỹ trước khi commit.
- Quên đổi `android:name` thành đường dẫn đầy đủ `.feature.settings.SettingsActivity`.

---

# Rollback consideration

Revert PR-004; module `feature/settings` cũ vẫn nguyên trên đĩa, khôi phục dòng
`project(":feature:settings")` trong `app/build.gradle.kts` để quay lại trạng thái hoạt động.

---

# Implementation Report

Chỉ được cập nhật bởi Implementation Agent.

## Start Time

2026-08-05 13:00:00 (UTC+7)

## Completion Time

2026-08-05 13:40:00 (UTC+7)

## Branch

refactor/task-004-migrate-settings

## Commit

229f1a0 — refactor: migrate feature settings into app (TASK-004)

## Build Result

PASS — `./gradlew clean assembleDebug` (BUILD SUCCESSFUL, 18s)

## Test Result

PASS — `./gradlew :app:testDebugUnitTest` (34 tests: 3 SettingsViewModel mới, cộng 31 test trước
đó); `./gradlew check` PASS; `./gradlew testDebugUnitTest ktlintCheck detekt` PASS.

## Files Changed

Source di chuyển (3 file, `git mv`):

- `app/src/main/java/com/wz/base/feature/settings/{SettingsActivity,SettingsAdapter,SettingsViewModel}.kt`

Test di chuyển (1 file, `git mv`):

- `app/src/test/java/com/wz/base/feature/settings/SettingsViewModelTest.kt`

Resource di chuyển (2 file, `git mv`):

- `app/src/main/res/layout/{activity_settings,item_settings_row}.xml`

Sửa import R/ViewBinding (2 file — theo pattern TASK-001 mục 4):

- `SettingsActivity.kt`: thêm `import com.wz.base.R`; bỏ fully-qualified
  `com.wz.base.feature.settings.databinding.ActivitySettingsBinding` → `import
  com.wz.base.databinding.ActivitySettingsBinding` + dùng tên ngắn gọn.
- `SettingsAdapter.kt`: đổi `import com.wz.base.feature.settings.databinding.ItemSettingsRowBinding`
  → `import com.wz.base.databinding.ItemSettingsRowBinding`.

Manifest + strings + Gradle:

- `app/src/main/AndroidManifest.xml`: thêm
  `<activity android:name=".feature.settings.SettingsActivity" android:exported="false" />`.
- `app/src/main/res/values/strings.xml`: merge 19 string EN của settings (không trùng với app).
- `app/src/main/res/values-vi/strings.xml`: merge 19 string VI của settings; **giữ nguyên** 3 key
  `app_name`/`language_title`/`language_next` của màn LanguageSelection (merge thêm vào cuối file,
  không ghi đè).
- `app/build.gradle.kts`: xoá `implementation(project(":feature:settings"))`; **giữ nguyên**
  `implementation(project(":core:update"))` (chưa migrate ở Task này, thuộc TASK-007).
- `docs/workflow/tasks/TASK-004.md` — Status → IN_REVIEW, Implementation Report, History.
- `docs/workflow/pull-requests/PR-004/PR-004.md` — tạo mới.

## Implementation Notes

- `SettingsViewModel.kt` không có resource reference → không cần đổi import.
- `SettingsActivity.kt` dùng `android.R.string.cancel`/`android.R.string.ok` (đã qualify) — không
  đụng tới.
- Module `feature/settings` cũ còn trên đĩa (chỉ còn `build.gradle.kts`), `settings.gradle.kts`
  không đổi.
- Settings module có sẵn `values-vi/strings.xml` đầy đủ → merge sang `app` mà không gặp lint
  `MissingTranslation` (khác TASK-003); không cần `translatable="false"`.
- Smoke test thủ công (theme/locale/update/rate persist) không chạy được trong CLI — cần Planning
  Agent/người dùng xác nhận trên device/emulator.

---

# Review Result

APPROVED — xem `docs/workflow/pull-requests/PR-004/review-001.md` (Review #1, 2026-08-05 13:55).
Build/`check`/`:app:testDebugUnitTest` verify độc lập bởi Planning Agent: PASS (34 test, đếm lại
khớp báo cáo). Không có Review Item nào — PR sạch, đúng toàn bộ Scope/Out of Scope.

---

# Merge Result

MERGED — merge commit `391fa6b` vào `master`, 2026-08-05 14:00 (UTC+7). Chi tiết:
`docs/workflow/pull-requests/PR-004/merge-report.md`.

---

# History

TODO (2026-08-05, Planning Agent)

TODO → READY (2026-08-05, Planning Agent — TASK-001 MERGED/DONE)

READY → IN_PROGRESS (2026-08-05, Implementation Agent)

IN_PROGRESS → IN_REVIEW (2026-08-05, Implementation Agent)

IN_REVIEW → APPROVED (2026-08-05, Planning Agent — Review #1 APPROVED)

APPROVED → MERGED → DONE (2026-08-05, Planning Agent — merge commit `391fa6b`)
