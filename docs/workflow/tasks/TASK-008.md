# Task

## Basic Information

### Task ID

TASK-008

### Title

Migrate `core:ads`

### Type

refactor

### Priority

P1

### Status

READY

### Assignee

Implementation Agent

---

# Objective

Di chuyển toàn bộ source, resource (manifest meta-data AdMob App ID), test của `core:ads` vào
`app`, giữ nguyên hành vi `AdGateway`/`AdFlowGateway`/`AdPlacements`/`PremiumGate` kill-switch.

---

# Background

`core:ads` chỉ còn `app` phụ thuộc sau khi `feature:splash` (dùng `core:ads`) đã migrate ở
TASK-005. Vẫn phụ thuộc `core:remote-config` (chưa migrate, giữ nguyên module riêng ở Task này —
không sao vì `app` vẫn khai `project(":core:remote-config")` bình thường).

---

# Scope

- Di chuyển source: `core/ads/src/main/java/com/wz/base/ads/**` →
  `app/src/main/java/com/wz/base/ads/**`; test → `app/src/test/java/...`.
- Merge `AndroidManifest.xml`: thêm `<meta-data android:name="com.google.android.gms.ads.APPLICATION_ID" android:value="ca-app-pub-3940256099942544~3347511713" />`
  vào `<application>` trong `app/src/main/AndroidManifest.xml` — **giữ nguyên test App ID**,
  không đổi sang App ID thật (đúng theo trạng thái hiện tại của dự án — chưa gắn key thật, xem
  `docs/PROJECT_STATUS.md`).
- `app/build.gradle.kts`: xoá `implementation(project(":core:ads"))`; xác nhận `libs.adflow.core`,
  `libs.adflow.admob` đã có sẵn ở `app` (app hiện đã khai `libs.adflow.admob` trực tiếp — thêm
  `libs.adflow.core` nếu còn thiếu, kiểm tra kỹ trước khi thêm để tránh khai trùng).

---

# Out of Scope

- Không đụng `core:remote-config` (TASK-009, sau khi Task này DONE).
- Không đổi ad unit ID, placement, `PremiumGate` kill-switch logic (`ads_enabled` remote config
  key).
- Không xoá module `core/ads` khỏi `settings.gradle.kts`.

---

# Dependencies

- TASK-005 (DONE).

---

# Acceptance Criteria

- Build/test PASS.
- Splash vẫn hiện interstitial ad đúng timing (5-8s) như trước khi migrate — smoke test lại vì
  đây là thay đổi trực tiếp lên module `core:ads` mà splash phụ thuộc.
- Chỉ có đúng 1 `APPLICATION_ID` meta-data trong manifest gộp (không trùng lặp).
- Không còn `project(":core:ads")` trong `app/build.gradle.kts`; module cũ vẫn còn trên đĩa.

---

# Implementation Notes

Module không có resource XML ngoài manifest — rủi ro R-class/ViewBinding không áp dụng cho phần
Kotlin, nhưng manifest merge cần cẩn thận (đã ghi rõ ở Scope).

---

# Checklist

- [ ] Đọc toàn bộ Task.
- [ ] Tạo branch.
- [ ] Di chuyển source.
- [ ] Merge AndroidManifest (meta-data AdMob App ID).
- [ ] Cập nhật `app/build.gradle.kts`.
- [ ] Build thành công.
- [ ] Test thành công.
- [ ] Smoke test thủ công splash + interstitial ad.
- [ ] Commit code.
- [ ] Tạo Pull Request.

---

# Branch

refactor/task-008-migrate-ads

---

# Pull Request

pull-requests/PR-008/

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew check
```

Thủ công: mở app từ launcher, xác nhận splash + interstitial ad timing không đổi.

---

# Deliverables

- Source + test `core:ads` trong `app`.
- `AndroidManifest.xml` gộp với đúng 1 AdMob App ID meta-data.

---

# Risks

- Trùng `APPLICATION_ID` meta-data nếu merge thủ công sai (2 entry cùng key) → AdMob SDK có thể
  crash lúc init — kiểm tra kỹ manifest gộp trước khi build.

---

# Rollback consideration

Revert PR-008; khôi phục `project(":core:ads")`; module cũ vẫn nguyên trên đĩa.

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

TODO (2026-08-05, Planning Agent)

TODO → READY (2026-08-05, Planning Agent — TASK-005 MERGED/DONE; Task cuối cùng Wave 2)
