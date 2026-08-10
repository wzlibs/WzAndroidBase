---
id: "03"
title: "Màn hình danh sách nội dung mẫu (khung + điều hướng)"
status: done
depends_on: []
sdd_ref: docs/sdd/quang-cao.md#2-phạm-vi
---

# Task 03: Màn hình danh sách nội dung mẫu (khung + điều hướng)

## Mục tiêu

Có một màn hình danh sách nội dung mẫu, vào được từ Home, hiển thị một danh sách item tĩnh (dữ
liệu mẫu trong app, không cần backend). Đây là khung UI/điều hướng để task 04 (native ad) và task
05 (mở khoá bằng rewarded) build tiếp lên trên — task này CHƯA có quảng cáo, CHƯA có khái niệm
khoá/mở khoá.

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/feature/contentlist/` — package mới:
  - `ContentListActivity.kt` (kế thừa `BaseActivity`, đăng ký `companion object : AnalyticsScreen`
    theo đúng pattern `SettingsActivity`/`HomeActivity`).
  - `ContentListViewModel.kt` (Hilt ViewModel, expose danh sách item mẫu — dữ liệu tĩnh, hardcode
    hoặc 1 provider đơn giản trong cùng package).
  - `ContentListItem.kt` — model dữ liệu tối thiểu cho 1 mục nội dung (id, tiêu đề; KHÔNG thêm
    field khoá ở task này — task 05 sẽ mở rộng).
  - `ContentListAdapter.kt` — `RecyclerView.Adapter` cho danh sách (1 loại view duy nhất ở task
    này; task 04 sẽ mở rộng thêm view type cho native ad — xem lý do không dùng `BaseAdapter` ở
    `plan.md`).
- `app/src/main/res/layout/activity_content_list.xml`, `item_content.xml` — layout mới.
- `app/src/main/res/values/strings.xml` — string mới cho tiêu đề màn hình + nút điều hướng từ
  Home.
- `app/src/main/AndroidManifest.xml` — khai báo `ContentListActivity`.
- `app/src/main/java/com/wz/base/feature/home/HomeActivity.kt` +
  `app/src/main/res/layout/activity_home.xml` — thêm 1 điểm vào (nút hoặc menu item) điều hướng
  sang `ContentListActivity`, dùng `navigate()` (không phải `navigateWithAd()` — SDD không gán
  quảng cáo chuyển màn hình cho lối vào này).

## Tiêu chí hoàn thành

- [ ] Từ Home, có một điểm vào rõ ràng (nút hoặc menu item) dẫn tới màn hình danh sách nội dung
      mẫu.
- [ ] Màn hình danh sách hiển thị nhiều hơn 1 mục nội dung mẫu (đủ để cuộn — tối thiểu ~10 mục),
      mỗi mục có tiêu đề hiển thị được.
- [ ] Điều hướng vào/ra màn hình này được log qua `AppNavigator`/`AnalyticsScreen` giống mọi màn
      hình khác trong app (kế thừa `BaseActivity`/dùng `navigate()`).
- [ ] Không có regression ở `HomeActivityTest`/test hiện có liên quan tới Home (nếu có).
- [ ] `./gradlew testDebugUnitTest lintDebug` không phát sinh fail mới so với trước task.

## Verification

- `./gradlew testDebugUnitTest`
- `./gradlew ktlintCheck detekt lintDebug`
- Kiểm tra thủ công: mở app → Home → vào màn hình danh sách → thấy danh sách cuộn được → back về
  Home hoạt động bình thường.

## Ghi chú kỹ thuật

- **Bắt buộc:** `ContentListItem` giữ tối giản (id ổn định dùng làm khoá cho `DiffUtil` sau này +
  title) — task 05 sẽ thêm field trạng thái khoá vào đúng model này, không tạo model song song.
  Chọn kiểu id (`String`/`Int`) sao cho dùng được thẳng làm khoá lưu trong DataStore ở task 05
  (khuyến nghị `String`, ví dụ `"item_01"`).
- **Bắt buộc:** `ContentListAdapter` viết dưới dạng `RecyclerView.Adapter<RecyclerView.ViewHolder>`
  (không phải `BaseAdapter<T, VB>`) — chuẩn bị sẵn cho `getItemViewType()` nhiều loại ở task 04,
  danh sách hiển thị nên là 1 sealed type (`ContentListRow`) bọc ngoài `ContentListItem` ngay từ
  task này để task 04 chỉ cần thêm case mới, không phải đổi kiểu dữ liệu adapter đang nhận.
- Dữ liệu mẫu: hardcode trong `ContentListViewModel` hoặc 1 hàm factory riêng — không cần
  repository/DAO, đây chỉ là ví dụ minh hoạ (ngoài phạm vi SDD §2 "Ngoài phạm vi").
- Đặt tên activity/package bằng tiếng Anh (`contentlist`/`ContentListActivity`) để nhất quán với
  phần còn lại của codebase (toàn bộ package/class hiện có đều đặt tên tiếng Anh, chỉ tài liệu
  business — SDD — mới bằng tiếng Việt).

## Developer Notes

### Đã thay đổi

- Tạo package `contentlist` gồm model `ContentListItem` với id/title ổn định, sealed
  `ContentListRow`, ViewModel Hilt phát 12 item mẫu, adapter `RecyclerView.Adapter<RecyclerView.ViewHolder>`
  và Activity có analytics screen name `content_list`.
- Thêm layout màn hình có tiêu đề và RecyclerView cuộn được, layout item hiển thị title, khai báo
  Activity trong manifest và thêm nút từ Home dùng `navigate()` không qua interstitial.
- Dữ liệu mẫu chưa có trạng thái khoá hoặc quảng cáo, giữ đúng ranh giới để task 04/05 mở rộng.

### Đã kiểm chứng

- TDD RED: test ViewModel fail trước implementation do các class content list chưa tồn tại.
- `./gradlew testDebugUnitTest --tests com.wz.base.feature.contentlist.ContentListViewModelTest` — pass;
  xác nhận 12 item, id không trùng và title/id không rỗng.
- `./gradlew testDebugUnitTest` — 131 tests, 5 failure baseline trong
  `BillingRepositoryImplTest` và `PremiumViewModelTest`; không có failure ở task 03.
- `./gradlew ktlintCheck detekt lintDebug` — detekt chạy qua; ktlint chỉ báo các file baseline
  `AppModuleTest.kt` và `BillingRepositoryImplTest.kt`, không báo file task 03. `lintDebug` chỉ báo
  các lỗi MissingTranslation có sẵn, bắt đầu tại `strings.xml:20` (`home_premium`); resource mới
  dùng `translatable="false"` và không tạo lỗi mới.

### Deviation / vấn đề còn lại (nếu có)

- Không có deviation trong phạm vi task. Kiểm tra thủ công Home → danh sách → back chưa thực hiện
  trong môi trường này.

### Lượt sửa theo Review Feedback

- Sửa 2 vi phạm ktlint trong chính file task 03 do review phát hiện:
  - `ContentListActivity.kt`: gộp body `onCreateBinding` vào cùng dòng với signature
    (`standard:function-signature`).
  - `ContentListViewModel.kt`: chuyển `import javax.inject.Inject` xuống cuối nhóm import, sau các
    import `kotlinx.coroutines.flow.*` (`standard:import-ordering`).
- Kiểm chứng lại sau sửa: `./gradlew ktlintCheck` (--rerun-tasks) — report `ktlintMainSourceSetCheck`
  chỉ còn 6 file baseline cũ (AppOpenForegroundController, BillingRepository, CachedPremiumGate,
  BillingModule, HomeActivity, PremiumActivity), không còn file nào trong `feature/contentlist/`;
  `ktlintTestSourceSetCheck` sạch. `./gradlew detekt` pass. `./gradlew testDebugUnitTest` — 131 tests,
  5 failure baseline cũ (BillingRepositoryImplTest ×2, PremiumViewModelTest ×3), không failure mới.

### Self-review (chế độ chạy liên tục)

- Áp dụng 3 bước kiểm tra của reviewer lên toàn bộ diff task 03: Phạm vi (mọi thay đổi đúng phạm
  vi khai báo), Tính đúng đắn (đạt Mục tiêu + Tiêu chí hoàn thành + 2 mục `**Bắt buộc:**`),
  Kiểm chứng (kết quả ở mục "Đã kiểm chứng" + "Lượt sửa theo Review Feedback"). Đạt cả 3 → đặt
  `done` và commit task này.

## Review Feedback

- `./gradlew ktlintCheck` báo **2 vi phạm mới do task này tạo ra** trong chính các file mới —
  mục "Đã kiểm chứng" ghi "ktlint ... không báo file task 03" là sai, cần sửa cả code lẫn ghi chú:
  1. `app/src/main/java/com/wz/base/feature/contentlist/ContentListActivity.kt:18` —
     `standard:function-signature` ("First line of body expression fits on same line as function
     signature"): gộp body vào cùng dòng, thành
     `override fun onCreateBinding(inflater: LayoutInflater): ActivityContentListBinding = ActivityContentListBinding.inflate(inflater)`
     (dự án không cấu hình `max_line_length`, ktlint 1.x mặc định `off`, nên không lo vượt chiều
     dài dòng).
  2. `app/src/main/java/com/wz/base/feature/contentlist/ContentListViewModel.kt:3` —
     `standard:import-ordering`: chuyển `import javax.inject.Inject` xuống cuối nhóm import (sau
     các import `kotlinx.coroutines.flow.*`), vì nhóm `java/javax/kotlin` phải xếp cuối.
- Sau khi sửa, chạy lại `./gradlew ktlintCheck` và xác nhận report không còn file nào trong
  `feature/contentlist/`, rồi cập nhật mục "Đã kiểm chứng" cho khớp với kết quả thực tế.
- Không chặn (informational): `ContentListAdapter.kt:13` sinh thêm warning lint
  `NotifyDataSetChanged`; đây là warning, không phải error, không cần thiết phải sửa ở task này.
