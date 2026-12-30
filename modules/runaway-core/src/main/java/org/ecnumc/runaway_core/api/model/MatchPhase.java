package org.ecnumc.runaway_core.api.model;

/**
 * 比赛阶段。
 *
 * @author liudongyu
 */
public enum MatchPhase {
	/**
	 * 候场。
	 */
	STANDBY,
	/**
	 * 热身。
	 */
	WARMUP,
	/**
	 * 重置。
	 */
	RESET,
	/**
	 * 部署冻结。
	 */
	DEPLOYMENT_FROZEN,
	/**
	 * 正式运行。
	 */
	RUNNING,
	/**
	 * 撤离阶段。
	 */
	EVACUATION,
	/**
	 * 结算。
	 */
	SETTLED,
	/**
	 * 结束。
	 */
	ENDED
}
