package org.ecnumc.runaway_core.service;

import com.mojang.logging.LogUtils;
import net.minecraft.server.MinecraftServer;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * 按 {@code MinecraftServer} 实例隔离的内部服务注册表。
 * <p>
 * 仅在服务端主线程访问。键使用实例身份而非 {@code equals}，避免不同服务端会话之间共享服务。
 *
 * @author liudongyu
 */
public final class ServerServiceRegistry {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final Map<MinecraftServer, Map<Class<?>, Object>> SERVICES = new IdentityHashMap<>();

	/**
	 * 为指定服务端建立空注册表；已存在时保持不变。
	 *
	 * @param server 服务端实例
	 */
	public static void initialize(MinecraftServer server) {
		SERVICES.computeIfAbsent(server, ignored -> new HashMap<>());
	}

	/**
	 * 为指定服务端注册服务实现。
	 * <p>
	 * 同一接口重复注册时记录 WARN 并保留原实例；注册表尚未建立时记录 WARN 并忽略。
	 *
	 * @param server 服务端实例
	 * @param type 服务接口类型
	 * @param service 服务实例
	 * @param <T> 服务接口泛型
	 */
	public static <T> void register(MinecraftServer server, Class<T> type, T service) {
		if (type == null || service == null) {
			LOGGER.warn("服务接口类型或实现为空，忽略注册");
			return;
		}
		Map<Class<?>, Object> table = SERVICES.get(server);
		if (table == null) {
			LOGGER.warn("服务注册表尚未初始化，忽略接口 {} 的注册", type.getName());
			return;
		}
		if (table.containsKey(type)) {
			LOGGER.warn("服务接口 {} 已注册，保留原实例并忽略重复注册", type.getName());
			return;
		}
		table.put(type, service);
	}

	/**
	 * 查询指定服务端已注册的服务实现。
	 *
	 * @param server 服务端实例
	 * @param type 服务接口类型
	 * @param <T> 服务接口泛型
	 * @return 服务实例，未注册或注册表不存在时返回 null
	 */
	@Nullable
	public static <T> T find(MinecraftServer server, Class<T> type) {
		Map<Class<?>, Object> table = SERVICES.get(server);
		if (table == null) {
			return null;
		}
		Object service = table.get(type);
		return type.isInstance(service) ? type.cast(service) : null;
	}

	/**
	 * 清空指定服务端注册的全部服务，保留空注册表。
	 *
	 * @param server 服务端实例
	 */
	public static void clear(MinecraftServer server) {
		Map<Class<?>, Object> table = SERVICES.get(server);
		if (table != null) {
			table.clear();
		}
	}

	/**
	 * 移除指定服务端的整张注册表。
	 *
	 * @param server 服务端实例
	 */
	public static void remove(MinecraftServer server) {
		SERVICES.remove(server);
	}

	private ServerServiceRegistry() {
		// 工具类禁止实例化
	}
}
