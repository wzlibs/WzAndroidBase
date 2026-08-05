# TASK-001: Phân tích dependency graph + chuẩn bị Gradle cho `app`

Priority: P0 · Depends on: —

---

# Objective

Chuẩn bị module `app` về mặt cấu hình Gradle để nhận source code từ các module `core/*`/
`feature/*` ở các Task tiếp theo (không di chuyển source code trong Task này), và chốt lại thứ tự
migrate an toàn + bảng ánh xạ package đích để mọi Task sau dùng chung một tài liệu tham chiếu.

---

# Scope

- `app/build.gradle.kts` — thêm plugin `wz.android.room`, `wz.kotlin.serialization` (không xoá
  bất kỳ `implementation(project(":..."))` nào).

---

# Out of Scope

- Không di chuyển source/resource nào từ `core/*`/`feature/*` vào `app`, không xoá module nào,
  không sửa `settings.gradle.kts`, không đổi business logic/UI/navigation/schema, không nâng cấp
  dependency version.

---

# Acceptance Criteria

- `app/build.gradle.kts` áp dụng thêm `id("wz.android.room")` và `id("wz.kotlin.serialization")`
  không gây lỗi build.
- `./gradlew clean assembleDebug` và `./gradlew check` PASS.
- Không có file source nào bị di chuyển/xoá.
- Bảng mapping/wave-plan dưới đây khớp với source thực tế.

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew check
```

---

# Ghi chú kỹ thuật dùng chung cho toàn bộ đợt migrate

Đây là tài liệu tham chiếu cho TASK-002 → TASK-010 — không sửa trừ khi phát hiện sai lệch.

## 1. Wave-plan migrate

Dependency graph thực tế giữa các module:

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

Nguyên tắc: module M chỉ an toàn migrate khi không còn Gradle module nào khác (ngoài `app`) khai
`project(":M")` — tránh duplicate-class giữa source vừa copy vào `app` và class lọt vào transitively
qua module cũ chưa migrate.

- **Wave 1**: `core:network`, `core:database`, `core:analytics`, `core:billing`,
  `feature:onboarding`, `feature:home`, `feature:settings`, `feature:splash` → TASK-002..005.
- **Wave 2** (sau khi 4 `feature/*` migrate xong): `core:datastore`, `core:ui`, `core:update`,
  `core:ads` → TASK-006..008.
- **Wave 3** (sau Wave 2): `core:remote-config`, `core:designsystem` → TASK-009.
- **Wave 4** (bắt buộc cuối cùng): `core:common` → TASK-010.

## 2. Bảng ánh xạ package đích

Giữ nguyên package name hiện tại, chỉ chuyển vị trí thư mục vật lý:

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

## 3. Rủi ro kỹ thuật xuyên suốt — R-class & ViewBinding

Sau khi merge vào `app` (namespace duy nhất `com.wz.base`), chỉ còn `com.wz.base.R` và
`com.wz.base.databinding.*`. Mọi file di chuyển nhưng vẫn giữ package cũ (vd.
`com.wz.base.feature.home`) sẽ KHÔNG còn tự resolve được `R`/`*Binding` không qualify → lỗi
compile "unresolved reference". Bắt buộc thêm `import com.wz.base.R` và/hoặc
`import com.wz.base.databinding.<TênBinding>` ở mỗi file bị ảnh hưởng — đây là thay đổi cơ học bắt
buộc để compile, không tính là thay đổi hành vi.

## 4. Resource trùng tên

`app_name` khai cả ở `app/src/main/res/values/strings.xml` và
`feature/splash/src/main/res/values/strings.xml` (cùng giá trị `"Wz Base"`). Khi migrate
`feature:splash`, xoá dòng trùng, giữ bản ở `app`. Không phát hiện trùng tên nào khác.

## 5. `billing-library`

Không tồn tại như module Gradle (đã thay bằng dependency JitPack
`com.github.wzlibs:billing_library`, alias `libs.billing.library`). `core:billing` migrate bình
thường như một module dùng thư viện ngoài.

---

# Log

Task DONE trước khi áp dụng quy trình workflow rút gọn — xem `git log --grep TASK-001` /
`git show c39d553` để biết chi tiết triển khai/review/merge (build/test PASS, review APPROVED).
