package org.ecnumc.runaway_core;

import net.neoforged.fml.common.Mod;

/**
 * Runaway Suite 核心模块的模组入口。
 * <p>
 * 当前仅保留空入口，用于验证模块可独立加载；业务逻辑在后续阶段接入。
 *
 * @author liudongyu
 */
@Mod(RunawayCore.MODID)
public final class RunawayCore {
	/**
	 * 模块 ID，与 {@code META-INF/neoforge.mods.toml} 保持一致。
	 */
	public static final String MODID = "runaway_core";

	/**
	 * 创建模块入口实例。
	 */
	public RunawayCore() {
		// 框架占位：业务注册与事件订阅在后续阶段接入
	}
}
