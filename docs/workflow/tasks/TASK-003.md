# Task

## Basic Information

### Task ID

TASK-003

### Title

Migrate `feature:onboarding` + `feature:home`

### Type

refactor

### Priority

P1

### Sprint

SPRINT-003

### Status

DONE

### Assignee

Implementation Agent

---

# Objective

Di chuyển toàn bộ source, resource, manifest của `feature:onboarding` và `feature:home` vào
`app`, giữ nguyên hành vi. Đây là bước đầu tiên có va chạm thật với rủi ro R-class/ViewBinding mô
tả ở TASK-001 mục 4 — dùng làm "phép thử" cho pattern sẽ lặp lại ở TASK-004/005.

---

# Background

Cả 2 module này thuộc Wave 1 (chỉ `app` phụ thuộc `project(":feature:onboarding")` /
`project(":feature:home")`, không module nào khác phụ thuộc chúng), độc lập với nhau, đều phụ
thuộc `core:common`/`core:ui`/`core:datastore` (giữ nguyên là module riêng, chưa migrate — không
sao vì `app` vẫn khai `project(":core:ui")` bình thường). Gộp chung Task vì cùng mức độ rủi ro
thấp, không phải launcher activity, không đụng ads/billing.

---

# Scope

- Di chuyển source:
  - `feature/onboarding/src/main/java/com/wz/base/feature/onboarding/**` →
    `app/src/main/java/com/wz/base/feature/onboarding/**`
  - `feature/home/src/main/java/com/wz/base/feature/home/**` →
    `app/src/main/java/com/wz/base/feature/home/**`
  - Test tương ứng → `app/src/test/java/...`
- Di chuyển resource:
  - `feature/onboarding/src/main/res/**` → `app/src/main/res/**` (layout `activity_onboarding.xml`,
    `item_onboarding_page.xml`; `values/strings.xml` — merge từng `<string>` vào
    `app/src/main/res/values/strings.xml`, không có tên trùng theo rà soát ở TASK-001).
  - `feature/home/src/main/res/**` → `app/src/main/res/**` (layout `activity_home.xml`, menu
    `home_toolbar_menu.xml`, `values/strings.xml` merge tương tự).
- Merge `AndroidManifest.xml`: thêm `<activity android:name=".feature.onboarding.OnboardingActivity" android:exported="false" />`
  và `<activity android:name=".feature.home.HomeActivity" android:exported="false" />` vào
  `<application>` trong `app/src/main/AndroidManifest.xml` (giữ đúng `exported="false"` như hiện
  tại). **Lưu ý:** vì package đã đổi vị trí vật lý nhưng package name giữ nguyên
  (`com.wz.base.feature.home`), attribute `android:name` phải dùng **đường dẫn đầy đủ**
  (`.feature.home.HomeActivity`, không phải `.HomeActivity`) vì package của Activity khác với
  namespace `com.wz.base` của manifest gộp.
- Cập nhật import trong 2 module: mọi file dùng `R.xxx`/`*Binding` không qualify → thêm
  `import com.wz.base.R` / `import com.wz.base.databinding.ActivityOnboardingBinding` /
  `ActivityHomeBinding` / `ItemOnboardingPageBinding` / `ItemHomeXxxBinding` theo đúng tên
  binding sinh ra từ layout.
- `app/build.gradle.kts`: xoá `implementation(project(":feature:onboarding"))`,
  `implementation(project(":feature:home"))`; thêm trực tiếp dependency riêng của 2 module nếu
  `app` chưa có (`androidx-viewpager2` cho onboarding — kiểm tra vì `app` hiện chưa khai; các
  dependency khác như `appcompat`/`fragment-ktx`/`material`/`recyclerview` đã có sẵn ở `app`).
- Cập nhật `AppNavigator.kt` (đã nằm trong `app`): import `OnboardingActivity`/`HomeActivity` vẫn
  trỏ đúng package cũ, không cần đổi vì package name không đổi — chỉ xác nhận vẫn compile.

---

# Out of Scope

- Không đụng `feature:settings`, `feature:splash`, bất kỳ `core:*` nào.
- Không đổi luồng `Splash → LanguageSelection → Onboarding → Home`, không đổi
  `onboarding_done` key, không đổi UI/text.
- Không xoá module `feature/onboarding`, `feature/home` khỏi `settings.gradle.kts`.

---

# Dependencies

- TASK-001 (DONE).

---

# Acceptance Criteria

- Build/test PASS như mục Verification.
- App cài được, luồng first-launch (chưa onboard) đi đúng
  `Splash → LanguageSelection → Onboarding (3 trang, Skip/Get started) → Home`; luồng đã onboard
  đi thẳng `Splash → Home` — kiểm tra thủ công trên emulator/thiết bị.
- `HomeActivity` toolbar menu "Settings" vẫn mở được `SettingsActivity`.
- Không còn `project(":feature:onboarding")`/`project(":feature:home")` trong
  `app/build.gradle.kts`.
- 2 module cũ vẫn còn trên đĩa, không bị xoá.

---

# Implementation Notes

- Danh sách file cần thêm import `R`/`*Binding` dự kiến (xác nhận lại khi implement, có thể phát
  sinh thêm do compiler báo lỗi):
  - `OnboardingActivity.kt`, `OnboardingPagerAdapter.kt` (dùng `R.layout.item_onboarding_page`
    qua `LayoutInflater`, `ItemOnboardingPageBinding`)
  - `HomeActivity.kt` (đã xác nhận dùng `R.menu.home_toolbar_menu` không qualify,
    `ActivityHomeBinding`)
- `OnboardingViewModel`/`HomeViewModel` không có resource reference — không cần đổi import.
- Cách làm khuyến nghị: build trước (`./gradlew :app:compileDebugKotlin`), dùng danh sách lỗi
  "unresolved reference: R" / "unresolved reference: ActivityXxxBinding" để xác định chính xác
  từng file cần sửa, tránh bỏ sót.

---

# Checklist

- [ ] Đọc toàn bộ Task.
- [ ] Tạo branch.
- [ ] Di chuyển source + resource 2 module.
- [ ] Merge AndroidManifest.
- [ ] Sửa import R/ViewBinding theo lỗi compiler.
- [ ] Cập nhật `app/build.gradle.kts`.
- [ ] Build thành công.
- [ ] Test thành công.
- [ ] Smoke test thủ công luồng onboarding + home.
- [ ] Commit code.
- [ ] Tạo Pull Request.

---

# Branch

refactor/task-003-migrate-onboarding-home

---

# Pull Request

pull-requests/PR-003/

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew check
```

Thủ công: cài `app-debug.apk`, xoá data app, mở app → xác nhận luồng first-launch và luồng đã
onboard như Acceptance Criteria.

---

# Deliverables

- Source + resource `feature:onboarding`, `feature:home` trong `app`.
- `AndroidManifest.xml` gộp đã có 2 activity mới.
- Test tương ứng trong `app/src/test`.
- Implementation Report ghi rõ danh sách file đã sửa import R/ViewBinding.

---

# Risks

- Sai `android:name` trong manifest (thiếu prefix package đầy đủ) → app crash "class not found"
  khi mở màn hình tương ứng — đã ghi rõ cách xử lý ở Scope.
- Bỏ sót 1 file cần import R/ViewBinding → lỗi compile ngay lập tức, dễ phát hiện, không phải
  rủi ro runtime âm thầm.
- Merge nhầm/sai string resource giữa 2 module (trùng tên) — đã rà soát ở TASK-001, không phát
  hiện trùng giữa onboarding/home.

---

# Rollback consideration

Revert PR-003; 2 module cũ (`feature/onboarding`, `feature/home`) vẫn nguyên trên đĩa và có thể
được `app` phụ thuộc lại ngay bằng cách khôi phục dòng `project(...)` đã xoá.

---

# Implementation Report

Chỉ được cập nhật bởi Implementation Agent.

## Start Time

2026-08-05 12:00:00 (UTC+7)

## Completion Time

2026-08-05 12:40:00 (UTC+7)

## Branch

refactor/task-003-migrate-onboarding-home

## Commit

4b622f8 — refactor: migrate feature onboarding+home into app (TASK-003)

## Build Result

PASS — `./gradlew clean assembleDebug` (BUILD SUCCESSFUL, 20s)

## Test Result

PASS — `./gradlew :app:testDebugUnitTest` (31 tests: 4 OnboardingViewModel + 1 HomeViewModel mới, cộng 26 test trước đó); `./gradlew check` PASS; `./gradlew testDebugUnitTest ktlintCheck detekt` PASS.

## Files Changed

Source di chuyển (5 file, `git mv`):

- `app/src/main/java/com/wz/base/feature/onboarding/{OnboardingActivity,OnboardingPagerAdapter,OnboardingViewModel}.kt`
- `app/src/main/java/com/wz/base/feature/home/{HomeActivity,HomeViewModel}.kt`

Resource di chuyển (4 file, `git mv`):

- `app/src/main/res/layout/{activity_onboarding,item_onboarding_page,activity_home}.xml`
- `app/src/main/res/menu/home_toolbar_menu.xml`

Test di chuyển (2 file, `git mv`):

- `app/src/test/java/com/wz/base/feature/onboarding/OnboardingViewModelTest.kt`
- `app/src/test/java/com/wz/base/feature/home/HomeViewModelTest.kt`

Sửa import (3 file — R/ViewBinding theo rủi ro TASK-001 mục 4):

- `OnboardingActivity.kt`: thêm `import com.wz.base.R`, đổi binding import →
  `com.wz.base.databinding.ActivityOnboardingBinding`
- `OnboardingPagerAdapter.kt`: thêm `import com.wz.base.R`, đổi →
  `com.wz.base.databinding.ItemOnboardingPageBinding`
- `HomeActivity.kt`: thêm `import com.wz.base.R`, đổi →
  `com.wz.base.databinding.ActivityHomeBinding`

Manifest + strings + Gradle:

- `app/src/main/AndroidManifest.xml`: thêm 2 activity với đường dẫn đầy đủ
  `.feature.onboarding.OnboardingActivity`, `.feature.home.HomeActivity` (`exported="false"`).
- `app/src/main/res/values/strings.xml`: merge 11 string của 2 module (9 onboarding + 2 home),
  đánh dấu `translatable="false"` (lý do ở mục Notes).
- `app/build.gradle.kts`: xoá `implementation(project(":feature:onboarding"))`,
  `implementation(project(":feature:home"))`; thêm `libs.androidx.viewpager2`.
- `docs/workflow/tasks/TASK-003.md` — Status → IN_REVIEW, Implementation Report, History.
- `docs/workflow/pull-requests/PR-003/PR-003.md` — tạo mới.

## Implementation Notes

- Đây là Task đầu tiên áp dụng pattern sửa import R/ViewBinding. Phương pháp theo khuyến nghị của
  Task: `./gradlew :app:compileDebugKotlin` → đọc lỗi "unresolved reference" → sửa import. Chỉ có
  3 file bị ảnh hưởng (đúng danh sách dự kiến trong Task), các file còn lại không có resource
  reference. Sau khi sửa, build xanh.
- Manifest: vì package Activity khác namespace `com.wz.base` của manifest gộp, dùng đường dẫn đầy
  đủ `.feature.onboarding.OnboardingActivity` / `.feature.home.HomeActivity` (đúng Scope).
- Dependency: `app` đã có sẵn mọi dependency của 2 module trừ `viewpager2` (chỉ onboarding dùng) —
  thêm `libs.androidx.viewpager2`. Không thêm thừa dependency nào khác.
- `AppNavigator.kt` (trong `app`) import `com.wz.base.feature.home.HomeActivity` /
  `com.wz.base.feature.onboarding.OnboardingActivity` — package name không đổi nên vẫn compile.
- 2 module cũ vẫn còn trên đĩa (chỉ còn `build.gradle.kts`), `settings.gradle.kts` không đổi.
- Smoke test thủ công (luồng first-launch, toolbar Settings) không chạy được trong CLI — cần
  Planning Agent/người dùng xác nhận trên device/emulator.

## Notes — `translatable="false"` trên string mới

- App dùng `resConfigs("en", "vi")`; khi merge 11 string của 2 module (vốn chỉ có bản English,
  không có `values-vi`) vào `app`, lint báo `MissingTranslation` cho locale `vi` và làm
  `check` FAIL.
- Không thêm bản dịch vi vì điều đó ĐỔI hành vi hiện tại (vi user đang thấy tiếng Anh cho các
  string này vì module cũ không có `values-vi`). Đánh `translatable="false"` giữ nguyên hành vi và
  cho lint qua. Nếu sau này muốn dịch onboarding/home sang tiếng Việt, làm ở Task riêng.
- Đây là phát hiện ngoài danh sách dự kiến của Task (Task chỉ dự kiến rủi ro trùng tên, không phải
  MissingTranslation) — ghi nhận để Planning Agent cập nhật tài liệu nếu cần.

---

# Review Result

APPROVED — xem `docs/workflow/pull-requests/PR-003/review-001.md` (Review #1, 2026-08-05 13:00).
Build/`check`/`:app:testDebugUnitTest` verify độc lập bởi Planning Agent: PASS (31 test, đếm lại
khớp báo cáo). RI-1 (Suggestion, `translatable="false"` cho string mới merge — ngoài Scope gốc
nhưng đúng đắn để tránh lint `MissingTranslation`, không đổi hành vi runtime) Accepted. Đã bổ
sung ghi chú phòng ngừa rủi ro tương tự vào TASK-005.

---

# Merge Result

MERGED — merge commit `28b12f4` vào `master`, 2026-08-05 13:10 (UTC+7). Chi tiết:
`docs/workflow/pull-requests/PR-003/merge-report.md`.

---

# History

TODO (2026-08-05, Planning Agent)

TODO → READY (2026-08-05, Planning Agent — TASK-001 MERGED/DONE)

READY → IN_PROGRESS (2026-08-05, Implementation Agent)

IN_PROGRESS → IN_REVIEW (2026-08-05, Implementation Agent)

IN_REVIEW → APPROVED (2026-08-05, Planning Agent — Review #1 APPROVED)

APPROVED → MERGED → DONE (2026-08-05, Planning Agent — merge commit `28b12f4`)
