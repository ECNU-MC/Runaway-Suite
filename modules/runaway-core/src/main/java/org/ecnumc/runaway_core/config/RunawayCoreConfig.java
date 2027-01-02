package org.ecnumc.runaway_core.config;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.ecnumc.runaway_core.RunawayCore;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * 核心模块的服务端配置定义、配置快照与配置指纹计算。
 * <p>
 * 配置项使用 NeoForge {@link ModConfigSpec} 定义并注册为服务端配置；运行期间通过
 * {@link #currentSnapshot()} 读取有效配置，部署冻结后由比赛服务保存快照。
 *
 * @author liudongyu
 */
public final class RunawayCoreConfig {
	/**
	 * 核心服务端配置文件名。
	 */
	public static final String FILE_NAME = "runaway_core-server.toml";

	private static final Logger LOGGER = LogUtils.getLogger();
	private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

	/**
	 * 主赛程时长（秒），范围 1 到 86400，默认 3600。
	 */
	public static final ModConfigSpec.IntValue MAIN_DURATION_SECONDS = BUILDER
			.comment("主赛程时长（秒），从正式运行到进入撤离阶段")
			.defineInRange("main_duration_seconds", 3600, 1, 86400);

	/**
	 * 撤离阶段时长（秒），范围 0 到 86400，默认 300。
	 */
	public static final ModConfigSpec.IntValue EVACUATION_DURATION_SECONDS = BUILDER
			.comment("撤离阶段时长（秒），从进入撤离到终场结算")
			.defineInRange("evacuation_duration_seconds", 300, 0, 86400);

	/**
	 * 捕获默认生效时刻（秒，相对开赛），范围 0 到 86400，默认 60；0 表示开赛时立即生效。
	 */
	public static final ModConfigSpec.IntValue CAPTURE_ENABLED_DEFAULT_SECONDS = BUILDER
			.comment("捕获默认生效时刻（秒，相对开赛），0 表示开赛时立即生效")
			.defineInRange("capture_enabled_default_seconds", 60, 0, 86400);

	/**
	 * 起跑游戏挑战者人数上限，范围 1 到 64，默认 3。
	 */
	public static final ModConfigSpec.IntValue START_CHALLENGE_COUNT = BUILDER
			.comment("起跑游戏挑战者人数上限")
			.defineInRange("start_challenge_count", 3, 1, 64);

	/**
	 * 起跑游戏每名挑战者的倒计时（秒），范围 1 到 3600，默认 15。
	 */
	public static final ModConfigSpec.IntValue START_CHALLENGE_TIMEOUT_SECONDS = BUILDER
			.comment("起跑游戏每名挑战者的倒计时（秒）")
			.defineInRange("start_challenge_timeout_seconds", 15, 1, 3600);

	/**
	 * 当前配置规范，由模组入口注册。
	 */
	public static final ModConfigSpec SPEC = BUILDER.build();

	@Nullable
	private static volatile Path configFilePath;

	/**
	 * 读取当前活动配置并生成快照。
	 * <p>
	 * 配置尚未加载时记录 WARN 并返回默认快照。
	 *
	 * @return 当前配置快照
	 */
	public static MatchConfigSnapshot currentSnapshot() {
		try {
			return new MatchConfigSnapshot(
					MAIN_DURATION_SECONDS.get(),
					EVACUATION_DURATION_SECONDS.get(),
					CAPTURE_ENABLED_DEFAULT_SECONDS.get(),
					START_CHALLENGE_COUNT.get(),
					START_CHALLENGE_TIMEOUT_SECONDS.get()
			);
		} catch (IllegalStateException e) {
			LOGGER.warn("核心配置尚未加载，使用默认配置快照", e);
			return MatchConfigSnapshot.DEFAULT;
		}
	}

	/**
	 * 判断当前活动配置是否在有效范围内。
	 *
	 * @return 全部配置项有效时为 true
	 */
	public static boolean isValid() {
		return currentSnapshot().isValid();
	}

	/**
	 * 计算核心配置文件的 SHA-256 指纹。
	 * <p>
	 * 读取文件字节并转为小写十六进制字符串；读取失败时记录 WARN，并用有效配置值拼成的稳定字符串计算指纹。
	 *
	 * @param snapshot 已通过校验的配置快照
	 * @return 小写十六进制的 SHA-256 指纹
	 */
	public static String computeFingerprint(MatchConfigSnapshot snapshot) {
		Path path = resolveConfigPath();
		try {
			return sha256Hex(Files.readAllBytes(path));
		} catch (IOException e) {
			LOGGER.warn("读取核心配置文件失败，改用有效配置值计算指纹：{}", e.getMessage());
			return sha256Hex(snapshot.stableString().getBytes(StandardCharsets.UTF_8));
		}
	}

	/**
	 * 在配置加载或重载时捕获核心配置文件路径。
	 * <p>
	 * 仅处理 {@code runaway_core} 的服务端配置事件；路径为空时保留先前捕获的路径。
	 *
	 * @param event 配置事件
	 */
	public static void onConfigEvent(ModConfigEvent event) {
		ModConfig config = event.getConfig();
		if (!RunawayCore.MODID.equals(config.getModId()) || config.getType() != ModConfig.Type.SYNCED) {
			return;
		}
		Path path = config.getFullPath();
		if (path != null) {
			configFilePath = path;
		}
	}

	private static Path resolveConfigPath() {
		Path path = configFilePath;
		if (path != null) {
			return path;
		}
		return FMLPaths.CONFIGDIR.get().resolve(FILE_NAME);
	}

	private static String sha256Hex(byte[] bytes) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			return HexFormat.of().formatHex(digest.digest(bytes));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("当前 Java 运行时不支持 SHA-256", e);
		}
	}

	private RunawayCoreConfig() {
		// 工具类禁止实例化
	}
}
