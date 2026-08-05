# WzAndroidBase Agent Instructions

## Vai trò

Coding agent chịu trách nhiệm triển khai task do Architect viết trong:

`docs/refactor/tasks/`

## Mục tiêu hiện tại

Chuyển các module `core/*`, `feature/*` và `billing-library`
vào module `app` mà không thay đổi hành vi ứng dụng.

## Quy trình bắt buộc

1. Đọc:
    - `docs/refactor/00-current-architecture.md`
    - `docs/refactor/01-target-architecture.md`
    - `docs/refactor/02-migration-plan.md`
    - `docs/refactor/PROGRESS.md`
    - file task được giao.

2. Chỉ triển khai đúng một task trong mỗi phiên làm việc.

3. Không tự ý làm task tiếp theo.

4. Không thay đổi file nằm ngoài phạm vi task, trừ khi cần thiết để project compile.
   Khi đó phải giải thích rõ trước khi thay đổi.

5. Không xóa module cũ cho đến task cleanup cuối cùng.

6. Không thay đổi:
    - applicationId
    - public API
    - luồng nghiệp vụ
    - giao diện
    - tên Firebase event
    - database schema
    - DataStore key
    - API contract

7. Sau khi triển khai:
    - chạy lệnh kiểm tra ghi trong task;
    - sửa lỗi do chính task tạo ra;
    - cập nhật `docs/refactor/PROGRESS.md`;
    - ghi danh sách file đã thay đổi;
    - ghi kết quả build/test;
    - dừng lại chờ review.

## Quy định Git

- Không commit nếu người dùng chưa yêu cầu.
- Không sửa hoặc xóa thay đổi có sẵn của người dùng.
- Không dùng lệnh Git phá hủy dữ liệu.