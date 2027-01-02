package org.ecnumc.runaway_core.event;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.ecnumc.runaway_core.api.MatchApi;
import org.ecnumc.runaway_core.match.MatchServiceImpl;
import org.ecnumc.runaway_core.service.ServerServiceRegistry;

/**
 * 服务端 tick 事件处理器。
 * <p>
 * 按事件携带的服务端显式查询内部注册表，并推进对应比赛服务的时钟。
 *
 * @author liudongyu
 */
public final class ServerTickEvents {
	/**
	 * 在指定事件总线上注册服务端 tick 监听器。
	 *
	 * @param eventBus 游戏事件总线
	 */
	public static void register(IEventBus eventBus) {
		eventBus.addListener(EventPriority.HIGHEST, ServerTickEvent.Post.class, ServerTickEvents::onServerTick);
	}

	private static void onServerTick(ServerTickEvent.Post event) {
		MatchApi match = ServerServiceRegistry.find(event.getServer(), MatchApi.class);
		if (match instanceof MatchServiceImpl matchService) {
			matchService.tick();
		}
	}

	private ServerTickEvents() {
		// 工具类禁止实例化
	}
}
