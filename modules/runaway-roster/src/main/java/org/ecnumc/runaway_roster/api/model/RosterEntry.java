package org.ecnumc.runaway_roster.api.model;

import java.util.UUID;

/**
 * 玩家名单与权限快照。
 *
 * @param playerId 玩家 UUID
 * @param displayName 显示名称
 * @param schoolId 学校标识
 * @param role 基础角色
 * @param captain 是否为队长
 * @param mole 是否带有内鬼标签
 * @param whistleBlocked 是否禁止后续密告登记
 * @param hunterCaptureEnabled 猎人是否可捕获；false 同时包含不可捕获猎人与飞行猎人
 * @param disqualified 是否被取消资格
 */
public record RosterEntry(
		UUID playerId,
		String displayName,
		String schoolId,
		ParticipantRole role,
		boolean captain,
		boolean mole,
		boolean whistleBlocked,
		boolean hunterCaptureEnabled,
		boolean disqualified
) {
}
