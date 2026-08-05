# Task

## Basic Information

### Task ID

TASK-001

### Title

Phân tích dependency graph + chuẩn bị Gradle cho `app` (single-module migration)

### Type

chore

### Priority

P0

### Sprint

SPRINT-001

### Status

DONE

### Assignee

Implementation Agent

---

# Objective

Chuẩn bị module `app` về mặt cấu hình Gradle để có thể nhận source code từ các module
`core/*`/`feature/*` ở các Task tiếp theo, **không di chuyển source code trong Task này**. Xác
nhận lại (bằng cách đọc kỹ file này) thứ tự migrate an toàn và bảng ánh xạ package đích, để mọi
Task sau đều dùng chung một tài liệu tham chiếu duy nhất.

---

# Background

- Dự án hiện có 17 module Gradle (`app`, 11 `core/*`, 4 `feature/*`) + `build-logic`. ADR-001
  (`docs/workflow/DECISIONS.md`) đã quyết định chuyển toàn bộ source nghiệp vụ vào `app`.
- Phân tích dependency graph thực tế (không phải thứ tự tham khảo trong yêu cầu ban đầu) cho thấy
  thứ tự migrate phải theo nguyên tắc: **module nào còn nhiều Gradle module khác (ngoài `app`)
  phụ thuộc vào nó thì phải migrate SAU CÙNG**, để tránh duplicate-class conflict giữa source vừa
  copy vào `app` và class transitively lọt vào qua module cũ chưa migrate. Chi tiết wave-plan ở
  mục Implementation Notes.
- Task này không phụ thuộc Task nào khác — có thể bắt đầu ngay.

---

# Scope

Chỉ được thay đổi:

- `app/build.gradle.kts` — thêm plugin `wz.android.room`, `wz.kotlin.serialization` (KHÔNG xoá
  bất kỳ `implementation(project(":..."))` nào trong Task này — các module vẫn được dùng nguyên
  trạng).
- `docs/workflow/DECISIONS.md`, `docs/workflow/BACKLOG.md`, `docs/workflow/SPRINT.md`,
  `docs/workflow/tasks/*` — chỉ nếu phát hiện sai lệch so với phân tích trong Task này (báo cáo
  trước khi sửa, đây là tài liệu do Planning Agent sở hữu).

Không được đụng tới source code trong `core/*`, `feature/*`, hoặc di chuyển bất kỳ file nào.

---

# Out of Scope

- Không di chuyển bất kỳ file source/resource nào từ `core/*`/`feature/*` vào `app`.
- Không xoá module nào, không sửa `settings.gradle.kts`.
- Không đổi business logic, UI, navigation, database schema, DataStore key, ads/billing config.
- Không nâng cấp dependency version.
- Không tối ưu không liên quan (vd. dọn convention plugin — để dành cho TASK-011).

---

# Dependencies

Không có.

---

# Acceptance Criteria

- `app/build.gradle.kts` áp dụng thêm `id("wz.android.room")` và `id("wz.kotlin.serialization")`
  mà không gây lỗi build (2 plugin này hiện chưa có consumer code trong `app` nên chỉ thêm
  dependency/KSP processor, không ảnh hưởng runtime).
- `./gradlew clean assembleDebug` và `./gradlew check` chạy xanh, không có module nào bị ảnh
  hưởng hành vi.
- Không có file source nào bị di chuyển hoặc xoá.
- Bảng ánh xạ package đích (mục Implementation Notes) được xác nhận khớp với source thực tế —
  nếu Implementation Agent phát hiện sai lệch, phải dừng và báo cáo lại Planning Agent thay vì tự
  sửa sai kiến trúc.

---

# Implementation Notes

## 1. Thay đổi Gradle cụ thể

Trong `app/build.gradle.kts`, khối `plugins {}` hiện tại:

```kotlin
plugins {
    id("wz.android.application")
    id("wz.android.hilt")
}
```

Thêm 2 plugin (giữ nguyên phần còn lại của file, không đổi `defaultConfig`/`signingConfigs`/
`buildTypes`):

```kotlin
plugins {
    id("wz.android.application")
    id("wz.android.hilt")
    id("wz.android.room")
    id("wz.kotlin.serialization")
}
```

Lý do: `wz.android.room` (Room + KSP) hiện chỉ áp dụng ở `core:database`, `wz.kotlin.serialization`
chỉ áp dụng ở `core:network`. Khi 2 module này migrate vào `app` (TASK-002), `app` cần 2 plugin
này sẵn sàng. Thêm từ bây giờ để tách rủi ro "thêm plugin" khỏi rủi ro "di chuyển source" thành 2
bước kiểm chứng độc lập.

Không cần thêm gì khác vào `app/build.gradle.kts` ở Task này — các `implementation(project(":..."))`
hiện tại vẫn giữ nguyên cho tới khi module tương ứng migrate.

## 2. Wave-plan migrate (áp dụng cho TASK-002 → TASK-010)

Dependency graph thực tế giữa các module (đã xác nhận bằng cách đọc toàn bộ `build.gradle.kts`):

| Module | Phụ thuộc project() | Bị phụ thuộc bởi (ngoài `app`) |
|---|---|---|
| `core:common` | — | ui, network, datastore, database, remote-config, analytics, update, ads, billing, feature:splash, feature:onboarding, feature:home, feature:settings (13 module) |
| `core:designsystem` | — | ui |
| `core:ui` | common, designsystem | feature:splash, onboarding, home, settings |
| `core:network` | common | — |
| `core:datastore` | common | feature:splash, onboarding, home, settings |
| `core:database` | common | — |
| `core:remote-config` | common | ads |
| `core:analytics` | common | — |
| `core:update` | common | feature:settings |
| `core:ads` | common, remote-config | feature:splash |
| `core:billing` | common | — |
| `feature:splash` | common, ui, datastore, ads | — |
| `feature:onboarding` | common, ui, datastore | — |
| `feature:home` | common, ui, datastore | — |
| `feature:settings` | common, ui, datastore, update | — |

Nguyên tắc: một module M chỉ an toàn để migrate (copy source vào `app`, xoá
`implementation(project(":M"))` khỏi `app`) khi **không còn Gradle module nào khác (ngoài `app`)
còn khai báo `project(":M")`**. Thứ tự wave (đã tính đúng theo bảng trên):

- **Wave 1** (an toàn ngay sau TASK-001, không phụ thuộc lẫn nhau): `core:network`,
  `core:database`, `core:analytics`, `core:billing`, `feature:onboarding`, `feature:home`,
  `feature:settings`, `feature:splash` → TASK-002 đến TASK-005.
- **Wave 2** (an toàn sau khi toàn bộ 4 `feature/*` đã migrate ở Wave 1): `core:datastore`,
  `core:ui` (hết dependent ngoài `app`), `core:update` (hết dependent sau khi `feature:settings`
  xong), `core:ads` (hết dependent sau khi `feature:splash` xong) → TASK-006, TASK-007, TASK-008.
- **Wave 3** (an toàn sau Wave 2): `core:remote-config` (hết dependent sau khi `core:ads` xong),
  `core:designsystem` (hết dependent sau khi `core:ui` xong) → TASK-009.
- **Wave 4** (bắt buộc cuối cùng): `core:common` (chỉ còn `app` phụ thuộc sau khi toàn bộ Wave
  1-3 xong) → TASK-010.

Nếu Implementation Agent thấy một Task yêu cầu migrate module mà vẫn còn module khác (ngoài
`app`) khai báo `project(":module-đó")`, đây là dấu hiệu Task bị giao sai thứ tự — phải dừng lại
và báo Planning Agent, không tự ý migrate để "cho xong".

## 3. Bảng ánh xạ package đích

Theo ADR-001: **giữ nguyên package name hiện tại**, chỉ chuyển vị trí thư mục vật lý.

| Module nguồn | Package hiện tại | Đích trong `app` |
|---|---|---|
| `core/common` | `com.wz.base.common` | `app/src/main/java/com/wz/base/common/` |
| `core/designsystem` | (không có code, chỉ resource) | resource merge thẳng vào `app/src/main/res/` |
| `core/ui` | `com.wz.base.ui` | `app/src/main/java/com/wz/base/ui/` |
| `core/network` | `com.wz.base.network` | `app/src/main/java/com/wz/base/network/` |
| `core/datastore` | `com.wz.base.datastore` | `app/src/main/java/com/wz/base/datastore/` |
| `core/database` | `com.wz.base.database` | `app/src/main/java/com/wz/base/database/` |
| `core/remote-config` | `com.wz.base.remoteconfig` | `app/src/main/java/com/wz/base/remoteconfig/` |
| `core/analytics` | `com.wz.base.analytics` | `app/src/main/java/com/wz/base/analytics/` |
| `core/update` | `com.wz.base.update` | `app/src/main/java/com/wz/base/update/` |
| `core/ads` | `com.wz.base.ads` | `app/src/main/java/com/wz/base/ads/` |
| `core/billing` | `com.wz.base.billing` | `app/src/main/java/com/wz/base/billing/` |
| `feature/splash` | `com.wz.base.feature.splash` | `app/src/main/java/com/wz/base/feature/splash/` |
| `feature/onboarding` | `com.wz.base.feature.onboarding` | `app/src/main/java/com/wz/base/feature/onboarding/` |
| `feature/home` | `com.wz.base.feature.home` | `app/src/main/java/com/wz/base/feature/home/` |
| `feature/settings` | `com.wz.base.feature.settings` | `app/src/main/java/com/wz/base/feature/settings/` |

Sub-package `di/` (Hilt module) của từng module giữ nguyên vị trí tương đối (vd.
`com.wz.base.network.di.NetworkModule` → `app/.../network/di/NetworkModule.kt`).

## 4. Rủi ro kỹ thuật xuyên suốt — R-class & ViewBinding (áp dụng mọi Task migrate)

Mỗi module library hiện có `namespace` riêng (vd. `com.wz.base.feature.home`) → AGP sinh R-class
và ViewBinding-class riêng theo namespace đó (`com.wz.base.feature.home.R`,
`com.wz.base.feature.home.databinding.ActivityHomeBinding`), cho phép các file trong package đó
dùng `R.xxx`/`ActivityHomeBinding` KHÔNG cần import tường minh (Kotlin same-package resolution).
Sau khi merge vào `app` (namespace duy nhất `com.wz.base`), chỉ còn `com.wz.base.R` và
`com.wz.base.databinding.*`. Mọi file đã di chuyển nhưng vẫn giữ package cũ (vd.
`com.wz.base.feature.home`) sẽ KHÔNG còn tự resolve được `R`/`*Binding` → lỗi compile "unresolved
reference". **Bắt buộc** với mỗi file bị ảnh hưởng: thêm `import com.wz.base.R` và/hoặc
`import com.wz.base.databinding.<TênBinding>`. Đây là thay đổi cơ học bắt buộc để project compile
được, KHÔNG tính là thay đổi hành vi/business logic — được phép và bắt buộc trong phạm vi mọi Task
migrate từ TASK-002 trở đi.

## 5. Resource trùng tên đã phát hiện

`app_name` được khai cả ở `app/src/main/res/values/strings.xml` và
`feature/splash/src/main/res/values/strings.xml` (cùng giá trị `"Wz Base"`). Khi migrate
`feature:splash` (TASK-005), xoá dòng `<string name="app_name">` khỏi file strings.xml chuyển từ
`feature/splash` (giữ lại bản ở `app`, giá trị giống hệt nên không đổi hành vi). Không phát hiện
trùng tên nào khác trong `strings.xml`/`drawable`/`layout`/`menu` của toàn bộ 15 module.

## 6. `billing-library`

Không tồn tại như module Gradle (đã gỡ khỏi git từ trước, thay bằng dependency JitPack
`com.github.wzlibs:billing_library`, khai trong `gradle/libs.versions.toml` alias
`libs.billing.library`). Không có Task riêng cho việc này — `core:billing` (TASK-002) migrate
bình thường, chỉ dùng `billing_library` như một thư viện ngoài, không đổi.

---

# Checklist

- [ ] Đọc toàn bộ Task.
- [ ] Tạo branch.
- [ ] Thêm `id("wz.android.room")`, `id("wz.kotlin.serialization")` vào `app/build.gradle.kts`.
- [ ] Build thành công.
- [ ] Test thành công.
- [ ] Xác nhận bảng mapping/wave-plan ở trên khớp với source thực tế; báo cáo nếu lệch.
- [ ] Commit code.
- [ ] Tạo Pull Request.

---

# Branch

refactor/task-001-app-prep

---

# Pull Request

pull-requests/PR-001/

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew check
```

Kỳ vọng: cả hai lệnh PASS, không có module nào khác bị ảnh hưởng (diff chỉ trong
`app/build.gradle.kts` và tài liệu `docs/workflow/`).

---

# Deliverables

- `app/build.gradle.kts` đã thêm 2 plugin, build xanh.
- Xác nhận (bằng văn bản trong Implementation Report) rằng bảng mapping/wave-plan trong Task này
  đã được đối chiếu với source thực tế và không có sai lệch — hoặc liệt kê sai lệch phát hiện
  được để Planning Agent cập nhật tài liệu trước khi mở TASK-002.

---

# Risks

- Thêm `wz.android.room`/`wz.kotlin.serialization` vào `app` có thể kích hoạt KSP xử lý thêm
  trong `app` dù chưa có entity/`@Serializable` nào ở đó — rủi ro thấp (chỉ tăng nhẹ thời gian
  build), không ảnh hưởng hành vi vì chưa có code dùng.
- Nếu Implementation Agent nhầm lẫn migrate luôn source trong Task này (ngoài phạm vi) sẽ vi phạm
  wave-plan và có thể gây duplicate-class ở các Task sau — Out of Scope đã ghi rõ để tránh.

---

# Rollback consideration

Revert commit duy nhất (chỉ đổi 1 file cấu hình + tài liệu) — không có rủi ro dữ liệu, không có
migration script, rollback an toàn 100% bằng `git revert`.

---

# Implementation Report

Chỉ được cập nhật bởi Implementation Agent.

## Start Time

2026-08-05 10:50:00 (UTC+7)

## Completion Time

2026-08-05 11:10:00 (UTC+7)

## Branch

refactor/task-001-app-prep

## Commit

efffc46 — chore: prepare app gradle plugins for single-module migration (TASK-001)

## Build Result

PASS — `./gradlew clean assembleDebug` (BUILD SUCCESSFUL, 24s)

## Test Result

PASS — `./gradlew check` (BUILD SUCCESSFUL, 44s); `./gradlew testDebugUnitTest ktlintCheck detekt` (BUILD SUCCESSFUL)

## Files Changed

- `app/build.gradle.kts` — thêm `id("wz.android.room")`, `id("wz.kotlin.serialization")` vào khối `plugins {}`.
- `docs/workflow/tasks/TASK-001.md` — cập nhật Status → IN_REVIEW, Implementation Report, History.
- `docs/workflow/pull-requests/PR-001/PR-001.md` — tạo mới.

## Implementation Notes

- Chỉ sửa đúng 1 file cấu hình (`app/build.gradle.kts`) như Scope; không di chuyển/xoá bất kỳ file
  source nào ở `core/*`/`feature/*`, không sửa `settings.gradle.kts`, không đổi dependency version.
- Đã xác minh 2 convention plugin `wz.android.room` (`WzAndroidRoomConventionPlugin`) và
  `wz.kotlin.serialization` (`WzKotlinSerializationConventionPlugin`) được đăng ký trong
  `build-logic/convention/build.gradle.kts` trước khi thêm vào `app`.
- Build/test/lint/ktlint/detekt tất cả xanh sau khi thêm plugin. Không module nào khác bị ảnh hưởng
  (diff chỉ gồm file cấu hình + tài liệu workflow).

## Package Mapping & Wave-plan Verification

- Bảng ánh xạ package đích (mục Implementation Notes §3) đối chiếu với source thực tế: **khớp
  100%** với package hiện tại của từng module (`com.wz.base.common`, `.ui`, `.network`,
  `.datastore`, `.database`, `.remoteconfig`, `.analytics`, `.update`, `.ads`, `.billing`,
  `.feature.splash/onboarding/home/settings`), gồm cả sub-package `di/`.
- Wave-plan (mục Implementation Notes §2) đối chiếu với dependency graph thực tế (đọc toàn bộ
  `build.gradle.kts` của 15 module): **khớp** — thứ tự Wave 1→4 đúng nguyên tắc "module còn bị
  module khác (ngoài `app`) phụ thuộc thì migrate sau", `core:common` là module cuối cùng.
- **Sai lệch tài liệu cần Planning Agent cập nhật (đã báo cáo, không tự sửa vì tài liệu thuộc
  quyền Planning Agent):** bảng dependency trong Task ghi `core:common` "Bị phụ thuộc bởi (ngoài
  `app`): ui, network, datastore, database, remote-config, analytics, update, ads, billing (9
  module)" — nhưng theo reverse-dependency graph thực tế, `core:common` bị **13 module** phụ thuộc
  (9 module `core/*` kể trên **cộng thêm** cả 4 `feature/*`: splash, onboarding, home, settings).
  Sai lệch này **không làm thay đổi wave-plan** (thứ tự vẫn đúng vì `core:common` là module bị
  nhiều module nhất phụ thuộc → migrate cuối cùng), chỉ cần cập nhật số liệu/liệt kê trong bảng
  cho chính xác trước khi mở TASK-002.

## Notes

- `docs/workflow/WORKFLOW.md` có một thay đổi ngoài Task này đang nằm trong working tree (không
  thuộc commit của TASK-001) — để nguyên cho Planning Agent/người dùng xử lý.
- Theo WORKFLOW.md §3, đã dừng lại đúng chỗ: không tự tạo Task mới, không tự approve/merge, không
  tự sửa tài liệu Planning Agent sở hữu khi phát hiện sai lệch tài liệu.

---

# Review Result

APPROVED — xem `docs/workflow/pull-requests/PR-001/review-001.md` (Review #1, 2026-08-05 11:01).
Build (`clean assembleDebug`) và `check` verify độc lập bởi Planning Agent: PASS. 1 Review Item
Minor (RI-1: sai lệch số liệu dependency của `core:common` trong bảng Implementation Notes) —
không chặn merge, Planning Agent tự sửa trực tiếp trong bước cập nhật tài liệu sau merge.

---

# Merge Result

MERGED — merge commit `c39d553` vào `master`, 2026-08-05 11:05 (UTC+7). Chi tiết:
`docs/workflow/pull-requests/PR-001/merge-report.md`.

---

# History

TODO → READY (2026-08-05, Planning Agent)

READY → IN_PROGRESS (2026-08-05, Implementation Agent)

IN_PROGRESS → IN_REVIEW (2026-08-05, Implementation Agent)

IN_REVIEW → APPROVED (2026-08-05, Planning Agent — Review #1 APPROVED)

APPROVED → MERGED → DONE (2026-08-05, Planning Agent — merge commit `c39d553`)
