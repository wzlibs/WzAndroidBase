# Task

## Basic Information

### Task ID

TASK-005

### Title

Migrate `feature:splash` (launcher activity)

### Type

refactor

### Priority

P1

### Sprint

SPRINT-005

### Status

READY

### Assignee

Implementation Agent

---

# Objective

Di chuyển toàn bộ source, resource, manifest của `feature:splash` vào `app`, giữ nguyên hành vi
splash + interstitial ad timing (spec §5.5: hiện tối thiểu 5s, tối đa 8s). Tách riêng thành Task
độc lập vì đây là **launcher activity** (`MAIN`/`LAUNCHER` intent-filter) — rủi ro cao nhất trong
Wave 1 nếu sai sót (app không mở được).

---

# Background

`feature:splash` thuộc Wave 1 (chỉ `app` phụ thuộc). Phụ thuộc `core:ads` (chưa migrate, vẫn giữ
nguyên module riêng ở Task này). Sau khi Task này DONE, `core:ads` mới đủ điều kiện migrate ở
TASK-008 (Wave 2).

---

# Scope

- Di chuyển source: `feature/splash/src/main/java/com/wz/base/feature/splash/**` →
  `app/src/main/java/com/wz/base/feature/splash/**`; toàn bộ test (`SplashRoutingTest`,
  `SplashViewModelTest`, `FakeAdGateway`) → `app/src/test/java/...`.
- Di chuyển resource: `drawable/ic_splash_logo.xml`, `layout/activity_splash.xml`,
  `values/strings.xml` (merge — **xoá dòng `app_name` trùng** theo phát hiện ở TASK-001 mục 5,
  giữ nguyên `splash_logo_desc`).
- Merge `AndroidManifest.xml`: thêm activity launcher vào `app/src/main/AndroidManifest.xml`:

  ```xml
  <activity
      android:name=".feature.splash.SplashActivity"
      android:exported="true">
      <intent-filter>
          <action android:name="android.intent.action.MAIN" />
          <category android:name="android.intent.category.LAUNCHER" />
      </intent-filter>
  </activity>
  ```

  **Quan trọng:** `app/src/main/AndroidManifest.xml` hiện tại KHÔNG có activity nào là launcher
  (launcher hiện đến từ `feature:splash`'s manifest được merge vào). Sau Task này, `SplashActivity`
  trở thành launcher activity khai trực tiếp trong `app`. Không được để 2 launcher activity cùng
  tồn tại, không được đổi `exported="true"` hay bỏ intent-filter.
- Sửa import R/ViewBinding cho `SplashActivity.kt`, `SplashViewModel.kt` (nếu có dùng resource
  trực tiếp) theo pattern TASK-001 mục 4.
- `app/build.gradle.kts`: xoá `implementation(project(":feature:splash"))`; thêm
  `androidx-core-splashscreen` trực tiếp nếu `app` chưa khai (kiểm tra trước khi thêm, tránh
  trùng).

---

# Out of Scope

- Không migrate `core:ads` (TASK-008, sau khi Task này DONE).
- Không đổi logic timing 5s/8s, không đổi ad placement (`AdPlacements.SPLASH_INTERSTITIAL`),
  không đổi test ad unit ID.
- Không xoá module `feature/splash` khỏi `settings.gradle.kts`.

---

# Dependencies

- TASK-001 (DONE).
- Khuyến nghị chạy sau TASK-003/TASK-004 (không bắt buộc về mặt kỹ thuật vì độc lập, nhưng giữ
  nguyên tắc "launcher activity migrate cuối cùng trong Wave 1" để giảm rủi ro tích luỹ — nếu có
  vấn đề phát sinh từ pattern R-class/ViewBinding thì đã được phát hiện và xử lý ở 2 Task trước).

---

# Acceptance Criteria

- Build/test PASS.
- Cài app mới (chưa có data) → mở app → `SplashActivity` là màn đầu tiên hiển thị, logo + tên
  app + loading spinner đúng như hiện tại.
- Timing: nếu ad sẵn sàng trong khoảng 5-8s, hiện interstitial trước khi navigate; nếu quá 8s mà
  ad chưa sẵn sàng, navigate thẳng không chờ; tối thiểu vẫn chờ 5s dù ad đã sẵn sàng sớm hơn.
- Navigate đúng đích: chưa onboard → `LanguageSelection`; đã onboard → `Home`.
- App chỉ có đúng 1 launcher activity sau merge (kiểm tra bằng cách mở app từ launcher icon —
  không có 2 icon, không crash "no launcher activity").
- `app_name` hiển thị đúng "Wz Base" ở cả splash và toàn app (dùng chung 1 resource sau dedupe).

---

# Implementation Notes

- Đây là Task rủi ro cao nhất trong Wave 1 — khuyến nghị build + cài thử **ngay sau khi merge
  manifest**, trước khi commit, để phát hiện sớm lỗi launcher.
- **Rủi ro `MissingTranslation` (phát hiện từ TASK-003):** `feature:splash` không có
  `values-vi/strings.xml` (chỉ có `values/strings.xml` với `app_name`, `splash_logo_desc`). Khi
  merge vào `app` (có `resConfigs("en", "vi")`), lint sẽ báo `MissingTranslation` cho locale `vi`
  và làm `./gradlew check` FAIL nếu không xử lý. Cách xử lý đã được TASK-003 xác nhận đúng: thêm
  `translatable="false"` cho các string mới merge (không có bản dịch vi từ trước) — **không**
  được tự thêm bản dịch tiếng Việt mới (sẽ đổi hành vi hiện tại: user vi đang thấy tiếng Anh cho
  các string này). `app_name` không cần đánh dấu vì đã tồn tại sẵn ở `app` (dedupe theo TASK-001
  mục 5, không phải string mới).
- `FakeAdGateway` (test double) di chuyển cùng `SplashViewModelTest`/`SplashRoutingTest` — không
  đổi logic fake.

---

# Checklist

- [ ] Đọc toàn bộ Task.
- [ ] Tạo branch.
- [ ] Di chuyển source + resource.
- [ ] Merge AndroidManifest (launcher activity + dedupe `app_name`).
- [ ] Sửa import R/ViewBinding.
- [ ] Cập nhật `app/build.gradle.kts`.
- [ ] Build thành công.
- [ ] Test thành công.
- [ ] Cài app mới, xác nhận mở được từ launcher, luồng splash đúng timing.
- [ ] Commit code.
- [ ] Tạo Pull Request.

---

# Branch

refactor/task-005-migrate-splash

---

# Pull Request

pull-requests/PR-005/

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew check
```

Thủ công (bắt buộc, không được bỏ qua vì đây là launcher):
1. `adb uninstall com.wz.base` (xoá cài đặt cũ nếu có).
2. Cài `app-debug.apk`, mở từ launcher icon.
3. Xác nhận splash hiện đúng, timing 5-8s, navigate đúng đích.

---

# Deliverables

- Source + resource `feature:splash` trong `app`.
- `AndroidManifest.xml` gộp với launcher activity đúng.
- Test tương ứng trong `app/src/test`.

---

# Risks

- Sai sót ở intent-filter/`exported` → app không cài được hoặc không có icon launcher — rủi ro
  cao nhất toàn bộ đợt refactor, đã có bước smoke test bắt buộc để chặn trước khi merge.
- Quên dedupe `app_name` → lỗi AAPT "resource string/app_name already defined" chặn build ngay
  lập tức (dễ phát hiện, không phải rủi ro âm thầm).

---

# Rollback consideration

Revert PR-005; khôi phục `implementation(project(":feature:splash"))` và revert
`AndroidManifest.xml` của `app` về bản không có launcher activity (launcher activity quay lại
đến từ module `feature:splash` cũ, module này vẫn nguyên trên đĩa).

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
