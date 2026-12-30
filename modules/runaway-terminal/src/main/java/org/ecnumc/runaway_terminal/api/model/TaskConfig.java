package org.ecnumc.runaway_terminal.api.model;

import net.minecraft.resources.Identifier;

/**
 * 可扩展的任务配置接口。
 * <p>
 * 各任务类型实现自己的超参数 schema；具体反序列化和判定由 runaway-terminal 注册的任务类型与任务类负责。
 *
 * @author liudongyu
 */
public interface TaskConfig {
	/**
	 * 返回任务类型 ID，例如 {@code runaway:team_formation}。
	 *
	 * @return 带命名空间的任务类型 ID
	 */
	Identifier type();

	/**
	 * 返回任务开始的比赛秒数。
	 *
	 * @return 开始时刻
	 */
	int startAt();

	/**
	 * 返回任务结束的比赛秒数。
	 *
	 * @return 结束时刻
	 */
	int endAt();
}
