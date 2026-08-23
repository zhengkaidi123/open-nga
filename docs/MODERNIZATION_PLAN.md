# OpenNGA 现代化方案（评审稿）

## 结论

不建议直接把项目从 AGP 7/Kotlin 1.5 一步跳到 AGP 9，也不建议先做 Compose 或全量 Kotlin 重写。当前最重要的是先获得一个可持续升级的构建基线，再沿着可测试的数据边界拆除旧框架。

建议路线：

1. 收紧当前基线和依赖治理。
2. 迁移到 JDK 17、AGP 8.13、Gradle 8.13，并将 compile/target SDK 提升到 36。
3. 移除阻塞新版构建工具的 ButterKnife、旧 Variant API、动态依赖和本地 AAR。
4. 以帖子读取链为第一条纵向切片，分离网络、解析、领域模型和 WebView 渲染。
5. 最后评估 AGP 9、内建 Kotlin、协程/Flow 和局部 Compose。

截至 2026-08-23，Google Play 从 2026-08-31 起要求普通手机应用的新版本 target API 36；当前项目仍为 API 31，因此构建链和 target SDK 升级是发布阻断项，而不只是代码洁癖。[官方 target API 要求](https://developer.android.com/google/play/requirements/target-sdk)

## 当前画像

### 构建基线

| 项目 | 当前值 | 观察 |
| --- | --- | --- |
| Gradle Wrapper | 7.3 | 与当前 AGP 可构建，但已落后多个大版本 |
| Android Gradle Plugin | 7.0.4 | 仍使用旧 DSL/Variant API |
| Gradle JDK | 11 | AGP 8/9 需要 JDK 17 |
| Kotlin | 1.5.0 | 会拒绝 Kotlin 1.7+ 元数据，已限制测试库选择 |
| compile/target SDK | 31 | 不满足 2026 年 Play 发布要求 |
| Java source level | 8 | 可以独立于 Gradle JDK 分步提升 |
| 依赖声明 | 各模块 Groovy 散落声明 | 有重复、动态版本和版本漂移 |

Android 官方当前兼容表显示：AGP 8.13 最低要求 Gradle 8.13；AGP 9.2 最低要求 Gradle 9.4.1。AGP 8.x 和 9.x 均以 JDK 17 为运行基线。[AGP/Gradle 兼容表](https://developer.android.com/build/releases/about-agp)、[Android 构建 JDK 说明](https://developer.android.com/build/jdks)

### 模块和代码

仓库约有 322 个 Java/Kotlin 主源码文件，其中 App 模块约 269 个。当前依赖关系为：

```mermaid
flowchart LR
    app["nga_phone_base_3.0"] --> common["lib_common"]
    app --> core["lib_core"]
    app --> cloud["lib_cloud"]
    app --> logger["lib_base_logger"]
    cloud --> common
    core -. "compileOnly" .-> common
```

主要问题：

- `lib_common` 同时暴露 UI、偏好、RxJava、Fastjson、Retrofit 和工具类，是“公共杂物间”，不是稳定边界。
- `lib_core` 名义上是解析核心，却通过 `compileOnly` 使用 `lib_common` 的 Android/全局能力；单元测试因此容易碰到 `android.* not mocked`。
- App 内并存 `sp.phone.*` 与 `gov.anzong.androidnga.*` 两套包根，以及 MVP、MVVM、`task`/AsyncTask 和全局单例多种状态管理方式。
- 现有 `BasePresenter` 虽继承 `ViewModel`，却由 Fragment 手工创建并持有 Fragment；它没有真正获得 ViewModel 的生命周期能力，还增加了泄漏风险。现有 MVVM 代码也在 ViewModel 内直接创建具体 Model，不能作为新功能模板。
- `ArticleConvertFactory` 同时做容错 JSON 预处理、DTO 映射、用户偏好读取、主题读取、HTML 渲染和图片列表收集，网络响应无法在纯 JVM 中完整验证。
- WebView URL、附件、登录态和页面级服务端配置跨越网络、转换器、UI Adapter 和图库，缺少明确的请求/页面作用域对象。
- WebView 的配置和导航判断分散，已有 `host.contains("nga")` 这类过宽的站内域判断；Room 还使用主线程查询和破坏性迁移回退。这两项应作为安全与数据完整性问题优先治理。
- `lib_cloud` 把 Bugly/友盟直接带入 App；构建、隐私开关和开源发行版没有清晰隔离。
- 当前 Release APK 可以构建，但友盟 `common:9.3.8` 在 D8 阶段产生大量 stack-map warning；这应在升级构建链前建立 spike 和替换/升级决策，不能长期忽略。

这些问题不适合通过一次“大分层重写”解决。应先在现有模块内建立依赖方向和测试缝，再物理拆模块。

## 建议目标架构

```mermaid
flowchart LR
    app["app / composition root"] --> feature["feature:topic / login / profile"]
    feature --> domain["domain: forum contracts + models"]
    feature --> coreui["core:ui + WebView renderer"]
    data["data:nga HTTP + session + DTO"] --> domain
    parser["core:parser pure JVM"] --> domain
    data --> parser
    app --> cloudapi["observability API"]
    cloudimpl["Bugly/友盟 impl or no-op"] --> cloudapi
```

边界规则：

- `core:parser` 不读取 `Context`、主题、偏好或静态单例；输入响应和显式 `PageRenderContext`，输出不可变模型。
- `data:nga` 负责 HTTP、Cookie/登录态、字符集和错误映射，不生成 HTML。
- `core:ui` 负责 UBB/HTML/WebView 和图片点击，不解析 NGA 网络响应。
- Feature 层只通过接口使用帖子仓库；Activity/Fragment 不直接拼接接口 URL。
- 云统计通过接口注入；开源 Debug/测试构建可使用 no-op 实现。

物理模块不是第一步。先在 App 内按上述包边界移动新代码，清除反向依赖后再拆 Gradle 模块，能显著降低一次性迁移风险。

## 分阶段路线

### Stage 0：把基线变成真正门禁

目标：后续每次升级都能判断是工具变化还是产品回归。

- 当前 App lint 报告有 14 个 error、756 个 warning，但 `abortOnError false` 使任务仍返回成功。先修完 error；对审查后接受的历史 warning 建 baseline，再移除该开关，让新增问题真正阻断合入。
- 引入 Version Catalog，统一 JUnit、AndroidX Test、Retrofit、RxJava 和 AndroidX 版本。
- 消除 `junit:4.+` 等动态版本；启用 Gradle dependency locking 和 dependency verification。
- 去除 `flatDir` 与 `floatingactionmenu.aar`：优先引入源码模块，其次使用可校验的 Maven 制品。
- 将仓库声明集中到 `settings.gradle` 并为镜像/JitPack 添加 group content filter；Gradle Wrapper 改回官方分发地址并配置 ZIP SHA-256。
- 为 WebView 导航提取可单测的精确域名规则，盘点 JavaScript bridge；为帖子解析、账号重试和 Room migration 建立 characterization tests。
- CI 保留 JVM/assemble/lint，并让 API 31 的确定性 instrumentation 成为独立门禁。
- 为线上 smoke 增加登录态预检；它仍不进入普通 PR 门禁。

验收：干净 checkout 上 `doctor`、`verify full`、API 31 E2E 和 Release APK 构建全部可重复。

### Stage 1：升级构建底座和 target SDK

目标中间站建议使用 JDK 17 + Gradle 8.13 + AGP 8.13，而不是直接进 AGP 9。

原因：AGP 9 移除了更多旧 DSL/Variant API，并默认引入内建 Kotlin；当前项目还有 `android.applicationVariants.all`、旧注解处理器和大量 final `R` 假设。先到 AGP 8 能把这些问题逐项暴露，同时支持 API 36.1。[AGP 9 迁移变化](https://developer.android.com/build/releases/agp-9-0-0-release-notes)

建议拆成独立 PR：

1. 先做 AGP 8 兼容预处理：为所有 library 添加 `namespace`；显式启用仍被源码使用的 `BuildConfig`；暂时保留 final R 兼容开关并逐步消除 `case R.id`；将 APK 命名从旧 `applicationVariants` API 迁走。
2. Gradle JDK 切到 17；Java/Kotlin bytecode 目标暂时保持 8，避免同时改变运行语义。
3. 如果直接升级 spike 暴露的问题过多，可用 AGP 7.4.2、Gradle 7.6、Kotlin 1.8.22 作短期桥接；桥接版本不发布新架构，也不长期维护。
4. Wrapper 升到 8.13，AGP 升到 8.13.x；选择经兼容 spike 验证的 Kotlin 2.x 版本。
5. `compileSdk` 升到 36，但 `targetSdk` 暂不变，先处理编译/API 变化。
6. 单独把 `targetSdk` 从 31 依次验证到 33、34、35、36，逐级检查通知、存储、后台任务、PendingIntent、导出组件、WebView 和照片权限行为。
7. 增加 API 36 模拟器矩阵，同时保留 API 31，确保 minSdk 26 到新系统两端行为。

验收：API 31/36 E2E 均通过，Release 签名包可安装，Play 预发布报告无 target SDK 阻断。

### Stage 2：按风险分批升级依赖

不要把所有依赖放在一个 Renovate PR 中。建议三组：

#### 2A：构建与基础 AndroidX

- AppCompat 当前是 `1.2.0-alpha03`，先迁到稳定版。
- Core KTX、Lifecycle、Preference、Material、Room 分库升级；Room 必须附数据库 migration test。
- 删除显式 `com.android.databinding:viewbinding:4.0.1`，ViewBinding 是 AGP 能力，不应作为运行依赖。
- JUnit 全仓固定为 4.13.2；AndroidX Test 在 Kotlin/AGP 升级后再升到当前稳定线。

AndroidX 各组件独立版本化，升级前必须读取每个组件 release notes，不能假设一次统一版本即可。[AndroidX 稳定版本台账](https://developer.android.com/jetpack/androidx/versions)

#### 2B：网络、图片和存储

- Retrofit 2.3/旧 OkHttp 传递依赖升级到受支持版本，使用 MockWebServer 固化 Cookie、GBK、403 和异常响应契约。
- Glide 4.11 升级前先验证 GIF、头像、图片查看器和缓存清理。
- Commons IO、Guava、PhotoView 逐个升级并检查方法替换，不在同一 PR 改业务行为。
- Fastjson 2 先包进 `NgaResponseParser` 接口；保留 NGA 非标准 JSON 修复器，之后再评估 Moshi/kotlinx.serialization。不能直接全局替换。

#### 2C：替换停止演进或高耦合框架

- ButterKnife → ViewBinding：这是 AGP 8 非 final `R`、旧注解处理器和可维护性的共同阻断点，优先于 UI 重写。
- ARouter 1.2.4 → 小型 `Navigator`/显式 Intent + Android App Links；路由只有少量 Activity，不值得继续依赖旧编译器。
- RxJava 2/RxBinding/RxLifecycle → Kotlin coroutines/Flow：按 Repository/Feature 一条链迁移，不做全仓机械替换。
- `AsyncTask`/`task` 类 → coroutine/WorkManager 或明确的 Executor；先按生命周期与是否需要后台保证分类。
- 旧 UI 小库（SwipeBack、LoadToast、Toasty、RecyclerTabLayout、SignSeekBar）逐个评估源码接管、Material 替代或删除。

验收：每个升级 PR 只包含一组依赖，有对应回归测试、APK size/启动/崩溃差异和回滚点。

### Stage 3：以帖子读取为第一条架构切片

建议先改最有测试资产的 `tid → API → parser → HTML → WebView → gallery` 链：

1. 定义 `ThreadPageSource`、`ThreadPageParser`、`ThreadRepository` 和 `PageRenderContext`。
2. 在 Application 层增加轻量的组合根（例如 `AppGraph`），先用适配器包住现有 Retrofit、账号、设置和缓存单例，让依赖从调用点显式可见。
3. 把 `_ATTACH_BASE_VIEW`、NGA host、图片模式、主题和是否加载图片放入显式页面上下文，不再从转换器读取全局单例。
4. 网络 DTO 与 UI `ThreadRowInfo` 分开；解析结果不可变。
5. 将 UBB/HTML 转换放入纯 parser/renderer API，图片 URL 作为返回值而不是 decoder 可变字段。
6. Activity/Fragment 只观察页面状态：Loading、Content、AuthRequired、PermissionDenied、NetworkError、ParseError。
7. 用匿名化真实 fixture 覆盖正常、未登录、权限不足、畸形字段、评论、附件和旧图床。

完成这一条纵向切片后，再用同一模式迁移主题列表、搜索、私信和用户资料，避免先造抽象再找场景。

### Stage 4：可观测性、隐私和发布治理

- 把 Bugly/友盟改为可选实现，Debug、开源和 F-Droid 风格构建默认 no-op。
- 明确 Cookie/账号存储、日志脱敏和 WebView 安全策略；CI fixture 不保存真实 Cookie 或响应全文。
- 引入 Dependabot/Renovate 但按依赖组限流；安全更新与功能升级分开。
- Release workflow 增加 reproducible metadata、SBOM、依赖校验和最小权限；第三方 Action 固定到 commit SHA。
- APK/AAB、签名、ProGuard/R8 和数据库 migration 都加入发布候选验证。

### Stage 5：AGP 9 与 UI 技术选择

完成旧 Variant API、ButterKnife、namespace、依赖版本和 Kotlin 迁移后，再升级到当时稳定的 AGP 9.x/Gradle 9.x。AGP 9 默认内建 Kotlin，迁移应单独成 PR，不能与业务架构改动混合。

Compose 不是前置条件。现有 RecyclerView/WebView 页面可以继续使用 Views；只有新页面或已经拥有稳定 ViewModel/状态模型的独立页面，才适合评估局部 Compose。

## 建议的前五个后续变更

1. `modernize/lint-baseline`：修完当前 error，启用严格 lint 和依赖锁定。
2. `modernize/viewbinding`：移除 ButterKnife 与显式 ViewBinding 依赖，处理 non-final `R`。
3. `modernize/agp8`：JDK 17、Gradle 8.13、AGP 8.13、namespace/DSL 迁移。
4. `modernize/sdk36`：compile 36 后单独迁移 target 36 行为，并增加 API 36 E2E。
5. `modernize/thread-slice`：抽离帖子 repository/parser/render context，建立 MockWebServer 和完整 fixture。

每个变更都应满足：不混入无关格式化；前后 APK 行为可对比；`verify full` 和模拟器测试通过；有明确回滚提交。

## 需要用户确认的决策

进入实际升级前需要确认：

1. 发布渠道是否包含 Google Play；若包含，target 36 应立即提升为最高优先级。
2. 是否继续支持 minSdk 26；提高 minSdk 会减少兼容代码，但影响旧设备用户。
3. 是否需要保留 Bugly/友盟，以及开源构建是否默认禁用统计。
4. 是否要求继续兼容 Java 调用为主，还是允许新代码 Kotlin-first。
5. 是否接受逐步移除 ARouter/RxJava，还是仅做版本维护。

未确认这些决策前，可以安全执行 Stage 0；Stage 1 之后的行为和发行策略需要单独方案确认。
