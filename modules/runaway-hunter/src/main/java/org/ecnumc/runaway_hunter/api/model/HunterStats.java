package org.ecnumc.runaway_hunter.api.model;

/**
 * 猎人的捕获统计与冷却。
 *
 * @param validCaptures 有效捕获数
 * @param cooldownUntilTick 冷却结束的比赛 tick
 */
public record HunterStats(
		int validCaptures,
		long cooldownUntilTick
) {
}
