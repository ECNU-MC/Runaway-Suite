package org.ecnumc.runaway_score.api.model;

import java.util.UUID;

/**
 * 单个逃走者的个人积分快照。
 *
 * @param playerId 玩家 UUID
 * @param total 当前个人总分
 * @param captured 是否因捕获、撤离失败或未组队定位抓捕而出局
 * @param disqualified 是否被取消资格
 * @param penaltyCount 判罚次数
 * @param effectiveSurvivalTicks 有效存活 tick
 *
 * @author liudongyu
 */
public record ScoreAccount(
		UUID playerId,
		int total,
		boolean captured,
		boolean disqualified,
		int penaltyCount,
		long effectiveSurvivalTicks
) {
}
