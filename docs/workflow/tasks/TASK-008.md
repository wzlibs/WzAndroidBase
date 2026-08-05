# TASK-008: Migrate `core:ads`

Priority: P1 · Depends on: TASK-005

---

# Objective

Di chuyển toàn bộ source, resource (manifest meta-data AdMob App ID), test của `core:ads` vào
`app`, giữ nguyên hành vi `AdGateway`/`AdFlowGateway`/`AdPlacements`/`PremiumGate` kill-switch.
Task cuối cùng của Wave 2 (an toàn vì `feature:splash`, consumer duy nhất ngoài `app`, đã migrate
ở TASK-005).

---

# Scope

- Di chuyển source + test vào `app`.
- Merge `AndroidManifest.xml`: thêm `<meta-data android:name="com.google.android.gms.ads.APPLICATION_ID" android:value="ca-app-pub-3940256099942544~3347511713" />`
  vào `<application>` — giữ nguyên test App ID, không đổi sang App ID thật.
- `app/build.gradle.kts`: xoá `project(":core:ads")`; thêm `libs.adflow.core` nếu `app` chưa khai
  (hiện chỉ khai `libs.adflow.admob` trực tiếp).

---

# Out of Scope

- Không đụng `core:remote-config` (thuộc TASK-009).
- Không đổi ad unit ID, placement, `PremiumGate` kill-switch logic.
- Không xoá module cũ khỏi `settings.gradle.kts`.

---

# Acceptance Criteria

- Build/test PASS.
- Splash vẫn hiện interstitial ad đúng timing (5-8s) như trước khi migrate.
- Chỉ có đúng 1 `APPLICATION_ID` meta-data trong manifest gộp.
- Không còn `project(":core:ads")` trong `app/build.gradle.kts`. Module cũ vẫn còn trên đĩa.

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew check
```

Thủ công: mở app từ launcher, xác nhận splash + interstitial ad timing không đổi.

---

# Risks

Trùng `APPLICATION_ID` meta-data nếu merge sai (2 entry cùng key) → AdMob SDK có thể crash lúc
init — kiểm tra kỹ manifest gộp trước khi build.

---

# Log

### 2026-08-05 — Implementation Agent — Implemented
- Commit: `0499199` (branch `refactor/task-008-migrate-ads`)
- Build: PASS (`./gradlew clean assembleDebug`, 14s)
- Test: PASS (57 test: 4 `AdFlowGatewayTest` mới, cộng 53 trước đó)
- Notes: 4 file source + 1 test di chuyển bằng `git mv`. Merged manifest xác nhận đúng 1
  `APPLICATION_ID`. Thêm `libs.adflow.core` vào `app/build.gradle.kts` (module `core:ads` khai
  tường minh, `app` trước đó chỉ có `adflow.admob`). Smoke test splash + interstitial timing chưa
  chạy được trong môi trường CLI của Implementation Agent — cần Planning Agent xác nhận khi
  review (có device thật thì nên chạy lại, theo tiền lệ TASK-005).

### 2026-08-05 — Planning Agent — Reviewed
- Verify độc lập: build PASS (`clean assembleDebug`, 17s), test PASS (`check`, 37s), unit test
  PASS (57 test, đếm lại khớp báo cáo).
- Diff đối chiếu với branch `refactor/task-008-migrate-ads`: đúng 8 file (4 source + 1 test
  rename thuần, `app/build.gradle.kts` +1/-1 dòng, `app/src/main/AndroidManifest.xml` +5 dòng,
  `core/ads/src/main/AndroidManifest.xml` xoá) — khớp 100% báo cáo, không thừa không thiếu.
- Merged manifest xác nhận đúng 1 `APPLICATION_ID`. `settings.gradle.kts` không đổi. Không còn
  reference `com.wz.base.ads` nào trong `core/*` còn lại.
- Smoke test thủ công thực hiện trên device thật (`7DXK6H95X85PJ7FM`): `pm clear` + mở từ
  launcher, poll focus mỗi giây — Splash giữ focus tới t+8s (đúng nhánh "hết 8s, ad chưa sẵn sàng
  → navigate không chờ" vì AdMob chặn hiển thị interstitial do `CONSENT_REQUIRED` trên device test,
  không phải regression từ Task này), điều hướng đúng sang LanguageSelection ở t+9s, không crash,
  UI render đúng (xác nhận qua screenshot).
- Findings: không có.
- Verdict: APPROVED.

### 2026-08-05 — Planning Agent — Merged
- Merge commit: áp dụng trực tiếp bằng commit thường trên `master` (không dùng `git merge
  --no-ff` theo văn bản) — branch `refactor/task-008-migrate-ads` được tạo **trước** đợt tái
  cấu trúc `docs/workflow/` nên còn mang theo tài liệu khuôn cũ (PR-as-file, field Type/Status/
  Assignee); merge thẳng sẽ hồi sinh các file/khuôn đã bị xoá. Đã áp dụng chọn lọc đúng phần code
  (`app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, source `com.wz.base.ads.*`, xoá
  `core/ads/src/main/AndroidManifest.xml`) lên `master`, bỏ qua toàn bộ thay đổi tài liệu cũ trên
  branch; nội dung Log này thay thế cho `docs/workflow/pull-requests/PR-008/PR-008.md` (không tồn
  tại trên `master`).
- Notes: bài học cho các Task còn lại (TASK-009..012) — branch của các Task đó cũng được tạo
  trước đợt tái cấu trúc chỉ khi Implementation Agent đã bắt đầu trước khi Planning Agent redesign
  workflow; nếu vậy áp dụng lại đúng cách review chọn lọc này thay vì merge thẳng.
