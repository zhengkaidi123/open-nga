# OpenNGA 工程协作指南

本文件适用于整个仓库。目标是在不扩大改动面的前提下，让人工开发者和编码 Agent 都能重复完成环境诊断、构建、测试和交付。

## 工程基线

- Android 应用模块：`nga_phone_base_3.0`
- 公共模块：`lib_common`、`lib_core`、`lib_cloud`、`lib_base_logger`
- 构建基线：Gradle Wrapper 7.3、Android Gradle Plugin 7.0.4、JDK 11、compile/target SDK 31、min SDK 26
- UI 技术：传统 Android Views、RecyclerView 和 WebView，不是 Compose
- 只使用仓库的 `./gradlew`；不要引入全局 Gradle

## 必须遵守的原则

1. 根因导向：先复现和定位数据流，再修改代码；禁止用吞异常、延时或硬编码帖子数据掩盖问题。
2. 最小影响：不顺手升级 AGP、Gradle、SDK 或大批依赖；独立升级应单独规划。
3. Plan → Execute → Verify → Learn：非平凡任务先写清验收标准，执行后提供命令和测试证据；用户纠正产生的通用经验写回本文件或 `docs/`。
4. 保持兼容：页面解析数据必须按响应作用域传递，不能把页面级服务端值放进全局静态缓存。
5. 保护用户状态：不得提交 `local.properties`、签名材料、Cookie、账号数据、模拟器快照或真实线上响应全文。

## 开发流程

1. 运行 `./scripts/doctor.sh`，确认 JDK、SDK 和 Wrapper。
2. 阅读任务涉及的数据入口、转换层和渲染层；跨层修改必须列出每一层的调用点。
3. 先添加失败测试或最小 fixture，再实现修复。
4. 开发中运行 `./scripts/verify.sh fast`；交付前运行 `./scripts/verify.sh full`。
5. 涉及界面或 WebView 时，额外运行 `./scripts/e2e.sh`。线上 NGA smoke test 必须显式设置 `OPENNGA_LIVE_E2E=1`。
6. 最终检查 `git diff --check` 和 `git status --short`，说明未验证项及原因。

## 测试分层

- JVM 单元测试：URL 规范化、JSON 字段解析、UBB/HTML 转换。必须使用本地 fixture，可作为 CI 门禁。
- Android instrumentation：验证真实 WebView DOM、图片加载和 Activity 跳转。使用本地 fixture 的用例可作为稳定门禁。
- Maestro 黑盒 E2E：验证启动、Deep Link、帖子页面和用户点击流程。
- 线上 smoke：只读访问明确指定、当前账号获准查看的帖子；登录、内容变化、权限和风控失败必须与产品回归分开报告，不得作为普通 PR 的稳定门禁。

## NGA 图片与资源约束

- 附件正文路径 `/attachments/...` 与论坛资源路径 `/ngabbs/...` 属于不同主机族。
- 板块图标优先使用 APK 内置的 180×180 高清素材；缺失时依次使用 category API 的 `_l` 大图、`_s` 小图和本地默认图。合集远程图标在同一清晰度内先尝试 `stid`，再回退父 `fid`；禁止让 `_s` 小图覆盖本地高清素材。
- `THREAD.PAGE` 的 `data.__GLOBAL._ATTACH_BASE_VIEW` 是本页附件渲染上下文；仅在自动模式下使用，并在当前响应内传递。
- 缺失、畸形或不安全的页面值回退到 `https://img.nga.cn/attachments`。
- 表情、勋章等 `/ngabbs/...` 资源保留编号并迁移到相应的 `imgN.nga.cn`，不要统一改成附件主机。
- WebView 发起图片请求，HTTP 拦截器无法替代 HTML 生成阶段的 URL 修正。

## 常用命令

```bash
./scripts/doctor.sh
./scripts/verify.sh fast
./scripts/verify.sh full
./scripts/e2e.sh
```

完整环境、CI 和 E2E 说明见 `docs/HARNESS.md`；外部实现证据见 `docs/REFERENCE_PROJECTS.md`。
