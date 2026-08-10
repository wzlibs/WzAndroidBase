---
id: "01"
title: "Nâng cấp BaseAdapter hỗ trợ multi view type (tương thích ngược)"
status: in_review
depends_on: []
sdd_ref: docs/sdd/quang-cao.md#màn-hình-danh-sách-nội-dung
---

# Task 01: Nâng cấp BaseAdapter hỗ trợ multi view type (tương thích ngược)

## Mục tiêu

`core/ui/BaseAdapter` hỗ trợ danh sách nhiều loại row (mỗi item quyết định view type của
nó) trong khi 3 adapter đang dùng nó (Settings, Premium, Language) vẫn compile và hoạt
động không đổi — không được phá API của chúng.

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/core/ui/BaseAdapter.kt` — mở rộng.
- Không sửa `SettingsAdapter`/`PremiumAdapter`/`LanguageAdapter` (phải compile nguyên vẹn).
- Không sửa `ContentListAdapter` (task 02).

## Tiêu chí hoàn thành

- [ ] `BaseAdapter` route view type qua item: mỗi view type có binding factory và bind
      riêng (có default cho case 1 loại — API cũ không đổi).
- [ ] Toàn bộ project compile (3 adapter cũ không cần sửa dòng nào).
- [ ] Không có warning/broken contract từ `ListAdapter.getItemViewType`.

## Verification

- `./gradlew compileDebugKotlin`

## Ghi chú kỹ thuật

**Bắt buộc:** giữ nguyên các member hiện có của `BaseAdapter` (constructor `diffCallback`,
`createBinding(inflater, parent)`, `bind(vb, item, position)`, `ViewHolder`) — task 02
phụ thuộc vào contract này.

- Thêm `protected open fun getItemViewType(item: T): Int = 0`.
- Thêm `protected open fun createBinding(inflater, parent, viewType: Int): VB` default
  delegate về `createBinding(inflater, parent)`.
- Thêm `protected open fun bind(vb, item, position, viewType: Int)` default delegate về
  `bind(vb, item, position)`.
- Override `getItemViewType(position)` → `getItemViewType(getItem(position))`;
  `onCreateViewHolder` dùng biến thể 3 tham số; `onBindViewHolder` truyền `getItemViewType`.
- Verify nhanh: chạy test của Settings/Premium/Language nếu có (`./gradlew testDebugUnitTest`)
  để chắc adapter cũ không đổi hành vi.

## Developer Notes

<!-- Developer điền trước khi chuyển task sang done -->

### Đã thay đổi

- `core/ui/BaseAdapter.kt`: thêm `getItemViewType(item)` (default 0), `createBinding(inflater, parent, viewType)` (default delegate về API 2 tham số), `bind(vb, item, position, viewType)` (default delegate về API 3 tham số). Override `getItemViewType(position)` → theo item; `onCreateViewHolder`/`onBindViewHolder`/`ViewHolder.bind` route qua viewType.
- Không sửa `SettingsAdapter`/`PremiumAdapter`/`LanguageAdapter` — chúng compile nguyên vẹn (dùng default path).

### Đã kiểm chứng

- `./gradlew compileDebugKotlin` → BUILD SUCCESSFUL.
- `testDebugUnitTest` cho settings/language/premium: 13 tests, 3 fail — đều là `PremiumViewModelTest` pre-existing (restore/purchase events, đã xác nhận fail từ trước rework, không liên quan adapter/base).

### Deviation / vấn đề còn lại (nếu có)

- Với adapter multi-type, `VB` phải khai là common supertype `ViewBinding` (vì 1 generic duy nhất) và bind route viewType bằng cast — ghi chú đã thêm KDoc hướng dẫn; ContentListAdapter (task 02) sẽ theo cách này.

