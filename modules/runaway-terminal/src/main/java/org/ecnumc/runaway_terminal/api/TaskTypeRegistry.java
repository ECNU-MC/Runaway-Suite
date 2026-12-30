package org.ecnumc.runaway_terminal.api;

import com.mojang.serialization.MapCodec;
import net.minecraft.resources.Identifier;
import org.ecnumc.runaway_terminal.api.model.TaskConfig;
import org.jspecify.annotations.Nullable;

/**
 * 任务类型注册表。
 * <p>
 * 内置任务类型使用 {@code runaway} 命名空间；附属模组应使用自己的 mod id 命名空间注册，
 * 以避免类型标识冲突。当前仅保留 API 占位实现。
 *
 * @author liudongyu
 */
public final class TaskTypeRegistry {
	/**
	 * 内置任务 1：组队认证。
	 */
	public static final Identifier TEAM_FORMATION = Identifier.fromNamespaceAndPath("runaway", "team_formation");
	/**
	 * 内置任务 2：红包警报。
	 */
	public static final Identifier RED_ENVELOPE_ALERT = Identifier.fromNamespaceAndPath("runaway", "red_envelope_alert");
	/**
	 * 内置任务 3：指认装置。
	 */
	public static final Identifier ACCUSATION_DEVICE = Identifier.fromNamespaceAndPath("runaway", "accusation_device");
	/**
	 * 内置任务 4：烟花箱目标。
	 */
	public static final Identifier FIREWORK_BOX_TARGET = Identifier.fromNamespaceAndPath("runaway", "firework_box_target");

	private TaskTypeRegistry() {
		// 工具类禁止实例化
	}

	/**
	 * 注册一个任务类型。
	 *
	 * @param id 带命名空间的任务类型 ID
	 * @param mapCodec 该任务类型的配置编解码器
	 * @param factory 任务实例工厂
	 */
	public static void register(Identifier id, MapCodec<? extends TaskConfig> mapCodec, TaskFactory factory) {
		// TODO 检查重复 ID，并把 TaskType 登记到注册表
	}

	/**
	 * 按任务类型 ID 查找已注册的任务类型。
	 *
	 * @param id 任务类型 ID
	 * @return 已注册的任务类型，未找到时返回 null
	 */
	@Nullable
	public static TaskType find(Identifier id) {
		// TODO 从任务类型注册表读取
		return null;
	}

	/**
	 * 清空任务类型注册表。
	 */
	public static void clear() {
		// TODO 清空注册表，用于服务端重载或测试隔离
	}
}
