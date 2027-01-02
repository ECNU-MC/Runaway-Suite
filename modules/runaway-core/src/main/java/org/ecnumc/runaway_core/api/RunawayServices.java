package org.ecnumc.runaway_core.api;

import com.mojang.logging.LogUtils;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.ecnumc.runaway_core.service.ServerServiceRegistry;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * 服务端可选模块接口注册表。
 * <p>
 * 功能模块在服务端启动时注册实现，服务端停止时清理。注册表按当前服务端实例隔离，
 * 通过 {@link ServerLifecycleHooks#getCurrentServer()} 解析；没有当前服务端时不访问任何旧会话实例。
 *
 * @author liudongyu
 */
public final class RunawayServices {
	private static final Logger LOGGER = LogUtils.getLogger();

	/**
	 * 注册一个可选服务接口。
	 * <p>
	 * 当前没有服务端时记录 WARN 并忽略；同一接口重复注册时保留原实例。
	 *
	 * @param type 服务接口类型
	 * @param service 服务实例
	 * @param <T> 服务接口泛型
	 */
	public static <T> void register(Class<T> type, T service) {
		MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
		if (server == null) {
			LOGGER.warn("当前没有运行中的服务端，忽略服务接口 {} 的注册", type);
			return;
		}
		ServerServiceRegistry.register(server, type, service);
	}

	/**
	 * 查询已注册的可选服务接口。
	 *
	 * @param type 服务接口类型
	 * @param <T> 服务接口泛型
	 * @return 服务实例，未注册时返回 null
	 */
	public static <T> @Nullable T find(Class<T> type) {
		MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
		if (server == null) {
			return null;
		}
		return ServerServiceRegistry.find(server, type);
	}

	/**
	 * 清理当前服务端注册的全部服务。
	 * <p>
	 * 当前没有服务端时记录 WARN 并忽略。
	 */
	public static void clear() {
		MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
		if (server == null) {
			LOGGER.warn("当前没有运行中的服务端，忽略服务注册表清理");
			return;
		}
		ServerServiceRegistry.clear(server);
	}

	private RunawayServices() {
		// 工具类禁止实例化
	}
}
