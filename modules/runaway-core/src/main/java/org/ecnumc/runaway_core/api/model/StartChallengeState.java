package org.ecnumc.runaway_core.api.model;

import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * 起跑游戏队列的不可变快照。
 *
 * @param queue 挑战者顺序
 * @param currentIndex 当前挑战者下标；全部结束后等于队列长度
 * @param remainingTicks 当前挑战者剩余 tick；无当前挑战者时为 0
 * @param currentResult 最近一次已结束挑战者的结果；尚未结束时为 null
 */
public record StartChallengeState(
		List<UUID> queue,
		int currentIndex,
		long remainingTicks,
		@Nullable ChallengeResult currentResult
) {
	/**
	 * 创建快照并复制挑战者列表。
	 */
	public StartChallengeState {
		queue = List.copyOf(queue);
	}
}
