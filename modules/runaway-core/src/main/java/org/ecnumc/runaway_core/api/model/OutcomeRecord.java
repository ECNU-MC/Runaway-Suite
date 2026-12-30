package org.ecnumc.runaway_core.api.model;

import org.jspecify.annotations.Nullable;

import java.util.UUID;

/**
 * 一次出局的不可变记录。
 *
 * @param playerId 出局玩家
 * @param reason 出局原因
 * @param ticks 出局时的比赛 tick
 * @param actorId 触发者，可为空
 * @param eventId 唯一事件 ID
 *
 * @author liudongyu
 */
public record OutcomeRecord(
		UUID playerId,
		OutReason reason,
		long ticks,
		@Nullable UUID actorId,
		UUID eventId
) {
}
