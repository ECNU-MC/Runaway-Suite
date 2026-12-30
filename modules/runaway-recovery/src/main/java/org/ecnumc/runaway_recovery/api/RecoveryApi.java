package org.ecnumc.runaway_recovery.api;

import java.util.UUID;

/**
 * 掉线保护和状态恢复的公共服务接口。
 *
 * @author liudongyu
 */
public interface RecoveryApi {
	/**
	 * 获取玩家剩余的保护 tick。
	 *
	 * @param playerId 玩家 UUID
	 * @return 剩余保护 tick，无保护时为 0
	 */
	default long protectionTicksRemaining(UUID playerId) {
		// TODO 由 runaway_recovery 实现
		return 0L;
	}

	/**
	 * 判断玩家当前是否受到掉线保护。
	 *
	 * @param playerId 玩家 UUID
	 * @return 受保护时为 true
	 */
	default boolean isProtected(UUID playerId) {
		// TODO 由 runaway_recovery 实现
		return false;
	}
}
