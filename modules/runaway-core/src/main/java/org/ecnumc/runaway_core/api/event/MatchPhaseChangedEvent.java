package org.ecnumc.runaway_core.api.event;

import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.Event;
import org.ecnumc.runaway_core.api.model.MatchPhase;

/**
 * 比赛阶段、暂停状态或捕获生效状态变化事件。
 * <p>
 * 在服务端主线程同步发布；构造后字段不可变。
 *
 * @author liudongyu
 */
public final class MatchPhaseChangedEvent extends Event {
	private final MinecraftServer server;
	private final MatchPhase previousPhase;
	private final MatchPhase phase;
	private final boolean captureEnabled;
	private final boolean captureOverridden;
	private final boolean paused;

	/**
	 * 创建阶段变化事件。
	 *
	 * @param server 当前服务端
	 * @param previousPhase 变化前的阶段
	 * @param phase 变化后的阶段
	 * @param captureEnabled 捕获生效状态是否开启
	 * @param captureOverridden 捕获生效状态是否已被人工覆盖
	 * @param paused 是否暂停
	 */
	public MatchPhaseChangedEvent(MinecraftServer server, MatchPhase previousPhase, MatchPhase phase,
								  boolean captureEnabled, boolean captureOverridden, boolean paused) {
		this.server = server;
		this.previousPhase = previousPhase;
		this.phase = phase;
		this.captureEnabled = captureEnabled;
		this.captureOverridden = captureOverridden;
		this.paused = paused;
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
	 * 获取变化前的阶段。
	 *
	 * @return 变化前的阶段
	 */
	public MatchPhase previousPhase() {
		return this.previousPhase;
	}

	/**
	 * 获取变化后的阶段。
	 *
	 * @return 变化后的阶段
	 */
	public MatchPhase phase() {
		return this.phase;
	}

	/**
	 * 获取捕获生效状态。
	 *
	 * @return 捕获生效状态是否开启
	 */
	public boolean captureEnabled() {
		return this.captureEnabled;
	}

	/**
	 * 获取捕获生效状态是否已被人工覆盖。
	 *
	 * @return 已被人工覆盖时为 true
	 */
	public boolean captureOverridden() {
		return this.captureOverridden;
	}

	/**
	 * 获取暂停状态。
	 *
	 * @return 当前暂停时为 true
	 */
	public boolean paused() {
		return this.paused;
	}
}
