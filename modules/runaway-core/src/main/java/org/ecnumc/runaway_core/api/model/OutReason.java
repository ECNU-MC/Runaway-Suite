package org.ecnumc.runaway_core.api.model;

/**
 * 玩家出局原因。
 *
 * @author liudongyu
 */
public enum OutReason {
	/**
	 * 被有效捕获。
	 */
	CAPTURED,
	/**
	 * 成功撤离。
	 */
	EVACUATED,
	/**
	 * 被取消资格。
	 */
	DISQUALIFIED,
	/**
	 * 终场撤离失败。
	 */
	EVACUATION_FAILED,
	/**
	 * 未组队定位抓捕。
	 */
	UNORGANIZED_CAPTURE
}
