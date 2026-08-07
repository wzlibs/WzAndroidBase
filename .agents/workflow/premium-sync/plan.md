# Plan: Đồng bộ trạng thái Premium từ Google Play Billing (kèm cache)

## Mục tiêu

Triển khai logic xác định trạng thái premium của người dùng dựa trên dữ liệu sở hữu gói từ
Google Play Billing, phản ứng ngay khi giao dịch thay đổi trong phiên, lưu kết quả premium lên
thiết bị để áp dụng được khi không thể đồng bộ với Google Play, và áp dụng trạng thái đó cho
ads (dừng hiển thị quảng cáo) cùng màn hình các gói (hiển thị trạng thái premium).

## Tham chiếu SDD

- `docs/sdd/premium-sync.md`

## Phạm vi kỹ thuật

Codebase hiện tại đã có sẵn hạ tầng billing và lưu trữ:

- `core/billing/BillingRepository` + `BillingRepositoryImpl` bọc `BillingLibrary` (Google Play),
  expose `products: StateFlow<List<StoreProduct>>` với cờ `owned` (chưa query → `emptyList()`),
  `purchaseEvents`, `connect`, `purchase`, `restorePurchases`, `disconnect`. `owned` được cập
  nhật khi query lúc connect, khi purchase update, và khi restore.
- `WzBaseApplication.onCreate` đã gọi `billingRepository.connect(billingProducts)` khi vào app.
- `core/common/PremiumGate` (interface: `isPremiumBlocking()` + `observePremium()`) tồn tại nhưng
  chưa có binding thật — app hiện dùng mặc định "never premium" qua `@BindsOptionalOf`.
- `di/AppModule.provideAdServeGate` đã tổng hợp `Optional<PremiumGate>` + remote kill-switch
  thành `AdServeGate`; ads đã tôn trọng premium một khi `PremiumGate` được bind thật.
- `core/data/local/datastore` có sẵn DataStore-based store (mẫu `SettingsRepository`,
  `PreferencesStore`, `PreferencesKeys`) để lưu giá trị premium cached.
- `feature/premium/PremiumProducts` là điểm cấu hình danh mục gói (per-app business logic).

Khoảng trống cần lấp:

1. **Nguồn sự thật premium từ billing** — hiện chưa có nơi nào tính "user premium theo Google
   Play" từ `StoreProduct.owned`. Cần một provider expose `StateFlow<Boolean?>`: `null` = chưa
   có kết quả query (đang kết nối/thất bại), `true/false` = kết quả Google Play. Vì `products`
   cập nhật trên mọi thay đổi giao dịch (mua, hủy, restore, hết hạn được billing báo), flow này
   tự phản ứng.
2. **Cấu hình gói premium** — danh sách product id được tính là premium là logic riêng từng app;
   bổ sung vào `PremiumProducts` (`PREMIUM_PRODUCT_IDS`), inject vào provider qua qualifier để
   `core/billing` không phụ thuộc `feature/premium`.
3. **Cache premium trên thiết bị** — store DataStore lưu/đọc giá trị premium đã xác định gần
   nhất, dùng làm dự phòng khi không đồng bộ được với Google Play.
4. **`CachedPremiumGate : PremiumGate`** — gate ghép nguồn sự thật + cache: khởi tạo từ giá trị
   cached (áp dụng ngay khi vào app), cập nhật từ nguồn Google Play mỗi khi có kết quả mới, và
   ghi kết quả đó vào cache. Nguồn chưa có kết quả (null) → giữ giá trị đang có.
5. **DI binding** — bind `PremiumGate` → `CachedPremiumGate`; khi đó `Optional<PremiumGate>`
   trong `provideAdServeGate` nhận instance thật → ads bị chặn khi premium (kể cả theo cache).
6. **Màn hình các gói** — `PremiumViewModel`/`PremiumActivity` expose `isPremium` để hiển thị
   trạng thái premium (chuyển subtitle giữa "free" và "premium"). Cờ "đã sở hữu" trên từng item
   đã hoạt động sẵn qua `StoreProduct.owned`.

Không thay đổi `BillingRepository`/`BillingLibrary`; không thêm server-side validation
(ngoài phạm vi SDD §2).

## Rủi ro / câu hỏi còn mở

- Sự kiện "gói hết hiệu lực" phụ thuộc việc `BillingLibrary` báo qua purchase update; nếu không
  báo, `owned` chỉ giảm ở lần query tiếp theo. Gate chỉ phản ánh `products`.
- `products.isEmpty()` được dùng làm tín hiệu "chưa có kết quả query". Nếu catalog cấu hình rỗng,
  gate sẽ không bao giờ có kết quả mới — chấp nhận được vì catalog do app cấu hình (không rỗng
  trong template).
- Đọc cache tại DI bằng `runBlocking` (để `isPremiumBlocking()` trả giá trị cached ngay khi vào
  app). Precedent đã có trong `AppModule.provideAdServeGate`.

## Danh sách Task

Chỉ liệt kê thông tin tĩnh: thứ tự và dependency, do architect quyết định một lần. Không
có cột status; muốn biết trạng thái hiện tại thì đọc đúng task file.

| id | title | depends_on |
|---|---|---|
| 01 | Nguồn sự thật premium từ billing + cấu hình gói premium | — |
| 02 | Cache premium trên thiết bị (DataStore) | — |
| 03 | CachedPremiumGate: ghép nguồn Google Play + cache | 01, 02 |
| 04 | Bind PremiumGate để ads tôn trọng premium | 03 |
| 05 | Màn hình các gói hiển thị trạng thái premium | 04 |
