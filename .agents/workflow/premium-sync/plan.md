# Plan: Đồng bộ trạng thái Premium từ Google Play Billing

## Mục tiêu

Triển khai logic xác định trạng thái premium của người dùng dựa trên dữ liệu sở hữu gói từ
Google Play Billing, phản ứng ngay khi giao dịch thay đổi trong phiên, và áp dụng trạng thái
đó cho ads (dừng hiển thị quảng cáo) cùng màn hình các gói (hiển thị trạng thái premium).

## Tham chiếu SDD

- `docs/sdd/premium-sync.md`

## Phạm vi kỹ thuật

Codebase hiện tại đã có sẵn hạ tầng billing:

- `core/billing/BillingRepository` + `BillingRepositoryImpl` bọc `BillingLibrary` (Google Play),
  expose `products: StateFlow<List<StoreProduct>>` với cờ `owned`, `purchaseEvents`,
  `connect`, `purchase`, `restorePurchases`, `disconnect`. `owned` được cập nhật lại khi query
  lúc connect, khi có purchase update, và khi restore.
- `WzBaseApplication.onCreate` đã gọi `billingRepository.connect(billingProducts)` khi vào app.
- `core/common/PremiumGate` (interface: `isPremiumBlocking()` + `observePremium()`) tồn tại nhưng
  chưa có binding thật — app hiện dùng mặc định "never premium" qua `@BindsOptionalOf`.
- `di/AppModule.provideAdServeGate` đã tổng hợp `PremiumGate` (optional) + remote kill-switch
  thành `AdServeGate`; ads đã tôn trọng premium một khi `PremiumGate` được bind thật.
- `feature/premium/PremiumProducts` là điểm cấu hình danh mục gói (per-app business logic).

Khoảng trống cần lấp:

1. **Logic xác định premium** — hiện chưa có nơi nào tính "user premium" từ `StoreProduct.owned`.
   Cần một `BillingPremiumGate : PremiumGate` dẫn xuất từ `BillingRepository.products`: premium
   khi có ít nhất một gói thuộc danh sách premium được cấu hình và đang owned. Người dùng chưa
   có kết quả query (products rỗng) → không premium. Vì `products` cập nhật trên mọi thay đổi
   giao dịch (mua, hủy, restore, hết hạn được billing báo), flow dẫn xuất sẽ tự phản ứng.
2. **Cấu hình gói premium** — danh sách product id được tính là premium là logic riêng từng app;
   bổ sung vào `PremiumProducts` (ví dụ `PREMIUM_PRODUCT_IDS`), inject vào gate qua qualifier để
   `core/billing` không phụ thuộc `feature/premium`.
3. **DI binding** — bind `BillingPremiumGate` thành `PremiumGate`. Khi đó
   `Optional<PremiumGate>` trong `provideAdServeGate` nhận instance thật → ads bị chặn khi premium.
4. **Màn hình các gói** — `PremiumViewModel`/`PremiumActivity` expose `isPremium` để hiển thị
   trạng thái premium (chuyển subtitle giữa "free" và "premium"). Cờ "đã sở hữu" trên từng item
   đã hoạt động sẵn qua `StoreProduct.owned`.

Không thay đổi `BillingRepository`/`BillingLibrary`; không thêm server-side validation
(ngoài phạm vi SDD §2).

## Rủi ro / câu hỏi còn mở

- Sự kiện "gói hết hiệu lực" phụ thuộc vào việc `BillingLibrary` báo qua purchase update; nếu
  library không emit sự kiện hết hạn, `owned` chỉ giảm ở lần query tiếp theo (restore/re-open).
  Gate chỉ phản ánh `products`, không tự phát hiện hết hạn.
- Danh sách premium product id thật chưa chốt (SDD §7); `PREMIUM_PRODUCT_IDS` chỉ là mặc định
  cho template, app thật chỉnh tại `PremiumProducts`.

## Danh sách Task

Chỉ liệt kê thông tin tĩnh: thứ tự và dependency, do architect quyết định một lần. Không
có cột status; muốn biết trạng thái hiện tại thì đọc đúng task file.

| id | title | depends_on |
|---|---|---|
| 01 | Premium gate: dẫn xuất trạng thái premium từ billing ownership | — |
| 02 | Bind premium gate để ads tôn trọng trạng thái premium | 01 |
| 03 | Màn hình các gói hiển thị trạng thái premium | 02 |
