package org.ecnumc.runaway_terminal.api;

import org.ecnumc.runaway_terminal.api.model.TaskConfig;
import org.ecnumc.runaway_terminal.api.model.TaskRef;

/**
 * 根据任务配置创建具体任务类实例的工厂。
 *
 * @author liudongyu
 */
@FunctionalInterface
public interface TaskFactory {
	/**
	 * 创建任务实例。
	 *
	 * @param ref 任务引用
	 * @param config 已反序列化的具体任务配置
	 * @return 新建的任务实例
	 */
	RunawayTask create(TaskRef ref, TaskConfig config);
}
