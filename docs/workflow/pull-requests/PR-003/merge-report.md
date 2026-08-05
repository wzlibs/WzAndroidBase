# Merge Report

## Purpose

Tài liệu này ghi lại kết quả cuối cùng của Pull Request sau khi được merge.

Planning Agent là người duy nhất được cập nhật tài liệu này.

Implementation Agent chỉ được đọc.

Mỗi Pull Request chỉ có duy nhất một Merge Report.

---

# Merge Information

## Pull Request

PR-003

## Task

TASK-003

## Source Branch

refactor/task-003-migrate-onboarding-home

## Target Branch

master

## Merge Commit

28b12f4 — Merge PR-003: TASK-003 — migrate feature:onboarding + feature:home into app

## Merged By

Planning Agent

## Merge Date

2026-08-05 13:10:00 (UTC+7)

---

# Merge Result

## Status

MERGED

---

## Verification Summary

Planning Agent xác nhận:

- Build thành công (`./gradlew clean assembleDebug` trên branch trước merge: PASS, 15s;
  `./gradlew assembleDebug` trên `master` sau merge: PASS).
- Test thành công (`./gradlew check`: PASS, 38s, không còn `MissingTranslation`;
  `./gradlew :app:testDebugUnitTest`: PASS, đếm lại độc lập = 31 test).
- Review hoàn tất — Review #1 APPROVED (`review-001.md`).
- Acceptance Criteria đạt toàn bộ 5/5 (xem TASK-003.md) — riêng mục "app cài được, luồng
  first-launch đúng" chỉ verify được gián tiếp (build/test xanh), không cài được lên
  device/emulator thật trong môi trường CLI của cả 2 Agent.
- Không còn Review Item ở trạng thái Open — RI-1 Accepted.

---

# Deliverables

- 11 file source/test/resource của `feature:onboarding` + `feature:home` chuyển vào `app` bằng
  `git mv` (rename detection 92-100% tuỳ file, phần thay đổi nội dung chỉ là import R/Binding).
- `app/src/main/AndroidManifest.xml`: 2 activity mới (đường dẫn đầy đủ, `exported="false"`).
- `app/src/main/res/values/strings.xml`: merge 11 string (`translatable="false"`).
- `app/build.gradle.kts`: xoá 2 dòng `project(...)`, thêm `androidx-viewpager2`.
- `docs/workflow/tasks/TASK-005.md`: bổ sung ghi chú phòng ngừa rủi ro `MissingTranslation`.
- `docs/workflow/pull-requests/PR-003/` (PR-003.md, review-001.md, merge-report.md).

---

# Files Impacted

- `app/src/main/java/com/wz/base/feature/{onboarding,home}/`
- `app/src/test/java/com/wz/base/feature/{onboarding,home}/`
- `app/src/main/res/{layout,menu,values}/`
- `app/src/main/AndroidManifest.xml`
- `app/build.gradle.kts`
- `docs/workflow/tasks/TASK-003.md`, `docs/workflow/tasks/TASK-005.md`
- `docs/workflow/pull-requests/PR-003/`

---

# Architecture Impact

Không có thay đổi kiến trúc mới so với ADR-001. Xác nhận thực tế đúng như dự đoán ở ADR-001/
TASK-001: merge module gây lint `MissingTranslation` do resource pool gộp lại — xử lý bằng
`translatable="false"`, không cần sửa ADR. Liên kết: ADR-001.

---

# Risks After Merge

- Smoke test thủ công trên device (luồng first-launch: Splash → LanguageSelection → Onboarding →
  Home; luồng đã onboard: Splash → Home; toolbar Settings) **chưa thực hiện được** — cùng hạn chế
  môi trường như PR-002. Khuyến nghị người dùng tự cài `app-debug.apk` xác nhận khi thuận tiện.
- Rủi ro `MissingTranslation` sẽ tái diễn ở TASK-005 (`feature:splash`, cũng không có
  `values-vi`) — đã ghi chú trước trong TASK-005.md để không bị bất ngờ.

---

# Follow-up Tasks

TASK-004 — Migrate `feature:settings`. Đủ điều kiện chuyển READY ngay sau Merge Report này
(dependency TASK-001 đã DONE; độc lập với TASK-003).

---

# Lessons Learned

- Gộp module vào `app` (namespace duy nhất + `resConfigs` áp dụng cho toàn bộ resource pool) có
  thể kích hoạt lint rule mà module con riêng lẻ trước đây không bao giờ gặp (ở đây là
  `MissingTranslation`). Nên rà soát trước cho các Task còn lại xem module nào thiếu
  `values-vi` để không bị bất ngờ — đã làm việc này cho TASK-005 ngay trong lần review này.
- `git mv` tiếp tục là cách làm đúng, kể cả khi file cần sửa thêm vài dòng import sau khi move
  (git vẫn nhận diện rename ở mức similarity 92-95%, đủ để giữ lịch sử).
- Task History được Implementation Agent cập nhật đầy đủ ngay từ đầu ở Task này (khắc phục RI-2
  của PR-002) — không cần Planning Agent nhắc lại.

---

# Notes

None
