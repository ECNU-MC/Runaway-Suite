package org.ecnumc.runaway_core;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import org.ecnumc.runaway_core.config.RunawayCoreConfig;
import org.ecnumc.runaway_core.event.ServerLifecycleEvents;
import org.ecnumc.runaway_core.event.ServerTickEvents;
import org.ecnumc.runaway_core.gametest.CoreGameTests;

/**
 * Runaway Suite 核心模块的模组入口。
 * <p>
 * 注册服务端配置，并接入配置、服务端生命周期与 tick 事件。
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
	 * 核心服务端配置文件名。
	 */
	public static final String CONFIG_FILE_NAME = RunawayCoreConfig.FILE_NAME;

	/**
	 * 创建模块入口实例并完成注册。
	 *
	 * @param modEventBus 模组事件总线
	 * @param modContainer 当前模组容器
	 */
	public RunawayCore(IEventBus modEventBus, ModContainer modContainer) {
		// NeoForge 26.3 的 FML 不再提供 ModConfig.Type.SERVER，服务端配置使用 SYNCED 并显式指定文件名
		modContainer.registerConfig(ModConfig.Type.SYNCED, RunawayCoreConfig.SPEC, CONFIG_FILE_NAME);
		modEventBus.addListener(ModConfigEvent.Loading.class, RunawayCoreConfig::onConfigEvent);
		modEventBus.addListener(ModConfigEvent.Reloading.class, RunawayCoreConfig::onConfigEvent);
		modEventBus.addListener(RegisterGameTestsEvent.class, CoreGameTests::register);
		ServerLifecycleEvents.register(NeoForge.EVENT_BUS);
		ServerTickEvents.register(NeoForge.EVENT_BUS);
	}
}
