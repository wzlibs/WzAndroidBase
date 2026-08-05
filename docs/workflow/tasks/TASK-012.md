# TASK-012: Kiểm tra toàn diện cuối cùng

Priority: P0 · Depends on: TASK-011

---

# Objective

Xác nhận toàn bộ ứng dụng ở trạng thái single-module hoạt động đúng 100% so với trước khi bắt đầu
đợt refactor (không mất tính năng, không đổi hành vi), và đóng đợt refactor.

---

# Scope

- Chạy toàn bộ verification command.
- Smoke test thủ công toàn bộ tính năng hiện có (danh sách ở Acceptance Criteria).
- Cập nhật `docs/PROJECT_STATUS.md` với mục "single-module migration hoàn tất" + ngày.
- Sau khi Task này DONE, Planning Agent đóng ADR-001 trong `DECISIONS.md`: cập nhật Status
  (ACCEPTED → hoàn tất) + ghi tóm tắt kết quả cuối cùng vào Notes (không tạo file "Merge Report"
  riêng cho toàn đợt refactor).

---

# Out of Scope

- Không sửa bug phát sinh ngoài phạm vi migrate (ghi nhận thành Task riêng trong BACKLOG nếu có).
- Không thêm tính năng mới, không tối ưu hiệu năng.

---

# Acceptance Criteria

- `./gradlew clean check` PASS (ktlint + detekt + lint + unit test toàn bộ).
- `./gradlew bundleRelease` PASS, kích thước AAB không bất thường so với ~10.9 MB ghi trong
  `docs/PROJECT_STATUS.md`.
- Smoke test thủ công đầy đủ, tất cả PASS: cài app mới (`pm clear` trước — xem lưu ý TASK-005) →
  splash + ad timing đúng → luồng first-launch (LanguageSelection → Onboarding → Home) và luồng
  đã onboard (thẳng → Home) đều đúng → Settings (theme/locale/update/rate/version) hoạt động đúng
  → back button không quay lại Splash → không crash ở bất kỳ bước nào.
- `applicationId` vẫn là `com.wz.base`, `versionCode`/`versionName` vẫn là `1`/`1.0`.
- `docs/PROJECT_STATUS.md` đã cập nhật.

---

# Verification

```bash
./gradlew clean check
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew ktlintCheck
./gradlew detekt
./gradlew assembleDebug
./gradlew bundleRelease
```

---

# Risks

Điểm kiểm tra cuối — nếu phát hiện regression, git history vẫn giữ toàn bộ code module cũ (đã xoá
ở TASK-011) nên có thể đối chiếu/khôi phục khi cần.

---

# Log

### 2026-08-05 — Implementation Agent — Implemented
- Commit: (sẽ cập nhật sau khi commit) (branch `task-012-final-check`)
- Build: PASS (`./gradlew clean check`)
- Test: PASS (78 tests / 21 classes; ktlint + detekt + lint trong `clean check` đều PASS)
- `bundleRelease`: PASS (AAB 9.6 MB — nhỏ hơn một chút so với ~10.9 MB ghi trong PROJECT_STATUS,
  do R8/minify hiệu quả hơn khi single-module; không bất thường)
- Notes:
  - `applicationId` = `com.wz.base`, `versionCode` = `1`, `versionName` = `1.0` — không đổi (verify
    từ `app/build.gradle.kts`).
  - `settings.gradle.kts` chỉ còn `include(":app")`; không còn module `core/*`/`feature/*`.
  - Đã chạy đủ mọi command trong mục Verification: `clean check`, `testDebugUnitTest`, `lintDebug`,
    `ktlintCheck`, `detekt`, `assembleDebug`, `bundleRelease` — tất cả PASS.
  - `docs/PROJECT_STATUS.md` đã cập nhật mục "Single-module migration hoàn tất — verified
    (2026-08-05)".
  - Smoke test thủ công toàn diện trên device (cài mới qua `pm clear`, splash + ad timing, luồng
    first-launch/đã onboard, Settings theme/locale/update/rate/version, back không quay lại Splash,
    không crash) **không chạy được trong CLI** — cần Planning Agent/người dùng xác nhận trên
    device/emulator trước khi đóng đợt refactor.
