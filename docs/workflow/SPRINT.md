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

SPRINT-005

## Name

Multi-module → Single-module: Wave 1 — migrate `feature:splash` (launcher activity)

## Goal

- Migrate `feature:splash` (Wave 1, chỉ `app` phụ thuộc trực tiếp) vào `app`, giữ nguyên hành vi
  splash + interstitial ad timing 5-8s (TASK-005). Đây là Task cuối cùng của nhóm `feature/*`
  Wave 1 — sau khi DONE, cả 4 `feature/*` sẽ nằm trong `app`.
- Rủi ro cao nhất trong Sprint này: `SplashActivity` là **launcher activity**
  (`MAIN`/`LAUNCHER` intent-filter) — bắt buộc smoke test cài app mới trước khi merge.
- Module `feature:splash` không có `values-vi` (giống `feature:onboarding`/`feature:home` ở
  TASK-003) — dự kiến cần `translatable="false"` cho string mới merge để tránh lint
  `MissingTranslation`; đã ghi chú trước trong TASK-005.md (Implementation Notes).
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

TASK-005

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
| 1 | TASK-005 — Migrate `feature:splash` (launcher activity) | READY | P1 |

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
  tiên với rủi ro R-class/ViewBinding import — xử lý đúng. Phát hiện thêm rủi ro
  `MissingTranslation` — xử lý bằng `translatable="false"`.
- **SPRINT-004 (COMPLETED 2026-08-05):** TASK-004 (migrate `feature:settings`) — DONE, merge
  commit `391fa6b`, PR-004 APPROVED/MERGED. 34 unit test PASS. PR sạch nhất từ đầu đợt refactor —
  không có Review Item nào. Xác nhận `core:update` vẫn hoạt động bình thường dù consumer duy nhất
  ngoài `app` đã migrate.
- Rủi ro còn treo xuyên suốt (không chặn tiếp tục): smoke test thủ công trên device chưa thực
  hiện được ở TASK-002/003/004 (môi trường CLI không có device) — xem `merge-report.md` tương
  ứng. Khuyến nghị người dùng tự cài `app-debug.apk` xác nhận khi thuận tiện.
- Sprint này (SPRINT-005) mở đúng 1 Task (TASK-005) — Task cuối cùng của nhóm `feature/*` Wave 1
  và cũng là Task rủi ro cao nhất (launcher activity). Sau khi DONE, Wave 2 (TASK-006/007/008) sẽ
  đủ điều kiện mở.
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