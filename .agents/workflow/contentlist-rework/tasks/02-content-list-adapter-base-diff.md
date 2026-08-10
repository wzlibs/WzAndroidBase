---
id: "02"
title: "ContentListAdapter dùng BaseAdapter + DiffUtil cho ContentListRow"
status: in_review
depends_on: ["01"]
sdd_ref: docs/sdd/quang-cao.md#màn-hình-danh-sách-nội-dung
---

# Task 02: ContentListAdapter dùng BaseAdapter + DiffUtil cho ContentListRow

## Mục tiêu

`ContentListAdapter` không còn là `RecyclerView.Adapter` thuần: kế thừa `BaseAdapter`,
cập nhật danh sách qua DiffUtil (không `notifyDataSetChanged`), vẫn render đủ 2 loại row
(item nội dung + native ad) và giữ nguyên hành vi click item khoá.

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/feature/contentlist/ContentListAdapter.kt` — viết lại trên
  `BaseAdapter`.
- `ContentListRow.kt` / `ContentListActivity.kt` — chỉ sửa nếu thật cần (không nên).
- Task 03 xử lý `reload()` của native ad — task này chỉ chuyển cấu trúc adapter, giữ
  nguyên hành vi bind hiện có.

## Tiêu chí hoàn thành

- [ ] `ContentListAdapter` extends `BaseAdapter<ContentListRow, ViewBinding>` với DiffUtil
      riêng: `areItemsTheSame` theo `item.id` (row item) và 1 key cố định cho native ad;
      `areContentsTheSame` theo equality của row.
- [ ] Bỏ `notifyDataSetChanged`; vẫn expose `submitList` (kiểu `ListAdapter`).
- [ ] Click item khoá vẫn dẫn tới `onLockedItemClick` với đúng item id.

## Verification

- `./gradlew compileDebugKotlin`
- `./gradlew testDebugUnitTest --tests "com.wz.base.feature.contentlist.*"`

## Ghi chú kỹ thuật

**Bắt buộc:** dùng đúng base nâng cấp ở task 01 — override `getItemViewType`,
`createBinding(inflater, parent, viewType)` và `bind(vb, item, position, viewType)`;
không quay lại `RecyclerView.Adapter` thô.

- DiffUtil cho `ContentListRow.Item`: key = `content.id`; cho `NativeAd`: key cố định (vd.
  `"native-ad"`). DiffUtil giữa item↔native ad là khác type → contents khác nhau là đúng.
- `onLockedItemClick` giữ kiểu `((String) -> Unit)?` để `ContentListActivity` không đổi.
- Hướng test JVM thuần (không Robolectric): tách DiffUtil/`getItemViewType` thành member
  dễ assert, hoặc kiểm qua `ContentListRow` mapping — chi tiết ở task 06.

## Developer Notes

<!-- Developer điền trước khi chuyển task sang done -->

### Đã thay đổi

- `ContentListAdapter` viết lại: extends `BaseAdapter<ContentListRow, ViewBinding>`; override `getItemViewType(item)`, `createBinding(inflater, parent, viewType)` (Item vs NativeAd binding), `bind(vb, item, position)` route theo row (sealed `when`). Bỏ `notifyDataSetChanged`/`RecyclerView.Adapter`, bỏ 2 class ViewHolder nội bộ.
- `createBinding` 2 tham số (abstract của base) được stub bằng `error(...)` vì adapter này luôn đi qua biến thể viewType.
- Companion expose `viewTypeOf(item)` và `diffCallback` (internal) cho test task 06; `CONTENT_ITEM`/`NATIVE_AD_ITEM` giữ giá trị 0/1.
- DiffUtil: `areItemsTheSame` theo `content.id` (item) / key native-ad (hằng); `areContentsTheSame` theo equality.

### Đã kiểm chứng

- `./gradlew compileDebugKotlin` → BUILD SUCCESSFUL.
- `testDebugUnitTest --tests "com.wz.base.feature.contentlist.*"` → BUILD SUCCESSFUL (8 tests).
- `ContentListActivity` không đổi — vẫn gọi `adapter.submitList(rows)` (API của `ListAdapter`) và `adapter.onLockedItemClick`.

### Deviation / vấn đề còn lại (nếu có)

- Hành vi bind được giữ nguyên từ bản cũ (title/lock label/click) — đã bao gồm phần việc của task 03 (không còn `reload()` vì view tự load); xem task 03.

