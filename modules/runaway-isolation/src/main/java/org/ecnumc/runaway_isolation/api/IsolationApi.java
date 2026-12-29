package org.ecnumc.runaway_isolation.api;

import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

/**
 * 出局隔离观赛的公共服务接口。
 */
public interface IsolationApi {
	/**
	 * 判断玩家是否处于隔离观赛状态。
	 *
	 * @param playerId 玩家 UUID
	 * @return 处于隔离状态时为 true
	 */
	default boolean isIsolated(UUID playerId) {
		// TODO 由 runaway_isolation 实现
		return false;
	}

	/**
	 * 对指定玩家重新应用隔离状态。
	 *
	 * @param player 服务端玩家
	 */
	default void reapply(ServerPlayer player) {
		// TODO 由 runaway_isolation 实现
	}
}
