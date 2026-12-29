package org.ecnumc.runaway_hunter.api.model;

import java.util.UUID;

/**
 * 最佳猎人榜条目。
 *
 * @param hunterId 猎人 UUID
 * @param validCaptures 有效捕获数
 * @param rank 并列名次
 */
public record HunterRankEntry(
		UUID hunterId,
		int validCaptures,
		int rank
) {
}
