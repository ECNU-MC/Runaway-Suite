package org.ecnumc.runaway_roster.api.model;

/**
 * 玩家在单场比赛中的基础角色。
 */
public enum ParticipantRole {
	/**
	 * 逃走者，包含内鬼标签。
	 */
	ESCAPEE,
	/**
	 * 猎人，通过 {@code hunterCaptureEnabled} 区分可捕获与不可捕获。
	 */
	HUNTER
}
