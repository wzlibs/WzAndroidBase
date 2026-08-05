# TASK-005: Migrate `feature:splash` (launcher activity)

Priority: P1 · Depends on: TASK-001

---

# Objective

Di chuyển toàn bộ source, resource, manifest của `feature:splash` vào `app`, giữ nguyên hành vi
splash + interstitial ad timing (5s min / 8s max). Đây là **launcher activity** — rủi ro cao nhất
trong Wave 1 nếu sai sót (app không mở được).

---

# Scope

- Di chuyển source + test vào `app`.
- Di chuyển resource: `drawable/ic_splash_logo.xml`, layout, `values/strings.xml` (dedupe
  `app_name` trùng theo TASK-001 mục 4, giữ `splash_logo_desc`; áp dụng `translatable="false"`
  cho string mới vì module không có `values-vi` — cùng rủi ro `MissingTranslation` đã gặp ở
  TASK-003).
- Merge `AndroidManifest.xml`: thêm activity launcher (`MAIN`/`LAUNCHER`, `exported="true"`) —
  hiện `app` chưa có launcher activity nào (launcher tới từ manifest module cũ merge vào), không
  được để 2 launcher activity cùng tồn tại.
- Sửa import `R`/`*Binding` theo TASK-001 mục 3.
- `app/build.gradle.kts`: xoá `project(":feature:splash")`; thêm `androidx-core-splashscreen`
  nếu `app` chưa có.

---

# Out of Scope

- Không migrate `core:ads` (thuộc TASK-008).
- Không đổi logic timing 5s/8s, ad placement, test ad unit ID.
- Không xoá module cũ khỏi `settings.gradle.kts`.

---

# Acceptance Criteria

- Build/test PASS.
- Cài app mới → mở app → `SplashActivity` hiển thị đúng, timing 5-8s đúng, navigate đúng đích
  (chưa onboard → LanguageSelection; đã onboard → Home).
- App chỉ có đúng 1 launcher activity. `app_name` hiển thị đúng "Wz Base".

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew check
```

Thủ công (bắt buộc, không được bỏ qua vì đây là launcher): `adb shell pm clear com.wz.base`
(không chỉ uninstall/install — app có `allowBackup="true"` nên có thể tự khôi phục data cũ), mở
từ launcher icon, xác nhận splash + timing + navigate đúng.

---

# Log

Task DONE trước khi áp dụng quy trình workflow rút gọn — xem `git log --grep TASK-005` /
`git show a8765cd` để biết chi tiết triển khai/review/merge (42 test PASS; smoke test bắt buộc đã
thực hiện trên device thật, review APPROVED).
