# Current Sprint

## Purpose

Sprint là tập hợp các Task sẽ được thực hiện trong một giai đoạn.

Planning Agent chịu trách nhiệm:

- Tạo Sprint.
- Chọn Task từ Backlog.
- Sắp xếp thứ tự triển khai.
- Quản lý tiến độ Sprint.
- Đóng Sprint.

Implementation Agent:

- Chỉ được đọc.
- Không được chỉnh sửa Sprint.

---

# Sprint Information

## Sprint ID

SPRINT-006

## Name

Multi-module → Single-module: Wave 2 — migrate `core:datastore` + `core:ui`

## Goal

- Migrate `core:datastore` + `core:ui` (Wave 2 — an toàn vì cả 4 `feature/*` đã nằm trong `app`,
  không còn module nào khác phụ thuộc 2 module này ngoài `app`) vào `app`, giữ nguyên hành vi
  `BaseActivity`/`BaseFragment`/`BaseAdapter`/`LocaleDelegate`/`PreferencesStore`/`EncryptedStore`/
  `AuthPreferences`/`SettingsRepository` (TASK-006).
- Đây là Task mở đầu Wave 2 — module nền tảng UI cho toàn bộ 4 màn hình đã migrate, cần smoke
  test kỹ hơn các Task Wave 1 (ảnh hưởng toàn app, không chỉ 1 màn hình).
- Đảm bảo project vẫn build/test thành công, không thay đổi hành vi ứng dụng.

## Status

Một trong các trạng thái:

PLANNING

ACTIVE

BLOCKED

COMPLETED

Hiện tại:

PLANNING

---

# Current Task

Task hiện tại được phép triển khai.

Task ID

TASK-006

Status

READY

Owner

Implementation Agent

Branch

None (chưa tạo — tạo khi Task chuyển IN_PROGRESS)

Pull Request

None

---

# Sprint Tasks

| Order | Task | Status | Priority |
|------:|------|---------|----------|
| 1 | TASK-006 — Migrate `core:datastore` + `core:ui` | READY | P1 |

---

# Sprint Progress

## Total Tasks

1

## Completed

0

## Remaining

1

---

# Blocking Issues

Nếu Sprint đang bị chặn, Planning Agent phải ghi rõ nguyên nhân.

Ví dụ:

- Chưa có API.
- Chưa thống nhất kiến trúc.
- Build đang lỗi.
- Đang chờ review.

Hiện tại:

None

---

# Sprint Notes

- **SPRINT-001 (COMPLETED 2026-08-05):** TASK-001 (chuẩn bị Gradle `app`) — DONE, merge commit
  `c39d553`, PR-001 APPROVED/MERGED.
- **SPRINT-002 (COMPLETED 2026-08-05):** TASK-002 (migrate `core:network`/`database`/`analytics`/
  `billing`) — DONE, merge commit `cf1f423`, PR-002 APPROVED/MERGED. 26 unit test PASS.
- **SPRINT-003 (COMPLETED 2026-08-05):** TASK-003 (migrate `feature:onboarding` + `feature:home`)
  — DONE, merge commit `28b12f4`, PR-003 APPROVED/MERGED. 31 unit test PASS.
- **SPRINT-004 (COMPLETED 2026-08-05):** TASK-004 (migrate `feature:settings`) — DONE, merge
  commit `391fa6b`, PR-004 APPROVED/MERGED. 34 unit test PASS.
- **SPRINT-005 (COMPLETED 2026-08-05):** TASK-005 (migrate `feature:splash`, launcher activity) —
  DONE, merge commit `a8765cd`, PR-005 APPROVED/MERGED. 42 unit test PASS. **Task rủi ro cao nhất
  Wave 1** — smoke test thủ công bắt buộc được Planning Agent thực hiện trực tiếp trên device
  thật kết nối (`7DXK6H95X85PJ7FM`) trong bước review: cài mới (`pm clear`), mở từ launcher, xác
  nhận đúng 1 launcher activity, routing đúng, không crash. Phát hiện lưu ý quy trình: `allowBackup
  ="true"` khiến `uninstall`+`install` đơn thuần không đủ để test "first launch" (Android tự khôi
  phục data) — phải dùng `pm clear`. **Cột mốc: toàn bộ 4 `feature/*` nay đã nằm trong `app`.**
- Rủi ro còn treo (không chặn tiếp tục): smoke test thủ công cho TASK-002/003/004 vẫn chỉ verify
  gián tiếp (build/test xanh), chưa chạy lại trên device thật — có thể làm khi thuận tiện, không
  bắt buộc vì các Task đó không đụng launcher/entry point.
- Sprint này (SPRINT-006) mở đầu **Wave 2**: TASK-006 (`core:datastore`+`core:ui`). TASK-007
  (`core:update`) và TASK-008 (`core:ads`) cũng đã đủ điều kiện (dependency DONE) nhưng chưa mở
  READY — giữ kỷ luật một Task tại một thời điểm.
- Không còn blocker mở nào.

---

# Completion Rules

Sprint chỉ được đánh dấu COMPLETED khi:

- Không còn Task ở trạng thái:
    - READY
    - IN_PROGRESS
    - IN_REVIEW
    - CHANGES_REQUESTED
    - APPROVED

- Tất cả Task trong Sprint đã ở trạng thái:
    - DONE
      hoặc
    - CANCELLED

Sau khi Sprint hoàn thành:

Planning Agent:

- Đóng Sprint.
- Tạo Sprint mới nếu còn Backlog.
- Chọn Task tiếp theo từ Backlog.

Implementation Agent không được tự tạo Sprint mới.