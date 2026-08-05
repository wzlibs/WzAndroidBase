# TASK-004: Migrate `feature:settings`

Priority: P1 · Depends on: TASK-001

---

# Objective

Di chuyển toàn bộ source, resource, manifest của `feature:settings` vào `app`, giữ nguyên hành vi
(theme switch, locale switch, rate app, check update, version display).

---

# Scope

- Di chuyển source + test vào `app`.
- Di chuyển resource: layout, `values/strings.xml`, `values-vi/strings.xml` (merge cẩn thận, file
  `values-vi/strings.xml` của `app` đã có 3 key màn LanguageSelection — không ghi đè, chỉ thêm).
- Merge `AndroidManifest.xml`: thêm 1 activity `exported="false"`.
- Sửa import `R`/`*Binding` theo TASK-001 mục 3.
- `app/build.gradle.kts`: xoá `project(":feature:settings")`. Giữ nguyên
  `project(":core:update")` (thuộc TASK-007, chưa migrate ở Task này).

---

# Out of Scope

- Không migrate `core:update`.
- Không đổi theme/locale logic, DataStore key.
- Không xoá module cũ khỏi `settings.gradle.kts`.

---

# Acceptance Criteria

- Build/test PASS.
- Theme/locale đổi ngay và persist sau restart. "Check for updates"/"Rate this app" hoạt động
  đúng hành vi hiện tại.
- Không còn `project(":feature:settings")` trong `app/build.gradle.kts`. Module cũ vẫn còn trên
  đĩa.

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew check
```

Thủ công: mở Settings, đổi theme + locale, kiểm tra persist sau khi kill/restart app.

---

# Log

Task DONE trước khi áp dụng quy trình workflow rút gọn — xem `git log --grep TASK-004` /
`git show 391fa6b` để biết chi tiết triển khai/review/merge (34 test PASS, review APPROVED, không
có Review Item nào).
