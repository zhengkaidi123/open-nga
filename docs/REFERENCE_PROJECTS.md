# 参考项目与来源台账

参考仓库仅用于研究公开实现；不作为构建依赖，也不提交到本仓库。默认本地位置为 `/Users/zkd/code/open-nga-references/`。

| 项目 | 用途 | 本次结论 |
| --- | --- | --- |
| NGA Just Works | 同源 Android 修复基准 | 5.3.0 迁移旧图床；5.3.2 增加页面级自动附件主机 |
| Justwen/NGA-CLIENT-VER-OPEN-SOURCE | 原始上游 | 已读取 `_ATTACH_BASE_VIEW`，但旧实现的空值、切分和跨层覆盖不完整 |
| ymback/NGA-CLIENT-VER-OPEN-SOURCE | 同源分支 | 用于比对历史实现 |
| mlzzen/open-nga | 当前项目上游 | v1.3.0 只有全局图片域名选择，未完整采用页面级上下文 |
| MNGA | Swift 客户端 | 按路径族迁移：附件到 `img.nga.cn`，`/ngabbs/` 到 `img4.nga.cn` |
| NgaLite | Kotlin 客户端 | 相对附件默认补全到 `https://img.nga.cn/attachments/` |
| NGNGA / nga_harmony | 其他客户端 | 用于接口与交互交叉检查，本次不直接移植代码 |

关键公开证据：

- NGA Just Works [`fb88ef64`](https://github.com/tophtab/nga-just-works/commit/fb88ef6453e2302f81d8b3c22ead27f73d49f827)（[5.3.0](https://github.com/tophtab/nga-just-works/releases/tag/5.3.0)）：迁移图片主机并提供覆盖设置。
- NGA Just Works [`f4c47f3d`](https://github.com/tophtab/nga-just-works/commit/f4c47f3d13989d2edb6231367c4d048951d68642)：使用 `THREAD.PAGE.data.__GLOBAL._ATTACH_BASE_VIEW`，并把附件前缀限制在页面解析作用域；该修复进入 [5.3.2](https://github.com/tophtab/nga-just-works/releases/tag/5.3.2)。
- MNGA [`ba4515e6`](https://github.com/BugenZhao/MNGA/commit/ba4515e682d9656d910e91964c1f18f08211b33a)：按 `/attachments/` 与 `/ngabbs/` 路径族分别迁移遗留域名。

移植代码时必须遵守各项目许可证，并在复制实质代码时补充逐文件来源说明。本次实现优先根据公开契约重新实现并保留提交证据。
