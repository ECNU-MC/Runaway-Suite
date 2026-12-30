package org.ecnumc.runaway_score.api.model;

import java.util.UUID;

/**
 * 个人积分榜条目。
 *
 * @param playerId 玩家 UUID
 * @param total 个人总分
 * @param captured 是否已被捕获或按被抓结算
 * @param effectiveSurvivalTicks 有效存活 tick
 * @param penaltyCount 判罚次数
 * @param disqualified 是否被取消资格
 * @param rank 并列名次
 *
 * @author liudongyu
 */
public record RankingEntry(
		UUID playerId,
		int total,
		boolean captured,
		long effectiveSurvivalTicks,
		int penaltyCount,
		boolean disqualified,
		int rank
) {
}
