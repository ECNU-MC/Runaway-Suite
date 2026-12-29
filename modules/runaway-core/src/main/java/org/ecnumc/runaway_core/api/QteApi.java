package org.ecnumc.runaway_core.api;

import net.minecraft.resources.Identifier;

import java.util.UUID;

/**
 * 可选 QTE 会话的公共服务接口。
 */
public interface QteApi {
	/**
	 * 判断 QTE 功能是否启用。
	 *
	 * @return 启用时为 true
	 */
	default boolean isEnabled() {
		// TODO 由 runaway_qte 实现
		return false;
	}

	/**
	 * 开始一个 QTE 会话。
	 *
	 * @param playerId 玩家 UUID
	 * @param taskId 关联任务定义 ID
	 * @param steps 步骤数
	 * @param stepTicks 每步允许的 tick 数
	 * @return 会话创建成功时为 true
	 */
	default boolean start(UUID playerId, Identifier taskId, int steps, long stepTicks) {
		// TODO 由 runaway_qte 实现
		return false;
	}

	/**
	 * 提交当前 QTE 步骤结果。
	 *
	 * @param playerId 玩家 UUID
	 * @param step 步骤索引
	 * @param success 是否成功
	 * @return 提交被接受时为 true
	 */
	default boolean submit(UUID playerId, int step, boolean success) {
		// TODO 由 runaway_qte 实现
		return false;
	}

	/**
	 * 取消指定玩家的 QTE 会话。
	 *
	 * @param playerId 玩家 UUID
	 */
	default void cancel(UUID playerId) {
		// TODO 由 runaway_qte 实现
	}
}
