# Plan: Rework màn hình danh sách nội dung (content list)

## Mục tiêu

Làm lại màn hình danh sách nội dung mẫu cho đúng chuẩn base project và thực sự hoạt động
trên thiết bị: adapter dùng `BaseAdapter` (sau khi base được nâng cấp hỗ trợ nhiều view
type), bỏ hành vi reload quảng cáo sai thiết kế, làm gate quảng cáo reactive để UI không
bị "đóng băng" theo trạng thái premium/remote config, và dọn các lỗi phụ (listener trùng
trên Home) kèm test bổ sung.

## Tham chiếu SDD

- `docs/sdd/quang-cao.md` (các mục mô tả màn danh sách nội dung, native ad xen danh sách,
  mở khoá bằng rewarded, và quy tắc "ads tắt/premium → mọi mục coi như mở khoá").

## Phạm vi kỹ thuật

Hiện trạng:

- `core/ui/BaseAdapter<T, VB>` — `ListAdapter` + DiffUtil nhưng **chỉ 1 view type**; được
  dùng bởi `SettingsAdapter`, `PremiumAdapter`, `LanguageAdapter` (3 adapter này là ràng
  buộc tương thích khi nâng cấp).
- `feature/contentlist/ContentListAdapter` — `RecyclerView.Adapter` thuần: không DiffUtil,
  `notifyDataSetChanged()` mỗi lần submit; có 2 view type (item nội dung + native ad).
- `feature/contentlist/ContentListActivity` — đã dùng `BaseActivity`; rewarded flow qua
  `adGateway.showRewarded(REWARDED)`.
- `feature/contentlist/ContentListViewModel` — build rows từ `sampleItems` (12 mục, cứ 1/3
  khoá), chèn native ad mỗi 5 item, `bypass = !adServeGate.isAdsEnabled()`; **đọc gate 1
  lần**, không reactive.
- `core/ads/AdServeGate` — `fun interface` 1 hàm `isAdsEnabled()` (SAM); composition thật ở
  `di/AppModule.provideAdServeGate`: `remoteEnabled && !premium` (premium từ
  `CachedPremiumGate`, khởi tạo từ cache thiết bị).
- `WzBaseApplication.initializeAdFlow` — native placement đã có `loadWhen/showWhen` qua
  `nativeAdRule`; `AdFlowNativeAdView` (autoCollapse=true) **tự load khi attach** —
  `reload()` trong `NativeAdViewHolder.bind()` là `forceReload()` thừa, gây churn/flicker.
- `feature/home/HomeActivity` — `btnNavigateToPremiumScreen` được set listener 2 lần, lần
  đầu navigate nhầm sang `ContentListActivity` (bị ghi đè, code chết).
- Test hiện có: `ContentListViewModelTest` (7 test), `ContentListNativeAdLayoutTest`
  (parsing XML + rule). Không có test cho adapter/gate reactivity.

Khoảng trống cần lấp (6 task, xem "Danh sách Task"):

1. Nâng cấp `BaseAdapter` hỗ trợ multi view type **tương thích ngược** (3 adapter cũ không
   đổi): thêm `getItemViewType(item)`, `createBinding(inflater, parent, viewType)` và
   `bind(vb, item, position, viewType)` với default delegate về API cũ.
2. `ContentListAdapter` chuyển sang `BaseAdapter` + DiffUtil cho `ContentListRow` (items
   theo `item.id`, native ad là 1 key cố định), bỏ `notifyDataSetChanged`.
3. Bỏ `reload()` trong `NativeAdViewHolder.bind()` — view tự load theo vòng đời attach;
   DiffUtil giảm rebind thừa.
4. `AdServeGate` thêm default method `observeAdsEnabled(): Flow<Boolean>` (vẫn giữ SAM);
   `AppModule.provideAdServeGate` trả composition reactive (premium flow + remote flow);
   `ContentListViewModel` combine `unlockedIds` + gate flow để rebuild rows khi gate đổi.
5. Điều tra trạng thái thiết bị khiến gate=false (cache premium rác từ billing testing
   trước đó / remote config) và verify end-to-end trên máy: item khoá hiện, native ad
   hiện, unlock bằng rewarded chạy.
6. Dọn `HomeActivity` (listener trùng) + bổ sung test: view-type/DiffUtil logic cho
   adapter (JVM thuần, pattern `ContentListNativeAdLayoutTest`), test reactive gate cho
   ViewModel.

Ngoài phạm vi: không đổi hành vi gate/`showRewarded` ở `AdFlowGateway`; không sửa
`SettingsAdapter`/`PremiumAdapter`/`LanguageAdapter`; không đổi SDD. Fix
`AppOpenForegroundController` (đang uncommitted) là bugfix riêng, không thuộc plan này.

## Rủi ro / câu hỏi còn mở

- `fun interface` + default method: SAM conversion `AdServeGate { … }` ở `AppModule` và
  test phải vẫn compile — cần verify ngay task 04.
- Native ad fill phụ thuộc consent + test device → verification cuối phải chạy trên máy
  thật (task 05), không thể chứng minh bằng unit test.
- 5 test billing/premium hiện fail là **pre-existing** (đã xác nhận trước rework) — khi
  verify suite phải ghi rõ không phát sinh từ các task này.
- Cache premium sai trên thiết bị là trạng thái, không phải bug code — xử lý bằng cách
  verify/xoá cache khi cần, không đổi logic gate.

## Danh sách Task

Chỉ liệt kê thông tin tĩnh: thứ tự và dependency, do architect quyết định một lần. Không
có cột status; muốn biết trạng thái hiện tại thì đọc đúng task file.

| id | title | depends_on |
|---|---|---|
| 01 | Nâng cấp BaseAdapter hỗ trợ multi view type (tương thích ngược) | — |
| 02 | ContentListAdapter dùng BaseAdapter + DiffUtil cho ContentListRow | 01 |
| 03 | Bỏ reload() spam, để AdFlowNativeAdView tự load theo vòng đời | 02 |
| 04 | AdServeGate reactive + ContentListViewModel rebuild rows khi gate đổi | — |
| 05 | Xử lý trạng thái thiết bị + verify end-to-end màn danh sách nội dung | 04 |
| 06 | Dọn HomeActivity listener trùng + bổ sung adapter/gate tests | 02, 04 |
