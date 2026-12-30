package org.ecnumc.runaway_terminal.api;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import org.ecnumc.runaway_terminal.api.model.TaskConfig;
import org.ecnumc.runaway_terminal.api.model.TaskRef;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 任务定义、任务调度和任务交互的公共服务接口。
 *
 * @author liudongyu
 */
public interface TaskApi {
	/**
	 * 获取当前加载的任务定义。
	 *
	 * @return 任务 ID 到任务配置的映射
	 */
	default Map<Identifier, TaskConfig> definitions() {
		// TODO 由 runaway_terminal 实现
		return null;
	}

	/**
	 * 查询指定任务类型的当前活跃实例。
	 *
	 * @param type 任务类型 ID
	 * @return 活跃任务引用，不存在时返回 null
	 */
	@Nullable
	default TaskRef activeTask(Identifier type) {
		// TODO 由 runaway_terminal 实现
		return null;
	}

	/**
	 * 登记一个任务 1 的组队认证。
	 *
	 * @param leaderId 队长或登记发起者 UUID
	 * @param memberIds 队伍成员 UUID 列表
	 * @param taskId 任务定义 ID
	 * @param operatorId 裁判操作者 UUID
	 * @return 登记成功时为 true
	 */
	default boolean registerTeam(UUID leaderId, List<UUID> memberIds, Identifier taskId, UUID operatorId) {
		// TODO 由 runaway_terminal 实现
		return false;
	}

	/**
	 * 请求由当前红包任务向玩家发放红包。
	 *
	 * @param playerId 玩家 UUID
	 * @return 发放成功时为 true
	 */
	default boolean requestEnvelope(UUID playerId) {
		// TODO 由 runaway_terminal 实现
		return false;
	}

	/**
	 * 提交一次指认。
	 *
	 * @param actorId 发起者 UUID
	 * @param targetId 被指认者 UUID
	 * @return 指认被接受时为 true
	 */
	default boolean accuse(UUID actorId, UUID targetId) {
		// TODO 由 runaway_terminal 实现
		return false;
	}

	/**
	 * 解除指定任务的警报。
	 *
	 * @param taskId 任务定义 ID
	 * @param operatorId 操作者 UUID
	 * @param reason 解除原因
	 * @return 解除成功时为 true
	 */
	default boolean clearAlarm(Identifier taskId, UUID operatorId, String reason) {
		// TODO 由 runaway_terminal 实现
		return false;
	}

	/**
	 * 登记一处烟花箱放置。
	 *
	 * @param playerId 放置玩家 UUID
	 * @param pos 放置位置
	 * @return 放置被任务接受时为 true
	 */
	default boolean claimFirework(UUID playerId, BlockPos pos) {
		// TODO 由 runaway_terminal 实现
		return false;
	}
}
