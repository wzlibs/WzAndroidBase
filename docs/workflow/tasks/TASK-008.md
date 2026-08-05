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
