package org.ecnumc.runaway_core.api.model;

/**
 * 起跑游戏的单次挑战结果。
 *
 * @author liudongyu
 */
public enum ChallengeResult {
	/**
	 * 成功。
	 */
	SUCCESS,
	/**
	 * 失败。
	 */
	FAILURE,
	/**
	 * 15 秒超时。
	 */
	TIMEOUT
}
