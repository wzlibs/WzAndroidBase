# TASK-009: Migrate `core:remote-config` + `core:designsystem`

Priority: P1 · Depends on: TASK-006, TASK-008

---

# Objective

Di chuyển toàn bộ source/test của `core:remote-config` và toàn bộ resource của
`core:designsystem` vào `app`, giữ nguyên hành vi `RemoteConfig` seam và toàn bộ theme/màu/kích
thước dùng chung. Mở đầu Wave 3 (2 module chỉ còn `app` phụ thuộc sau khi `core:ads`/`core:ui`
migrate ở TASK-008/006 — xem wave-plan TASK-001 mục 1).

---

# Scope

- Di chuyển source + test `core:remote-config` vào `app`.
- Di chuyển resource `core:designsystem` (không có code Kotlin) thẳng vào `app/src/main/res/`:
  `colors.xml`, `values-night/colors.xml`, `dimens.xml`, `themes.xml` (định nghĩa `Theme.WzBase`
  — lần đầu `app` có các file này riêng, xác nhận không trùng tên với resource đã có), 4 string
  `wz_loading`/`wz_empty`/`wz_error`/`wz_retry`, 3 layout `view_loading`/`view_empty`/`view_error`.
  Không tạo package `designsystem/` trong `app/src/main/java/` (module resource-only).
- `app/build.gradle.kts`: xoá 2 dòng `project(...)`.

---

# Out of Scope

- Không migrate `core:common` (TASK-010).
- Không đổi màu sắc, dimens, theme attribute nào.
- Không xoá module cũ khỏi `settings.gradle.kts`.

---

# Acceptance Criteria

- Build/test PASS.
- Toàn bộ UI (theme sáng/tối, màu Material3) hiển thị y hệt trước khi migrate.
- `RemoteConfig.refresh()` vẫn được gọi đúng lúc trong `WzBaseApplication.onCreate()`.
- Không còn `project(":core:remote-config")`/`project(":core:designsystem")` trong
  `app/build.gradle.kts`. Module cũ vẫn còn trên đĩa.

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew check
```

Thủ công: kiểm tra theme sáng/tối trên toàn bộ màn hình, xác nhận không có màu/kích thước lệch.

---

# Risks

Lần đầu `app` sở hữu `themes.xml` riêng — rủi ro theme không áp dụng đúng do merge sai `parent`
style hoặc thiếu attribute; so sánh side-by-side với bản trước migrate.

---

# Log

_(chưa có mục nào)_
