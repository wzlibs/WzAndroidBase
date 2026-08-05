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

SPRINT-003

## Name

Multi-module → Single-module: Wave 1 — migrate `feature:onboarding` + `feature:home`

## Goal

- Migrate `feature:onboarding` + `feature:home` (Wave 1, chỉ `app` phụ thuộc trực tiếp) vào
  `app`, giữ nguyên luồng onboarding/home hiện tại (TASK-003).
- Đây là Task migrate đầu tiên va chạm thật với rủi ro R-class/ViewBinding import (mô tả ở
  TASK-001 mục 4) — dùng làm phép thử cho pattern sẽ lặp lại ở TASK-004/005.
- Giữ kỷ luật "một Task READY tại một thời điểm": TASK-004/005 (cũng thuộc Wave 1, độc lập với
  TASK-003) chưa mở READY trong Sprint này.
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

TASK-003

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
| 1 | TASK-003 — Migrate `feature:onboarding` + `feature:home` | READY | P1 |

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
  `billing`) — DONE, merge commit `cf1f423`, PR-002 APPROVED/MERGED. 26 unit test PASS, không có
  duplicate-class/unresolved-reference. Rủi ro còn treo (không chặn tiếp tục): smoke test thủ công
  trên device chưa thực hiện được (môi trường CLI) — xem `merge-report.md` của PR-002.
- Sprint này (SPRINT-003) mở đúng 1 Task (TASK-003) theo nguyên tắc "chỉ một Task READY tại một
  thời điểm" ở BACKLOG.md, dù TASK-004/005 cũng đã đủ điều kiện (chỉ phụ thuộc TASK-001, nay đã
  DONE). Có thể mở thêm nếu người dùng muốn triển khai song song nhiều Task độc lập.
- Rủi ro kỹ thuật áp dụng **lần đầu tiên thật sự** ở Sprint này (đã ghi chi tiết trong TASK-001
  mục 4 và ADR-001): `OnboardingActivity`/`OnboardingPagerAdapter`/`HomeActivity` dùng `R.xxx`/
  `*Binding` không qualify — cần thêm `import com.wz.base.R` /
  `import com.wz.base.databinding.XxxBinding` sau khi merge vào `app`. TASK-002 (Sprint trước)
  không đụng rủi ro này vì 4 module đó không có resource XML.
- Blocker `docs/refactor/REFACTOR-INSTRUCTIONS.md` đã giải quyết (xoá file, xem ADR-001 Notes) —
  không còn blocker mở nào.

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