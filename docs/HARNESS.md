# OpenNGA Harness 规格

## 目标

Harness 将“开发者机器上的偶然成功”转换为可重复的环境、命令和证据。它覆盖环境诊断、统一验证、CI、模拟器和端到端测试，但不借机升级产品架构。

## 支持环境

- JDK 11（项目构建）
- JDK 17（Maestro CLI 使用；若本地新版 Android 命令行工具拒绝 JDK 11，也用它运行 `sdkmanager`）
- Android SDK Platform 31
- Android Build Tools 30.0.2（AGP 7.0.4 的默认版本）
- Android Platform Tools
- E2E 额外需要 Android Emulator、Android 31 Google APIs x86_64 system image 和 Maestro

Android Studio 可选；构建与测试均可使用命令行完成。脚本优先读取现有 `JAVA_HOME`、`ANDROID_SDK_ROOT`，其次探测 Homebrew JDK 和 `$HOME/Library/Android/sdk`。

## 标准入口

| 命令 | 用途 | 是否访问 NGA |
| --- | --- | --- |
| `./scripts/doctor.sh` | 诊断构建环境 | 否 |
| `./scripts/doctor.sh --e2e` | 额外诊断模拟器和 Maestro | 否 |
| `./scripts/verify.sh fast` | 单元测试与 Debug APK | 否 |
| `./scripts/verify.sh full` | 单元测试、Debug APK、lint 和静态检查 | 否 |
| `./scripts/e2e.sh` | 本地 fixture instrumentation | 否 |
| `OPENNGA_LIVE_E2E=1 ./scripts/e2e.sh` | 再执行线上 instrumentation 与 Maestro smoke | 是 |

## 验收门槛

### 提交门槛

1. 环境诊断通过。
2. JVM 测试通过。
3. Debug APK 可构建。
4. `git diff --check` 无错误。

### 合并门槛

1. `verify.sh full` 通过；当前 lint 会生成完整报告，但 App 的历史配置为 `abortOnError false`，严格 lint 留在现代化 Stage 0 收口。
2. 涉及 UI/WebView 的改动有本地 fixture instrumentation 证据。
3. 需要线上事实的修复有独立 smoke 结果；线上权限或风控失败不得伪装成产品测试通过。

## E2E 设计

稳定用例使用最小帖子 fixture，覆盖：

1. `THREAD.PAGE` 响应带页面级 `_ATTACH_BASE_VIEW`。
2. 正文相对图片和附件生成同一个安全的 `/attachments` 前缀。
3. WebView 中目标图片 `naturalWidth > 0`。
4. 点击图片后进入 `ImageZoomActivity`。

线上 smoke 使用 Deep Link：

```text
https://bbs.nga.cn/read.php?tid=47423852
```

它验证 App 能打开帖子并进入内容页。该帖子当前要求登录；帖子权限、账号状态、NGA 风控和内容变化均属于外部依赖，必须单独记录。

## 本地安装参考

```bash
brew install openjdk@11 openjdk@17
brew install --cask android-commandlinetools

export ANDROID_SDK_ROOT="$HOME/Library/Android/sdk"
export ANDROID_HOME="$ANDROID_SDK_ROOT"

yes | JAVA_HOME="$(brew --prefix openjdk@17)/libexec/openjdk.jdk/Contents/Home" \
  sdkmanager --sdk_root="$ANDROID_SDK_ROOT" --licenses
JAVA_HOME="$(brew --prefix openjdk@17)/libexec/openjdk.jdk/Contents/Home" \
  sdkmanager --sdk_root="$ANDROID_SDK_ROOT" \
  "cmdline-tools;latest" \
  "platforms;android-31" \
  "build-tools;30.0.2" \
  "platform-tools" \
  "emulator" \
  "system-images;android-31;google_apis;x86_64"

echo no | JAVA_HOME="$(brew --prefix openjdk@17)/libexec/openjdk.jdk/Contents/Home" \
  "$ANDROID_SDK_ROOT/cmdline-tools/latest/bin/avdmanager" create avd \
  --name opennga-api31 \
  --package "system-images;android-31;google_apis;x86_64" \
  --device pixel_4

export JAVA_HOME="$(brew --prefix openjdk@11)/libexec/openjdk.jdk/Contents/Home"
```

Maestro CLI 固定使用 2.8.0，并由 `scripts/e2e.sh` 使用 JDK 17 启动；Gradle 仍使用 JDK 11。CI 同时运行 JVM/构建门禁和独立的 API 31 确定性模拟器任务；需要账号的线上 smoke 仅显式运行。

## 产物与排障

- APK：`nga_phone_base_3.0/build/outputs/apk/debug/`
- JVM 报告：各模块 `build/reports/tests/`
- Android 测试报告：`nga_phone_base_3.0/build/reports/androidTests/`
- E2E 截图与日志：`build/e2e/`（不提交）

失败时先运行 `doctor.sh`，再查看 Gradle 报告和 `adb logcat`。不要以增加任意 sleep 作为异步问题的最终修复。
