# Task

## Basic Information

### Task ID

TASK-012

### Title

Kiểm tra toàn diện cuối cùng: build, test, lint, smoke test thủ công, cập nhật tài liệu

### Type

chore

### Priority

P0

### Sprint

SPRINT-005

### Status

TODO

### Assignee

Implementation Agent

---

# Objective

Xác nhận toàn bộ ứng dụng ở trạng thái single-module hoạt động đúng 100% so với trước khi bắt đầu
đợt refactor (không mất tính năng, không đổi hành vi), và chốt tài liệu cho đợt refactor.

---

# Background

Task cuối cùng của toàn bộ đợt migrate — sau TASK-011 (cleanup), cần một vòng kiểm tra toàn diện
độc lập (không chỉ build/test tự động mà cả smoke test thủ công đầy đủ) trước khi coi Sprint cuối
hoàn thành và đóng đợt refactor.

---

# Scope

- Chạy toàn bộ verification command (xem mục Verification).
- Smoke test thủ công toàn bộ tính năng hiện có (danh sách đầy đủ ở Acceptance Criteria).
- Cập nhật `docs/PROJECT_STATUS.md` với mục "single-module migration hoàn tất" + ngày.
- Viết Merge Report tổng hợp cho toàn bộ đợt refactor (không phải 1 PR đơn lẻ) — Planning Agent
  thực hiện phần này sau khi Implementation Agent nộp báo cáo kỹ thuật.

---

# Out of Scope

- Không sửa bug phát sinh ngoài phạm vi migrate (nếu phát hiện bug KHÔNG liên quan tới refactor,
  ghi nhận thành Task riêng trong BACKLOG, không sửa trong Task này).
- Không thêm tính năng mới, không tối ưu hiệu năng.

---

# Dependencies

- TASK-011 (DONE).

---

# Acceptance Criteria

- `./gradlew clean check` PASS (ktlint + detekt + lint + unit test toàn bộ).
- `./gradlew bundleRelease` PASS, R8/minify hoạt động, kích thước AAB tương đương trước refactor
  (đối chiếu ~10.9 MB ghi trong `docs/PROJECT_STATUS.md` — không bắt buộc giống hệt, chỉ để phát
  hiện bất thường lớn).
- Smoke test thủ công đầy đủ, tất cả PASS:
  - Cài app mới (uninstall trước) → Splash hiện đúng, interstitial ad timing 5-8s.
  - Chưa onboard → LanguageSelection → chọn ngôn ngữ → Onboarding (3 trang, Skip/Get Started) →
    Home.
  - Đã onboard (mở lại app) → Splash → Home thẳng (không qua Language/Onboarding).
  - Home → toolbar menu Settings → mở đúng Settings.
  - Settings: đổi theme Light/Dark/System áp dụng ngay + persist sau restart.
  - Settings: đổi ngôn ngữ System/English/Tiếng Việt áp dụng ngay.
  - Settings: "Check for updates" hiện đúng dialog.
  - Settings: "Rate this app" throttle đúng theo launch count.
  - Settings: version hiển thị đúng `1.0`.
  - Back button không quay lại Splash từ bất kỳ màn nào (theo `FLAG_ACTIVITY_CLEAR_TASK` hiện
    tại).
  - Không crash ở bất kỳ bước nào (kiểm tra Logcat không có exception chưa bắt).
- `applicationId` vẫn là `com.wz.base`, `versionCode`/`versionName` vẫn là `1`/`1.0`.
- `docs/PROJECT_STATUS.md` đã cập nhật.

---

# Implementation Notes

- Đây là Task xác nhận, không phải Task tạo mới — nếu bất kỳ Acceptance Criteria nào FAIL, dừng
  lại, báo cáo Planning Agent, KHÔNG tự sửa ngoài phạm vi (nếu lỗi do sót sót từ Task migrate
  trước, Planning Agent sẽ quyết định mở lại Task đó hoặc tạo Task fix riêng).
- Khuyến nghị test trên ít nhất 1 thiết bị/emulator API thấp gần `minSdk = 24` và 1 API cao gần
  `targetSdk = 37` nếu có sẵn, để phát hiện sớm vấn đề tương thích (không bắt buộc nếu không có
  thiết bị, nhưng phải ghi rõ trong Implementation Report đã test trên API nào).

---

# Checklist

- [ ] Đọc toàn bộ Task.
- [ ] Chạy toàn bộ verification command.
- [ ] Smoke test thủ công đầy đủ theo Acceptance Criteria.
- [ ] Cập nhật `docs/PROJECT_STATUS.md`.
- [ ] Commit code (chỉ tài liệu, không có source thay đổi).
- [ ] Tạo Pull Request.

---

# Branch

refactor/task-012-final-verification

---

# Pull Request

pull-requests/PR-012/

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

# Deliverables

- Báo cáo smoke test đầy đủ (Implementation Report).
- `docs/PROJECT_STATUS.md` cập nhật.
- Xác nhận sẵn sàng đóng đợt refactor (Planning Agent viết Merge Report tổng hợp sau khi Task này
  APPROVED).

---

# Risks

- Đây là điểm kiểm tra cuối — nếu phát hiện regression, chi phí sửa có thể cao vì đã xoá module
  cũ (TASK-011); tuy nhiên git history vẫn giữ toàn bộ code cũ nên có thể đối chiếu/khôi phục khi
  cần.

---

# Rollback consideration

Không có thay đổi source trong Task này (chỉ verification + tài liệu) — không có gì để rollback
ngoài revert PR tài liệu nếu cần. Nếu smoke test phát hiện lỗi nghiêm trọng, rollback thực tế nằm
ở việc revert các PR migrate trước đó (TASK-002 → TASK-011), không phải PR-012.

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

TODO (2026-08-05, Planning Agent — chờ TASK-011 DONE)
