package org.ecnumc.runaway_core.api;

import org.jspecify.annotations.Nullable;

/**
 * Runaway Suite 公共 API 的静态入口。
 * <p>
 * 所有方法都必须在服务端主线程调用；每次调用都通过当前服务端解析服务表，不缓存跨会话实例。
 *
 * @author liudongyu
 */
public final class RunawayCoreApi {
	/**
	 * 获取当前服务端的比赛状态接口。
	 *
	 * @return 比赛状态接口，尚未接入时返回 null
	 */
	@Nullable
	public static MatchApi match() {
		return RunawayServices.find(MatchApi.class);
	}

	/**
	 * 查询当前服务端已注册的可选模块接口。
	 *
	 * @param type 服务接口类型
	 * @param <T> 服务接口泛型
	 * @return 服务实例，尚未注册时返回 null
	 */
	@Nullable
	public static <T> T service(Class<T> type) {
		return RunawayServices.find(type);
	}

	/**
	 * 注册一个可选服务接口。
	 *
	 * @param type 服务接口类型
	 * @param service 服务实例
	 * @param <T> 服务接口泛型
	 */
	public static <T> void registerService(Class<T> type, T service) {
		RunawayServices.register(type, service);
	}

	private RunawayCoreApi() {
		// 工具类禁止实例化
	}
}
