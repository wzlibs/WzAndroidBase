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

SPRINT-004

## Name

Multi-module → Single-module: Wave 1 — migrate `feature:settings`

## Goal

- Migrate `feature:settings` (Wave 1, chỉ `app` phụ thuộc trực tiếp) vào `app`, giữ nguyên theme/
  locale/update/rate logic hiện tại (TASK-004).
- Module này đã có sẵn `values-vi/strings.xml` đầy đủ — không gặp rủi ro `MissingTranslation`
  như TASK-003 (không cần `translatable="false"`), chỉ cần merge cẩn thận không ghi đè
  `values-vi/strings.xml` hiện có của `app` (đã chứa string màn LanguageSelection).
- Giữ kỷ luật "một Task READY tại một thời điểm": TASK-005 (cũng thuộc Wave 1, độc lập với
  TASK-004) chưa mở READY trong Sprint này.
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

TASK-004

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
| 1 | TASK-004 — Migrate `feature:settings` | READY | P1 |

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
  — DONE, merge commit `28b12f4`, PR-003 APPROVED/MERGED. 31 unit test PASS. Va chạm thật đầu
  tiên với rủi ro R-class/ViewBinding import (TASK-001 mục 4) — đúng 3 file bị ảnh hưởng, xử lý
  đúng. Phát hiện thêm rủi ro `MissingTranslation` (module merge vào `app` có `resConfigs`
  chung) — xử lý bằng `translatable="false"`, đã ghi chú phòng ngừa trước cho TASK-005.
- Rủi ro còn treo xuyên suốt (không chặn tiếp tục): smoke test thủ công trên device chưa thực
  hiện được ở TASK-002/003 (môi trường CLI không có device) — xem `merge-report.md` tương ứng.
  Khuyến nghị người dùng tự cài `app-debug.apk` xác nhận khi thuận tiện.
- Sprint này (SPRINT-004) mở đúng 1 Task (TASK-004) theo nguyên tắc "chỉ một Task READY tại một
  thời điểm" ở BACKLOG.md, dù TASK-005 cũng đã đủ điều kiện. Có thể mở thêm nếu người dùng muốn
  triển khai song song nhiều Task độc lập.
- Không còn blocker mở nào (`docs/refactor/REFACTOR-INSTRUCTIONS.md` đã giải quyết, xem ADR-001
  Notes).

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