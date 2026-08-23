# open-nga

此项目是 https://github.com/Justwen/NGA-CLIENT-VER-OPEN-SOURCE 的分支

## 新特性

1. 支持自动签到，默认关闭
2. 支持 NG 娘表情
3. 发表情从发图片 url 改成了 bbcode
4. 帖子跳到版面
5. 常用的表情
6. 发帖上传的图片宽度调整
7. 评分正常显示
8. 投票正常展示
9. 备注用户
10. 导入和导出黑名单

## roadmap

[roadmap](https://github.com/mlzzen/open-nga/issues/1)

## 下载

[github](https://github.com/mlzzen/open-nga/releases)

[gitee](https://gitee.com/mlzzen/open-nga/releases)

[酷安](https://www.coolapk.com/u/1683318)

[123 盘](https://www.123pan.com/s/q6P8jv-mB9Fd.html)

[<img src="https://fdroid.gitlab.io/artwork/badge/get-it-on-zh-hans.png"
    alt="下载应用，请到 F-Droid"
    height="80">](https://f-droid.org/packages/dev.mlzzen.androidnga)

## 开发与测试

项目使用 JDK 11、Android SDK 31 和仓库自带的 Gradle Wrapper。首次开发先运行：

```bash
./scripts/doctor.sh
./scripts/verify.sh fast
```

提交前运行 `./scripts/verify.sh full`。涉及帖子渲染、WebView 或交互时，使用 Android 31 模拟器运行 `./scripts/e2e.sh`；访问线上 NGA 的 smoke test 需要显式设置 `OPENNGA_LIVE_E2E=1`。

完整流程见 [Harness 规格](docs/HARNESS.md)，工程协作约束见 [AGENTS.md](AGENTS.md)，参考实现台账见 [参考项目](docs/REFERENCE_PROJECTS.md)，后续升级顺序见 [现代化方案](docs/MODERNIZATION_PLAN.md)。
