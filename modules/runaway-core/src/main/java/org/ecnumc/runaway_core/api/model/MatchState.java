package org.ecnumc.runaway_core.api.model;

import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.UUID;

/**
 * 比赛运行时状态的不可变快照。
 *
 * @param phase 当前阶段
 * @param ticks 当前有效比赛 tick
 * @param paused 是否暂停
 * @param captureEnabled 捕获生效状态是否开启
 * @param captureOverridden 捕获生效状态是否已被裁判台覆盖
 * @param configHash 部署冻结时的配置 SHA-256 指纹；未冻结时为 null
 * @param outcomes 出局记录，按玩家 UUID 索引
 * @param startChallenge 起跑游戏队列状态
 */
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
	/**
	 * 创建快照并复制出局记录。
	 */
	public MatchState {
		outcomes = Map.copyOf(outcomes);
	}
}
