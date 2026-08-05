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

READY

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

---

# Review Result

Chỉ được cập nhật bởi Planning Agent.

---

# Merge Result

Chỉ được cập nhật sau khi Merge.

---

# History

TODO (2026-08-05, Planning Agent)

TODO → READY (2026-08-05, Planning Agent — TASK-001 MERGED/DONE)
