package org.ecnumc.runaway_core.config;

import net.minecraft.SharedConstants;

/**
 * 核心模块配置的不可变快照。
 *
 * @param mainDurationSeconds 主赛程时长（秒）
 * @param evacuationDurationSeconds 撤离阶段时长（秒）
 * @param captureEnabledDefaultSeconds 捕获默认生效时刻（秒，相对开赛）
 * @param startChallengeCount 起跑游戏挑战者人数上限
 * @param startChallengeTimeoutSeconds 起跑游戏每名挑战者倒计时（秒）
 * @author liudongyu
 */
public record MatchConfigSnapshot(
		int mainDurationSeconds,
		int evacuationDurationSeconds,
		int captureEnabledDefaultSeconds,
		int startChallengeCount,
		int startChallengeTimeoutSeconds
) {

	/**
	 * 与配置默认值一致的默认快照。
	 */
	public static final MatchConfigSnapshot DEFAULT = new MatchConfigSnapshot(3600, 300, 60, 3, 15);

	/**
	 * 将主赛程时长换算为 tick。
	 *
	 * @return 主赛程时长（tick）
	 */
	public long mainDurationTicks() {
		return (long) this.mainDurationSeconds * SharedConstants.TICKS_PER_SECOND;
	}

	/**
	 * 将撤离阶段时长换算为 tick。
	 *
	 * @return 撤离阶段时长（tick）
	 */
	public long evacuationDurationTicks() {
		return (long) this.evacuationDurationSeconds * SharedConstants.TICKS_PER_SECOND;
	}

	/**
	 * 将捕获默认生效时刻换算为 tick。
	 *
	 * @return 捕获默认生效时刻（tick）
	 */
	public long captureEnabledDefaultTicks() {
		return (long) this.captureEnabledDefaultSeconds * SharedConstants.TICKS_PER_SECOND;
	}

	/**
	 * 将起跑游戏单名挑战者超时换算为 tick。
	 *
	 * @return 起跑游戏超时（tick）
	 */
	public long startChallengeTimeoutTicks() {
		return (long) this.startChallengeTimeoutSeconds * SharedConstants.TICKS_PER_SECOND;
	}

	/**
	 * 校验全部配置项是否位于允许范围内。
	 *
	 * @return 全部有效时为 true
	 */
	public boolean isValid() {
		return this.mainDurationSeconds >= 1 && this.mainDurationSeconds <= 86400
				&& this.evacuationDurationSeconds >= 0 && this.evacuationDurationSeconds <= 86400
				&& this.captureEnabledDefaultSeconds >= 0 && this.captureEnabledDefaultSeconds <= 86400
				&& this.startChallengeCount >= 1 && this.startChallengeCount <= 64
				&& this.startChallengeTimeoutSeconds >= 1 && this.startChallengeTimeoutSeconds <= 3600;
	}

	/**
	 * 生成用于回退指纹计算的稳定字符串。
	 *
	 * @return 配置值的稳定字符串表示
	 */
	public String stableString() {
		return "main_duration_seconds=" + this.mainDurationSeconds
				+ ",evacuation_duration_seconds=" + this.evacuationDurationSeconds
				+ ",capture_enabled_default_seconds=" + this.captureEnabledDefaultSeconds
				+ ",start_challenge_count=" + this.startChallengeCount
				+ ",start_challenge_timeout_seconds=" + this.startChallengeTimeoutSeconds;
	}
}
