package org.ecnumc.runaway_terminal.api;

import org.ecnumc.runaway_terminal.api.model.TaskConfig;
import org.ecnumc.runaway_terminal.api.model.TaskRef;
import org.jspecify.annotations.Nullable;

/**
 * 所有具体任务类的抽象基类。
 * <p>
 * 当前仅保留公共生命周期骨架；后续子类覆盖自己的判定逻辑。
 *
 * @author liudongyu
 */
public abstract class RunawayTask {
	/**
	 * 创建任务基类实例。
	 *
	 * @param ref 任务引用
	 * @param config 任务配置
	 */
	protected RunawayTask(TaskRef ref, TaskConfig config) {
		// TODO 保存任务身份和配置
	}

	/**
	 * 获取任务引用。
	 *
	 * @return 任务引用，尚未接入时返回 null
	 */
	@Nullable
	public TaskRef ref() {
		// TODO 返回任务引用
		return null;
	}

	/**
	 * 获取任务配置。
	 *
	 * @return 任务配置，尚未接入时返回 null
	 */
	@Nullable
	public TaskConfig config() {
		// TODO 返回任务配置
		return null;
	}

	/**
	 * 任务开始时的生命周期入口。
	 */
	public void start() {
		// TODO 由具体任务类实现开始逻辑
	}

	/**
	 * 任务活跃期间每个服务端 tick 的入口。
	 */
	public void tick() {
		// TODO 由具体任务类实现 tick 判定
	}

	/**
	 * 任务结束时的生命周期入口。
	 */
	public void end() {
		// TODO 由具体任务类实现结束逻辑
	}

	/**
	 * 清理任务物品、实体和临时状态。
	 */
	public void cleanup() {
		// TODO 由具体任务类实现清理逻辑
	}
}
