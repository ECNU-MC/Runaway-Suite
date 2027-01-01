package org.ecnumc.runaway_core.api;

import org.ecnumc.runaway_core.api.model.ChallengeResult;
import org.ecnumc.runaway_core.api.model.MatchPhase;
import org.ecnumc.runaway_core.api.model.MatchState;
import org.ecnumc.runaway_core.api.model.OutReason;
import org.ecnumc.runaway_core.api.model.OutcomeRecord;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * 比赛状态、权威时钟和出局记录的公共服务接口。
 *
 * @author liudongyu
 */
public interface MatchApi {
	/**
	 * 获取当前比赛阶段。
	 *
	 * @return 当前阶段
	 */
	MatchPhase phase();

	/**
	 * 获取当前比赛 tick。
	 *
	 * @return 有效比赛 tick
	 */
	long ticks();

	/**
	 * 判断比赛是否处于暂停状态。
	 *
	 * @return 暂停时为 true
	 */
	boolean isPaused();

	/**
	 * 判断捕获生效状态是否开启。
	 *
	 * @return 开启时为 true
	 */
	boolean isCaptureEnabled();

	/**
	 * 判断当前是否接受比赛规则相关的交互。
	 *
	 * @return 可交互时为 true
	 */
	boolean isAcceptingGameplay();

	/**
	 * 从待机进入热身。
	 *
	 * @return 仅在当前阶段为 STANDBY 时返回 true
	 */
	boolean warmup();

	/**
	 * 清空运行时状态并回到重置阶段；可在任意阶段调用。
	 *
	 * @return 操作被接受时为 true
	 */
	boolean reset();

	/**
	 * 校验当前配置并进入部署冻结。
	 *
	 * @return 仅当阶段为 RESET 且配置校验通过时返回 true
	 */
	boolean freeze();

	/**
	 * 从部署冻结进入正式运行并把比赛 tick 清零。
	 *
	 * @return 仅当阶段为 DEPLOYMENT_FROZEN 时返回 true
	 */
	boolean start();

	/**
	 * 从结算进入结束阶段。
	 *
	 * @return 仅当阶段为 SETTLED 时返回 true
	 */
	boolean end();

	/**
	 * 暂停比赛，冻结比赛时钟、起跑游戏倒计时和其他规则计时。
	 * <p>
	 * 仅 WARMUP、RESET、DEPLOYMENT_FROZEN、RUNNING、EVACUATION 阶段可暂停。
	 *
	 * @return 成功进入暂停状态时为 true；已暂停或当前阶段不支持暂停时返回 false
	 */
	boolean pause();

	/**
	 * 恢复被暂停的比赛。
	 *
	 * @return 成功解除暂停时为 true；当前未暂停时返回 false
	 */
	boolean resume();

	/**
	 * 由裁判台设置捕获生效状态，并记录为人工覆盖，后续不再按默认时刻自动切换。
	 * <p>
	 * 仅 DEPLOYMENT_FROZEN、RUNNING、EVACUATION 阶段可调用。
	 *
	 * @param enabled 是否开启捕获生效
	 * @return 设置被接受时为 true
	 */
	boolean setCaptureEnabled(boolean enabled);

	/**
	 * 查询玩家的出局记录。
	 *
	 * @param playerId 玩家 UUID
	 * @return 出局记录，玩家未出局时返回 null
	 */
	@Nullable OutcomeRecord outcome(UUID playerId);

	/**
	 * 将玩家标记为出局，并产生唯一的出局记录。
	 * <p>
	 * 已有出局记录时直接返回 true，不重复发布事件。新出局仅在未暂停且阶段为 RUNNING 或 EVACUATION 时接受；
	 * CAPTURED 还要求捕获已生效，EVACUATED 仅限 EVACUATION。EVACUATION_FAILED 由 core 在终场结算内部生成。
	 *
	 * @param playerId 玩家 UUID
	 * @param reason 出局原因
	 * @param actorId 触发者 UUID，可为空
	 * @return 新建或已有出局记录时为 true
	 */
	boolean markOut(UUID playerId, OutReason reason, @Nullable UUID actorId);

	/**
	 * 替换起跑游戏挑战者队列。
	 * <p>
	 * 仅在开赛前阶段（STANDBY、WARMUP、RESET、DEPLOYMENT_FROZEN）接受。列表必须非空、UUID 不重复，
	 * 长度不超过 {@code start_challenge_count}。调用后下标重置为 0，当前挑战者重新获得完整倒计时。
	 *
	 * @param playerIds 挑战者 UUID 列表
	 * @return 成功加入时为 true
	 */
	boolean queueStartChallenge(List<UUID> playerIds);

	/**
	 * 登记当前起跑游戏挑战者的成功或失败结果。
	 * <p>
	 * 仅在开赛前阶段且未暂停时接受；队列必须未结束，给定玩家必须是当前挑战者，结果只能是 SUCCESS 或 FAILURE。
	 * 登记后立即推进队列。
	 *
	 * @param playerId 挑战者 UUID
	 * @param result 挑战结果
	 * @return 登记成功时为 true
	 */
	boolean registerStartChallengeResult(UUID playerId, ChallengeResult result);

	/**
	 * 获取比赛运行时状态的不可变快照。
	 *
	 * @return 当前状态快照
	 */
	MatchState snapshot();
}
