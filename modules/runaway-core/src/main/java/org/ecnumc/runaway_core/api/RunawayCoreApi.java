package org.ecnumc.runaway_core.api;

import org.jspecify.annotations.Nullable;

/**
 * Runaway Suite 公共 API 的静态入口。
 * <p>
 * 所有方法都必须在服务端主线程调用；当前仅提供占位实现，具体服务由核心模块后续注册。
 */
public final class RunawayCoreApi {
	private RunawayCoreApi() {
		// 工具类禁止实例化
	}

	/**
	 * 获取当前服务端的比赛状态接口。
	 *
	 * @return 比赛状态接口，尚未接入时返回 null
	 */
	public static @Nullable MatchApi match() {
		// TODO 从当前服务端的服务注册表获取 MatchApi
		return null;
	}

	/**
	 * 查询当前服务端已注册的可选模块接口。
	 *
	 * @param type 服务接口类型
	 * @param <T> 服务接口泛型
	 * @return 服务实例，尚未注册时返回 null
	 */
	public static <T> @Nullable T service(Class<T> type) {
		// TODO 转为 RunawayServices.find(type)
		return null;
	}

	/**
	 * 注册一个可选服务接口。
	 *
	 * @param type 服务接口类型
	 * @param service 服务实例
	 * @param <T> 服务接口泛型
	 */
	public static <T> void registerService(Class<T> type, T service) {
		// TODO 转为 RunawayServices.register(type, service)
	}
}
