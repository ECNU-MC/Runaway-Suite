# Runaway Suite

基于 NeoForge 26.3、Minecraft 26.3 与 Java 25 的模块化模组工程骨架。

根工程只包含一个空的 `RunawaySuite` 模组入口，不承载业务功能；全部业务由 `modules/` 下的独立模组承担。根工程通过 Jar-in-Jar 将所有子模块聚合为单个分发包，每个子模块也可以单独安装或运行。

## 命名约定

- 模块目录：横杠命名，例如 `modules/runaway-core`。
- Gradle 工程路径与归档名：下划线命名，例如 `:runaway_core`、`runaway_core-0.1.0.jar`。
- `modId`：下划线命名，例如 `runaway_core`。
- Java 根包：下划线命名，例如 `org.ecnumc.runaway_core`。

## 目录结构

```text
.
├── build.gradle                 根工程构建与 Jar-in-Jar 聚合
├── settings.gradle              根工程与子模块映射
├── gradle/
│   └── mod-common.gradle        根工程与子模块共享的构建约定
├── src/main/                    根模组空入口与元数据
└── modules/
    ├── runaway-core/            对应 :runaway_core
    ├── runaway-roster/          对应 :runaway_roster
    ├── runaway-hunter/          对应 :runaway_hunter
    ├── runaway-terminal/        对应 :runaway_terminal
    ├── runaway-items/           对应 :runaway_items
    ├── runaway-score/           对应 :runaway_score
    ├── runaway-isolation/       对应 :runaway_isolation
    ├── runaway-referee/         对应 :runaway_referee
    ├── runaway-hud/             对应 :runaway_hud
    ├── runaway-recovery/        对应 :runaway_recovery
    ├── runaway-qte/             对应 :runaway_qte
    └── runaway-broadcast/       对应 :runaway_broadcast
```

每个子模块都是一个完整的 NeoForge 工程，包含：

- 独立的 `build.gradle`、`gradle.properties`；
- 独立的 `@Mod` 入口与包级 Javadoc；
- 独立的 `META-INF/neoforge.mods.toml`。

子模块之间当前没有编译依赖，可以分别构建、安装和启动。

## 构建

Windows 下使用 `gradlew.bat`，其他平台使用 `./gradlew`。

```powershell
.\gradlew.bat build
```

根工程产物：

- `build/libs/runaway_suite-<version>.jar`：最终聚合包，`jarJar` 任务将全部子模块放入 `META-INF/jarjar/` 并生成 `metadata.json`。
- `build/libs/runaway_suite-<version>-dev.jar`：仅含根工程的中间产物，不用于分发。
- `build/libs/runaway_suite-<version>-sources.jar`：汇总根工程与全部子模块的 Java 源码。

单个子模块的产物位于 `modules/<模块目录>/build/libs/`，例如：

- `runaway_core-<version>.jar`
- `runaway_core-<version>-sources.jar`

所有二进制 jar 与 sources jar 均携带仓库根目录的 `LICENSE`。

## 运行

根工程开发环境：

```powershell
.\gradlew.bat runClient
.\gradlew.bat runServer
```

根工程的开发运行通过 `localRuntime` 加载全部子模块，便于联调。

仅运行某一个子模块：

```powershell
.\gradlew.bat :runaway_core:runClient
.\gradlew.bat :runaway_core:runServer
```

各模块的运行目录位于其自身的 `run/<运行名>` 下。

## 发布与安装

- 完整安装：只安装根工程聚合包 `runaway_suite-<version>.jar`，不要同时安装单独的子模块 jar，否则会出现重复的 `modId`。
- 按需安装：单独安装一个或多个子模块 jar；当前各模块彼此独立，不要求同时存在。
- 修改版本号时只需修改根 `gradle.properties` 中的 `mod_version`，根工程与全部子模块共用该版本。
