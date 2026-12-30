package org.ecnumc.runaway_score.api;

import org.ecnumc.runaway_score.api.model.RankingEntry;
import org.ecnumc.runaway_score.api.model.ScoreAccount;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * 个人积分账本、排名、判罚和核验的公共服务接口。
 *
 * @author liudongyu
 */
public interface ScoreApi {
	/**
	 * 查询单个逃走者的积分快照。
	 *
	 * @param playerId 玩家 UUID
	 * @return 积分快照，未找到时返回 null
	 */
	@Nullable
	default ScoreAccount account(UUID playerId) {
		// TODO 由 runaway_score 实现
		return null;
	}

	/**
	 * 获取个人积分榜。
	 *
	 * @return 个人积分榜列表
	 */
	default List<RankingEntry> personalRanking() {
		// TODO 由 runaway_score 实现
		return null;
	}

	/**
	 * 追加一次个人判罚分录。
	 *
	 * @param playerId 玩家 UUID
	 * @param points 扣分值，传入正数
	 * @param reason 原因
	 * @param operatorId 操作者 UUID
	 * @return 写入成功时为 true
	 */
	default boolean penalize(UUID playerId, int points, String reason, UUID operatorId) {
		// TODO 由 runaway_score 实现
		return false;
	}

	/**
	 * 追加一次裁判更正分录。
	 *
	 * @param playerId 玩家 UUID
	 * @param delta 分数变化量
	 * @param reason 原因
	 * @param operatorId 操作者 UUID
	 * @return 写入成功时为 true
	 */
	default boolean correct(UUID playerId, int delta, String reason, UUID operatorId) {
		// TODO 由 runaway_score 实现
		return false;
	}

	/**
	 * 使用原始积分分录重新计算个人账本并与实时结果比较。
	 *
	 * @return 两条路径一致时为 true
	 */
	default boolean verifyLedger() {
		// TODO 由 runaway_score 实现
		return false;
	}
}
