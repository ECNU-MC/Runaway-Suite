package org.ecnumc.runaway_terminal.api;

import com.mojang.serialization.MapCodec;
import net.minecraft.resources.Identifier;
import org.ecnumc.runaway_terminal.api.model.TaskConfig;

/**
 * 已注册的任务类型描述。
 *
 * @param id 带命名空间的任务类型 ID
 * @param mapCodec 该任务类型的配置编解码器
 * @param factory 该任务类型的任务实例工厂
 *
 * @author liudongyu
 */
public record TaskType(
		Identifier id,
		MapCodec<? extends TaskConfig> mapCodec,
		TaskFactory factory
) {
}
