package org.ecnumc.runaway_core.api;

import org.ecnumc.runaway_core.api.model.ChallengeResult;
import org.ecnumc.runaway_core.api.model.MatchPhase;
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
	 * @return 当前阶段，未接入时返回 null
	 */
	@Nullable
	default MatchPhase phase() {
		// TODO 由 runaway_core 实现
		return null;
	}

	/**
	 * 获取当前比赛 tick。
	 *
	 * @return 有效比赛 tick
	 */
	default long ticks() {
		// TODO 由 runaway_core 实现
		return 0L;
	}

	/**
	 * 判断比赛是否处于暂停状态。
	 *
	 * @return 暂停时为 true
	 */
	default boolean isPaused() {
		// TODO 由 runaway_core 实现
		return false;
	}

	/**
	 * 判断捕获生效状态是否开启。
	 *
	 * @return 开启时为 true
	 */
	default boolean isCaptureEnabled() {
		// TODO 由 runaway_core 实现
		return false;
	}

	/**
	 * 判断当前是否接受比赛规则相关的交互。
	 *
	 * @return 可交互时为 true
	 */
	default boolean isAcceptingGameplay() {
		// TODO 由 runaway_core 实现
		return false;
	}

	/**
	 * 查询玩家的出局记录。
	 *
	 * @param playerId 玩家 UUID
	 * @return 出局记录，玩家未出局时返回 null
	 */
	@Nullable
	default OutcomeRecord outcome(UUID playerId) {
		// TODO 由 runaway_core 实现
		return null;
	}

	/**
	 * 将玩家标记为出局，并产生唯一的出局记录。
	 *
	 * @param playerId 玩家 UUID
	 * @param reason 出局原因
	 * @param actorId 触发者 UUID，可为空
	 * @return 新建或已有出局记录时为 true
	 */
	default boolean markOut(UUID playerId, OutReason reason, @Nullable UUID actorId) {
		// TODO 由 runaway_core 实现
		return false;
	}

	/**
	 * 将起跑游戏挑战者加入待挑战队列。
	 *
	 * @param playerIds 挑战者 UUID 列表
	 * @return 成功加入时为 true
	 */
	default boolean queueStartChallenge(List<UUID> playerIds) {
		// TODO 由 runaway_core 实现
		return false;
	}

	/**
	 * 登记当前起跑游戏挑战者的成功或失败结果。
	 *
	 * @param playerId 挑战者 UUID
	 * @param result 挑战结果
	 * @return 登记成功时为 true
	 */
	default boolean registerStartChallengeResult(UUID playerId, ChallengeResult result) {
		// TODO 由 runaway_core 实现
		return false;
	}
}
