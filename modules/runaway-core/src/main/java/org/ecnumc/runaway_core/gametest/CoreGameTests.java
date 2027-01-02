package org.ecnumc.runaway_core.gametest;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import org.ecnumc.runaway_core.RunawayCore;
import org.ecnumc.runaway_core.api.EscaperDirectory;
import org.ecnumc.runaway_core.api.MatchApi;
import org.ecnumc.runaway_core.api.RunawayCoreApi;
import org.ecnumc.runaway_core.api.model.ChallengeResult;
import org.ecnumc.runaway_core.api.model.MatchPhase;
import org.ecnumc.runaway_core.api.model.MatchState;
import org.ecnumc.runaway_core.api.model.OutReason;
import org.ecnumc.runaway_core.api.model.OutcomeRecord;
import org.ecnumc.runaway_core.api.model.StartChallengeState;
import org.ecnumc.runaway_core.config.RunawayCoreConfig;
import org.ecnumc.runaway_core.match.MatchSavedData;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * core 模块的 GameTest 注册与比赛生命周期测试。
 *
 * @author liudongyu
 */
public final class CoreGameTests {
	/**
	 * 向 GameTest 注册表登记 core 的比赛生命周期测试。
	 *
	 * @param event GameTest 注册事件
	 */
	public static void register(RegisterGameTestsEvent event) {
		Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(
				Identifier.fromNamespaceAndPath(RunawayCore.MODID, "default"),
				new TestEnvironmentDefinition.AllOf()
		);
		TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(
				environment, Identifier.withDefaultNamespace("empty"), 500, 0, true
		);
		event.registerTest(
				Identifier.fromNamespaceAndPath(RunawayCore.MODID, "match_lifecycle"),
				new CoreMatchLifecycleTest(data)
		);
		TestData<Holder<TestEnvironmentDefinition<?>>> savedDataTestData = new TestData<>(
				environment, Identifier.withDefaultNamespace("empty"), 100, 0, true
		);
		event.registerTest(
				Identifier.fromNamespaceAndPath(RunawayCore.MODID, "saved_data_roundtrip"),
				new SavedDataRoundTripTest(savedDataTestData)
		);
	}

	private CoreGameTests() {
		// 工具类禁止实例化
	}

	/**
	 * 覆盖阶段控制、起跑队列、暂停、捕获覆盖、出局幂等和终场结算的比赛测试。
	 */
	private static final class CoreMatchLifecycleTest extends GameTestInstance {
		private static final UUID CHALLENGER_A = new UUID(1L, 1L);
		private static final UUID CHALLENGER_B = new UUID(1L, 2L);
		private static final UUID CHALLENGER_C = new UUID(1L, 3L);
		private static final UUID CAPTURED_PLAYER = new UUID(2L, 1L);
		private static final UUID PAUSED_PLAYER = new UUID(2L, 2L);
		private static final UUID ESCAPER_A = new UUID(3L, 1L);
		private static final UUID ESCAPER_B = new UUID(3L, 2L);
		private static final UUID HUNTER = new UUID(4L, 1L);

		private CoreMatchLifecycleTest(TestData<Holder<TestEnvironmentDefinition<?>>> data) {
			super(data);
		}

		@Override
		public void run(GameTestHelper helper) {
			MatchApi match = RunawayCoreApi.match();
			helper.assertTrue(match != null, "core 的 MatchApi 应已注册");
			if (match == null) {
				return;
			}

			int originalMain = RunawayCoreConfig.MAIN_DURATION_SECONDS.get();
			int originalEvacuation = RunawayCoreConfig.EVACUATION_DURATION_SECONDS.get();
			int originalCapture = RunawayCoreConfig.CAPTURE_ENABLED_DEFAULT_SECONDS.get();
			int originalCount = RunawayCoreConfig.START_CHALLENGE_COUNT.get();
			int originalTimeout = RunawayCoreConfig.START_CHALLENGE_TIMEOUT_SECONDS.get();

			RunawayCoreConfig.MAIN_DURATION_SECONDS.set(1);
			RunawayCoreConfig.EVACUATION_DURATION_SECONDS.set(1);
			RunawayCoreConfig.CAPTURE_ENABLED_DEFAULT_SECONDS.set(1);
			RunawayCoreConfig.START_CHALLENGE_COUNT.set(3);
			RunawayCoreConfig.START_CHALLENGE_TIMEOUT_SECONDS.set(1);

			if (RunawayCoreApi.service(EscaperDirectory.class) == null) {
				RunawayCoreApi.registerService(EscaperDirectory.class, () -> Set.of(ESCAPER_A, ESCAPER_B));
			}

			helper.assertTrue(match.reset(), "reset 应无条件成功");
			helper.assertTrue(match.phase() == MatchPhase.RESET, "reset 后应处于 RESET");
			helper.assertTrue(match.ticks() == 0L, "reset 后比赛 tick 应清零");
			helper.assertFalse(match.isPaused(), "reset 后不应处于暂停状态");
			helper.assertFalse(match.isCaptureEnabled(), "reset 后捕获应关闭");
			helper.assertFalse(match.warmup(), "RESET 阶段不能进入 WARMUP");
			helper.assertFalse(match.start(), "RESET 阶段不能直接开赛");

			helper.assertTrue(match.queueStartChallenge(List.of(CHALLENGER_A, CHALLENGER_B, CHALLENGER_C)),
					"开赛前应可登记起跑队列");
			StartChallengeState queued = match.snapshot().startChallenge();
			helper.assertTrue(queued.currentIndex() == 0, "新队列应从下标 0 开始");
			helper.assertTrue(queued.remainingTicks() == 20L, "测试配置下倒计时应为 20 tick");
			helper.assertTrue(queued.currentResult() == null, "新队列不应带已结束结果");

			helper.assertTrue(match.registerStartChallengeResult(CHALLENGER_A, ChallengeResult.SUCCESS),
					"应可登记当前挑战者的成功结果");
			helper.assertTrue(match.snapshot().startChallenge().currentResult() == ChallengeResult.SUCCESS,
					"currentResult 应记录刚结束挑战者的结果");
			helper.assertFalse(match.registerStartChallengeResult(CHALLENGER_A, ChallengeResult.FAILURE),
					"同一挑战者的旧结果不能再次登记");
			helper.assertFalse(match.registerStartChallengeResult(CHALLENGER_B, ChallengeResult.TIMEOUT),
					"裁判登记不接受 TIMEOUT");

			helper.assertTrue(match.pause(), "开赛前应可暂停");
			helper.assertFalse(match.registerStartChallengeResult(CHALLENGER_B, ChallengeResult.FAILURE),
					"暂停期间不应接受起跑结果登记");
			helper.assertTrue(match.resume(), "应可解除暂停");
			helper.assertTrue(match.registerStartChallengeResult(CHALLENGER_B, ChallengeResult.FAILURE),
					"恢复后应可登记当前挑战者的失败结果");

			helper.runAfterDelay(25L, () -> {
				StartChallengeState timedOut = match.snapshot().startChallenge();
				helper.assertTrue(timedOut.currentIndex() == 3, "第三名挑战者应在超时后推进到队尾");
				helper.assertTrue(timedOut.currentResult() == ChallengeResult.TIMEOUT,
						"超时推进应记录 TIMEOUT");
				helper.assertTrue(timedOut.remainingTicks() == 0L, "队列结束后剩余时间应为 0");

				helper.assertTrue(match.queueStartChallenge(List.of(CHALLENGER_A)), "应可再次替换起跑队列");
				helper.assertTrue(match.freeze(), "RESET 阶段配置有效时应进入 DEPLOYMENT_FROZEN");
				helper.assertTrue(match.phase() == MatchPhase.DEPLOYMENT_FROZEN, "冻结后阶段应为 DEPLOYMENT_FROZEN");
				String configHash = match.snapshot().configHash();
				helper.assertTrue(configHash != null && configHash.length() == 64, "冻结应生成 64 位十六进制配置指纹");

				helper.assertTrue(match.start(), "部署冻结后应可开赛");
				helper.assertTrue(match.phase() == MatchPhase.RUNNING, "开赛后阶段应为 RUNNING");
				helper.assertTrue(match.ticks() == 0L, "开赛时比赛 tick 应清零");
				helper.assertFalse(match.markOut(CAPTURED_PLAYER, OutReason.CAPTURED, null), "捕获生效关闭时不应产生捕获出局");
				helper.assertTrue(match.setCaptureEnabled(true), "开赛后应可由裁判台开启捕获");
				helper.assertTrue(match.markOut(CAPTURED_PLAYER, OutReason.CAPTURED, null), "捕获生效后应可产生捕获出局");
				OutcomeRecord firstCapture = match.outcome(CAPTURED_PLAYER);
				helper.assertTrue(
						firstCapture != null && firstCapture.reason() == OutReason.CAPTURED,
						"应保存捕获出局记录"
				);
				helper.assertTrue(
						match.markOut(CAPTURED_PLAYER, OutReason.DISQUALIFIED, null),
						"已有出局记录时应幂等返回 true"
				);
				OutcomeRecord repeated = match.outcome(CAPTURED_PLAYER);
				helper.assertTrue(
						repeated != null && firstCapture != null && repeated.eventId().equals(firstCapture.eventId()),
						"重复 markOut 不应改写原出局记录"
				);

				helper.runAfterDelay(5L, () -> {
					long ticksBeforePause = match.ticks();
					helper.assertTrue(ticksBeforePause > 0L, "RUNNING 阶段 tick 应推进");
					helper.assertTrue(match.pause(), "RUNNING 阶段应可暂停");
					helper.assertFalse(match.markOut(PAUSED_PLAYER, OutReason.DISQUALIFIED, null),
							"暂停期间不应接受新出局");
					helper.runAfterDelay(5L, () -> {
						helper.assertTrue(match.ticks() == ticksBeforePause, "暂停期间比赛 tick 不应推进");
						helper.assertTrue(match.resume(), "应可恢复比赛");
						helper.runAfterDelay(60L, () -> {
							MatchState settled = match.snapshot();
							helper.assertTrue(
									settled.phase() == MatchPhase.SETTLED,
									"测试缩短配置下应完成 RUNNING -> EVACUATION -> SETTLED"
							);
							OutcomeRecord escaperA = match.outcome(ESCAPER_A);
							OutcomeRecord escaperB = match.outcome(ESCAPER_B);
							helper.assertTrue(
									escaperA != null && escaperA.reason() == OutReason.EVACUATION_FAILED,
									"终场应为逃走者 A 生成撤离失败出局"
							);
							helper.assertTrue(
									escaperB != null && escaperB.reason() == OutReason.EVACUATION_FAILED,
									"终场应为逃走者 B 生成撤离失败出局"
							);
							helper.assertTrue(match.outcome(HUNTER) == null, "终场不应把猎人标记为出局");
							OutcomeRecord captured = match.outcome(CAPTURED_PLAYER);
							helper.assertTrue(
									captured != null && captured.reason() == OutReason.CAPTURED,
									"终场不应覆盖已有的捕获出局记录"
							);
							helper.assertTrue(match.end(), "冻结后应可结束比赛");
							helper.assertTrue(match.phase() == MatchPhase.ENDED, "结束后阶段应为 ENDED");
							helper.assertTrue(match.reset(), "结束后应可重新重置");

							restoreConfig(
									originalMain, originalEvacuation, originalCapture, originalCount,
									originalTimeout
							);
							helper.succeed();
						});
					});
				});
			});
		}

		@Override
		public MapCodec<? extends GameTestInstance> codec() {
			return MapCodec.unit(this);
		}

		@Override
		protected MutableComponent typeDescription() {
			return Component.literal("runaway_core match lifecycle");
		}

		private static void restoreConfig(int main, int evacuation, int capture, int count, int timeout) {
			RunawayCoreConfig.MAIN_DURATION_SECONDS.set(main);
			RunawayCoreConfig.EVACUATION_DURATION_SECONDS.set(evacuation);
			RunawayCoreConfig.CAPTURE_ENABLED_DEFAULT_SECONDS.set(capture);
			RunawayCoreConfig.START_CHALLENGE_COUNT.set(count);
			RunawayCoreConfig.START_CHALLENGE_TIMEOUT_SECONDS.set(timeout);
		}
	}

	/**
	 * 验证比赛存档 Codec 的保存/恢复与损坏数据回退。
	 */
	private static final class SavedDataRoundTripTest extends GameTestInstance {
		private SavedDataRoundTripTest(TestData<Holder<TestEnvironmentDefinition<?>>> data) {
			super(data);
		}

		@Override
		public void run(GameTestHelper helper) {
			UUID playerId = new UUID(11L, 12L);
			UUID actorId = new UUID(13L, 14L);
			UUID eventId = new UUID(15L, 16L);
			MatchState originalState = new MatchState(
					MatchPhase.RUNNING, 123L, true, true, true, "abc123",
					Map.of(playerId, new OutcomeRecord(playerId, OutReason.CAPTURED, 100L, actorId, eventId)),
					new StartChallengeState(
							List.of(new UUID(21L, 22L), new UUID(23L, 24L)),
							1, 42L, ChallengeResult.FAILURE
					)
			);
			MatchSavedData original = new MatchSavedData();
			original.setState(originalState);

			Codec<MatchSavedData> codec = MatchSavedData.TYPE.codecFactory().create(helper.getLevel());
			CompoundTag encoded = (CompoundTag) codec.encodeStart(NbtOps.INSTANCE, original).getOrThrow();
			MatchSavedData decoded = codec.parse(NbtOps.INSTANCE, encoded).getOrThrow();
			helper.assertTrue(decoded.getState().equals(originalState), "比赛存档应完整往返保存与恢复");

			CompoundTag corrupted = new CompoundTag();
			corrupted.putString("phase", "NOT_A_PHASE");
			MatchSavedData fallback = codec.parse(NbtOps.INSTANCE, corrupted).getOrThrow();
			helper.assertTrue(
					fallback.getState().phase() == MatchPhase.STANDBY,
					"损坏的存档应回退为空状态并停在 STANDBY"
			);
			helper.assertTrue(fallback.getState().outcomes().isEmpty(), "损坏的存档不应保留部分出局记录");
			helper.assertTrue(fallback.getState().configHash() == null, "空状态不应带配置指纹");
			helper.succeed();
		}

		@Override
		public MapCodec<? extends GameTestInstance> codec() {
			return MapCodec.unit(this);
		}

		@Override
		protected MutableComponent typeDescription() {
			return Component.literal("runaway_core saved data roundtrip");
		}
	}
}
