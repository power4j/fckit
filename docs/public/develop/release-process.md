# 版本发布流程

## 概述

本项目使用 `${revision}` 统一管理版本号，通过 Git tag 触发 GitHub Actions 自动发布到 Cloudsmith。Maven Central 与 GitHub Pages 静态仓为辅助通道。

## 发布通道

| 通道 | workflow | 触发方式 | 定位 |
|---|---|---|---|
| **Cloudsmith** (`power4j/fist4-release`) | `cloudsmith-release.yml` | push tag 自动 | **主通道**，权威源，总是有最新版本 |
| **Maven Central** | `oss-deploy.yml` | 仅手工触发 | 辅助通道。org 级 File Count 配额有限，fist-kit 家族默认不发 Central |
| **GitHub Pages** (`power4j.github.io/maven-public`) | `pages-release.yml` | 仅手工触发 | 应急备用 / snapshot 类需求 |

> 下游接入方式见仓库根目录 `docs/public/develop/downstream-setup.md`。

## 分支策略

本项目在 `master` 单线开发：`master` 同时是日常开发分支与发布基线，每次发布打 tag。

| 分支 | 用途 |
|---|---|
| `master` | 开发与发布基线（单线），每次发布打 tag |
| 功能分支 | 从 `master` 拉出，完成后合并回 `master` |
| `v3` | v3 线（`com.power4j.fist3`）历史归档，不再更新 |

## CI 触发规则

| 触发条件 | 执行动作 |
|---|---|
| push 到 `master` | 编译 + 测试（ci.yml） |
| push 任意 tag | 发布到 Cloudsmith（cloudsmith-release.yml） |
| 手工 dispatch | 发布到 Maven Central（oss-deploy.yml）或 Pages（pages-release.yml） |

---

## 正式版发布流程

以发布 `X.Y.Z`（含预发布后缀，如 `4.0.0-rc1`）为例，当前开发版本为 `X.Y-SNAPSHOT`。项目根目录的 `release.sh` 已自动化以下全部步骤，直接运行按提示输入版本号即可；以下为手动流程。

### 第一阶段：发布正式版

**Step 1：确保 master 测试全部通过**

```bash
git checkout master
git pull origin master
mvn test
```

**Step 2：修改版本号为发布版**

编辑根 `pom.xml`：

```xml
<revision>X.Y.Z</revision>
```

**Step 3：提交版本变更**

```bash
git add pom.xml
git commit -m "chore: bump version to X.Y.Z"
```

**Step 4：打 tag 并推送（触发自动发布）**

```bash
git tag vX.Y.Z
git push origin master
git push origin vX.Y.Z
```

推送 tag 后，GitHub Actions 的 `cloudsmith-release.yml` 会自动发布到 Cloudsmith `fist4-release` 仓。

**Step 5（可选）：发布到 Maven Central**

如确需 Central（例如 GA 版本希望被检索），在仓库 Actions 页手工运行 `Publish to the Maven Central`。注意 org 级配额，非必要不执行。

**Step 6（可选）：发布到 Pages 静态仓**

应急场景下在 Actions 页手工运行 `Publish to GitHub Pages (maven-public)`。该通道也用于对外提供 SNAPSHOT 版本。

---

### 第二阶段：开启下一开发版本

**Step 7：确认 Actions 发布成功**

在仓库 Actions 页确认 `Publish to Cloudsmith` 运行为绿色。

**Step 8：master 上升版本为下一 SNAPSHOT**

编辑根 `pom.xml`：

```xml
<revision>X.Z-SNAPSHOT</revision>
```

> GA 版本发布后通常 Z = 下一维护位，例如发布 4.0.0-rc1 后保持 4.0.0-SNAPSHOT 至 GA，GA 后升为 4.1.0-SNAPSHOT。

**Step 9：提交并推送**

```bash
git add pom.xml
git commit -m "chore: bump version to X.Z-SNAPSHOT"
git push origin master
```

---

## 流程图

```
功能分支 ──merge──► master
                 │
      [修改版本 X.Y.Z，打 tag]
                 │
           vX.Y.Z ──push──► Cloudsmith 自动发布（主通道）
                 │
      （可选）手工 dispatch ──► Maven Central / Pages
                 │
        [确认 Cloudsmith 发布成功]
                 │
      [修改版本 X.Z-SNAPSHOT]
                 │
           push master
```

---

## 注意事项

- 打 tag 前必须确认 `pom.xml` 中版本号已改为发布版（不含 `-SNAPSHOT`）
- `examples/` 和 `benchmarks/` 模块配置了 `maven.deploy.skip=true`，不会被发布
- Cloudsmith 通道依赖 Actions Secrets：`CLOUDSMITH_USERNAME`、`CLOUDSMITH_API_KEY`（fist4-release 仓配了 Central upstream，下游单仓即可解析全部依赖）
- Central 通道依赖 Secrets：`MAVEN_GPG_KEY`、`MAVEN_GPG_PASSPHRASE`、`MAVEN_CENTRAL_USERNAME`、`MAVEN_CENTRAL_PASSWORD`；GPG 签名必须可用
- Pages 通道依赖 Secret：`GH_MAVEN_PUBLIC_TOKEN`（power4j/maven-public 的 Contents R/W PAT）
- 发布后 Cloudsmith / Pages 有分钟级缓存延迟，立即可拉；Central 审核通过前不可用
- 脚本自动化见项目根目录 `release.sh`，直接运行后按提示输入版本号即可：
  ```bash
  ./release.sh
  # 提示输入发布版本（如 4.0.0-rc1），脚本自动添加 v 前缀生成 tag
  # 提示输入下一版本基础号（如 4.0.0），脚本自动添加 -SNAPSHOT 后缀
  ```
