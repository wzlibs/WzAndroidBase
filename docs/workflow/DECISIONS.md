# Architecture Decisions (ADR)

## Purpose

Tài liệu này lưu lại các quyết định kiến trúc của dự án.

Mỗi quyết định chỉ được tạo khi đã được thống nhất hoặc sau khi một Task liên quan được merge.

Mục tiêu:

- Giúp mọi Agent hiểu định hướng của dự án.
- Tránh đưa ra các quyết định mâu thuẫn trong tương lai.
- Lưu lại lý do của từng thay đổi kiến trúc.
- Hỗ trợ review và bảo trì lâu dài.

---

# Decision Format

Mỗi quyết định phải có cấu trúc sau:

## ADR-XXX

### Title

Tên ngắn gọn của quyết định.

### Status

Một trong các trạng thái:

- PROPOSED
- ACCEPTED
- SUPERSEDED
- DEPRECATED

### Date

Ngày tạo quyết định.

### Context

Bối cảnh dẫn đến quyết định.

Ví dụ:

- Build quá chậm.
- AI khó hiểu cấu trúc project.
- Module phụ thuộc lẫn nhau.
- Cần tối ưu khả năng bảo trì.

### Decision

Quyết định được đưa ra.

Mô tả rõ:

- Chọn giải pháp nào.
- Không chọn giải pháp nào.
- Phạm vi ảnh hưởng.

### Consequences

Ảnh hưởng của quyết định.

Bao gồm:

Ưu điểm

- ...

Nhược điểm

- ...

Rủi ro

- ...

### Notes

Tham chiếu commit/Task cụ thể nếu cần (chỉ khi thêm thông tin git log chưa thể hiện sẵn), cùng
thông tin bổ sung khác nếu có.

---

# Rules

Planning Agent chịu trách nhiệm:

- Tạo ADR mới khi cần.
- Cập nhật trạng thái ADR.

Implementation Agent:

- Phải đọc toàn bộ ADR trước khi triển khai.
- Không được tự tạo hoặc sửa ADR.
- Nếu phát hiện task hiện tại mâu thuẫn với ADR, phải dừng lại và báo cáo.

---

# Current Decisions

## ADR-001

### Title

Chuyển kiến trúc từ multi-module (17 module Gradle) sang gần như single-module (`app`)

### Status

ACCEPTED

### Date

2026-08-05

### Context

- Dự án hiện có 17 module Gradle: `app`, 11 module `core/*`, 4 module `feature/*`, và
  build-included `build-logic`. `billing-library` từng là submodule cục bộ nhưng đã bị gỡ khỏi
  git trước đó (xem `docs/PROJECT_STATUS.md`), hiện chỉ còn là dependency JitPack
  `com.github.wzlibs:billing_library` — không còn tồn tại như một module cần migrate.
- Tổng khối lượng source thực tế rất nhỏ (~70 file Kotlin/XML/test cho toàn bộ business logic),
  không tương xứng với chi phí duy trì 16 file `build.gradle.kts`, 16 `AndroidManifest.xml`,
  16 namespace/R-class/BuildConfig riêng biệt.
- Dự án là app đơn (không có multi-app/white-label, không dùng dynamic feature delivery, không
  publish module ra ngoài). Ranh giới module hiện tại không phục vụ mục tiêu build song song hay
  tái sử dụng — chỉ tạo thêm ma sát khi điều hướng codebase (đặc biệt với AI agent).
- `docs/PROJECT_STATUS.md` (mục "Thay đổi sau base v1") đã ghi nhận xu hướng "gom dần code về
  `:app`" (màn `LanguageSelection` được đặt thẳng trong `:app` thay vì tạo module mới) — quyết
  định này chính thức hoá và mở rộng xu hướng đó cho toàn bộ codebase.
- Người dùng (product owner) đã yêu cầu trực tiếp việc chuyển sang single-module với phạm vi và
  ràng buộc rõ ràng (không đổi hành vi, không đổi applicationId, migrate từng bước có kiểm chứng).

### Decision

- Chuyển toàn bộ source code, resource và cấu hình Gradle cần thiết của các module nghiệp vụ
  (`core/*`, `feature/*`) vào module `app`, tổ chức lại thành package rõ ràng bên trong
  `app/src/main/java/com/wz/base/...`.
- **Giữ nguyên tên package hiện có** của từng module khi di chuyển (`com.wz.base.common`,
  `.ui`, `.network`, `.datastore`, `.database`, `.remoteconfig`, `.analytics`, `.update`,
  `.ads`, `.billing`, `.feature.splash/onboarding/home/settings`) thay vì đổi sang nhóm
  `data.database` / `data.network` / `data.datastore` như gợi ý minh hoạ ban đầu trong yêu cầu.
  Lý do: các package hiện tại đã tách bạch theo domain, không trùng nhau, và việc merge module
  đã buộc phải sửa import cho **toàn bộ file dùng R-class/ViewBinding không qualify** (xem chi
  tiết rủi ro ở TASK-001); đổi tên package cùng lúc sẽ nhân đôi diện thay đổi & rủi ro mà không
  mang lại lợi ích hành vi. Việc nhóm lại package theo `data/*` có thể cân nhắc như task dọn dẹp
  cosmetic **riêng biệt, sau khi** single-module đã ổn định — không nằm trong phạm vi đợt này.
- **Thứ tự migrate xác nhận theo dependency graph thực tế, KHÔNG theo thứ tự tham khảo trong yêu
  cầu ban đầu.** Ràng buộc bắt buộc "không được để class/resource trùng nhau gây conflict" +
  "không xoá module ngay sau khi chuyển" buộc phải merge theo thứ tự **top-down**: module nào
  đang có **nhiều Gradle module khác phụ thuộc vào nó nhất phải merge SAU CÙNG**, không phải đầu
  tiên. Cụ thể: `core:common` hiện bị 13 module khác phụ thuộc trực tiếp (9 `core/*` + 4
  `feature/*`), cộng `app` là 14 — nếu merge trước,
  các module chưa migrate (vd. `core:ui`) vẫn phải giữ nguyên `project(":core:common")`, khiến
  class của `common` vừa được compile trực tiếp trong `app` vừa lọt vào classpath của `app` theo
  đường transitively qua `core:ui` → trùng class, build vỡ. Thứ tự an toàn là: migrate trước các
  module chỉ còn duy nhất `app` phụ thuộc (feature/* độc lập, core infra không ai dùng), sau đó
  các module chỉ còn `app` phụ thuộc *sau khi* các dependent của nó đã migrate, và merge
  `core:common`/`core:designsystem` sau cùng. Chi tiết wave-plan đầy đủ nằm trong TASK-001.
- Giữ lại `build-logic` và toàn bộ convention plugin hiện có (`wz.android.application`,
  `wz.android.hilt`, `wz.android.room`, `wz.kotlin.serialization`). Các plugin này chuẩn hoá
  compileSdk/minSdk/compileOptions/Hilt/Room/Serialization và **vẫn hữu ích cho một module đơn** —
  không tồn tại chỉ để phục vụ multi-module. `app` áp dụng thêm `wz.android.room` và
  `wz.kotlin.serialization` (trước đây chỉ `core:database`/`core:network` dùng).
- **Plugin `wz.android.library` đã bị XOÁ (TASK-011):** sau khi toàn bộ module `library` đã migrate
  vào `app` (chỉ còn `app` là `application`), plugin này không còn consumer nào. Đã xoá
  `WzAndroidLibraryConventionPlugin.kt` + đăng ký `androidLibrary` trong
  `build-logic/convention/build.gradle.kts`. `build-logic` giữ nguyên (vẫn cần cho các convention
  plugin còn lại). Không xoá version catalog alias `android-library` (plugin AGP) vì root
  `build.gradle.kts` còn `alias(libs.plugins.android.library) apply false` — nếu sau này cần tách
  module library, khôi phục lại bằng cách tái tạo plugin từ lịch sử git.
- Chỉ xoá module cũ (thư mục + entry `settings.gradle.kts` + dependency `project(...)`) trong
  task cleanup cuối cùng, sau khi toàn bộ source đã migrate và build/test toàn project xanh.
- Không đổi `applicationId`, package public bên ngoài (`com.wz.base` namespace của `app`), UI,
  business logic, API contract, database schema, DataStore key, Firebase Analytics event, Remote
  Config key, navigation behavior, billing product ID, ads configuration, deep link, intent
  filter, permission, minSdk/targetSdk/compileSdk, versionCode/versionName.

### Consequences

**Ưu điểm**

- Giảm 16 file `build.gradle.kts`/`AndroidManifest.xml` xuống chỉ còn của `app`; giảm số lượng
  namespace/R-class/BuildConfig trùng lặp (hiện có tới 15 R-class + 15 BuildConfig class riêng
  cho một app duy nhất).
- Giảm ma sát điều hướng codebase cho AI agent và dev mới — không cần nhớ ranh giới module để
  biết "class X nằm ở module nào, có được phép import không".
- Giảm thời gian cấu hình Gradle (sync, `:module:build.gradle.kts` boilerplate) khi thêm tính
  năng mới trong một app quy mô nhỏ/vừa như hiện tại.
- Tổ chức package rõ ràng bên trong `app` vẫn giữ được ranh giới logic (common/ui/network/...../
  feature/*) — chỉ mất ranh giới build-time, không mất ranh giới đọc-hiểu code.

**Nhược điểm**

- Mất khả năng Gradle **ép buộc** chiều phụ thuộc (`core` không được phụ thuộc `feature`/`app`)
  bằng compile-time boundary; sau migrate, ràng buộc này chỉ còn là quy ước (AGENTS.md + code
  review), không còn được build tool chặn cứng.
- Mất khả năng build/test song song theo module (Gradle configuration cache & incremental build
  theo module); với 1 module lớn, build time có thể tăng dần khi codebase phình to trong tương
  lai.
- Khó tách lại module nếu sau này cần multi-app / white-label / dynamic feature delivery — phải
  làm ngược lại toàn bộ công sức của đợt refactor này.

**Rủi ro**

- R-class và ViewBinding-class hiện được sinh riêng theo namespace từng module (vd.
  `com.wz.base.feature.home.R`, `com.wz.base.feature.home.databinding.ActivityHomeBinding`). Sau
  khi merge, chỉ còn một R-class/databinding-package duy nhất theo namespace `com.wz.base` của
  `app`. Mọi file dùng `R.xxx`/`*Binding` không qualify trong package khác `com.wz.base` (gần như
  toàn bộ Activity/Fragment/Adapter hiện tại) sẽ lỗi compile "unresolved reference" cho tới khi
  thêm `import com.wz.base.R` / `import com.wz.base.databinding.XxxBinding`. Đây là rủi ro kỹ
  thuật lớn nhất và không thể tránh — phải xử lý ở từng task migrate, được coi là thay đổi cơ học
  bắt buộc (không phải thay đổi hành vi).
- Trùng resource: `app_name` hiện được khai cả ở `app/src/main/res/values/strings.xml` và
  `feature/splash/src/main/res/values/strings.xml` (cùng giá trị "Wz Base") — phải dedupe khi
  merge `feature/splash`, nếu không AAPT sẽ báo lỗi resource trùng tên trong cùng module.
  Không phát hiện trùng resource nào khác (đã rà soát toàn bộ `strings.xml`, `drawable`,
  `layout`, `menu` của các module).
- Nếu migrate sai thứ tự (theo gợi ý ban đầu thay vì dependency graph thực tế) sẽ gây duplicate
  class error giữa module cũ và source vừa copy vào `app` — xem giải thích ở mục Decision.

### Notes

- `billing-library` không còn là module trong `settings.gradle.kts`/thư mục repo — đã được thay
  bằng dependency JitPack `com.github.wzlibs:billing_library:v1.0.0` từ trước đợt refactor này
  (xem `docs/PROJECT_STATUS.md`). Vì vậy backlog của đợt này **không có task "migrate
  billing-library"** — chỉ có task migrate `core/billing` (module Gradle thật sự tồn tại, dùng
  `billing_library` như một thư viện ngoài, không đổi).
- ~~Phát hiện `docs/refactor/REFACTOR-INSTRUCTIONS.md` trỏ tới một bộ tài liệu khác
  (`docs/refactor/00-current-architecture.md`, `01-target-architecture.md`,
  `02-migration-plan.md`, `PROGRESS.md`, `docs/refactor/tasks/`) mô tả cùng mục tiêu migrate
  nhưng dùng quy trình/thư mục khác với `docs/workflow/`. Các file đó chưa tồn tại (chỉ có
  `REFACTOR-INSTRUCTIONS.md`).~~ **Đã giải quyết (2026-08-05):** người dùng xác nhận xoá
  `docs/refactor/REFACTOR-INSTRUCTIONS.md` (không có tài liệu nào khác trong `docs/refactor/`
  từng được tạo, thư mục đã trống sau khi xoá). `docs/workflow/` là nguồn chân lý duy nhất cho
  toàn bộ đợt refactor — không còn quy trình song song nào khác trong repo.

### Điều kiện xem xét lại quyết định

Xem xét tách lại module (một phần hoặc toàn bộ) nếu xảy ra một trong các điều kiện sau:

- Cần phát hành nhiều app (white-label/multi-brand) dùng chung phần lớn code.
- Cần dynamic feature delivery (Play Feature Delivery) cho một phần chức năng.
- Team phát triển lớn lên đáng kể, cần build/test song song theo ranh giới sở hữu rõ ràng.
- Build time của `app` tăng vượt ngưỡng chấp nhận được so với lợi ích đơn giản hoá hiện tại.