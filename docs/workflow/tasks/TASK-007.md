# TASK-007: Migrate `core:update`

Priority: P1 · Depends on: TASK-004

---

# Objective

Di chuyển toàn bộ source, test của `core:update` vào `app`, giữ nguyên hành vi `UpdateChecker`
seam + `NoOpUpdateChecker` + `@BindsOptionalOf`.

---

# Scope

- Di chuyển source + test vào `app`.
- `app/build.gradle.kts`: xoá `project(":core:update")`.

---

# Out of Scope

- Không đổi `UpdateStatus` logic.
- Không xoá module cũ khỏi `settings.gradle.kts`.

---

# Acceptance Criteria

- Build/test PASS.
- Settings → "Check for updates" vẫn hiển thị đúng dialog.
- Không còn `project(":core:update")` trong `app/build.gradle.kts`. Module cũ vẫn còn trên đĩa.

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew check
```

---

# Log

Task DONE trước khi áp dụng quy trình workflow rút gọn — xem `git log --grep TASK-007` /
`git show e19a537` để biết chi tiết triển khai/review/merge (53 test PASS, không có Review Item
nào).
