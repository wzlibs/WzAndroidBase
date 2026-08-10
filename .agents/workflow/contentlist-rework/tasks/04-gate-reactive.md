---
id: "04"
title: "AdServeGate reactive + ContentListViewModel rebuild rows khi gate đổi"
status: in_review
depends_on: []
sdd_ref: docs/sdd/quang-cao.md#quy-tắc-chung-quảng-cáo
---

# Task 04: AdServeGate reactive + ContentListViewModel rebuild rows khi gate đổi

## Mục tiêu

Trạng thái "ads có được phép serve không" trở thành nguồn phát stream được: khi premium
resolve (billing connect xong) hoặc remote config áp dụng làm gate đổi, màn danh sách nội
dung tự rebuild rows (mở/đóng khoá lại cho đúng) thay vì đóng băng theo giá trị đọc 1 lần
lúc khởi tạo.

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/core/ads/AdServeGate.kt` — thêm default method.
- `app/src/main/java/com/wz/base/di/AppModule.kt` — `provideAdServeGate` trả composition
  reactive.
- `app/src/main/java/com/wz/base/feature/contentlist/ContentListViewModel.kt` — combine
  `unlockedIds` + gate flow.
- Test: `ContentListViewModelTest` (thêm case gate đổi), `FakeAdGateway` không đổi (chỉ
  implement `AdGateway`).

## Tiêu chí hoàn thành

- [ ] `AdServeGate` vẫn là `fun interface` — mọi usage dạng `AdServeGate { … }` (AppModule
      hiện tại + test) compile không đổi.
- [ ] `observeAdsEnabled()` phát đúng trạng thái hiện tại khi subscribe và phát lại mỗi
      khi thành phần (premium/remote) đổi.
- [ ] `ContentListViewModel.rows` rebuild khi gate đổi: test chứng minh list ban đầu có
      item khoá, sau khi gate → disabled thì mọi item mở khoá (và ngược lại).

## Verification

- `./gradlew testDebugUnitTest --tests "com.wz.base.feature.contentlist.ContentListViewModelTest"`
- `./gradlew compileDebugKotlin`

## Ghi chú kỹ thuật

- `fun interface` Kotlin cho phép 1 abstract method + các default method — SAM conversion
  `AdServeGate { … }` vẫn hợp lệ. **Bắt buộc:** giữ đúng cấu trúc này, đừng đổi sang class
  thường.
- `observeAdsEnabled()` default trong interface: `flowOf(isAdsEnabled())` — an toàn cho
  impl/test không cần reactive.
- `AppModule.provideAdServeGate`: hiện là lambda — chuyển thành object/class implement cả
  2 method: `isAdsEnabled()` giữ nguyên công thức `remoteEnabled && !premium`;
  `observeAdsEnabled()` = combine(remote flow, `Optional<PremiumGate>.map { it.observePremium() }`)
  → `distinctUntilChanged`. RemoteConfig đã có API flow (`FirebaseRemoteConfig` có variant
  flow) — kiểm tra sẵn rồi dùng, nếu không có thì subscribe qua polling/refresh hiện có
  theo cách ít thay đổi nhất.
- `ContentListViewModel`: `rows = combine(unlockedIds, adServeGate.observeAdsEnabled()) { ids, enabled -> buildRows(ids, bypass = !enabled) }.stateIn(...)`.
- Test: dùng `MutableStateFlow` fake gate (triển khai `AdServeGate` object với 2 method —
  không dùng SAM lambda nếu cần đổi trạng thái), hoặc test qua một helper combine.

## Developer Notes

<!-- Developer điền trước khi chuyển task sang done -->

### Đã thay đổi

- `core/ads/AdServeGate.kt`: thêm default method `observeAdsEnabled(): Flow<Boolean> = flowOf(isAdsEnabled())` — vẫn là `fun interface`, SAM `AdServeGate { … }` giữ nguyên.
- `di/AppModule.provideAdServeGate`: lambda → anonymous object implement cả 2 method; `observeAdsEnabled()` = `combine(remoteConfig.observeBoolean("ads_enabled", true), premiumGate.observePremium() hoặc flowOf(false)) { r, p -> r && !p }.distinctUntilChanged()`.
- `ContentListViewModel`: `rows = combine(unlockedIds, adServeGate.observeAdsEnabled()) { ids, enabled -> buildRows(ids, bypass = !enabled) }.stateIn(...)` — bỏ `map(::buildRows)` và lời đọc `isAdsEnabled()` 1 lần; `buildRows` nhận thêm tham số `bypass`.
- Test: `ContentListViewModelTest` — thêm `MutableAdServeGate` (fake 2 method, `MutableStateFlow`) + test `rows rebuild when the gate changes while the screen is alive` (enable→disable→enable, assert lock trạng thái chuyển đổi). Cùng đợt task này chứ không đợi task 06 vì là verification trực tiếp của hành vi mới.

### Đã kiểm chứng

- `./gradlew compileDebugKotlin` → BUILD SUCCESSFUL (SAM conversion `AdServeGate { adsEnabled }` trong test cũ vẫn compile).
- `testDebugUnitTest --tests "com.wz.base.feature.contentlist.*"` → BUILD SUCCESSFUL (9 tests, gồm test reactive mới).

### Deviation / vấn đề còn lại (nếu có)

- Test reactive gate làm trong task 04 thay vì task 06 (lý do: verification trực tiếp của task này). Task 06 còn lại: test adapter (view type + DiffUtil) và dọn HomeActivity.
- Khi `Optional<PremiumGate>` rỗng (app không bind gate), `observeAdsEnabled` theo remote flow — đúng ý nghĩa hiện tại.

