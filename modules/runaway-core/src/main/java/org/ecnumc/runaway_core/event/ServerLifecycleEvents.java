package org.ecnumc.runaway_core.event;

import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.ecnumc.runaway_core.api.MatchApi;
import org.ecnumc.runaway_core.match.MatchSavedData;
import org.ecnumc.runaway_core.match.MatchServiceImpl;
import org.ecnumc.runaway_core.service.ServerServiceRegistry;

/**
 * 服务端生命周期事件处理器。
 * <p>
 * 在服务端启动时恢复比赛存档并注册 {@link MatchApi}，停止时按事件携带的服务端移除注册表。
 *
 * @author liudongyu
 */
public final class ServerLifecycleEvents {
	/**
	 * 在指定事件总线上注册生命周期监听器。
	 *
	 * @param eventBus 游戏事件总线
	 */
	public static void register(IEventBus eventBus) {
		eventBus.addListener(EventPriority.HIGHEST, ServerAboutToStartEvent.class, ServerLifecycleEvents::onServerAboutToStart);
		eventBus.addListener(EventPriority.HIGHEST, ServerStartingEvent.class, ServerLifecycleEvents::onServerStarting);
		// 停服清理放在最低优先级，让其它模块的停止处理仍能查询本会话服务
		eventBus.addListener(EventPriority.LOWEST, ServerStoppedEvent.class, ServerLifecycleEvents::onServerStopped);
	}

	private static void onServerAboutToStart(ServerAboutToStartEvent event) {
		ServerServiceRegistry.initialize(event.getServer());
	}

	private static void onServerStarting(ServerStartingEvent event) {
		MinecraftServer server = event.getServer();
		ServerServiceRegistry.initialize(server);
		if (ServerServiceRegistry.find(server, MatchApi.class) != null) {
			// 同一服务端重复触发启动事件时复用已有服务
			return;
		}
		MatchSavedData savedData = server.overworld().getDataStorage().computeIfAbsent(MatchSavedData.TYPE);
		MatchServiceImpl matchService = new MatchServiceImpl(server, savedData);
		ServerServiceRegistry.register(server, MatchApi.class, matchService);
	}

	private static void onServerStopped(ServerStoppedEvent event) {
		ServerServiceRegistry.remove(event.getServer());
	}

	private ServerLifecycleEvents() {
		// 工具类禁止实例化
	}
}
