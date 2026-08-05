# Pull Request Review

## Purpose

Tài liệu này lưu toàn bộ lịch sử review của Pull Request.

Planning Agent là người duy nhất được cập nhật tài liệu này.

Implementation Agent chỉ được đọc.

Mỗi lần review sẽ thêm một phiên review mới vào cuối tài liệu.

Không được sửa hoặc xóa lịch sử review trước đó.

---

# Review History

---

## Review #1

### Date

2026-08-05 12:10:00 (UTC+7)

### Reviewer

Planning Agent

### Pull Request

PR-005

### Result

APPROVED

### Summary

- Build (`./gradlew clean assembleDebug`) verify độc lập: PASS (BUILD SUCCESSFUL, 16s).
- `./gradlew check` verify độc lập: PASS (BUILD SUCCESSFUL, 34s).
- `./gradlew :app:testDebugUnitTest` verify độc lập: PASS, đếm lại thủ công = **42 test**, khớp
  báo cáo (34 trước đó + 8 splash).
- Merged manifest (`app/build/intermediates/merged_manifest/.../AndroidManifest.xml`): xác nhận
  đúng **1** `<category android:name="android.intent.category.LAUNCHER">` trong toàn bộ manifest,
  thuộc `com.wz.base.feature.splash.SplashActivity` — không có launcher trùng.
- `app_name`: xác nhận `app/src/main/res/values/strings.xml` chỉ còn đúng 1 dòng
  `<string name="app_name">Wz Base</string>` (dedupe đúng theo TASK-001 mục 5).
- `SplashActivity.kt`/`SplashViewModel.kt`: xác nhận qua diff là di chuyển thuần (`SplashViewModel.kt`
  0 thay đổi nội dung; `SplashActivity.kt` chỉ đổi 1 dòng import ViewBinding) — logic timing
  5s/8s (`MIN_WAIT_MS`/`MAX_WAIT_MS`, `resolveStartTarget`) hoàn toàn không đổi.
- **Smoke test thủ công bắt buộc: ĐÃ THỰC HIỆN trên device thật** (`7DXK6H95X85PJ7FM`, kết nối
  qua `adb`) — Implementation Agent báo N/A do môi trường CLI không có device, nhưng Planning
  Agent xác nhận **có** device trong phiên review này nên trực tiếp verify thay vì chấp nhận bằng
  chứng gián tiếp. Chi tiết ở mục Verification.

### Review Items

| ID | Severity | File | Description | Resolution |
|----|----------|------|-------------|------------|
| RI-1 | Suggestion | (quy trình, không phải code) | Lần test đầu tiên (`adb uninstall` + `adb install -r`) vẫn khiến app vào thẳng `HomeActivity` thay vì `LanguageSelectionActivity` dù là "cài mới" — do `app` có `android:allowBackup="true"` nên Android tự động khôi phục dữ liệu DataStore từ backup cũ trên device sau khi cài lại. Phải dùng `adb shell pm clear com.wz.base` (không phải chỉ uninstall/install) để test đúng trạng thái first-launch. | Accepted (không phải lỗi của TASK-005 — `allowBackup="true"` là cấu hình có sẵn từ trước, đúng hành vi Android chuẩn; đây là bài học về phương pháp test, không phải defect code) |

### General Comments

- Đây là Task rủi ro cao nhất Wave 1 (launcher activity) và đã được xử lý cẩn trọng: Implementation
  Agent tự nhận không thể hoàn thành smoke test bắt buộc trong CLI và chủ động đề nghị Planning
  Agent/người dùng xác nhận trước khi merge — đúng tinh thần "không giả vờ đã test", nhất quán với
  các PR trước.
- Phát hiện RI-1 trong lúc review là một phát hiện hữu ích về hành vi thật của device (auto-backup
  restore) — không liên quan tới đúng/sai của code Task này, nhưng đáng lưu lại làm quy trình smoke
  test chuẩn cho các Task sau (TASK-006 trở đi, khi `core:ui`/`core:datastore` migrate, vẫn có thể
  cần test tương tự).
- Xác nhận trực quan qua screenshot: màn `LanguageSelectionActivity` hiển thị đúng, không lỗi theme/
  layout, "Tiếp theo" hoạt động bình thường (không thuộc phạm vi Task này nhưng xác nhận không có
  side-effect từ việc migrate splash).

### Required Actions

None.

### Verification

- Build
- Unit Test (đếm lại độc lập, khớp báo cáo)
- Lint / ktlint / detekt (qua `./gradlew check`)
- Architecture (đối chiếu Scope/Out of Scope; xác nhận `core:ads` không bị đụng)
- Dependency (`app/build.gradle.kts` — xoá đúng 1 dòng, thêm đúng 1 dependency thiếu)
- Resource (dedupe `app_name`, thêm `splash_logo_desc` với `translatable="false"`)
- Manifest (đúng 1 launcher activity, `exported="true"`, intent-filter `MAIN`/`LAUNCHER` nguyên vẹn)
- **Manual/Device** (bắt buộc theo Task, thực hiện trực tiếp bởi Planning Agent trên device thật):
  1. `adb shell pm clear com.wz.base` (đảm bảo state sạch, tránh auto-backup restore).
  2. `adb shell monkey -p com.wz.base -c android.intent.category.LAUNCHER 1` (mở từ launcher).
  3. Poll `dumpsys window | grep mCurrentFocus` mỗi giây: `SplashActivity` giữ focus tới ~t+3-4s,
     chuyển sang `LanguageSelectionActivity` trong khoảng t+4-5s (khớp `MIN_WAIT_MS = 5000L` cộng
     độ trễ cold-start + overhead polling qua adb), giữ ổn định tại `LanguageSelectionActivity`
     tới t+9s (không có ad khả dụng trong môi trường test → đúng nhánh "navigate không có ad" của
     `SplashViewModel`).
  4. `adb logcat -d | grep -iE "FATAL EXCEPTION|AndroidRuntime.*com.wz.base"` — không có kết quả,
     xác nhận không crash trong suốt quá trình.
  5. Screenshot xác nhận `LanguageSelectionActivity` render đúng, không lỗi UI.
  6. `versionName=1.0` xác nhận qua `dumpsys package` — không bị đổi.

### Conclusion

APPROVED — tiến hành Merge.

---

# Review Summary

## Total Reviews

1

## Request Changes

0

## Approved

1

## Final Result

APPROVED
