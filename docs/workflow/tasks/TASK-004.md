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

READY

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

---

# Review Result

Chỉ được cập nhật bởi Planning Agent.

---

# Merge Result

Chỉ được cập nhật sau khi Merge.

---

# History

TODO (2026-08-05, Planning Agent)

TODO → READY (2026-08-05, Planning Agent — TASK-001 MERGED/DONE)
