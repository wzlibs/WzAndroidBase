# Kế hoạch: Phase 2 — Paywall (`feature/paywall`) + Restore + điều hướng premium

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

## Context

Phase 2 theo spec v2 (`docs/superpowers/specs/2026-08-04-base-app-architecture-design.md` §5). `:core:billing` đã xong (Phase trước). Phase này xây UI paywall mẫu ở `:app`: hiển thị trạng thái premium, nút mua, nút Restore purchases, tự đóng khi đã premium. `PremiumGate` (qua `EntitlementRepositoryImpl`) là nguồn sự thật chung cho ads lẫn paywall — sau khi mua, ads tự tắt (đã wire ở `WzBaseApplication.loadWhen/showWhen`).

## Global Constraints

- `purchase()` không suspend (kết quả qua listener) — VM phát event, **Activity** gọi `entitlementRepository.purchase(this, productId)` vì cần `Activity`.
- Trạng thái premium: `EntitlementState.Premium` → VM tự phát `PaywallClosedEvent`.
- Product ID từ `BillingProductConfig.premiumProductIds` (inject, singleton) — không hardcode.
- Màn hình Compose dùng `:core:designsystem`; `LocaleAwareComponentActivity`.
- TDD: dùng `FakeEntitlementRepository` (`:core:testing`) — state là `MutableStateFlow` set được.

## Not covered

- Nút "Restore" UI hoàn chỉnh của từng app; hiển thị giá/ngày hết hạn thật; analytics track; `:core:remote-config` gating paywall (Phase 3).

---

### Task 1: `PaywallViewModel` (TDD)

**Files:**
- Create: `app/src/main/java/com/wavez/wzandroidbase/feature/paywall/PaywallViewModel.kt`
- Create: `app/src/test/java/com/wavez/wzandroidbase/feature/paywall/PaywallViewModelTest.kt`

```kotlin
data object PaywallClosedEvent : UiEvent
data class PurchaseRequestedEvent(val productId: String) : UiEvent

@HiltViewModel
class PaywallViewModel @Inject constructor(
    private val entitlementRepository: EntitlementRepository,
    private val billingProductConfig: BillingProductConfig,
) : BaseViewModel() {

    val state = entitlementRepository.state
    val productId: String = billingProductConfig.premiumProductIds.first()

    init {
        // Auto-close once the user is premium (already premium on open, or right after a purchase).
        viewModelScope.launch {
            entitlementRepository.state.collect { s ->
                if (s is EntitlementState.Premium) sendEvent(PaywallClosedEvent)
            }
        }
    }

    fun purchase() = sendEvent(PurchaseRequestedEvent(productId))

    fun restore() {
        viewModelScope.launch { entitlementRepository.restore() }
    }
}
```

**Test (FakeEntitlementRepository):**
1. `state` exposed — set `state.value = Premium()` → `viewModel.state.value` là Premium.
2. `productId` = `premiumProductIds.first()` (fake config).
3. `purchase()` → emit `PurchaseRequestedEvent(productId)`.
4. `restore()` → `repository.restoreCallCount == 1`.
5. `state` chuyển sang `Premium()` → emit `PaywallClosedEvent` (dùng Turbine: set state rồi await).
6. `state` là `Unknown`/`Free` → không emit `PaywallClosedEvent`.

**Verify:** `./gradlew :app:testDebugUnitTest`.

---

### Task 2: `PaywallActivity` (Compose) + manifest

**Files:**
- Create: `app/src/main/java/com/wavez/wzandroidbase/feature/paywall/ui/PaywallActivity.kt`
- Modify: `app/src/main/AndroidManifest.xml` — thêm `.feature.paywall.ui.PaywallActivity` (`exported=false`)

`PaywallActivity : LocaleAwareComponentActivity`:
- `@AndroidEntryPoint`, inject `EntitlementRepository`.
- `by viewModels()` → `PaywallViewModel`.
- Đọc `state` + `productId`; `AppTheme(darkTheme = settingsRepository.themeMode.collectAsUiState().resolve(...))`.
- UI theo `state`:
  - `Unknown`/`Free`: title + description + nút "Unlock premium" (`purchase()`) + nút "Restore purchases" (`restore()`).
  - `Premium`: text "You're premium" (auto-close sẽ xử lý đóng).
- `EventEffect`:
  - `PurchaseRequestedEvent(productId)` → `entitlementRepository.purchase(this, productId)`.
  - `PaywallClosedEvent` → `finish()`.

**Verify:** `./gradlew :app:assembleDebug`.

---

### Task 3: Điều hướng — `AppTarget.Paywall` + `AppNavigator` + Home button

**Files:**
- Modify: `app/src/main/java/com/wavez/wzandroidbase/navigation/AppTarget.kt` — thêm `Paywall`
- Modify: `app/src/main/java/com/wavez/wzandroidbase/navigation/AppNavigator.kt` — map `Paywall → PaywallActivity`
- Modify: `app/src/main/java/com/wavez/wzandroidbase/feature/home/HomeViewModel.kt` — `openPaywall()`
- Modify: `app/src/main/java/com/wavez/wzandroidbase/feature/home/ui/HomeActivity.kt` — nút "Unlock premium"
- Modify: `app/src/test/java/com/wavez/wzandroidbase/feature/home/HomeViewModelTest.kt` — test `openPaywall()` emit `NavigateHomeEvent(Paywall)`

Paywall không nằm trong danh sách `shouldGate = { target != Onboarding }` của AdGatedNavigator → vẫn gated ad như màn hình khác (bình thường).

**Verify:** `./gradlew :app:testDebugUnitTest :app:assembleDebug :app:hiltJavaCompileDebug`.

---

### Task 4: Full verification + review + merge + docs

- `./gradlew clean build` xanh.
- `:app:assembleDebugAndroidTest` xanh.
- Review toàn nhánh (`superpowers:requesting-code-review`) trước merge.
- Sau merge: cập nhật `docs/PROJECT_STATUS.md` (Phase 2 xong → Phase 3) + plan doc.

## Xác minh tổng thể

- Paywall hiển thị trạng thái từ `EntitlementRepository.state`; `purchase()`/`restore()` chạy đúng.
- User premium (state `Premium`) → paywall tự đóng; ads đã tắt qua `PremiumGate` (không cần sửa).
- Home có nút "Unlock premium" → Paywall.
