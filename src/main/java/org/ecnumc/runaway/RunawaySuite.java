package org.ecnumc.runaway;

import net.neoforged.fml.common.Mod;

/**
 * Runaway Suite 根模组的入口。
 * <p>
 * 根工程不包含业务逻辑，仅用于将全部子模块作为 Jar-in-Jar 聚合分发。
 *
 * @author liudongyu
 */
@Mod(RunawaySuite.MODID)
public final class RunawaySuite {
	/**
	 * 根模组 ID，与 {@code META-INF/neoforge.mods.toml} 保持一致。
	 */
	public static final String MODID = "runaway_suite";

	/**
	 * 创建根模组入口实例。
	 */
	public RunawaySuite() {
		// 根工程保持为空入口，具体能力由各子模块提供
	}
}
