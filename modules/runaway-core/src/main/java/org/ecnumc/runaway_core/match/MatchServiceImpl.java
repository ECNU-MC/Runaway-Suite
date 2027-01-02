package org.ecnumc.runaway_core.match;

import com.mojang.logging.LogUtils;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.common.NeoForge;
import org.ecnumc.runaway_core.api.EscaperDirectory;
import org.ecnumc.runaway_core.api.MatchApi;
import org.ecnumc.runaway_core.api.event.MatchPhaseChangedEvent;
import org.ecnumc.runaway_core.api.event.PlayerOutEvent;
import org.ecnumc.runaway_core.api.model.ChallengeResult;
import org.ecnumc.runaway_core.api.model.MatchPhase;
import org.ecnumc.runaway_core.api.model.MatchState;
import org.ecnumc.runaway_core.api.model.OutReason;
import org.ecnumc.runaway_core.api.model.OutcomeRecord;
import org.ecnumc.runaway_core.api.model.StartChallengeState;
import org.ecnumc.runaway_core.config.MatchConfigSnapshot;
import org.ecnumc.runaway_core.config.RunawayCoreConfig;
import org.ecnumc.runaway_core.service.ServerServiceRegistry;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 比赛状态机的服务端实现。
 * <p>
 * 所有方法仅在服务端主线程调用；状态变更后立即写入 {@link MatchSavedData} 并发布对应事件。
 *
 * @author liudongyu
 */
public final class MatchServiceImpl implements MatchApi {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final List<MatchPhase> PRE_START_PHASES = List.of(
			MatchPhase.STANDBY, MatchPhase.WARMUP,
			MatchPhase.RESET, MatchPhase.DEPLOYMENT_FROZEN
	);
	private static final List<MatchPhase> PAUSABLE_PHASES = List.of(
			MatchPhase.WARMUP, MatchPhase.RESET,
			MatchPhase.DEPLOYMENT_FROZEN, MatchPhase.RUNNING, MatchPhase.EVACUATION
	);

	private final MinecraftServer server;
	private final MatchSavedData savedData;
	@Nullable
	private MatchConfigSnapshot frozenConfig;

	/**
	 * 创建比赛服务并恢复存档状态。
	 * <p>
	 * 若恢复的阶段已达到部署冻结或更晚，则从当前配置生成冻结配置快照；当前配置无效时记录 WARN 并改用默认快照。
	 *
	 * @param server 当前服务端
	 * @param savedData 比赛存档
	 */
	public MatchServiceImpl(MinecraftServer server, MatchSavedData savedData) {
		this.server = server;
		this.savedData = savedData;
		MatchPhase phase = savedData.getState().phase();
		if (phase.ordinal() >= MatchPhase.DEPLOYMENT_FROZEN.ordinal()) {
			MatchConfigSnapshot snapshot = RunawayCoreConfig.currentSnapshot();
			if (!snapshot.isValid()) {
				LOGGER.warn("恢复比赛状态时当前核心配置无效，冻结配置改用默认值（阶段 {}）", phase);
				snapshot = MatchConfigSnapshot.DEFAULT;
			}
			this.frozenConfig = snapshot;
		}
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public MatchPhase phase() {
		return this.state().phase();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public long ticks() {
		return this.state().ticks();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean isPaused() {
		return this.state().paused();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean isCaptureEnabled() {
		return this.state().captureEnabled();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean isAcceptingGameplay() {
		MatchState current = this.state();
		return !current.paused() && (current.phase() == MatchPhase.RUNNING || current.phase() == MatchPhase.EVACUATION);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean warmup() {
		MatchState current = this.state();
		if (current.phase() != MatchPhase.STANDBY) {
			return false;
		}
		this.applyTransition(withPhase(current, MatchPhase.WARMUP));
		return true;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean reset() {
		MatchPhase previousPhase = this.state().phase();
		this.frozenConfig = null;
		MatchState next = emptyState(MatchPhase.RESET);
		this.savedData.setState(next);
		LOGGER.info("比赛状态已重置：{} -> {}", previousPhase, MatchPhase.RESET);
		this.publishPhaseChanged(previousPhase, next);
		return true;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean freeze() {
		MatchState current = this.state();
		if (current.phase() != MatchPhase.RESET) {
			return false;
		}
		MatchConfigSnapshot snapshot = RunawayCoreConfig.currentSnapshot();
		if (!snapshot.isValid()) {
			LOGGER.warn("核心配置校验失败，无法进入部署冻结：{}", snapshot);
			return false;
		}
		this.frozenConfig = snapshot;
		String fingerprint = RunawayCoreConfig.computeFingerprint(snapshot);
		MatchState next = new MatchState(
				MatchPhase.DEPLOYMENT_FROZEN, current.ticks(), current.paused(), current.captureEnabled(),
				current.captureOverridden(), fingerprint, current.outcomes(), current.startChallenge()
		);
		this.savedData.setState(next);
		LOGGER.info("比赛阶段切换：{} -> {}", current.phase(), next.phase());
		LOGGER.info("核心配置已冻结，指纹：{}", fingerprint);
		this.publishPhaseChanged(current.phase(), next);
		return true;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean start() {
		MatchState current = this.state();
		if (current.phase() != MatchPhase.DEPLOYMENT_FROZEN) {
			return false;
		}
		MatchState next = new MatchState(
				MatchPhase.RUNNING, 0L, current.paused(), current.captureEnabled(),
				current.captureOverridden(), current.configHash(), current.outcomes(), current.startChallenge()
		);
		this.applyTransition(next);
		MatchConfigSnapshot config = this.activeConfig();
		if (!next.captureOverridden() && !next.captureEnabled() && config.captureEnabledDefaultSeconds() <= 0) {
			MatchState captured = withCapture(next, true, false);
			this.savedData.setState(captured);
			LOGGER.info("捕获默认生效时刻为 0 秒，开赛时立即生效");
			this.publishPhaseChanged(captured.phase(), captured);
		}
		return true;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean end() {
		MatchState current = this.state();
		if (current.phase() != MatchPhase.SETTLED) {
			return false;
		}
		this.applyTransition(withPhase(current, MatchPhase.ENDED));
		return true;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean pause() {
		MatchState current = this.state();
		if (current.paused() || !PAUSABLE_PHASES.contains(current.phase())) {
			return false;
		}
		MatchState next = withPaused(current, true);
		this.savedData.setState(next);
		LOGGER.info("比赛已暂停：阶段 {}，tick {}", next.phase(), next.ticks());
		this.publishPhaseChanged(next.phase(), next);
		return true;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean resume() {
		MatchState current = this.state();
		if (!current.paused()) {
			return false;
		}
		MatchState next = withPaused(current, false);
		this.savedData.setState(next);
		LOGGER.info("比赛已恢复：阶段 {}，tick {}", next.phase(), next.ticks());
		this.publishPhaseChanged(next.phase(), next);
		return true;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean setCaptureEnabled(boolean enabled) {
		MatchState current = this.state();
		MatchPhase phase = current.phase();
		if (phase != MatchPhase.DEPLOYMENT_FROZEN && phase != MatchPhase.RUNNING && phase != MatchPhase.EVACUATION) {
			return false;
		}
		if (current.captureEnabled() == enabled && current.captureOverridden()) {
			return true;
		}
		MatchState next = withCapture(current, enabled, true);
		this.savedData.setState(next);
		LOGGER.info("裁判台覆盖捕获生效状态：{}（阶段 {}）", enabled ? "开启" : "关闭", phase);
		this.publishPhaseChanged(phase, next);
		return true;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public @Nullable OutcomeRecord outcome(UUID playerId) {
		return this.state().outcomes().get(playerId);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean markOut(UUID playerId, OutReason reason, @Nullable UUID actorId) {
		if (playerId == null || reason == null) {
			return false;
		}
		MatchState current = this.state();
		if (current.outcomes().containsKey(playerId)) {
			// 已有出局记录时保持幂等，不重复发布事件
			return true;
		}
		if (current.paused()) {
			return false;
		}
		MatchPhase phase = current.phase();
		if (phase != MatchPhase.RUNNING && phase != MatchPhase.EVACUATION) {
			return false;
		}
		if (reason == OutReason.EVACUATION_FAILED) {
			// 终场撤离失败仅允许 core 内部结算生成
			return false;
		}
		if (reason == OutReason.CAPTURED && !current.captureEnabled()) {
			return false;
		}
		if (reason == OutReason.EVACUATED && phase != MatchPhase.EVACUATION) {
			return false;
		}
		this.recordOutcome(playerId, reason, actorId);
		return true;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean queueStartChallenge(List<UUID> playerIds) {
		MatchState current = this.state();
		if (!isPreStartPhase(current.phase()) || playerIds == null || playerIds.isEmpty()) {
			return false;
		}
		Set<UUID> unique = new HashSet<>();
		for (UUID playerId : playerIds) {
			if (playerId == null || !unique.add(playerId)) {
				return false;
			}
		}
		MatchConfigSnapshot config = this.activeConfig();
		if (playerIds.size() > config.startChallengeCount()) {
			return false;
		}
		StartChallengeState startChallenge = new StartChallengeState(List.copyOf(playerIds), 0,
				config.startChallengeTimeoutTicks(), null);
		this.savedData.setState(withStartChallenge(current, startChallenge));
		LOGGER.info("起跑挑战队列已替换：{} 名挑战者，每名 {} tick", playerIds.size(), startChallenge.remainingTicks());
		return true;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean registerStartChallengeResult(UUID playerId, ChallengeResult result) {
		MatchState current = this.state();
		if (!isPreStartPhase(current.phase()) || current.paused()) {
			return false;
		}
		if (result != ChallengeResult.SUCCESS && result != ChallengeResult.FAILURE) {
			return false;
		}
		StartChallengeState startChallenge = current.startChallenge();
		if (startChallenge.currentIndex() >= startChallenge.queue().size()) {
			return false;
		}
		if (!startChallenge.queue().get(startChallenge.currentIndex()).equals(playerId)) {
			return false;
		}
		MatchConfigSnapshot config = this.activeConfig();
		StartChallengeState nextChallenge = advanceStartChallenge(startChallenge, result,
				config.startChallengeTimeoutTicks());
		this.savedData.setState(withStartChallenge(current, nextChallenge));
		LOGGER.info("起跑挑战结果已登记：玩家 {}，结果 {}，下标 {} -> {}", playerId, result,
				startChallenge.currentIndex(), nextChallenge.currentIndex());
		return true;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public MatchState snapshot() {
		return this.state();
	}

	/**
	 * 推进一次服务端 tick。
	 * <p>
	 * 开赛前阶段推进起跑游戏倒计时；正式运行与撤离阶段推进比赛时钟、默认捕获生效与阶段切换。
	 * 每 tick 结束时都标记存档为待保存。
	 */
	public void tick() {
		MatchState current = this.state();
		if (isPreStartPhase(current.phase()) && !current.paused()) {
			StartChallengeState startChallenge = current.startChallenge();
			StartChallengeState nextChallenge = tickStartChallenge(
					startChallenge, this.activeConfig().startChallengeTimeoutTicks()
			);
			if (!nextChallenge.equals(startChallenge)) {
				current = withStartChallenge(current, nextChallenge);
				this.savedData.setState(current);
				LOGGER.info("起跑挑战超时推进：下标 {} -> {}，剩余 {} tick", startChallenge.currentIndex(),
						nextChallenge.currentIndex(), nextChallenge.remainingTicks());
			}
		}
		if (!current.paused()
				&& (current.phase() == MatchPhase.RUNNING || current.phase() == MatchPhase.EVACUATION)) {
			MatchConfigSnapshot config = this.activeConfig();
			long ticks = current.ticks() + 1;
			current = withTicks(current, ticks);
			this.savedData.setState(current);
			if (!current.captureOverridden() && !current.captureEnabled() && ticks >= config.captureEnabledDefaultTicks()) {
				current = withCapture(current, true, current.captureOverridden());
				this.savedData.setState(current);
				LOGGER.info("捕获按默认时刻生效：阶段 {}，tick {}", current.phase(), ticks);
				this.publishPhaseChanged(current.phase(), current);
			}
			if (current.phase() == MatchPhase.RUNNING && ticks >= config.mainDurationTicks()) {
				MatchState next = withPhase(current, MatchPhase.EVACUATION);
				this.applyTransition(next);
				current = next;
			}
			if (current.phase() == MatchPhase.EVACUATION && ticks >= config.mainDurationTicks() + config.evacuationDurationTicks()) {
				MatchState next = withPhase(current, MatchPhase.SETTLED);
				this.applyTransition(next);
				this.settleEvacuationFailures(next);
			}
		}
	}

	private MatchState state() {
		return this.savedData.getState();
	}

	private MatchConfigSnapshot activeConfig() {
		MatchConfigSnapshot frozen = this.frozenConfig;
		return frozen != null ? frozen : RunawayCoreConfig.currentSnapshot();
	}

	private void applyTransition(MatchState next) {
		MatchPhase previousPhase = this.state().phase();
		this.savedData.setState(next);
		LOGGER.info("比赛阶段切换：{} -> {}", previousPhase, next.phase());
		this.publishPhaseChanged(previousPhase, next);
	}

	private void publishPhaseChanged(MatchPhase previousPhase, MatchState next) {
		NeoForge.EVENT_BUS.post(new MatchPhaseChangedEvent(this.server, previousPhase, next.phase(),
				next.captureEnabled(), next.captureOverridden(), next.paused()));
	}

	private void recordOutcome(UUID playerId, OutReason reason, @Nullable UUID actorId) {
		MatchState current = this.state();
		if (current.outcomes().containsKey(playerId)) {
			return;
		}
		OutcomeRecord record = new OutcomeRecord(playerId, reason, current.ticks(), actorId, UUID.randomUUID());
		Map<UUID, OutcomeRecord> outcomes = new HashMap<>(current.outcomes());
		outcomes.put(playerId, record);
		MatchState next = new MatchState(current.phase(), current.ticks(), current.paused(),
				current.captureEnabled(), current.captureOverridden(), current.configHash(), outcomes,
				current.startChallenge());
		this.savedData.setState(next);
		LOGGER.info("玩家出局：{}，原因 {}，tick {}，操作者 {}", playerId, reason, record.ticks(), actorId);
		NeoForge.EVENT_BUS.post(new PlayerOutEvent(this.server, record));
	}

	private void settleEvacuationFailures(MatchState settled) {
		EscaperDirectory directory = ServerServiceRegistry.find(this.server, EscaperDirectory.class);
		if (directory == null) {
			LOGGER.warn("未注册 EscaperDirectory，跳过终场自动撤离失败出局");
			return;
		}
		Set<UUID> escaperIds;
		try {
			escaperIds = directory.escaperIds();
		} catch (RuntimeException e) {
			LOGGER.warn("读取逃走者名单失败，跳过终场自动撤离失败出局：{}", e.getMessage());
			return;
		}
		if (escaperIds == null) {
			LOGGER.warn("EscaperDirectory 返回的逃走者名单为空引用，跳过终场自动撤离失败出局");
			return;
		}
		List<UUID> remaining = new ArrayList<>();
		for (UUID playerId : escaperIds) {
			if (playerId != null && !settled.outcomes().containsKey(playerId)) {
				remaining.add(playerId);
			}
		}
		remaining.sort(Comparator.naturalOrder());
		for (UUID playerId : remaining) {
			// 终场内部结算绕过阶段、暂停与捕获生效限制
			this.recordOutcome(playerId, OutReason.EVACUATION_FAILED, null);
		}
	}

	private static boolean isPreStartPhase(MatchPhase phase) {
		return PRE_START_PHASES.contains(phase);
	}

	private static MatchState emptyState(MatchPhase phase) {
		return new MatchState(
				phase, 0L, false, false, false, null, Map.of(), new StartChallengeState(List.of(), 0, 0L, null)
		);
	}

	private static StartChallengeState tickStartChallenge(StartChallengeState startChallenge, long timeoutTicks) {
		if (startChallenge.currentIndex() >= startChallenge.queue().size()) {
			return startChallenge;
		}
		long remaining = startChallenge.remainingTicks() - 1;
		if (remaining > 0) {
			return new StartChallengeState(
					startChallenge.queue(), startChallenge.currentIndex(), remaining, startChallenge.currentResult()
			);
		}
		// 倒计时归零或恢复到已归零的状态时记为超时并推进
		return advanceStartChallenge(startChallenge, ChallengeResult.TIMEOUT, timeoutTicks);
	}

	private static StartChallengeState advanceStartChallenge(StartChallengeState startChallenge,
															 ChallengeResult result, long timeoutTicks) {
		int nextIndex = startChallenge.currentIndex() + 1;
		long nextRemaining = nextIndex < startChallenge.queue().size() ? timeoutTicks : 0L;
		return new StartChallengeState(startChallenge.queue(), nextIndex, nextRemaining, result);
	}

	private static MatchState withPhase(MatchState state, MatchPhase phase) {
		return new MatchState(
				phase, state.ticks(), state.paused(), state.captureEnabled(),
				state.captureOverridden(), state.configHash(), state.outcomes(), state.startChallenge()
		);
	}

	private static MatchState withTicks(MatchState state, long ticks) {
		return new MatchState(
				state.phase(), ticks, state.paused(), state.captureEnabled(),
				state.captureOverridden(), state.configHash(), state.outcomes(), state.startChallenge()
		);
	}

	private static MatchState withPaused(MatchState state, boolean paused) {
		return new MatchState(
				state.phase(), state.ticks(), paused, state.captureEnabled(),
				state.captureOverridden(), state.configHash(), state.outcomes(), state.startChallenge()
		);
	}

	private static MatchState withCapture(MatchState state, boolean captureEnabled, boolean captureOverridden) {
		return new MatchState(
				state.phase(), state.ticks(), state.paused(), captureEnabled,
				captureOverridden, state.configHash(), state.outcomes(), state.startChallenge()
		);
	}

	private static MatchState withStartChallenge(MatchState state, StartChallengeState startChallenge) {
		return new MatchState(
				state.phase(), state.ticks(), state.paused(), state.captureEnabled(),
				state.captureOverridden(), state.configHash(), state.outcomes(), startChallenge
		);
	}
}
