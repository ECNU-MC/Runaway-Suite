package org.ecnumc.runaway_core.api;

import org.jspecify.annotations.Nullable;

/**
 * 服务端可选模块接口注册表。
 * <p>
 * 功能模块在服务端启动时注册实现，服务端停止时清理；当前仅保留方法签名和占位返回值。
 *
 * @author liudongyu
 */
public final class RunawayServices {
	/**
	 * 注册一个可选服务接口。
	 *
	 * @param type 服务接口类型
	 * @param service 服务实例
	 * @param <T> 服务接口泛型
	 */
	public static <T> void register(Class<T> type, T service) {
		// TODO 保存服务实例，重复注册时记录警告
	}

	/**
	 * 查询已注册的可选服务接口。
	 *
	 * @param type 服务接口类型
	 * @param <T> 服务接口泛型
	 * @return 服务实例，未注册时返回 null
	 */
	public static <T> @Nullable T find(Class<T> type) {
		// TODO 从当前服务端注册表读取服务实例
		return null;
	}

	/**
	 * 清理当前服务端注册的全部服务。
	 */
	public static void clear() {
		// TODO 清空服务注册表
	}

	private RunawayServices() {
		// 工具类禁止实例化
	}
}
