package org.ecnumc.runaway_core.api;

import java.util.Set;
import java.util.UUID;

/**
 * 逃走者名单查询扩展点。
 * <p>
 * 该接口由 roster 模块实现并在服务端启动时注册；core 在终场结算时用它找出所有仍未出局的逃走者。
 * 未注册时 core 跳过自动终场出局并记录 WARN。
 */
public interface EscaperDirectory {
	/**
	 * 获取当前名单中的全部逃走者 UUID。
	 * <p>
	 * 返回值应包含已出局、已撤离和离线的逃走者，不包含猎人。
	 *
	 * @return 逃走者 UUID 集合
	 */
	Set<UUID> escaperIds();
}
