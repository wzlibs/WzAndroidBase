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

_(chưa có mục nào)_
