package org.ecnumc.runaway_core.api.event;

import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.Event;
import org.ecnumc.runaway_core.api.model.OutcomeRecord;

/**
 * 玩家首次出局事件。
 * <p>
 * 每次首次出局只发布一次；在服务端主线程同步发布，构造后字段不可变。
 *
 * @author liudongyu
 */
public final class PlayerOutEvent extends Event {
	private final MinecraftServer server;
	private final OutcomeRecord outcome;

	/**
	 * 创建玩家出局事件。
	 *
	 * @param server 当前服务端
	 * @param outcome 出局记录
	 */
	public PlayerOutEvent(MinecraftServer server, OutcomeRecord outcome) {
		this.server = server;
		this.outcome = outcome;
	}

	/**
	 * 获取当前服务端。
	 *
	 * @return 当前服务端
	 */
	public MinecraftServer server() {
		return this.server;
	}

	/**
	 * 获取出局记录。
	 *
	 * @return 出局记录
	 */
	public OutcomeRecord outcome() {
		return this.outcome;
	}
}
