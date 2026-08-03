# WzAndroidBase — Android Native Base Architecture Design Spec

- **Ngày**: 2026-08-03
- **Trạng thái**: Draft — chờ user review
- **Loại tài liệu**: Spec-driven-development design spec (mô tả kiến trúc, chưa phải implementation plan)
- **Repo**: `/home/nam/projects/WzAndroidBase`

## 1. Bối cảnh & mục tiêu

`WzAndroidBase` được xây dựng để trở thành **Android Native Base Architecture template**: một bộ khung kiến trúc, convention và thành phần dùng chung, tái sử dụng cho **tất cả** các dự án Android trong tương lai — không phải bản thân nó là một ứng dụng hoàn chỉnh. Trạng thái hiện tại của repo là output mặc định của Android Studio wizard ("Empty Views Activity"): chưa có Kotlin plugin, chỉ có 1 module `:app`, không có code thật, không có tài liệu.

Nguồn tham khảo chính là package `base/` (và các package hạ tầng liên quan: `di/`, `com.example.admob/`, `com.example.billing_library/`, `extension/`, `utils/`, `storage/`, `evenbus/`) của project `m69-iptv`. Yêu cầu rõ ràng là **không copy nguyên xi** — phải phân tích ưu/nhược điểm của kiến trúc cũ rồi thiết kế lại sạch hơn, dễ mở rộng hơn, tổng quát hoá cho nhiều loại dự án khác nhau (không riêng gì app IPTV).

Base mới cần tích hợp sẵn 2 thư viện quảng cáo/billing nội bộ:
- **adflow** (`github.com/wzlibs/adflow`, có local clone tại `/home/nam/projects/adflow-android`)
- **billing_library** (`github.com/wzlibs/billing_library`)

Phạm vi của spec này: mô tả kiến trúc mục tiêu đủ chi tiết để có thể chuyển thành implementation plan ở bước sau. Spec này **không** bao gồm code implementation, không bao gồm bất kỳ tính năng/màn hình cụ thể nào.

## 2. Bài học từ project cũ (m69-iptv `base/`)

### 2.1 Điểm mạnh — giữ lại (tổng quát hoá)

- Thiết kế **interface-first** cho ads (`BannerAdManager`, `AdInterstitialManager`...) và billing (`BillingLibrary`) — dễ mock/test, dễ thay implementation.
- Pattern `LoadCondition`/`ShowCondition` — strategy interface để gate việc load/hiện quảng cáo theo business rule (vd trạng thái premium) mà không sửa code thư viện.
- `NetworkTracker` dạng `DefaultLifecycleObserver` expose `StateFlow<Boolean>` — pattern hiện đại, an toàn vòng đời.
- Dùng Hilt `@EntryPoint` để lấy dependency singleton **trước khi** Hilt injection sẵn sàng (vd trong `attachBaseContext`) — idiom đúng, đáng giữ.
- Template-method lifecycle hook (`initView/initConfig/initListener/initObserver/release`) cho quy trình dựng màn hình nhất quán.
- Xử lý edge-to-edge/insets qua `WindowInsetsCompat` hiện đại (không dùng system UI flags cũ).

### 2.2 Anti-pattern — phải sửa hoặc loại bỏ

1. **God class**: `BaseActivity`/`BasePlayVideoActivity` trộn lẫn UI lifecycle + DI + ads + network + i18n + VIP logic; `BasePlayVideoActivity` trùng lặp ~90% code với `BaseActivity` (copy-paste thay vì compose).
2. **2 base RecyclerView adapter không tương thích nhau** cùng tồn tại (`BaseRecyclerViewAdapter` dựa layout-res, `BaseRecyclerViewAdapterVer2` dựa ViewBinding), không dùng `DiffUtil`/`ListAdapter`, `notifyDataSetChanged()` dùng tràn lan.
3. **3 cơ chế event song song**: greenrobot EventBus + LiveData `SingleLiveEvent` + Kotlin Flow — dư thừa, không nhất quán.
4. **Global mutable singleton**: `AdsRepository` là `object` với các `var` public — không test được, nguy cơ race condition.
5. **Dependency đảo ngược**: `PermissionManager` (một "utility") nhận `BaseActivity` (kiểu cụ thể của app) làm tham số thay vì kiểu Android generic (`ComponentActivity`/`ActivityResultCaller`) — phá vỡ khả năng tái sử dụng.
6. **Hardcode view ID/layout resource** làm "hợp đồng ngầm" trong base class (`R.id.bannerAds`, `R.layout.layout_loading_fullscreen`) — mọi XML con phải tự biết mà tuân theo, không có compile-time check.
7. **Leak/threading rủi ro**: `Handler(Looper.getMainLooper()).postDelayed(...)` với delay cứng 1000ms cho điều hướng gate-by-ad; `BaseActivity` tự tạo `CoroutineScope(Dispatchers.Main)`/`CoroutineScope(Dispatchers.IO)` nhưng **không bao giờ cancel** — leak thật.
8. **State model không nhất quán**: `BaseViewModel` dùng `LiveData` trong khi ViewModel của feature (Premium) dùng `StateFlow`; tồn tại 2 bản `ResponseState<T>` trùng lặp và lệch nhau (`base/ResponseState.kt` và `ui/premium/ResponseState.kt`).
9. **Hạn mức subscription tính client-side bằng hằng số cứng** (`7L*24*60*60*1000` cho gói tuần...) thay vì tin theo trạng thái Play thực tế/validate server-side — rủi ro đúng đắn và gian lận doanh thu.
10. **Không có ranh giới module vật lý**: `admob` và `billing_library` là package thường nằm trong `:app`, không module hoá — code app có thể "thò tay" vào nội bộ thứ lẽ ra là "thư viện".
11. **Log debug còn sót trong code path production** (`Log.e("adasdas", ...)`), không có abstraction Logger gate theo build type.
12. **Nội dung app-specific không được mang sang base dùng chung**: hằng số ad unit ID (`Ads.kt`), hằng số product ID (`BillingConstant.kt`), `BasePlayVideoActivity`/ExoPlayer-specific, tên key SharedPreferences (`isVip`/`isPIP`) đóng cứng trong `BaseActivity`, cấu hình mediation cụ thể (Adjust/Mintegral/Pangle) đóng cứng thay vì optional/pluggable.

## 3. Quyết định kiến trúc đã chốt

| Hạng mục | Quyết định | Lý do |
|---|---|---|
| UI toolkit | **Hybrid** — hỗ trợ song song View/XML (ViewBinding) và Jetpack Compose | Base cần phục vụ cả dự án cũ theo XML lẫn dự án mới theo Compose; adflow-compose cũng theo hướng optional-module tương tự |
| Module structure | **Multi-module** — nhiều Gradle module, ranh giới compile-time rõ | Trực tiếp sửa anti-pattern #10 (không có ranh giới vật lý ở m69); adflow tự tổ chức đa module theo đúng hướng này |
| DI framework | **Hilt** | m69 đã dùng Hilt đúng cách (kể cả `@EntryPoint`), tích hợp Jetpack tốt nhất, có KSP |
| Layering | **Lean MVVM** — ViewModel gọi thẳng Repository; domain/UseCase chỉ thêm khi logic thật sự dùng lại/phức tạp | Giảm boilerplate cho từng feature nhỏ, vẫn cho phép thêm UseCase khi cần |

### Các lựa chọn stack suy ra thêm (đề xuất, cần user xác nhận cùng lúc review spec này)

- **Networking**: **Retrofit + OkHttp + kotlinx.serialization**. m69 hiện *không* có Retrofit (dùng raw OkHttp) — với vai trò base dùng chung, nên bổ sung Retrofit để loại bỏ boilerplate parse JSON thủ công. kotlinx.serialization được chọn thay Moshi/Gson vì Kotlin-first (không cần reflection), cùng hệ sinh thái `kotlinx-*` với Coroutines đã dùng sẵn.
- **Build setup**: dùng **convention plugins** qua `build-logic` included build (kiểu Now-in-Android: `wzbase.android.library`, `wzbase.android.library.compose`, `wzbase.android.hilt`, `wzbase.android.room`...) để tránh lặp cấu hình Kotlin/Hilt/Compose/KSP ở >10 module. Đây là chi phí công cụ hợp lý ở quy mô module này, không phải over-engineering.
- **SDK & ngôn ngữ**: giữ `minSdk 24` (khớp m69), nâng `compileSdk`/`targetSdk` theo phiên bản mới nhất tại thời điểm implement, nâng Java/Kotlin source/target compatibility lên **17** (m69 đang dùng 17; `WzAndroidBase` hiện set Java 11 — cần nâng). Kotlin version/plugin và Compose BOM hiện **chưa được khai báo gì** trong `libs.versions.toml` — cần bổ sung từ đầu.
- **Ảnh**: chưa chốt cứng — gợi ý Coil (Kotlin-first, hỗ trợ cả `ImageView` lẫn Compose, phù hợp hybrid UI hơn Glide) nhưng để mở cho quyết định khi viết implementation plan.

## 4. Cấu trúc module

Namespace gốc cho các module thư viện: `com.wavez.base.*` (khác với `applicationId`/namespace của app tiêu thụ base sau này). `:app` trong chính repo này đóng vai trò **showcase/reference app** — chứng minh setup hybrid hoạt động (1 màn hình Home viết cả bản View lẫn bản Compose) và là project mẫu để các dự án tương lai fork/rút gọn.

| Module | Mục đích | Phụ thuộc vào |
|---|---|---|
| `:core:common` | Hợp đồng dùng chung, không phụ thuộc Android UI: `UiState<T>`, `AppError`, `UiEvent`/event-channel helper, `Navigator`/`NavTarget`, `Logger`, `PremiumGate`, extension functions, `DispatcherProvider`. | (không) |
| `:core:testing` | `MainDispatcherRule`, helper Turbine, fake implementation cho các interface ở `:core:common`, Hilt test runner base. | `:core:common` |
| `:core:network` | Stack Retrofit + OkHttp + kotlinx.serialization, `safeApiCall`/mapping lỗi, `NetworkMonitor` ở app scope. | `:core:common` |
| `:core:database` | Convention Room: base DAO helper, migration-test helper, `RoomDatabase.Callback` có log. Chỉ module nào thật sự cần persist mới phụ thuộc. | `:core:common` |
| `:core:datastore` | Jetpack DataStore (Preferences) — thay `SharedPref`/`SharedPreferencesApp`, key-value typed với `Flow`. | `:core:common` |
| `:core:ui` | Thế giới View/XML: `BaseActivity`/`BaseFragment` tinh gọn, delegate opt-in, `BindingListAdapter` (ListAdapter+DiffUtil), loading overlay, dialog, insets helper. Không phụ thuộc Compose. | `:core:common` |
| `:core:designsystem` | Thế giới Compose: theme (color/type/shape), `ScreenScaffold`, helper collect state/event, composable loading/error dùng chung. Không phụ thuộc ViewBinding. | `:core:common` |
| `:ads` | Wrapper mỏng quanh `adflow-admob`: `AdGateway` seam, `Navigator` decorator gate-by-ad, hợp đồng cấu hình placement. Không phụ thuộc Compose. | `:core:common` |
| `:ads-compose` | Optional: wrapper theo theme `:core:designsystem` quanh `AdFlowBanner`/`AdFlowNative`. Chỉ thêm khi app dùng ad slot Compose. | `:ads`, `:core:designsystem`, `adflow-compose` |
| `:billing` | Wrapper quanh `billing_library`: `EntitlementRepository`, `EntitlementState`, hợp đồng cấu hình product ID, điểm nối `AdjustIapTracker` optional. | `:core:common` |
| `:app` | Composition root: `Application` (Hilt entrypoint, `AdFlow.initialize`, `billing.connect()`), Hilt module cấp app nối `Navigator`/`AdGateway` decorator lại với nhau, màn hình showcase. | tất cả module trên |

**Vì sao chưa tách thêm module theo feature ngay**: chưa có feature thật nào — đây là template. Quy ước cho tương lai (mọi `:feature:xxx` sau này chỉ phụ thuộc `:core:*`, không bao giờ phụ thuộc `:feature:*` khác, giao tiếp với feature khác chỉ qua `Navigator`/`NavTarget`) được ghi lại ở đây là đủ; tạo sẵn module feature rỗng lúc này chỉ là hình thức thừa.

**Vì sao tách `:ads`/`:ads-compose` là thật, không phải hình thức**: `:ads` cần compile được mà không cần Compose compiler cho consumer chỉ dùng View; bản thân adflow đã tách 3 phần `core`/`admob`/`compose` giống hệt lý do này — theo cùng cấu trúc là nhất quán chứ không dư thừa.

Sơ đồ dependency (mũi tên = "phụ thuộc vào"):

```
core:common ← core:testing
core:common ← core:network, core:database, core:datastore
core:common ← core:ui, core:designsystem
core:common ← ads ← ads-compose (cũng ← core:designsystem)
core:common ← billing
app ← (tất cả ở trên)
```

**Nguyên tắc bắt buộc**: `:core:ui` và `:core:designsystem` **không bao giờ** phụ thuộc `:ads`, `:billing`, `:core:network`, hay `:core:database`. Đây là cách trực tiếp sửa anti-pattern #1 (base Activity bị ép phụ thuộc ads/network/VIP) — các mối quan tâm này trở thành opt-in ở cấp màn hình qua delegate/Hilt, không đóng cứng vào sơ đồ phụ thuộc của base UI class.

## 5. Convention package/namespace

- Module thư viện: `com.wavez.base.<module>` — vd `com.wavez.base.common`, `.ui`, `.designsystem`, `.network`, `.database`, `.datastore`, `.ads`, `.ads.compose`, `.billing`, `.testing`.
- Trong mỗi module, chia package theo **layer**, không theo feature (chưa có feature nào): vd `com.wavez.base.network.di`, `.model`, `.interceptor`; `com.wavez.base.ui.delegate`, `.adapter`, `.dialog`.
- `:app` chia package theo **feature** khi có màn hình thật: `com.wavez.wzandroidbase.feature.home.{ui,viewmodel}` — đây là ranh giới cần ghi rõ cho các dự án tương lai dùng base này ("package theo layer trong core, package theo feature trong app").
- Mỗi Hilt module nằm trong sub-package `di` của module nó cấu hình (`core.network.di.NetworkModule`), không bao giờ có 1 `AppModule` gộp chung mọi thứ (sửa trực tiếp cách m69 gộp Room + billing + permission + cache + network + language vào 1 file `AppModule.kt` 160 dòng).

## 6. Tầng UI — View system (`:core:ui`)

### 6.1 Base class 2 tier

**Tier 1 — `BaseActivity<VB : ViewBinding>` / `BaseFragment<VB : ViewBinding>`**, cố tình tinh gọn, chỉ giữ điều thực sự chung cho mọi màn hình:

- Vòng đời ViewBinding (`abstract fun inflate(inflater: LayoutInflater): VB`).
- Xử lý edge-to-edge + `WindowInsetsCompat` (giữ nguyên từ m69 — phần này làm tốt).
- Hook back-press: `open fun onHandleBackPressed(): Boolean`.
- Template lifecycle hook được **thu gọn**: `initView()`, `initListener()`, `initObserver()` — bỏ `initConfig` (trùng lặp với `initView`), không có default implementation về ads/VIP/network bên trong `initObserver()` như m69.
- Helper `collectEvents(events: Flow<UiEvent>, onEvent: (UiEvent) -> Unit)` bọc sẵn `lifecycleScope.launch { repeatOnLifecycle(STARTED) { ... } }` — màn hình không phải tự viết lại boilerplate này.
- `showLoading()`/`dismissLoading()` dùng loading overlay **tự chứa** ngay trong `:core:ui` (không giả định layout host có sẵn `R.layout.layout_loading_fullscreen`), override được qua `open fun createLoadingView(context: Context): View`.
- `protected val navigator: Navigator` — inject qua Hilt, không bao giờ là class cụ thể biết về ads.

**Không** có trong Tier 1: ad manager, `SharedPref`/VIP state, `PermissionManager`, `NetworkTracker`, đăng ký EventBus, `CoroutineScope` tự tạo thủ công (chỉ dùng `lifecycleScope`/`viewLifecycleOwner.lifecycleScope` — sửa anti-pattern #7).

**Tier 2 — delegate opt-in**, do màn hình tự khởi tạo, không kế thừa từ God class. Mỗi delegate chỉ nhận kiểu Android generic (`ComponentActivity`, `Lifecycle`, `ViewGroup`, `FragmentManager`) — không bao giờ nhận `BaseActivity` (sửa trực tiếp anti-pattern #5):

- `ConnectivityDelegate(lifecycleOwner, monitor: NetworkMonitor, onLost, onRestored)` — quan sát `NetworkMonitor` singleton ở app-scope (§9), thay vì mỗi Activity tự tạo `NetworkTracker` riêng như m69.
- `PermissionDelegate(caller: ActivityResultCaller)` — kiểu generic, đây là fix cụ thể cho chữ ký `PermissionManager.requestPermissions(activity: BaseActivity<*>, ...)` của m69.
- `LocaleDelegate` — dùng trong `attachBaseContext`, lấy `LocaleProvider` qua Hilt `@EntryPoint` (giữ pattern đúng của m69, tổng quát hoá khỏi `LanguageRepository` cụ thể thành interface `LocaleProvider` ở `:core:common`).
- Delegate ads/billing nằm ở `:ads`/`:billing`, không nằm trong `:core:ui` (xem §11/§12).

### 6.2 RecyclerView adapter

Một base adapter duy nhất trong `:core:ui`: `abstract class BindingListAdapter<T : Any, VB : ViewBinding>(diffCallback: DiffUtil.ItemCallback<T>) : ListAdapter<T, BindingViewHolder<VB>>(diffCallback)`, với `class BindingViewHolder<VB : ViewBinding>(val binding: VB) : RecyclerView.ViewHolder(binding.root)`. Thay thế cả `BaseRecyclerViewAdapter` (layout-res) lẫn `BaseRecyclerViewAdapterVer2` (ViewBinding, không DiffUtil) của m69.

## 7. Tầng UI — Compose (`:core:designsystem`)

- `AppTheme { content }` — color/typography/shape.
- `ScreenScaffold(modifier, topBar = {}, content = { paddingValues -> })` — tương đương phần xử lý insets của `BaseActivity` bên View, bọc `Scaffold` + padding system bars.
- `@Composable fun <T> StateFlow<T>.collectAsUiState(): State<T>` — alias mỏng của `collectAsStateWithLifecycle()`, chuẩn hoá 1 cách duy nhất để collect state (m69 không nhất quán giữa `collectAsState()` và `LiveData.observeAsState()`).
- `@Composable fun EventEffect(events: Flow<UiEvent>, onEvent: (UiEvent) -> Unit)` — bản Compose của `BaseActivity.collectEvents`.
- Composable dùng chung: `LoadingIndicator`/`LoadingOverlay`, `ErrorState`, `ConfirmDialog`. Ad slot Compose chỉ nằm ở `:ads-compose`.

**Ranh giới chuyển giao View↔Compose**: luôn đi qua Activity (`Intent`), không cố gộp Fragment và Composable vào chung 1 NavGraph — quy tắc này ghi rõ để tránh các màn hình sau này cố trộn 2 hệ thống không cần thiết.

## 8. Navigation

`:core:common` định nghĩa hợp đồng tối giản, không phụ thuộc framework cụ thể:

```kotlin
sealed interface NavTarget
interface Navigator {
    fun navigate(target: NavTarget)
    fun back()
}
```

ViewModel chỉ phụ thuộc `Navigator`, phát điều hướng như một `UiEvent` một lần (không bao giờ gọi thẳng `startActivity`/`NavController`) — đây là điều làm ViewModel độc lập UI system và test được qua `FakeNavigator`.

- **Màn hình Compose**: host trong 1 Activity dùng Navigation-Compose; implementation `Navigator` dịch `NavTarget` → `NavController.navigate(route)`.
- **Màn hình View**: host qua `Intent` giữa các Activity (hoặc Navigation-Fragment trong 1 Activity host nếu 1 nhóm màn hình dùng Fragment); implementation `Navigator` dịch `NavTarget` → `Intent`.
- Decorator gate-by-ad (§11) bọc bất kỳ `Navigator` cụ thể nào vì nó chỉ phụ thuộc interface.

## 9. ViewModel & state convention

`:core:common` định nghĩa **1** wrapper generic duy nhất (sửa anti-pattern #8 — 2 bản `ResponseState<T>` trùng lặp ở m69):

```kotlin
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val error: AppError) : UiState<Nothing>
}
```

State riêng của từng màn hình là 1 data class **nhúng** `UiState<T>` cho phần thật sự có load/error (vd `data class HomeUiState(val channels: UiState<List<Channel>>, val isRefreshing: Boolean)`), thay vì ép toàn bộ state màn hình vào đúng 3 case — giữ nguyên tắc "1 wrapper" nhưng vẫn diễn tả được UI kiểu pull-to-refresh (có nội dung cũ + đang loading cùng lúc).

`AppError` (cũng ở `:core:common`) là từ vựng lỗi duy nhất:

```kotlin
sealed interface AppError {
    data class Network(val cause: Throwable) : AppError
    data class Http(val code: Int) : AppError
    data class Unknown(val cause: Throwable?) : AppError
    data class Validation(val message: String) : AppError
}
```

Tầng repository/network map exception sang `AppError` đúng **1 lần** (§10), ViewModel không bao giờ tự soi raw exception.

`BaseViewModel` (ở `:core:common`, không phụ thuộc Android View) chỉ dùng `StateFlow`, **không** LiveData (sửa anti-pattern #8), có event 1 lần qua `Channel`:

```kotlin
abstract class BaseViewModel : ViewModel() {
    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events: Flow<UiEvent> = _events.receiveAsFlow()
    protected fun sendEvent(event: UiEvent) { viewModelScope.launch { _events.send(event) } }
}
```

Đây là thay thế trực tiếp cho bộ 3 dư thừa (EventBus + `SingleLiveEvent` + Flow) của m69, và là nguồn duy nhất mà cả `BaseActivity.collectEvents`/`BaseFragment` (View) lẫn `EventEffect` (Compose) cùng tiêu thụ.

**Không có domain/UseCase layer mặc định** (theo quyết định Lean MVVM) — ViewModel inject thẳng interface Repository. UseCase chỉ thêm khi logic được dùng lại ở ≥2 ViewModel hoặc đủ phức tạp để cần unit test riêng — quy tắc này ghi lại như convention, không có scaffold ép buộc.

## 10. DI graph (Hilt)

- **1 Hilt module / 1 mối quan tâm / 1 Gradle module**, khớp convention package ở §5 (`core.network.di.NetworkModule`, `core.database.di.DatabaseModule`, `ads.di.AdsModule`, `billing.di.BillingModule`) — không bao giờ có 1 `AppModule` gộp hết như m69.
- **Scoping**: `@Singleton`/`SingletonComponent` cho service có state toàn app (OkHttp client, Retrofit, Room `RoomDatabase`, `NetworkMonitor`, `EntitlementRepository`, `AdGateway`); `@ActivityScoped`/`ActivityComponent` chỉ khi thật sự cần gắn với 1 Activity cụ thể (giữ pattern `ActivityModule` của m69 khi SDK cần `Context` kiểu Activity); `ViewModelComponent` là mặc định cho binding Repository mà ViewModel dùng.
- **`@EntryPoint`** (giữ lại — m69 dùng đúng): dùng cho `attachBaseContext` (`LocaleDelegate` lấy `LocaleProvider`) và cho `Application.onCreate()` đọc snapshot đồng bộ của `EntitlementRepository` trước khi field injection của Hilt chắc chắn đã xong. Quy tắc: `@EntryPoint` là cách **duy nhất** được chấp nhận để chạm vào Hilt singleton ngoài constructor/field injection — không dùng như service locator chung.
- `di/` riêng của `:app` là nơi duy nhất biết cả `:ads` lẫn `:billing`: bind `Navigator` cụ thể (thường vs. decorator gate-by-ad) và nối `EntitlementRepository` → `PremiumGate` mà `:ads` tiêu thụ.

## 11. Networking base (`:core:network`)

**Stack**: Retrofit + OkHttp + kotlinx.serialization (qua `retrofit2-kotlinx-serialization-converter`) — xem lý do ở §3.

- `core.network.di.NetworkModule`: cung cấp `Json`, `OkHttpClient` (chỉ gắn `HttpLoggingInterceptor` ở debug build qua `BuildConfig.DEBUG`, log đi qua `Logger` abstraction ở §13 thay vì `Log.e` rải rác như m69), `Retrofit`.
- Auth: base chỉ định nghĩa seam interceptor — `interface TokenProvider { fun currentToken(): String?; suspend fun refresh(): String? }` — app tự bind implementation; base không hardcode scheme auth cụ thể.
- Mapping lỗi tập trung: `suspend fun <T> safeApiCall(dispatcher: CoroutineDispatcher = Dispatchers.IO, block: suspend () -> T): UiState<T>` bắt `IOException` → `AppError.Network`, `HttpException` → `AppError.Http(code)`, lỗi khác → `AppError.Unknown`. Mỗi repository chỉ đi qua hàm này 1 lần — trái ngược với m69 không có mapping tập trung, mỗi call site tự `try/catch` rời rạc.
- **Connectivity-aware**: thay vì mỗi Activity tự khởi tạo `DefaultLifecycleObserver` riêng (như `NetworkTracker` của m69, kèm `AtomicBoolean` static leak-prone), `:core:network` cung cấp **1 `@Singleton NetworkMonitor`** duy nhất, đăng ký `ConnectivityManager.NetworkCallback` theo `ProcessLifecycleOwner` (không theo từng Lifecycle màn hình), expose `val isConnected: StateFlow<Boolean>`. `ConnectivityDelegate` ở `:core:ui` (§6.1) chỉ là observer mỏng của nguồn sự thật duy nhất này.

## 12. Tích hợp adflow (`:ads` / `:ads-compose`)

`:ads` là lớp convention mỏng — adflow đã tự lo orchestration/state/retry/consent/waterfall, base **không** viết lại logic ads.

- **`AdGateway` seam** (test được, sửa anti-pattern #4 — `AdsRepository` global mutable):

```kotlin
interface AdGateway {
    fun interstitial(placementId: String): InterstitialAd
    fun rewarded(placementId: String): RewardedAd
    fun appOpen(placementId: String): AppOpenAd
    fun banner(placementId: String): BannerAdController
    fun native(placementId: String): NativeAdController
}
```

Bind qua Hilt tới `AdFlowGateway` (pass-through 1 dòng tới `AdFlow.*` static thật). Consumer chỉ phụ thuộc `AdGateway`, không bao giờ gọi `AdFlow` trực tiếp — cho phép `FakeAdGateway` trong unit test (`:core:testing`).

- **Cấu hình placement per-app**: `AdFlow.initialize { ... }` được gọi 1 lần ở `Application.onCreate()` của `:app` — base **không** bọc thêm abstraction quanh DSL này (DSL đã đủ tốt, bọc thêm chỉ là indirection thừa); phần base đóng góp là (a) seam `AdGateway` ở trên, và (b) cầu nối `PremiumGate` bên dưới. Giá trị ad unit ID thật luôn nằm trong khối `initialize{}` của từng app — không bao giờ hardcode trong `:ads` (sửa anti-pattern #12).
- **Map `loadWhen`/`showWhen` sang business rule**: `:core:common` khai báo

```kotlin
fun interface PremiumGate {
    fun isPremiumBlocking(): Boolean
}
```

một predicate **đồng bộ** (không suspend), vì closure `loadWhen{}`/`showWhen{}` của adflow là lambda thường, không phải coroutine. `:billing` implement bằng cách giữ 1 boolean cache đọc đồng bộ được (backed bởi DataStore, cập nhật mỗi khi `StateFlow<EntitlementState>` đổi) — đây là bản tổng quát hoá trực tiếp cho cách m69 đọc `sharedPref.isVip` đồng bộ trong `ShowCondition`/`LoadCondition`. `Application.onCreate()` của `:app` nối `loadWhen { !premiumGate.isPremiumBlocking() }` bằng `PremiumGate` inject qua Hilt.
- **Điều hướng gate-by-ad không còn God-class coupling**: thay vì `BaseActivity.navigateTo(intent, forceShowAd, ...)` với `Handler.postDelayed(..., 1000)` hardcode (anti-pattern #7), `:ads` cung cấp decorator quanh interface `Navigator` (§8):

```kotlin
class AdGatedNavigator(
    private val delegate: Navigator,
    private val adGateway: AdGateway,
    private val placementId: String,
) : Navigator {
    override fun navigate(target: NavTarget) {
        // dùng AdGateway.interstitial(placementId).state / awaitReady(timeout), rồi delegate.navigate(target)
    }
    override fun back() = delegate.back()
}
```

dùng `state: StateFlow<AdState>`/`awaitReady(timeout)` của adflow thay vì delay cố định, chạy hoàn toàn trong `lifecycleScope`/`viewModelScope` (không `CoroutineScope` thủ công). Hilt module ở composition root của `:app` quyết định, theo build flavor hoặc theo nhóm màn hình, `Navigator` sẽ resolve về bản thường hay bản decorator — bản thân màn hình không cần biết có ads hay không. Cùng 1 cơ chế phục vụ cả màn hình View (`startActivity`) lẫn Compose (`NavController.navigate`) vì cả 2 đều đi qua `Navigator`.
- **Banner/native slot**: màn hình View dùng thẳng `AdFlowBannerView`/`AdFlowNativeAdView` trong XML với `app:adflowPlacementId="..."` (đã tự quản lý theo README adflow, base không cần bọc thêm); màn hình Compose dùng wrapper theo theme của `:ads-compose` quanh `AdFlowBanner`/`AdFlowNative`. Không màn hình nào cần biết trước 1 `R.id` container tồn tại sẵn trong layout base (sửa anti-pattern #6).

## 13. Tích hợp billing_library (`:billing`)

Bọc `BillingLibrary`/`GooglePlayBillingLibrary` sau 1 Repository duy nhất:

```kotlin
interface EntitlementRepository {
    val state: StateFlow<EntitlementState>
    suspend fun connect(): BillingConnectionResult
    suspend fun purchase(activity: Activity, productId: String)
    suspend fun restore(): List<PurchasedItem>
}

sealed interface EntitlementState {
    data object Unknown : EntitlementState
    data object Free : EntitlementState
    data class Premium(val expiresAtMs: Long?) : EntitlementState
}
```

Đây là kênh thông báo duy nhất, thay thế thông báo kép EventBus + StateFlow của m69 (anti-pattern #3 áp dụng cho billing) và thay thế cách tính hạn mức hardcode client-side (`WEEKLY_PREMIUM → +7 ngày`) bằng entitlement suy ra từ chính `PurchaseUpdate`/`restorePurchases()` của thư viện billing — tức trạng thái đã được Play xác thực là nguồn sự thật, đồng thời để ngỏ khả năng thay bằng nguồn validate server-side sau này mà không đổi consumer (sửa anti-pattern #9).

- `EntitlementRepositoryImpl` cũng giữ giá trị `PremiumGate` cache đồng bộ mô tả ở §12, cập nhật mỗi khi `state` đổi.
- **Product ID cấu hình per-app**, không hardcode trong `:billing` (sửa anti-pattern #12 — `BillingConstant` của m69 nằm trong code path dùng chung): base định nghĩa `data class BillingProductConfig(val subs: List<BillingProduct>, val inApp: List<BillingProduct>)`, app cung cấp qua Hilt module riêng của `:app`, inject vào `EntitlementRepositoryImpl`.
- `AdjustIapTracker` là optional và nullable ở constructor của `GooglePlayBillingLibrary` (`GooglePlayBillingLibrary(context, adjustTracker: AdjustIapTracker? = null)` — đúng như thư viện đã hỗ trợ sẵn). Binding mặc định của base là `null`; app nào muốn track Adjust tự cung cấp `@Provides` binding trong module riêng. Base không phụ thuộc Adjust SDK.
- **Chiều phụ thuộc giữa `:ads` và `:billing` (không có vòng lặp)**: không module nào phụ thuộc module kia. Điểm chạm chung — `PremiumGate` (§12) — khai báo ở `:core:common`. `:billing` implement nó; call site `AdFlow.initialize{}` (nằm ở `:app`, không nằm trong `:ads`) tiêu thụ nó. Chỉ `:app` import cả `:ads` lẫn `:billing` — đúng vai trò composition root.

## 14. `:core:common` — tiện ích dùng chung

Giữ lại (tổng quát hoá) từ phần thật sự tái sử dụng được của m69:

- Extension function: `View.visible()/invisible()/gone()`, chuyển đổi dp/px, `Intent`/`Bundle` getter parcelable/serializable an toàn theo SDK (`Intent.getParcel<T>` đã dùng `IntentCompat`, an toàn SDK 33 — giữ nguyên), helper màu/drawable/string của `Context`, ẩn/hiện bàn phím.
- `Logger` abstraction: `interface Logger { fun d(tag, msg); fun w(...); fun e(tag, msg, throwable?) }`, mặc định `LogcatLogger` gate theo `BuildConfig.DEBUG`, sink thay được sau này (vd Crashlytics) mà base không cần phụ thuộc Firebase ngay — sửa anti-pattern #11.
- `DispatcherProvider` (`main`, `io`, `default`) inject vào repository/ViewModel thay vì hardcode `Dispatchers.IO` khắp nơi — dễ swap `TestDispatcher` trong test.
- `PermissionManager` đã **sửa** để chỉ phụ thuộc `ActivityResultCaller`/`Context` (kiểu AndroidX generic), không phụ thuộc `BaseActivity<*>` — fix cụ thể cho anti-pattern #5.
- `UiState<T>`, `AppError`, `Navigator`/`NavTarget`, `UiEvent`, `PremiumGate` — từ vựng dùng chung xuyên suốt `:core:ui`, `:core:designsystem`, `:ads`, `:billing`.

**Bỏ hẳn, không mang sang dưới bất kỳ hình thức nào**: greenrobot EventBus và toàn bộ `evenbus/`, `SingleLiveEvent` (LiveData-based, thay bằng `events` dựa Channel trong `BaseViewModel`), hằng số app-specific kiểu `Constant.kt`/`AppState`, `AdsRepository` object (global mutable singleton).

## 15. Testing convention

- **Unit test ViewModel/Repository** (JVM, không cần emulator): mọi thứ inject qua interface (`Repository`, `AdGateway`, `EntitlementRepository`, `Navigator`, `DispatcherProvider`) để `:core:testing` có thể thay bằng fake. `MainDispatcherRule` (JUnit `TestRule` gọi `Dispatchers.setMain(testDispatcher)`) + `runTest`; Turbine (`flow.test { awaitItem() }`) để assert chuỗi `StateFlow`/`Channel` — kiểm chứng trực tiếp convention `UiState`/`events` ở §9.
- **Ads/billing test được**: vì `AdGateway` và `EntitlementRepository` là interface, mọi logic gate theo trạng thái premium/ad đều unit-test được qua `FakeAdGateway`/`FakeEntitlementRepository` mà không đụng SDK AdMob/Play Billing thật — đây là lợi ích trực tiếp của việc từ bỏ thiết kế singleton tĩnh `AdsRepository` của m69.
- **Repository/DAO test**: logic thuần (mapping, xử lý lỗi) test JVM-only với DAO/API giả; đúng đắn Room thật (migration, query) dùng `Room.inMemoryDatabaseBuilder` trong `androidTest` ở module sở hữu database đó.
- **Instrumentation**: Espresso cho smoke test đường đi chính của màn hình View; `createAndroidComposeRule` cho màn hình Compose. Test Hilt qua `@HiltAndroidTest` + `HiltTestApplication` + `AndroidJUnitRunner` tuỳ biến (`newApplication` trả `HiltTestApplication`), dùng `@UninstallModules` thay `NetworkModule`/`AdsModule`/`BillingModule` bằng test double khi cần tránh gọi network/ads/billing thật.
- `FakeNavigator` (ghi lại `NavTarget` đã emit) nằm trong `:core:testing` để logic ViewModel liên quan điều hướng assert được mà không cần class Navigation/Activity thật.

## 16. Ngoài phạm vi (explicitly out of scope)

- Bất kỳ feature/màn hình cụ thể nào (Home, Settings, Player, Onboarding...) — `:app` trong repo này chỉ là showcase.
- Giá trị thật của ad unit ID, product ID, hay giá trị placement ID cụ thể — chỉ hình dạng cấu hình nằm trong base.
- Base class cho phát media (`BasePlayVideoActivity`/ExoPlayer) — app-specific; sự trùng lặp ~90% với `BaseActivity` ở m69 chính là điều mà cơ chế delegate ở §6 nhằm ngăn tái diễn.
- Cấu hình mediation network cụ thể (Adjust, Mintegral, Pangle) ngoài hook network-agnostic `revenueLogger{}` của adflow — base chỉ định nghĩa hook, SDK nào nhận forward doanh thu là quyết định của app.
- Firebase (Analytics/RemoteConfig/Crashlytics/FCM) — chưa thêm dependency SDK vendor nào ở giai đoạn này; `Logger` (§14) để sẵn seam cho sink Crashlytics sau này mà base không cần phụ thuộc Firebase ngay.
- Tên key SharedPreferences/DataStore và nội dung cờ onboarding cụ thể của từng app — `:core:datastore` chỉ cung cấp cơ chế, không cung cấp key app-specific.
- greenrobot EventBus và pattern single-event dựa LiveData — loại bỏ hoàn toàn, không mang sang dưới bất kỳ hình thức nào.
- Bất kỳ layout/view ID nào giả định có sẵn trong XML của app tiêu thụ (kiểu hợp đồng ngầm `R.id.bannerAds`) — mọi slot UI của base hoặc tự chứa hoặc được tham số hoá rõ ràng.
- Nội dung string đa ngôn ngữ thật / danh sách locale hỗ trợ thật — base chỉ cung cấp cơ chế `LocaleProvider`/`LocaleDelegate`.
- Backend validate entitlement server-side thật — `:billing` tích hợp Play Billing client-side và để sẵn seam cho nguồn validate server-side, xây server đó là việc tương lai.
- CI/CD pipeline, cấu hình signing, release automation — nằm ngoài giai đoạn kiến trúc này.
- Logic nghiệp vụ deep-link/push-notification — chỉ có sẵn seam `Navigator`/`NavTarget` chung mà 1 deep-link handler tương lai có thể dùng tới.

## 17. Bước tiếp theo (sau khi spec này được duyệt)

Spec này là **design spec**, chưa phải implementation plan. Sau khi user xác nhận đồng ý nội dung (đặc biệt các đề xuất ở §3 chưa được hỏi trực tiếp: Retrofit+kotlinx.serialization, convention plugins, nâng Java/Kotlin lên 17), bước kế tiếp là viết implementation plan chi tiết (thứ tự dựng module, cấu hình `build-logic`, migrate `libs.versions.toml`, v.v.) trong một phiên làm việc riêng.
