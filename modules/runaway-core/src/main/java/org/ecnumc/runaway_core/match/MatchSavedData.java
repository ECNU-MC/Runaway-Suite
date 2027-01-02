package org.ecnumc.runaway_core.match;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.ecnumc.runaway_core.RunawayCore;
import org.ecnumc.runaway_core.api.model.ChallengeResult;
import org.ecnumc.runaway_core.api.model.MatchPhase;
import org.ecnumc.runaway_core.api.model.MatchState;
import org.ecnumc.runaway_core.api.model.OutReason;
import org.ecnumc.runaway_core.api.model.OutcomeRecord;
import org.ecnumc.runaway_core.api.model.StartChallengeState;
import org.slf4j.Logger;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * 比赛运行时状态的持久化载体。
 * <p>
 * 保存于主世界的 {@code runaway_core:match}；解码失败时记录 WARN 并以空状态启动。
 *
 * @author liudongyu
 */
public final class MatchSavedData extends SavedData {
	/**
	 * 当前持久化数据格式版本。
	 */
	public static final int DATA_VERSION = 1;

	/**
	 * SavedData 的标识。
	 */
	public static final Identifier ID = Identifier.fromNamespaceAndPath(RunawayCore.MODID, "match");

	private static final Logger LOGGER = LogUtils.getLogger();
	private static final StartChallengeState EMPTY_START_CHALLENGE = new StartChallengeState(List.of(), 0, 0L, null);
	private static final MatchState EMPTY_STATE = new MatchState(
			MatchPhase.STANDBY, 0L, false, false, false, null, Map.of(), EMPTY_START_CHALLENGE
	);

	private static final Codec<MatchPhase> PHASE_CODEC = enumCodec(MatchPhase.class);
	private static final Codec<OutReason> OUT_REASON_CODEC = enumCodec(OutReason.class);
	private static final Codec<ChallengeResult> CHALLENGE_RESULT_CODEC = enumCodec(ChallengeResult.class);

	private static final Codec<OutcomeRecord> OUTCOME_CODEC = RecordCodecBuilder.create(instance -> instance.group(
			UUIDUtil.CODEC.fieldOf("player_id").forGetter(OutcomeRecord::playerId),
			OUT_REASON_CODEC.fieldOf("reason").forGetter(OutcomeRecord::reason),
			Codec.LONG.optionalFieldOf("ticks", 0L).forGetter(OutcomeRecord::ticks),
			UUIDUtil.CODEC.optionalFieldOf("actor_id").forGetter(record -> Optional.ofNullable(record.actorId())),
			UUIDUtil.CODEC.fieldOf("event_id").forGetter(OutcomeRecord::eventId)
	).apply(instance, (playerId, reason, ticks, actorId, eventId) ->
			new OutcomeRecord(playerId, reason, ticks, actorId.orElse(null), eventId)));

	private static final Codec<StartChallengeState> START_CHALLENGE_CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.list(UUIDUtil.CODEC).optionalFieldOf("queue", List.of()).forGetter(StartChallengeState::queue),
			Codec.INT.optionalFieldOf("current_index", 0).forGetter(StartChallengeState::currentIndex),
			Codec.LONG.optionalFieldOf("remaining_ticks", 0L).forGetter(StartChallengeState::remainingTicks),
			CHALLENGE_RESULT_CODEC.optionalFieldOf("current_result")
					.forGetter(state -> Optional.ofNullable(state.currentResult()))
	).apply(instance, (queue, currentIndex, remainingTicks, currentResult) ->
			new StartChallengeState(queue, currentIndex, remainingTicks, currentResult.orElse(null))));

	private static final Codec<MatchState> STATE_CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.optionalFieldOf("data_version", DATA_VERSION).forGetter(_ -> DATA_VERSION),
			PHASE_CODEC.fieldOf("phase").forGetter(MatchState::phase),
			Codec.LONG.optionalFieldOf("ticks", 0L).forGetter(MatchState::ticks),
			Codec.BOOL.optionalFieldOf("paused", false).forGetter(MatchState::paused),
			Codec.BOOL.optionalFieldOf("capture_enabled", false).forGetter(MatchState::captureEnabled),
			Codec.BOOL.optionalFieldOf("capture_overridden", false).forGetter(MatchState::captureOverridden),
			Codec.STRING.optionalFieldOf("config_hash")
					.forGetter(state -> Optional.ofNullable(state.configHash())),
			Codec.unboundedMap(UUIDUtil.STRING_CODEC, OUTCOME_CODEC)
					.optionalFieldOf("outcomes", Map.of()).forGetter(MatchState::outcomes),
			START_CHALLENGE_CODEC.optionalFieldOf("start_challenge", EMPTY_START_CHALLENGE)
					.forGetter(MatchState::startChallenge)
	).apply(instance, (dataVersion, phase, ticks, paused, captureEnabled, captureOverridden, configHash, outcomes,
					   startChallenge) -> new MatchState(phase, ticks, paused, captureEnabled, captureOverridden,
			configHash.orElse(null), outcomes, startChallenge)));

	private static final Codec<MatchSavedData> CODEC = new Codec<>() {
		@Override
		public <T> DataResult<Pair<MatchSavedData, T>> decode(DynamicOps<T> ops, T input) {
			try {
				return STATE_CODEC.decode(ops, input).mapOrElse(
						pair -> {
							MatchSavedData data = new MatchSavedData();
							data.state = pair.getFirst();
							return DataResult.success(Pair.of(data, pair.getSecond()));
						},
						error -> {
							LOGGER.warn("解析核心比赛存档失败，使用空状态启动：{}", error.message());
							return DataResult.success(Pair.of(new MatchSavedData(), ops.empty()));
						}
				);
			} catch (RuntimeException e) {
				LOGGER.warn("解析核心比赛存档时发生异常，使用空状态启动：{}", e.getMessage());
				return DataResult.success(Pair.of(new MatchSavedData(), ops.empty()));
			}
		}

		@Override
		public <T> DataResult<T> encode(MatchSavedData input, DynamicOps<T> ops, T prefix) {
			return STATE_CODEC.encode(input.getState(), ops, prefix);
		}
	};

	/**
	 * SavedData 类型描述，供 {@code SavedDataStorage} 读取与保存。
	 */
	public static final SavedDataType<MatchSavedData> TYPE = new SavedDataType<>(ID, MatchSavedData::new, CODEC);

	private MatchState state;

	/**
	 * 创建空状态存档。
	 */
	public MatchSavedData() {
		this.state = EMPTY_STATE;
	}

	/**
	 * 获取当前持久化的比赛状态。
	 *
	 * @return 当前比赛状态
	 */
	public MatchState getState() {
		return this.state;
	}

	/**
	 * 替换当前比赛状态并标记为待保存。
	 *
	 * @param state 新的比赛状态
	 */
	public void setState(MatchState state) {
		this.state = state;
		this.setDirty();
	}

	private static <E extends Enum<E>> Codec<E> enumCodec(Class<E> enumType) {
		return Codec.STRING.comapFlatMap(
				name -> {
					try {
						return DataResult.success(Enum.valueOf(enumType, name));
					} catch (IllegalArgumentException _) {
						return DataResult.error(() -> "未知的枚举值: " + name);
					}
				},
				Enum::name
		);
	}
}
