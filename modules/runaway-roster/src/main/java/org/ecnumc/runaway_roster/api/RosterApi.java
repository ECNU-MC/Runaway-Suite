package org.ecnumc.runaway_roster.api;

import org.ecnumc.runaway_roster.api.model.RosterEntry;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * 名单、角色、权限和资格标记的公共服务接口。
 */
public interface RosterApi {
	/**
	 * 按 UUID 查询名单条目。
	 *
	 * @param playerId 玩家 UUID
	 * @return 名单条目，不存在时返回 null
	 */
	default @Nullable RosterEntry find(UUID playerId) {
		// TODO 由 runaway_roster 实现
		return null;
	}

	/**
	 * 查询某学校的全部名单条目。
	 *
	 * @param schoolId 学校标识
	 * @return 名单条目列表，尚未实现时返回 null
	 */
	default @Nullable List<RosterEntry> bySchool(String schoolId) {
		// TODO 由 runaway_roster 实现
		return null;
	}

	/**
	 * 更新猎人的可捕获权限。
	 *
	 * @param hunterId 猎人 UUID
	 * @param enabled 是否可捕获
	 * @param operatorId 操作者 UUID
	 * @return 更新成功时为 true
	 */
	default boolean setHunterCaptureEnabled(UUID hunterId, boolean enabled, UUID operatorId) {
		// TODO 由 runaway_roster 实现
		return false;
	}

	/**
	 * 清除内鬼标签并禁止后续密告登记。
	 *
	 * @param playerId 玩家 UUID
	 * @return 更新成功时为 true
	 */
	default boolean revealMole(UUID playerId) {
		// TODO 由 runaway_roster 实现
		return false;
	}

	/**
	 * 取消单个玩家的资格。
	 *
	 * @param playerId 玩家 UUID
	 * @param operatorId 操作者 UUID
	 * @param reason 原因
	 * @return 更新成功时为 true
	 */
	default boolean disqualify(UUID playerId, UUID operatorId, String reason) {
		// TODO 由 runaway_roster 实现
		return false;
	}

	/**
	 * 取消某学校全部成员的资格。
	 *
	 * @param schoolId 学校标识
	 * @param operatorId 操作者 UUID
	 * @param reason 原因
	 * @return 更新成功时为 true
	 */
	default boolean disqualifySchool(String schoolId, UUID operatorId, String reason) {
		// TODO 由 runaway_roster 实现
		return false;
	}
}
