package org.ecnumc.runaway_terminal.api.model;

import net.minecraft.resources.Identifier;

/**
 * 任务实例引用，由任务定义 ID 和代次组成。
 *
 * @param taskId 任务定义 ID
 * @param generation 任务代次
 *
 * @author liudongyu
 */
public record TaskRef(
		Identifier taskId,
		int generation
) {
}
