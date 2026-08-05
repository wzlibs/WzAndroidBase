# TASK-002: Migrate core infra độc lập (`core:network`, `core:database`, `core:analytics`, `core:billing`)

Priority: P1 · Depends on: TASK-001

---

# Objective

Di chuyển toàn bộ source, resource và cấu hình của 4 module `core:network`, `core:database`,
`core:analytics`, `core:billing` vào `app`, giữ nguyên hành vi và package name. Gộp chung một Task
vì cả 4 đều thuộc Wave 1 (xem TASK-001), không phụ thuộc lẫn nhau, cùng dạng "infra seam" ít rủi
ro (không resource/manifest).

---

# Scope

- Di chuyển source + test của 4 module (xem bảng package ở TASK-001 mục 2) vào `app` bằng `git mv`.
- `app/build.gradle.kts`: xoá 4 dòng `implementation(project(":core:{network,database,analytics,billing}"))`;
  thêm trực tiếp dependency thư viện tương ứng (`retrofit-core`, `retrofit-converter-kotlinx-serialization`,
  `okhttp-core`, `okhttp-logging-interceptor`, `billing-library`; Room đã có sẵn qua
  `wz.android.room` từ TASK-001, không thêm trùng).

---

# Out of Scope

- Không đụng `core:common`, `core:datastore`, `core:remote-config`, `core:ui`, `core:designsystem`,
  `core:update`, `core:ads`, bất kỳ `feature/*` nào.
- Không xoá module cũ khỏi `settings.gradle.kts`.
- Không đổi API contract, database schema, event billing.

---

# Acceptance Criteria

- Toàn bộ file `.kt` của 4 module có mặt nguyên vẹn trong `app`, package không đổi.
- Không còn `project(":core:{network,database,analytics,billing}")` trong `app/build.gradle.kts`.
- `./gradlew clean assembleDebug`, `./gradlew check`, `./gradlew :app:testDebugUnitTest` PASS,
  không giảm số lượng test.
- Module cũ vẫn còn trên đĩa (không xoá thư mục).

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew check
```

---

# Log

Task DONE trước khi áp dụng quy trình workflow rút gọn — xem `git log --grep TASK-002` /
`git show cf1f423` để biết chi tiết triển khai/review/merge (26 test PASS, review APPROVED).
