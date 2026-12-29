package org.ecnumc.runaway_hunter.api;

import org.ecnumc.runaway_hunter.api.model.HunterRankEntry;
import org.ecnumc.runaway_hunter.api.model.HunterStats;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * 猎人捕获、冷却和最佳猎人榜的公共服务接口。
 */
public interface HunterApi {
	/**
	 * 尝试执行一次猎人捕获判定。
	 *
	 * @param hunterId 猎人 UUID
	 * @param targetId 目标 UUID
	 * @return 有效捕获成立时为 true
	 */
	default boolean tryCapture(UUID hunterId, UUID targetId) {
		// TODO 由 runaway_hunter 实现
		return false;
	}

	/**
	 * 查询猎人的统计信息。
	 *
	 * @param hunterId 猎人 UUID
	 * @return 猎人统计，未找到时返回 null
	 */
	default @Nullable HunterStats stats(UUID hunterId) {
		// TODO 由 runaway_hunter 实现
		return null;
	}

	/**
	 * 获取最佳猎人榜。
	 *
	 * @return 最佳猎人榜列表，尚未实现时返回 null
	 */
	default @Nullable List<HunterRankEntry> bestHunters() {
		// TODO 由 runaway_hunter 实现
		return null;
	}
}
