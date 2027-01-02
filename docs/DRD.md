# Runaway Suite 技术设计（DRD）

> 依据：`docs/PRD.md` v0.6。目标版本：Minecraft 26.3、NeoForge 26.3.0.119、Java 25。
>
> 本文用于指导实现，不重复 PRD 的规则与验收口径；规则冲突时以 PRD 和已确认决策为准。

## 1. 已确认的设计决策

| 编号 | 决策 | 设计影响 |
| --- | --- | --- |
| D1 | `runaway-core` 作为共享内核 | 其他模块依赖 core；core 提供服务注册表和公共事件，各功能模块的公共 API 留在自己的 `api` 包中；模块间按接口类型从服务注册表查询，缺少可选模块时降级。 |
| D2 | P0 裁判台只做命令，高风险操作二次确认 | `runaway-referee` 不实现裁判客户端 GUI；命令先返回确认令牌，确认后执行；待确认动作只保存在内存。 |
| D3 | 除任务外使用 TOML，任务使用数据包 JSON | 人数、名单、点位、冷却、分值等放 NeoForge server TOML；任务 JSON 只保留 `type`、`start_at`、`end_at` 和该任务自己的超参数。`type` 是 `Identifier`（如 `runaway:team_formation`），由 `Codec` 的类型分发和任务类型注册表反序列化。任务判定逻辑全部写在继承 `RunawayTask` 的具体任务类中。证据包、导出、留痕、配置哈希只输出 INFO 日志，不实现独立证据文件或强一致审计系统。 |
| D4 | 飞行猎人复用不可捕获猎人 | 不建立 `FlyingHunter` 状态、实体或独立命令；`hunterCaptureEnabled=false` 的猎人同时覆盖不可捕获猎人和飞行猎人。飞行器由 Immersive Aircraft 和工作人员处理，模组不接入该模组，也不实现飞行能力。任务 4 以配置的非捕获猎人目标/烟花箱计数判定，不区分飞行与非飞行。任务 1 结束时假猎人退场由工作人员执行，模组在任务清理阶段清理其绑定任务物品并记录日志。 |
| D5 | 被捕获或 65:00 撤离失败时立即折算 | 出局事件发生时立即把逃走者个人分结算为 `floor(捕获前总分 × 10%)`，之后停止存活计分；捕获事件不给猎人增加个人分。 |

## 2. 模块边界与依赖

### 2.1 模块职责

| 模块 | 优先级 | 职责 | 对外提供 |
| --- | --- | --- | --- |
| `runaway-core` | P0 | 比赛状态机、权威时钟、暂停、起跑 15 秒计时、捕获生效状态、出局记录、服务注册、公共 API 与事件 | `MatchApi`、`EscaperDirectory`、`RunawayServices`、公共事件与数据类型 |
| `runaway-roster` | P0 | 名单导入、学校、角色、队长、内鬼标签、猎人的 `hunterCaptureEnabled`、DQ 标记、密告封禁标记 | `RosterApi` |
| `runaway-hunter` | P0 | 空手左键捕获校验、8 秒冷却、一次挥击一个主目标、有效捕获计数、最佳猎人数据 | `HunterApi` |
| `runaway-terminal` | P0 | 任务 JSON 加载与冻结、任务调度、任务基类与四个内置任务子类、任务类型注册表、组队登记、红包警报状态、指认进度、烟花箱进度 | `TaskApi`、`TaskTypeRegistry` |
| `runaway-items` | P0 | 任务物品、NPC、烟花箱、指认装置、撤离信标；交互与防复制；撤离引导 | 物品/方块/实体注册与交互 |
| `runaway-score` | P0 | 个人积分账本、实时总分、重算校验、个人榜/最佳逃跑者排序、判罚与追加更正 | `ScoreApi` |
| `runaway-isolation` | P0 | 出局隔离观赛、客户端信息隐藏、服务端旁观/传送限制、重连后恢复隔离 | `IsolationApi` |
| `runaway-referee` | P0 | `/runaway` 裁判命令、二次确认、申诉登记与结论、导出到日志 | 服务端命令 |
| `runaway-hud` | P1 | 选手 HUD、终端界面、服务端到客户端快照；不提供透视或雷达 | 客户端界面 |
| `runaway-recovery` | P1 | 掉线保护窗口、恢复次数、恢复协调 | `RecoveryApi` |
| `runaway-qte` | P1 | 可选 QTE 会话与步骤计时 | `QteApi` |
| `runaway-broadcast` | P2 | 只读赛事数据快照，供导播扩展使用 | 只读数据 |

### 2.2 依赖规则

- 根工程继续只做聚合，通过 Jar-in-Jar 内嵌全部模块；模块自身的 jar 仍是独立模组。
- 除 core 外，模块在构建中引入 `project(':runaway_core')`，并在 `neoforge.mods.toml` 中声明 `runaway_core` 为 required；单独安装功能模块时必须同时安装 core。
- 每个模块的公共 API 放在该模块的 `org.ecnumc.runaway_<module>.api` 包中，配套数据模型放在 `api.model`；core 只保留 core 自己的 API 和公共服务注册表。
- 功能模块不得 import 其他功能模块的实现类。消费其他模块 API 的模块在编译期依赖对方的 `api` 包（作为可选接口依赖），运行期通过 `RunawayCoreApi.service` 查询；接口未注册时返回 null 并跳过对应功能。
- core 不依赖任何功能模块。功能模块的可选依赖只声明在运行时判断或通过接口探测，不写进 Java 签名。
- 所有规则判断和状态修改只发生在服务端主线程。客户端只接收快照、显示界面、提交用户输入。

## 3. core 运行时模型

### 3.1 阶段与时钟

`MatchPhase` 使用以下枚举：

`STANDBY` → `WARMUP` → `RESET` → `DEPLOYMENT_FROZEN` → `RUNNING` → `EVACUATION` → `SETTLED` → `ENDED`

- `warmup` 从待机进入热身；`reset` 清空运行时状态并回到重置阶段；`freeze` 校验配置后进入部署冻结；`start` 从部署冻结进入正式运行并把 `ticks` 设为 0。
- 只有 `RUNNING`、`EVACUATION` 且未暂停时 `MatchService` 才在 `ServerTickEvent.Post` 中递增 `ticks`。60:00 自动进入 `EVACUATION`，65:00 自动进入 `SETTLED`。
- 进入 `SETTLED` 时，core 对所有仍未出局的逃走者执行 `markOut(uuid, EVACUATION_FAILED)`；成功撤离者此前已经出局，不会被再次处理。
- `paused` 是独立布尔值，不改变阶段。暂停期间时钟、任务、冷却、保护窗口、撤离引导都不推进；捕获、任务交互、撤离和 QTE 等规则操作拒绝执行。
- `captureEnabled` 初始为 false；到配置的默认捕获生效时刻时，若未被裁判台覆盖，则自动置为 true。裁判台提前或延后开关会把 `captureOverridden` 置为 true，后续不再自动切换。
- `MatchApi` 同时暴露赛程控制：`warmup`、`reset`、`freeze`、`start`、`end`、`pause`、`resume`、`setCaptureEnabled(boolean)` 和 `snapshot`。`freeze` 仅接受 `RESET` 且配置校验通过；`start` 仅接受 `DEPLOYMENT_FROZEN`；`end` 仅接受 `SETTLED`。`pause` 在 `WARMUP`、`RESET`、`DEPLOYMENT_FROZEN`、`RUNNING`、`EVACUATION` 可用；`setCaptureEnabled` 在 `DEPLOYMENT_FROZEN`、`RUNNING`、`EVACUATION` 可用，调用即视为人工覆盖。控制方法的权限与二次确认由 referee 负责。
- 起跑游戏使用独立于比赛时钟的 `remainingTicks` 队列计时，只要求在开赛前阶段使用；暂停时同样冻结。每名挑战者 15 秒超时后由 core 记为 `TIMEOUT`，成功/失败只由裁判台登记，core 不据此修改捕获状态。
- 起跑游戏队列长度为 `start_challenge_count`，按列表顺序逐个计时；超时或裁判登记 `SUCCESS`/`FAILURE` 后立即推进到下一位并重置完整倒计时。`currentResult` 保存最近一次已结束挑战者的结果，全部结束后 `currentIndex` 等于队列长度且 `remainingTicks` 为 0。
- 所有时间配置从 TOML 的秒值转换为内部 tick（20 tick/秒）。

### 3.2 出局与幂等

core 是“谁仍然在比赛中”的唯一来源。`markOut` 按以下顺序处理：

1. 若玩家已有出局记录，直接返回已有记录，不产生新事件。
2. 写入 `OutcomeRecord`，包含玩家、原因、比赛 tick、来源操作者和事件 ID。
3. 在服务端主线程发布 `PlayerOutEvent`。

`OutReason` 与处理方：

| 原因 | 触发方 | 积分处理 | 猎人捕获数 |
| --- | --- | --- | --- |
| `CAPTURED` | hunter 模块的有效捕获 | 立即折算为当前总分的 10% | 由 hunter 模块增加 |
| `EVACUATED` | items 模块的撤离引导完成 | +20，停止后续存活计分 | 不增加 |
| `DISQUALIFIED` | referee 命令 | 个人分置 0 | 不增加，且不计最佳猎人 |
| `EVACUATION_FAILED` | core 在 65:00 生成 | 立即折算为当前总分的 10% | 不增加 |
| `UNORGANIZED_CAPTURE` | referee 登记的未组队定位抓捕 | 立即折算为当前总分的 10% | 不增加 |

判罚 DQ 与出局是两个状态：已经出局的玩家被追加 DQ 时只更新 roster 的 `disqualified` 标记，`markOut` 仍保持原出局记录。所有派发事件都要检查当前阶段、暂停状态和模块是否注册，不能反向修改已经写入的出局记录。

`markOut` 先检查已有出局记录，再校验暂停与阶段；新出局仅在未暂停且阶段为 `RUNNING` 或 `EVACUATION` 时接受，`CAPTURED` 还要求捕获已生效，`EVACUATED` 仅限 `EVACUATION`。`EVACUATION_FAILED` 只能由 core 进入 `SETTLED` 时内部调用，不对外接受；该调用在阶段切换后对每个尚未出局的逃走者逐一写入记录并发布 `PlayerOutEvent`。

`EscaperDirectory` 是 core 定义的角色查询扩展点，由 roster 在服务端启动时实现并注册。终场时 core 用它取得全部逃走者 UUID（含离线和已出局，不含猎人），再过滤出尚未出局者；未注册时 core 记录 WARN 并跳过自动终场出局，其他逻辑不受影响。

### 3.3 公共 API 与事件

`RunawayCoreApi` 只是静态查询入口，不保存跨服务器会话的业务单例：

```java
public final class RunawayCoreApi {
	@Nullable
	public static MatchApi match() {
		// TODO 解析当前 MinecraftServer 对应的 MatchApi，未接入时返回 null
	}

	@Nullable
	public static <T> T service(Class<T> type) {
		// TODO 解析当前 MinecraftServer 的服务表，未注册时返回 null
	}

	public static <T> void registerService(Class<T> type, T service) {
		// TODO 在 ServerStartingEvent 阶段为当前 MinecraftServer 注册
	}
}
```

**服务注册表的生命周期**

- 单人游戏的内置服务端（包括从该存档“对局域网开放”的联机）随世界存档创建和销毁。退出存档时服务端停止；进入另一个存档时会创建新的 `MinecraftServer`，但模组类的静态状态仍保留在同一客户端 JVM 中。
- `RunawayServices` 不能把服务实现保存在进程级静态单例中。注册表按 `MinecraftServer` 实例隔离：`RunawayCoreApi.match()` 和 `service(Class)` 每次调用时通过 `ServerLifecycleHooks.getCurrentServer()` 取得当前服务端并查询该实例的服务表；没有当前服务端或该服务端尚未注册对应接口时返回 null，不能回落到上一会话的实例。
- core 在 `ServerAboutToStartEvent` 为当前服务端建立空注册表，各模块在 `ServerStartingEvent` 注册绑定当前服务端的实现；`ServerStoppedEvent` 按事件携带的 `MinecraftServer` 移除该实例的整张表并释放服务引用。不能用全局清空或按“当前服务器”清理，避免旧服务端的收尾误删或遗留下一会话的注册。服务注册不得放在模组构造器或静态初始化中。
- 调用方不得把服务接口实例存入 static 字段、模组级单例或跨会话缓存；应在调用时获取，或仅在单个服务端会话内持有。服务实现不得引用其他存档的世界、玩家、`SavedData`、调度任务或线程，停服时随注册表一起释放。
- 进程级静态表只保存与存档无关的元数据，例如 `TaskTypeRegistry` 的任务类型、`MapCodec` 和工厂。工厂和任务配置不得捕获服务器或存档状态，任务在调用时通过 `TaskContext` 获取当前服务端上下文。

公共接口与关键方法：

- 各接口位于所属模块的 `api` 包：core 提供 `MatchApi`、`EscaperDirectory`，roster 提供 `RosterApi`，hunter 提供 `HunterApi`，terminal 提供 `TaskApi`/`TaskTypeRegistry`，score 提供 `ScoreApi`，isolation 提供 `IsolationApi`，recovery 提供 `RecoveryApi`，qte 提供 `QteApi`。
- `MatchApi`：`phase()`、`ticks()`、`isPaused()`、`isCaptureEnabled()`、`isAcceptingGameplay()`、赛程控制 `warmup()`/`reset()`/`freeze()`/`start()`/`end()`/`pause()`/`resume()`/`setCaptureEnabled(boolean)`、`outcome(UUID)`、`markOut(...)`、`queueStartChallenge(...)`、`registerStartChallengeResult(...)`、`snapshot()`。
- `EscaperDirectory`：`escaperIds()`；由 roster 实现并注册，返回全部逃走者 UUID（含离线和已出局，不含猎人）。
- `RosterApi`：`find(UUID)`、`bySchool(String)`、`setHunterCaptureEnabled(...)`、`revealMole(UUID)`、`disqualify(...)`。
- `HunterApi`：`tryCapture(...)`、`stats(UUID)`、`bestHunters()`。
- `TaskApi`：`definitions()`、`activeTask(Identifier type)`、`registerTeam(...)`、`requestEnvelope(...)`、`accuse(...)`、`clearAlarm(...)`、`claimFirework(...)`；具体判定由活跃任务子类完成。
- `ScoreApi`：`account(UUID)`、`personalRanking()`、`penalize(...)`、`correct(...)`、`verifyLedger()`。
- `IsolationApi`：`isIsolated(UUID)`、`reapply(ServerPlayer)`。
- `RecoveryApi`：P1 恢复接口，`protectionTicksRemaining(UUID)`、`isProtected(UUID)`。

事件通过 `NeoForge.EVENT_BUS` 在服务端主线程同步发布。core 的 `api.event` 包提供以下事件：

- `MatchPhaseChangedEvent`
- `PlayerOutEvent`

`MatchPhaseChangedEvent` 携带 `server`、`previousPhase`、`phase`、`captureEnabled`、`captureOverridden`、`paused`，在阶段变化、暂停/恢复以及捕获生效状态变化时发布；`PlayerOutEvent` 携带 `server` 与 `OutcomeRecord`，每次首次出局发布一次。

`TaskStateChangedEvent`、`ScoreChangedEvent`、`HunterStatsChangedEvent`、`RosterChangedEvent` 分别由 terminal、score、hunter、roster 在自己的 `api.event` 包中定义并发布，核心不依赖这些事件的数据模型。任务事件不发给积分模块，积分模块也不订阅 `TaskStateChangedEvent`；猎人统计事件不进入个人积分。

## 4. 模块设计

### 4.1 roster

- `RosterSavedData` 保存当前名单和运行期修改，key 为 `runaway_roster:roster`。
- 初始名单由 `runaway_roster-server.toml` 的 `players` 加载；服务器重启且已处于比赛状态时优先使用 SavedData，不重新用 TOML 覆盖运行期修改。
- `mole` 和 `whistleBlocked` 都在 roster 中；`revealMole` 清除内鬼标签并禁止后续密告登记。
- `hunterCaptureEnabled` 的 `true`/`false` 是猎人权限的唯一判定字段。飞行猎人不另设状态；`false` 同时代表不可捕获猎人和飞行猎人。
- DQ 只修改 roster 标记；活动玩家的隔离由 core 的出局记录和 referee 命令共同触发。
- roster 实现并注册 `EscaperDirectory`，返回名单中的全部逃走者 UUID（含已出局和离线，不含猎人），供 core 在终场结算时筛选未出局逃走者。
- `RosterApi` 的实现不 import 任何兄弟模块类。

### 4.2 hunter

监听 `AttackEntityEvent`（服务端），在主手为空时调用 `HunterApi.tryCapture`。

捕获校验顺序：

1. 当前不在暂停状态，阶段是 `RUNNING` 或 `EVACUATION`。
2. `captureEnabled=true`。
3. 攻击者是 roster 中的 `HUNTER`，且 `hunterCaptureEnabled=true`。
4. 目标在 roster 中是 `ESCAPEE`，且 core 中没有出局记录。
5. 本次挥击未被消费。以“攻击者 + 当前服务端 tick”作为一次挥击的键，只允许一个主目标。
6. 攻击者的 `cooldownUntilTick` 不大于当前 `MatchApi.ticks()`。
7. 调用 `MatchApi.markOut(target, CAPTURED, attacker)` 成功。

只有第 7 步成功后才增加有效捕获数并把冷却设置为 `currentTicks + 160`（8 秒）；无效命中不写冷却、不增加捕获数。冷却使用比赛 tick，因此暂停时自动冻结。冷却和捕获数存入 `runaway_hunter:hunter`。最佳猎人查询时用 roster 过滤 `role=HUNTER`、`hunterCaptureEnabled=true`、`disqualified=false`，再按捕获数排序。

### 4.3 terminal

- `TaskConfigReloadListener` 继承 `SimpleJsonResourceReloadListener<TaskConfig>`，通过 `AddServerReloadListenersEvent` 注册；加载 `data/<namespace>/runaway_task/*.json`，按 `start_at` 排序。文件路径决定任务定义 ID，不在 JSON 内重复保存 ID；JSON 的 `type` 是独立的 `Identifier`。
- `TaskConfig` 是可扩展接口（不再使用 sealed），`type()` 返回带命名空间的 `Identifier`。`TaskTypeRegistry` 以 `Identifier` 为键登记每种任务类型的 `MapCodec` 和 `TaskFactory`；内置四种类型使用 `runaway` 命名空间，例如 `runaway:team_formation`。附属模组可以用自己的 mod id 命名空间登记新类型，不会与内置类型冲突。
- 任务 JSON 只描述 `type`、`start_at`、`end_at` 和类型超参数；JSON 不描述判定条件、失败动作或重连策略，这些都在任务类中实现。
- `TaskManager` 只负责调度和任务生命周期外壳：到达 `start_at` 时递增该任务 `generation`，创建对应的 `RunawayTask` 子类并调用 `start`；活跃期间每 tick 调用 `tick`；到达 `end_at` 时调用 `end` 和清理。任务开始时发给物品/实体的 `TaskRef` 绑定 `(taskId, generation)`，旧代次一律无效。
- `DEPLOYMENT_FROZEN` 时冻结当前 `Map<Identifier, TaskConfig>` 映射；比赛进行中收到数据包重载请求时忽略任务定义变化并记录 INFO。
- `RunawayTask` 基类负责公共生命周期、`TaskRef`/状态/起止 tick 和公共事件；子类覆盖生命周期钩子并硬编码判定逻辑：
  - `TeamFormationTask`：队伍人数、每个队伍的道具份数、站在猎人身前的持续秒数、黑色旗帜分配、未组队判定、任务结束时不可捕获猎人退场及道具清理。
  - `RedEnvelopeAlertTask`：NPC 发红包的资格判定、到期背包扫描、未持有红包的警报触发、配置解除时刻或裁判台解除判定。
  - `AccusationDeviceTask`：每名逃走者只可指认一次、发起者必须活跃未出局、可被指认对象的范围、错误不惩罚、正确后移除内鬼标签、禁止后续密告并公开广播。
  - `FireworkBoxTargetTask`：烟花箱配置点位校验、消除计数和达到目标数量后的任务完成判定；不区分飞行猎人与不可捕获猎人。
- `TaskManager` 读取 `TaskConfig.type()` 后从 `TaskTypeRegistry` 取出 `MapCodec` 和 `TaskFactory`，据此创建对应任务实例；`TaskApi` 的登记、发红包、指认、解除警报、烟花箱放置方法都委托当前活跃的任务实例，由任务类自行校验。
- 任务运行时状态由各自子类保存和编解码，不再有统一的通用 `TaskRuntime` 字段。重连、失败、清理等行为在基类和子类中固定或由子类覆盖，不由任务 JSON 开关控制。
- 任务状态变化只产生 `TaskStateChangedEvent` 和任务 INFO 日志，不调用 `ScoreApi`。P0 只实现 4 种任务类型；旧私人委托不实现，遇到未知 `type` 的 JSON 时跳过并 INFO 记录。

### 4.4 items

**任务物品**

- `BoundTaskItem` 是受保护任务物品的基类，子类区分组队道具、黑色旗帜、红包。物品携带 core 定义的 `TaskItemData(TaskRef, kind, teamId)` 数据组件。
- 跨模块共享的 TaskRef 和任务物品数据组件由 core 注册，terminal 和 items 通过 core 的类型读取，不互相 import 对方实现。
- 右键/拾取/使用前先比较 TaskRef 与当前任务世代；旧代次物品保持不可用，必要时由清理动作移除。
- 丢弃、放入容器、交易、合成、复制路径由物品方法和 `PlayerDropItemEvent`、`ItemEntityPickupEvent`、`PlayerContainerEvent`、`PlayerInteractEvent` 等事件共同拦截。任务物品默认不可消耗、不可交换、不可存箱，除非任务配置明确允许。
- items 模块只提供物品收发 helper；任务 1 发给哪些不可捕获猎人、`black_flag_hunters` 指定谁、谁能在持续多久后取得一份绑定当前 TaskRef 的道具，由 `TeamFormationTask` 决定并调用 helper。有效逃走者在猎人面前持续配置秒数才可取得，默认 1 秒。
- 红包由 NPC 交互触发后调用 `TaskApi.requestEnvelope`；是否发放给当前活跃逃走者、同一任务世代是否已持有，由 `RedEnvelopeAlertTask` 判定。任务 2 只读取是否持有红包，不消耗红包。
- 被捕获或出局时，items 清理该玩家当前任务世代的组队道具并写日志；不产生额外掉落复制。

**方块与实体**

- `FireworkBoxBlock`/`FireworkBoxBlockEntity` 用于烟花箱；放置时调用 `TaskApi.claimFirework`，由活跃的 `FireworkBoxTargetTask` 校验点位和目标数量并推进计数。
- `AccusationDeviceBlock` 接收玩家右键，服务端返回一次性可点击的目标玩家列表；玩家提交后调用 `TaskApi.accuse`，不实现独立客户端 GUI。
- `EvacuationBeaconBlock` 使用 TOML 中的信标点位；撤离服务只在 `EVACUATION` 阶段累计连续停留 tick。
- `NpcEntity` 继承 `PathfinderMob`，无攻击目标和攻击行为；用于红包任务发放与任务媒介。实体生成时根据任务 JSON 点位创建，并绑定 TaskRef。
- 任务生成的方块和实体在 `runaway_items:task_world` 中登记；服务器重启或区块重新加载时按记录恢复，已过旧代次的对象不再参与任务交互。

**撤离引导**

- 仅当阶段为 `EVACUATION`、玩家活跃且未出局时累计。玩家需在任一支援信标 3 格内连续停留 5 秒；离开范围、被捕获、掉线或到 65:00 会清空/结束引导。
- 累计到 5 秒后调用 `MatchApi.markOut(player, EVACUATED)`；core 的出局记录保证每人只能成功一次。撤离过程仍可被捕获，不提供免捕。

### 4.5 score

- `ScoreLedger` 只保存追加式 `ScoreEntry`；不覆盖原始分录。每条分录有唯一 `dedupeKey`，重复提交返回原结果。
- 积分操作枚举为 `ADD`、`CAPTURE_SETTLE`、`ZERO_DQ`：
  - 存活分每 120 个有效比赛 tick 对仍活跃的逃走者追加 `ADD +1`，最多 30 分，且只在主赛 60 分钟内产生。
  - 成功撤离在 `PlayerOutEvent(EVACUATED)` 中追加 `ADD +20`。
  - 捕获、65:00 撤离失败、未组队定位抓捕在出局事件中追加 `CAPTURE_SETTLE`，按当前总分计算 `floor(total × 10%)`。
  - 个人 DQ 追加 `ZERO_DQ`；判罚扣分和裁判更正分别追加 `ADD -5` 或 `ADD <delta>`。
- 内存中的 `ScoreAccount` 实时更新；`verifyLedger` 从原始 `ScoreEntry` 重新计算个人总分、存活分和撤离分并与实时缓存比较，结果写入 INFO 日志并返回给裁判台命令。
- 个人榜按总分降序，同分按未被捕获、有效存活秒数、判罚次数升序比较；仍相同则并列。有效存活秒数来自 core 出局记录的比赛 tick。
- DQ 标记来自 roster；被 DQ 者不参与最佳逃跑者。学校 DQ 对全校成员的 roster 标记逐一设置，并对每个成员追加 `ZERO_DQ`，已出局者同样归零。最佳猎人榜完全由 hunter 模块提供，不读取或写入本模块账本。

### 4.6 isolation

- 监听 `PlayerOutEvent` 和玩家登录事件：对 core 中已有出局记录的玩家重新应用隔离。
- 服务端把玩家设为旁观模式，传送到 TOML 配置的隔离观赛点，并在每个服务端 tick 锁定位置；重连后仍执行同样逻辑。
- 服务端拦截隔离玩家的方块/实体交互、攻击、丢弃、拾取、容器打开和旁观传送；任务、计分等业务 API 再根据 core 出局记录拒绝操作。
- 客户端显示隔离遮罩并隐藏玩家列表、F3 坐标和旁观者菜单；所需 Mixin 见第 9 节。
- `RESET` 或回到 `STANDBY`/`WARMUP` 时恢复在线玩家的生存模式和正常界面，清除旧隔离状态。

### 4.7 referee

- 所有管理命令注册在 `/runaway` 下，权限等级读取 `runaway_referee-server.toml`。命令只调用 core 或通过 `RunawayCoreApi.service` 获取的接口。
- 高风险命令先创建 `PendingAction(token, operator, action, expiresAtTick)` 并返回确认提示；`/runaway confirm <token>` 在超时前执行原动作，`/runaway cancel <token>` 取消。待确认动作不写 SavedData。
- 至少把 `reset`、`freeze`、`start`、`pause`/`resume`、捕获生效开关、猎人权限开关、个人/学校 DQ、判罚、追加更正、申诉结论列为高风险操作。
- 命令组包括：生命周期、捕获生效、起跑游戏、名单/猎人权限、任务与登记（组队、未组队抓捕、密告、警报解除）、判罚、追加更正、申诉、核验与日志导出。
- 申诉由队长在配置窗口提交一次，记录争议对象、条款、时间、原因；裁判长登记结论。超时提交返回拒绝并记录 INFO。
- `export`、`verify` 等命令只向服务器 INFO 日志输出结构化摘要，不生成证据包文件或签字页文件。

### 4.8 P1/P2 模块

- **HUD（P1）**：服务端构建只读快照（阶段、个人分、任务状态、冷却、撤离进度、隔离状态、分榜），通过 `CustomPacketPayload` + `StreamCodec` 同步；客户端用 `GuiLayer` 注册层、`TerminalScreen extends Screen` 展示终端。不把其他玩家坐标、存活名单或管理员数据发给客户端。
- **Recovery（P1）**：`RecoverySavedData` 保存每个玩家的保护次数和剩余保护窗口；首次掉线且未进入 60:00—65:00 时，只有未用尽的玩家获得一次总时长保护。保护只影响捕获判定，不暂停时钟、不顺延 65:00。重连不重放已成功的出局/计分事件，已有 SavedData 的角色、位置、冷却、任务代次和猎人权限直接恢复。
- **QTE（P1）**：默认关闭；`QteService` 保存会话 ID、玩家、步骤索引和截止 tick，3 步、每步 1.5 秒；成功才执行任务动作，旧会话 ID 不可重放。旧会话不持久化，重启即失效。
- **Broadcast（P2）**：只读查询 core、score、hunter 的快照，不写任何业务状态；缺失或异常不影响正赛。

## 5. 数据结构

以下记录使用 JSpecify `@Nullable` 表示可空字段；所有 ID 使用 `net.minecraft.resources.Identifier`。运行时通过不可变快照对外暴露，修改只能走对应服务。

```java
public record MatchState(
		MatchPhase phase,
		long ticks,
		boolean paused,
		boolean captureEnabled,
		boolean captureOverridden,
		@Nullable String configHash,
		Map<UUID, OutcomeRecord> outcomes,
		StartChallengeState startChallenge
) {
}

public record OutcomeRecord(
		UUID playerId,
		OutReason reason,
		long ticks,
		@Nullable UUID actorId,
		UUID eventId
) {
}

public record StartChallengeState(
		List<UUID> queue,
		int currentIndex,
		long remainingTicks,
		@Nullable ChallengeResult currentResult
) {
}

public record RosterEntry(
		UUID playerId,
		String displayName,
		String schoolId,
		ParticipantRole role,
		boolean captain,
		boolean mole,
		boolean whistleBlocked,
		boolean hunterCaptureEnabled,
		boolean disqualified
) {
}

public record HunterStats(
		int validCaptures,
		long cooldownUntilTick
) {
}

public record ScoreEntry(
		long seq,
		String dedupeKey,
		long ticks,
		UUID playerId,
		ScoreOperation operation,
		int value,
		String reason,
		@Nullable UUID operatorId
) {
}

public enum ScoreOperation {
	ADD,
	CAPTURE_SETTLE,
	ZERO_DQ
}

public record TaskRef(
		Identifier taskId,
		int generation
) {
}

public record TeamRecord(
		UUID leaderId,
		List<UUID> memberIds,
		@Nullable UUID operatorId,
		long ticks
) {
}

public record TaskItemData(
		TaskRef ref,
		TaskItemKind kind,
		@Nullable UUID teamId
) {
}
```

`MatchSavedData`、`RosterSavedData` 等只保存本模块状态；UI 使用的 DTO 不直接作为持久化格式，必要时在模块内转换为 `Codec` 记录。
任务配置的类型注册模型见 7.2；任务的运行期字段放在各具体 `RunawayTask` 子类中，由子类自己的状态记录和 `Codec` 负责序列化。

## 6. 持久化

所有持久化使用 26.3 的 `SavedData` + `SavedDataType<T>` + `Codec<T>`，保存在 overworld 的 `ServerLevel#getDataStorage()`；工作目录由原版世界保存机制管理。

| SavedData ID | 所属模块 | 保存内容 |
| --- | --- | --- |
| `runaway_core:match` | core | 阶段、比赛 tick、暂停、捕获生效状态及覆盖标记、配置指纹、出局记录、起跑游戏队列与倒计时 |
| `runaway_roster:roster` | roster | 当前 `RosterEntry` 快照，包括运行期修改的 `mole`、`whistleBlocked`、`hunterCaptureEnabled`、`disqualified` |
| `runaway_hunter:hunter` | hunter | 每个猎人的有效捕获数、冷却截止 tick |
| `runaway_terminal:task` | terminal | 公共 `TaskRef`/状态/起止 tick，以及各任务子类自己的运行期状态（由子类 `Codec` 编解码） |
| `runaway_score:score` | score | 追加式积分分录和实时账户缓存；重载时可从分录重建 |
| `runaway_referee:referee` | referee | 申诉记录及结论；待确认动作不持久化 |
| `runaway_items:task_world` | items | 任务生成的方块位置、实体 UUID、TaskRef，用于重载/重启后的恢复和旧代次清理 |
| `runaway_recovery:recovery` | recovery（P1） | 保护次数、保护窗口剩余量和恢复协调信息 |

- `PendingAction` 只存在内存；服务器重启后确认令牌失效。
- 物品的任务绑定在 ItemStack 数据组件中，随玩家背包持久化；方块/实体同时保存 TaskRef。
- 撤离引导中间进度不写入 SavedData；掉线或离开范围即清空，已完成撤离由 core 出局记录持久化。
- QTE 会话只在内存；重启后旧会话不可重放。
- 代码读取到无法解析的 SavedData 时记录 WARN 并使用空状态启动，不允许崩溃；数据格式增加字段时使用 Codec 默认值或版本字段兼容。

## 7. 配置

### 7.1 TOML 配置

NeoForge 26.3 的 `ModConfig.Type` 为 `LOCAL`、`CLIENT`、`SYNCED`、`STARTUP`，没有旧的 `SERVER`。服务端配置使用 `SYNCED`（仅服务端启动时加载，可被存档 `syncedconfig` 覆盖，并同步给客户端）；各模块注册时显式指定文件名为 `<modid>-server.toml`，保持下表路径口径。时间值单位为秒，服务内部转换为 tick（20 tick/秒）。

| 配置文件 | 键 | 默认值/说明 |
| --- | --- | --- |
| `runaway_core-server.toml` | `main_duration_seconds` | 3600 |
|  | `evacuation_duration_seconds` | 300 |
|  | `capture_enabled_default_seconds` | 60 |
|  | `start_challenge_count` | 3 |
|  | `start_challenge_timeout_seconds` | 15 |
| `runaway_roster-server.toml` | `players` | 字符串列表，每项格式为 `uuid\|name\|school\|role\|captain\|mole\|capture_enabled`；`role` 为 `ESCAPEE` 或 `HUNTER` |
| `runaway_hunter-server.toml` | `capture_cooldown_seconds` | 8 |
| `runaway_score-server.toml` | `survival_interval_seconds` | 120 |
|  | `survival_max_points` | 30 |
|  | `evacuation_bonus` | 20 |
|  | `capture_retention_percent` | 10 |
|  | `personal_penalty_points` | 5 |
| `runaway_items-server.toml` | `evacuation_beacons` | 形如 `minecraft:overworld,x,y,z` 的字符串列表，默认 2 个点位 |
|  | `evacuation_radius_blocks` | 3.0 |
|  | `evacuation_hold_seconds` | 5.0 |
| `runaway_isolation-server.toml` | `spectator_point` | 隔离观赛点，格式 `minecraft:overworld,x,y,z` |
| `runaway_referee-server.toml` | `permission_level` | 2；命令最低权限等级 |
|  | `confirmation_timeout_seconds` | 30 |
|  | `appeal_window_start_seconds` | 申诉窗口开始时间（相对开赛）；默认关闭 |
|  | `appeal_window_end_seconds` | 申诉窗口结束时间（相对开赛）；默认关闭 |
| `runaway_recovery-server.toml` | `enabled` | false（P1） |
|  | `protection_seconds` | 20（P1） |
|  | `max_protections` | 1（P1） |
| `runaway_qte-server.toml` | `enabled` | false（P1） |
|  | `steps` | 3；P1 |
|  | `step_seconds` | 1.5；P1 |

`runaway-terminal` 的任务相关业务参数全部来自任务 JSON；不额外增加同名 TOML 配置。HUD 与 Broadcast 没有需要冻结的业务配置。

配置冻结时，各模块监听 `MatchPhaseChangedEvent` 进入 `DEPLOYMENT_FROZEN`，把各自 TOML 或任务 JSON 的 SHA-256 指纹以 INFO 日志打印；配置未冻结时不能从 `RESET` 进入 `DEPLOYMENT_FROZEN`，也不能开始比赛。不生成证据文件或额外报告。

### 7.2 任务 JSON

任务定义路径：`data/<namespace>/runaway_task/<path>.json`。例如 `data/runaway/runaway_task/team_formation.json` 对应任务定义 ID `runaway:team_formation`；JSON 根字段 `type` 指向任务类型注册表中的 `runaway:team_formation`。任务定义 ID 由文件路径决定，`type` 决定使用哪个配置 Codec 和任务类，两者相互独立；内置任务两者相同。所有数据包中的定义合并加载，按 `start_at` 排序后构成冻结任务序列。

每份 JSON 只描述类型、起止时间和该任务自己的超参数；判定条件、失败处理、清理和重连行为不写入 JSON。

公共字段：

| 字段 | 类型 | 含义 |
| --- | --- | --- |
| `type` | Identifier 字符串 | 任务类型 ID，例如 `runaway:team_formation`；内置类型使用 `runaway` 命名空间 |
| `start_at` | number | 任务开始时刻，相对开赛秒数；到达时调用任务实例 `start` |
| `end_at` | number | 任务结束时刻，相对开赛秒数；到达时调用任务实例 `end` 和清理 |

任务 1 的完整 schema 示例（超参数扁平放在根对象，不额外包一层 `params`）：

```json
{
  "type": "runaway:team_formation",
  "start_at": 0,
  "end_at": 300,
  "team_size": 2,
  "item_count": 2,
  "acquire_seconds": 1.0,
  "black_flag_hunters": ["00000000-0000-0000-0000-000000000000"]
}
```

各类任务自己的 schema：

| 类型 | 字段 |
| --- | --- |
| `runaway:team_formation` | `team_size`、`item_count`、`acquire_seconds`、`black_flag_hunters` |
| `runaway:red_envelope_alert` | `npcs`（点位和发放数量）、`alarm_release_at`（可选，任务自己的警报解除时刻）、`envelope_item`（默认 `runaway_items:red_envelope`） |
| `runaway:accusation_device` | `devices`（设备点位列表）；目标范围、公开方式和错误处理固定由 `AccusationDeviceTask` 判定 |
| `runaway:firework_box_target` | `boxes`（烟花箱点位列表）、`required_count`（默认 4）；任务完成判定由 `FireworkBoxTargetTask` 实现 |

点位统一用 `{ "dimension": "minecraft:overworld", "pos": [x, y, z] }` 表示。任务 1 的不可捕获猎人退场只清理绑定任务物品并记录退场日志，不将不可捕获猎人记为出局，也不创建飞行状态。

```java
public interface TaskConfig {
	Identifier type();

	int startAt();

	int endAt();
}
```

`TaskTypeRegistry` 以 `Identifier` 为键保存 `TaskType(Identifier id, MapCodec<? extends TaskConfig> mapCodec, TaskFactory factory)`。`TaskFactory` 负责从已经反序列化的具体配置创建 `RunawayTask` 子类。任务类型反序列化使用 Identifier 分发：

```java
Codec<TaskConfig> CODEC = Identifier.CODEC.partialDispatch(
		"type",
		config -> DataResult.success(config.type()),
		id -> {
			TaskType type = TaskTypeRegistry.find(id);
			return type == null
					? DataResult.error(() -> "Unknown task type: " + id)
					: DataResult.success(type.mapCodec());
		}
);
```

内置类型由 `runaway-terminal` 在模组初始化阶段以 `runaway:<name>` 注册。附属模组需依赖 `runaway_terminal`，用自己的 mod id 命名空间调用 `TaskTypeRegistry.register(Identifier id, MapCodec<? extends TaskConfig> mapCodec, TaskFactory factory)`，注册新的 `TaskConfig`、`MapCodec` 和 `RunawayTask` 子类；重复 ID 拒绝注册并记录 WARN。遇到未知类型、字段缺失或 `end_at <= start_at` 时反序列化失败，数据包加载阶段记录日志并跳过该任务。任务 JSON 不再拥有通用的 `failure_actions`、`resume_on_reconnect`、`stop_at`、`expire_at`、`clear_at` 字段；确实需要额外时刻的任务，把该时刻作为自己的超参数并在对应任务类中解释（如任务的 `alarm_release_at`）。

## 8. 类继承链

```text
RunawayCore / RunawayRoster / ... / RunawayBroadcast
└─ @Mod 入口类（无公共基类）

SavedData
├─ MatchSavedData
├─ RosterSavedData
├─ HunterSavedData
├─ TaskSavedData
├─ ScoreSavedData
├─ RefereeSavedData
├─ TaskWorldSavedData
└─ RecoverySavedData（P1）

SimpleJsonResourceReloadListener<TaskConfig>
└─ TaskConfigReloadListener

RunawayTask（abstract）
├─ TeamFormationTask
├─ RedEnvelopeAlertTask
├─ AccusationDeviceTask
└─ FireworkBoxTargetTask

Item
└─ BoundTaskItem
   ├─ TeamItem
   ├─ BlackFlagItem
   └─ RedEnvelopeItem

Block
├─ AccusationDeviceBlock
├─ EvacuationBeaconBlock
└─ BaseEntityBlock
   └─ FireworkBoxBlock

BlockEntity
└─ FireworkBoxBlockEntity

PathfinderMob（→ Mob → LivingEntity → Entity）
└─ NpcEntity

Screen
└─ TerminalScreen（P1）
```

- `TaskManager` 负责按配置创建并调度具体任务实例，不是任务类的父类；每个具体任务类覆盖基类钩子来实现自己的判定。`RunawayTask` 和 `TaskConfig` 对所有模组开放，附属模组可注册自己的任务类型、配置类和任务子类。
- HUD 层实现 `GuiLayer`，在 `RegisterGuiLayersEvent` 中注册；不是实体或方块。
- 不创建 `FlyingHunterEntity`、`FlyingHunterState` 或对应的飞行能力代码。
- `CustomPacketPayload` 的请求/快照使用 record 实现，并配套 `StreamCodec`；P0 只有隔离和必要的 HUD 同步使用网络包，裁判台不新增客户端包。

```java
public abstract class RunawayTask {
	protected final TaskRef ref;
	protected final TaskConfig config;
	protected TaskStatus status = TaskStatus.PENDING;

	protected RunawayTask(TaskRef ref, TaskConfig config) {
		// 保存任务身份和类型化配置
	}

	public final void start(TaskContext context) {
		// 公共状态转换后调用 onStart
	}

	public final void tick(TaskContext context) {
		// 公共暂停/阶段检查后调用 onTick
	}

	public final void end(TaskContext context) {
		// 公共状态转换后调用 onEnd 和 onCleanup
	}

	protected abstract void onStart(TaskContext context);

	protected abstract void onTick(TaskContext context);

	protected abstract void onEnd(TaskContext context);

	protected void onCleanup(TaskContext context) {
	}

	protected void onPlayerReconnect(TaskContext context, ServerPlayer player) {
	}
}
```

## 9. Mixin

只把 Mixin 用于隔离观赛必须拦截的原版行为，其余功能全部使用 NeoForge 事件和 API。

| Mixin 类 | 侧 | 目标 | 用途 |
| --- | --- | --- | --- |
| `ServerGamePacketListenerImplMixin` | 服务端 | `ServerGamePacketListenerImpl` 的旁观/传送到实体包处理 | 拒绝隔离玩家的旁观切换和传送到实体请求 |
| `PlayerTabOverlayMixin` | 客户端 | `PlayerTabOverlay` | 隔离时隐藏玩家列表 |
| `DebugScreenOverlayMixin` | 客户端 | `DebugScreenOverlay` | 隔离时隐藏 F3 坐标和调试信息 |
| `SpectatorMenuMixin` | 客户端 | `SpectatorMenu` | 隔离时禁用旁观者菜单，避免通过菜单查看玩家 |

Mixin 文件放在 `runaway-isolation` 的 `mixin` 包，服务端/客户端配置分别放入模块的 Mixin JSON，并在 `neoforge.mods.toml` 中登记；新增方法或字段统一使用 `runaway_isolation$` 前缀。捕获、计分、任务、撤离和物品保护不写 Mixin。

## 10. 交互时序

### 10.1 开赛与时间节点

```mermaid
sequenceDiagram
    autonumber
    participant Admin as 裁判台命令
    participant Ref as RefereeService
    participant Core as MatchService
    participant Bus as NeoForge.EVENT_BUS
    participant Term as TaskManager

    Admin->>Ref: freeze（二次确认）
    Ref->>Core: freeze()
    Core->>Core: RESET → DEPLOYMENT_FROZEN
    Core->>Bus: MatchPhaseChangedEvent
    Bus-->>Term: 冻结 TaskConfig 映射并打 INFO 配置指纹
    Admin->>Ref: start（二次确认）
    Ref->>Core: start()
    Core->>Core: DEPLOYMENT_FROZEN → RUNNING，ticks=0
    Core->>Bus: MatchPhaseChangedEvent
    Bus-->>Term: 为 start_at=0 的任务创建实例并调用 start()

    loop 每个服务端 tick
        Core->>Core: RUNNING/EVACUATION 且未暂停时 ticks++
        alt ticks 到达默认捕获生效时刻且未覆盖
            Core->>Core: captureEnabled=true
            Core->>Bus: MatchPhaseChangedEvent
        else ticks=3600 秒
            Core->>Core: RUNNING → EVACUATION
            Core->>Bus: MatchPhaseChangedEvent
        else ticks=3900 秒
            Core->>Core: EVACUATION → SETTLED
            Core->>Core: markOut(所有未出局逃走者, EVACUATION_FAILED)
            Core->>Bus: PlayerOutEvent
        end
    end
```

### 10.2 有效捕获、无效命中和出局派发

```mermaid
sequenceDiagram
    autonumber
    participant Hunter as 猎人玩家（客户端输入）
    participant Event as AttackEntityEvent（服务端）
    participant HS as HunterService
    participant Roster as RosterApi
    participant Core as MatchService
    participant Bus as NeoForge.EVENT_BUS
    participant Score as ScoreService
    participant Iso as IsolationService

    Hunter->>Event: 空手左键目标
    Event->>HS: tryCapture(hunter, target)
    HS->>Core: isAcceptingGameplay / isCaptureEnabled
    alt 条件不满足、冷却中或本次挥击已消费
        HS->>HS: 记录无效命中；不冷却、不计捕获
    else 通过权限、目标与挥击校验
        HS->>Roster: 校验猎人权限与逃走者角色
        HS->>Core: markOut(target, CAPTURED, hunter)
        alt 目标已出局或状态拒绝
            HS->>HS: 无效命中
        else 首次出局
            Core->>Core: 保存 OutcomeRecord
            Core-->>Score: PlayerOutEvent
            Score->>Score: 追加 CAPTURE_SETTLE，floor(total×10%)
            Core-->>Iso: PlayerOutEvent
            Iso->>Iso: 旁观模式、传送并锁定隔离点
            Core-->>HS: 成功
            HS->>HS: 捕获数++；cooldownUntil=ticks+160
        end
    end
```

### 10.3 任务调度、红包警报与解除

```mermaid
sequenceDiagram
    autonumber
    participant Tick as ServerTickEvent
    participant Task as TaskManager/RedEnvelopeAlertTask
    participant Inv as 玩家背包/任务物品
    participant Bus as NeoForge.EVENT_BUS
    participant Optional as HUD/播报（可选）
    participant Ref as RefereeService

    Tick->>Task: tick active tasks
    alt 到达任务 start_at 或 end_at
        Task->>Task: 创建/结束任务实例并调用对应钩子；不写积分
        Task->>Bus: TaskStateChangedEvent
    end
    alt RedEnvelopeAlertTask 到达 end_at
        Task->>Inv: 扫描在线活跃逃走者是否持有当前红包
        Task->>Task: 对缺失者置 alarmActive=true
        Task->>Bus: TaskStateChangedEvent
        Bus-->>Optional: 显示警报状态
    end
    Ref->>Task: 解除警报（经确认）
    Task->>Task: alarmActive=false；记录 tick、操作者、原因
    Task->>Bus: TaskStateChangedEvent
```

### 10.4 撤离、终场和账本核验

```mermaid
sequenceDiagram
    autonumber
    participant Player as 逃走者
    participant Items as EvacuationService
    participant Core as MatchService
    participant Bus as NeoForge.EVENT_BUS
    participant Score as ScoreService
    participant Ref as RefereeService

    loop EVACUATION 阶段每个服务端 tick
        Items->>Items: 信标3格内连续停留5秒且未出局
        Items->>Core: markOut(player, EVACUATED)
        Core-->>Score: PlayerOutEvent(EVACUATED)
        Score->>Score: 追加 ADD +20，锁定得分
    end
    Core->>Core: 65:00 对未出局逃走者 markOut(EVACUATION_FAILED)
    Core-->>Score: PlayerOutEvent(EVACUATION_FAILED)
    Score->>Score: 追加 CAPTURE_SETTLE，立即折算10%
    Ref->>Score: verifyLedger()
    Score->>Score: 实时 ScoreAccount 对比原始 ScoreEntry 重放
    Score-->>Ref: 返回差异；结果写 INFO 日志
```

高风险命令的确认流程统一为：`RefereeCommand` 解析参数后不直接执行，先调用 `RefereeService.prepare` 保存待确认动作并返回令牌；`/runaway confirm <token>` 再执行并写 INFO 日志。确认令牌过期、操作者不符或阶段变化后执行失败，不产生任何业务副作用。

## 11. 实现检查清单

- 每个功能模块的 `neoforge.mods.toml` 声明 `runaway_core` required；公共 API 位于所属模块的 `api` 包，跨模块只消费对方 API 接口并通过服务注册表查询，不引用实现类。
- 服务注册表按 `MinecraftServer` 实例建立和释放，`ServerStoppedEvent` 按事件给出的服务器实例清理；`RunawayCoreApi.match()`/`service(Class)` 不得返回已停止服务器或上一存档的实例；调用方不得跨服务端会话缓存服务接口。
- core 通过 `EscaperDirectory` 获取全部逃走者并在 65:00 只对尚未出局者结算；未注册该扩展点时记录 WARN 并跳过自动终场出局。
- 所有出局只能经过 `MatchApi.markOut`；所有计分只能经过 `ScoreApi`；所有任务事件不得调用积分接口。
- 任务 JSON 只包含 `type`、`start_at`、`end_at` 和类型专属超参数；`type` 是带命名空间的 `Identifier`，通过 `Identifier.CODEC.partialDispatch` 和 `TaskTypeRegistry` 还原为可扩展的 `TaskConfig`，判定逻辑不在 JSON 中描述。
- 内置任务类型使用 `runaway` 命名空间，附属模组注册的任务类型使用自己的 mod id 命名空间；任务类型 ID 不设固定枚举，重复注册被拒绝并记录 WARN。
- `TaskManager` 只负责调度和公共生命周期；组队、红包、指认、烟花箱的判定分别硬编码在继承 `RunawayTask` 的具体任务类里。
- 捕获无效路径不写冷却，挥击键覆盖多人同时命中的首个目标。
- 暂停和 65:00 后，任务、捕获、撤离、QTE 和计分入口统一失败。
- 物品带有 TaskRef；旧代次和已出局玩家的任务物品失效；丢弃、存箱、交易、合成路径被拦截。
- core、roster、score、terminal、hunter 的 SavedData 能在服务端重启后恢复；派发事件不会重复写分录。
- 隔离玩家在服务端被锁定，客户端看不到玩家列表、坐标和旁观者菜单。
- 证据、哈希、配置指纹、导出内容通过 INFO 日志输出，不新增独立证据包文件。
