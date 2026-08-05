# TASK-003: Migrate `feature:onboarding` + `feature:home`

Priority: P1 · Depends on: TASK-001

---

# Objective

Di chuyển toàn bộ source, resource, manifest của `feature:onboarding` và `feature:home` vào
`app`, giữ nguyên hành vi. Đây là Task đầu tiên va chạm thật với rủi ro R-class/ViewBinding (xem
TASK-001 mục 3).

---

# Scope

- Di chuyển source + test 2 module vào `app` (package không đổi).
- Di chuyển resource: layout, `values/strings.xml` (merge, không trùng tên).
- Merge `AndroidManifest.xml`: thêm 2 activity `exported="false"`, dùng đường dẫn đầy đủ
  (`.feature.onboarding.OnboardingActivity`, `.feature.home.HomeActivity`) vì package khác
  namespace `com.wz.base` của manifest gộp.
- Sửa import `R`/`*Binding` ở mọi file dùng không qualify (theo TASK-001 mục 3).
- `app/build.gradle.kts`: xoá 2 dòng `project(...)`; thêm `androidx-viewpager2` nếu `app` chưa có.

---

# Out of Scope

- Không đụng `feature:settings`, `feature:splash`, bất kỳ `core:*` nào.
- Không đổi luồng `Splash → LanguageSelection → Onboarding → Home`, không đổi `onboarding_done`
  key, không đổi UI/text.
- Không xoá module cũ khỏi `settings.gradle.kts`.

---

# Acceptance Criteria

- Build/test PASS.
- Luồng first-launch đúng `Splash → LanguageSelection → Onboarding → Home`; đã onboard đi thẳng
  `Splash → Home`.
- `HomeActivity` toolbar menu "Settings" mở được `SettingsActivity`.
- Không còn `project(":feature:onboarding")`/`project(":feature:home")` trong
  `app/build.gradle.kts`. Module cũ vẫn còn trên đĩa.

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew check
```

Thủ công: cài app, xoá data, mở app → xác nhận luồng first-launch và luồng đã onboard.

---

# Log

Task DONE trước khi áp dụng quy trình workflow rút gọn — xem `git log --grep TASK-003` /
`git show 28b12f4` để biết chi tiết triển khai/review/merge (31 test PASS, review APPROVED; phát
hiện thêm rủi ro `MissingTranslation` khi merge resource vào `app` — xử lý bằng
`translatable="false"`, xem TASK-005 để biết cách áp dụng lại).
