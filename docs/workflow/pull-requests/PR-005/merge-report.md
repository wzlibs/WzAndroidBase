# Merge Report

## Purpose

Tài liệu này ghi lại kết quả cuối cùng của Pull Request sau khi được merge.

Planning Agent là người duy nhất được cập nhật tài liệu này.

Implementation Agent chỉ được đọc.

Mỗi Pull Request chỉ có duy nhất một Merge Report.

---

# Merge Information

## Pull Request

PR-005

## Task

TASK-005

## Source Branch

refactor/task-005-migrate-splash

## Target Branch

master

## Merge Commit

a8765cd — Merge PR-005: TASK-005 — migrate feature:splash (launcher activity) into app

## Merged By

Planning Agent

## Merge Date

2026-08-05 12:15:00 (UTC+7)

---

# Merge Result

## Status

MERGED

---

## Verification Summary

Planning Agent xác nhận:

- Build thành công (`./gradlew clean assembleDebug` trên branch trước merge: PASS, 16s;
  `./gradlew assembleDebug` trên `master` sau merge: PASS, up-to-date vì nội dung không đổi qua
  merge sạch).
- Test thành công (`./gradlew check`: PASS, 34s; `./gradlew :app:testDebugUnitTest`: PASS, đếm
  lại độc lập = 42 test).
- Review hoàn tất — Review #1 APPROVED (`review-001.md`).
- Acceptance Criteria đạt toàn bộ 5/5 (xem TASK-005.md), **bao gồm smoke test thủ công bắt buộc**
  — thực hiện trực tiếp trên device thật (`7DXK6H95X85PJ7FM`) trong bước review vì có device kết
  nối, không chấp nhận bằng chứng gián tiếp cho Task rủi ro cao nhất này.
- Không còn Review Item ở trạng thái Open — RI-1 Accepted (ghi chú quy trình test, không phải lỗi
  code).

---

# Deliverables

- 7 file source/test/resource của `feature:splash` chuyển vào `app` bằng `git mv`.
- `app/src/main/AndroidManifest.xml`: launcher activity (`MAIN`/`LAUNCHER`, `exported="true"`)
  chuyển thẳng vào `app`, xác nhận qua device test thật.
- `app/src/main/res/values/strings.xml`: dedupe `app_name`, thêm `splash_logo_desc`
  (`translatable="false"`).
- `app/build.gradle.kts`: xoá `project(":feature:splash")`, thêm `androidx-core-splashscreen`.
- `docs/workflow/pull-requests/PR-005/` (PR-005.md, review-001.md, merge-report.md).

---

# Files Impacted

- `app/src/main/java/com/wz/base/feature/splash/`
- `app/src/test/java/com/wz/base/feature/splash/`
- `app/src/main/res/{drawable,layout,values}/`
- `app/src/main/AndroidManifest.xml`
- `app/build.gradle.kts`
- `docs/workflow/tasks/TASK-005.md`
- `docs/workflow/pull-requests/PR-005/`

---

# Architecture Impact

Không có thay đổi kiến trúc mới so với ADR-001. **Cột mốc quan trọng:** đây là Task cuối cùng của
nhóm `feature/*` Wave 1 — sau merge này, cả 4 `feature/*` (`splash`, `onboarding`, `home`,
`settings`) đã nằm hoàn toàn trong `app`. Wave 2 (`core:datastore`+`core:ui` — TASK-006,
`core:update` — TASK-007, `core:ads` — TASK-008) nay đủ điều kiện mở theo wave-plan TASK-001, vì
điều kiện chặn của cả 3 module này ("còn module `feature/*` phụ thuộc") đã được giải toả. Liên
kết: ADR-001.

---

# Risks After Merge

None mới. Rủi ro smoke-test-thủ-công-chưa-làm (treo từ PR-002/003/004) đã được giải quyết dứt
điểm cho Task này — khuyến nghị áp dụng cùng phương pháp (`pm clear` + `monkey` + poll
`dumpsys window`) cho các Task Wave 2 nếu device vẫn còn kết nối ở phiên review sau.

---

# Follow-up Tasks

TASK-006 — Migrate `core:datastore` + `core:ui`. Đủ điều kiện chuyển READY ngay sau Merge Report
này (dependency TASK-003, TASK-004, TASK-005 đều đã DONE). Đây là Task mở đầu Wave 2.

---

# Lessons Learned

- `android:allowBackup="true"` khiến `adb uninstall` + `adb install` **không** đảm bảo trạng thái
  "cài mới hoàn toàn" trên device đã từng cài app trước đó — Android tự khôi phục dữ liệu private
  (bao gồm DataStore) từ backup. Phương pháp test đúng cho "first launch": `adb shell pm clear
  <package>` sau khi cài, không chỉ uninstall/install. Áp dụng cho mọi smoke test first-launch còn
  lại trong đợt refactor này.
- Khi có device thật kết nối trong phiên review, Planning Agent nên tự thực hiện smoke test bắt
  buộc thay vì chấp nhận N/A/bằng chứng gián tiếp — đặc biệt với Task rủi ro cao (launcher
  activity, thay đổi manifest). Nâng chất lượng review đáng kể so với chỉ tin tưởng báo cáo build/
  test xanh.
- Xác nhận lại: pattern `git mv` + sửa import R/ViewBinding theo lỗi compiler tiếp tục hoạt động
  ổn định qua 4/4 Task migrate `feature/*` — sẵn sàng áp dụng tương tự cho `core:ui` (TASK-006),
  module có nhiều file hơn.

---

# Notes

None
