# TASK-XXX: <Tên ngắn gọn>

Priority: P0-P3 · Depends on: TASK-XXX, TASK-YYY (hoặc —)

Trạng thái sống ở `BACKLOG.md`, không lặp lại ở đây (xem WORKFLOW.md §3).

---

# Objective

Task này cần đạt được điều gì, và tại sao (bối cảnh, liên quan ADR nào nếu có).

---

# Scope

Những gì được phép thay đổi (module/package/file cụ thể).

---

# Out of Scope

Những gì không được làm trong Task này (business logic, UI, dependency version, v.v. không liên
quan).

---

# Acceptance Criteria

Điều kiện để coi Task hoàn thành. Planning Agent review dựa trên đúng phần này.

---

# Verification

Lệnh cần chạy để verify, vd:

```bash
./gradlew clean assembleDebug
./gradlew test
./gradlew check
```

---

# Risks

Chỉ ghi nếu có rủi ro đáng chú ý (không bắt buộc phải luôn có mục này).

---

# Log

Nối tiếp — mỗi Agent thêm một mục mới khi hoàn thành một bước, không sửa mục cũ (đây là audit
trail duy nhất còn giữ). Khung cố định:

```markdown
### YYYY-MM-DD — Implementation Agent — Implemented
- Commit: <hash> (branch `<tên-branch>`)
- Build: PASS/FAIL
- Test: PASS/FAIL (N test)
- Notes: <sai lệch/phát hiện, nếu có>

### YYYY-MM-DD — Planning Agent — Reviewed
- Verify độc lập: build <PASS/FAIL>, test <PASS/FAIL>
- Findings: <không có | liệt kê>
- Verdict: APPROVED / cần sửa (nêu rõ)

### YYYY-MM-DD — Planning Agent — Merged
- Merge commit: <hash>
- Notes: <bài học/ảnh hưởng Task sau, chỉ nếu đáng chú ý>
```
