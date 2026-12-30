package org.ecnumc.runaway_items.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.math.OctahedralGroup;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.ecnumc.runaway_items.common.block.LockerGateModelBlock;
import org.ecnumc.runaway_items.common.block.ParcelLockerBlock;
import org.ecnumc.runaway_items.common.block.entity.LockerBlockEntity;
import org.ecnumc.runaway_items.register.ModBlocks;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public class LockerRenderer implements BlockEntityRenderer<LockerBlockEntity, LockerRenderer.LockerRenderState> {
	// Rear edge on the side opposite the handle (handle is near x=13..14).
	private static final float HINGE_X = 1.0F / 16.0F;
	private static final float HINGE_Z = 2.0F / 16.0F;
	private static final BlockDisplayContext DISPLAY_CONTEXT = BlockDisplayContext.create();

	private final BlockModelResolver blockModelResolver;

	public LockerRenderer(BlockEntityRendererProvider.Context context) {
		this.blockModelResolver = context.blockModelResolver();
	}

	@Override
	public LockerRenderState createRenderState() {
		return new LockerRenderState();
	}

	@Override
	public void extractRenderState(LockerBlockEntity locker, LockerRenderState state, float partialTicks,
								   Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(locker, state, partialTicks, cameraPosition, breakProgress);
		BlockState blockState = locker.getBlockState();
		state.setFacing(blockState.getValue(ParcelLockerBlock.FACING));
		state.setOpenness(locker.getOpenness(partialTicks));
		state.setDelivery(locker.isDelivery());

		BlockState gateState = ModBlocks.LOCKER_GATE_MODEL_BLOCK.get()
				.defaultBlockState()
				.setValue(LockerGateModelBlock.DELIVERY, state.isDelivery());
		this.blockModelResolver.update(state.getGateModel(), gateState, DISPLAY_CONTEXT);
	}

	@Override
	public void submit(LockerRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		float t = 1.0F - state.getOpenness();
		float eased = 1.0F - t * t * t;

		poseStack.pushPose();
		// Blockstate model rotations happen around the centre of the block.
		// The raw octahedral matrix rotates around the local origin, so wrap
		// it with the half-block centre translation to avoid shifting the gate
		// into an adjacent block for east/south/west facings.
		poseStack.translate(0.5F, 0.0F, 0.5F);
		poseStack.mulPose(BlockModelRotation.get(facingGroup(state.getFacing())).transformation().getMatrix());
		poseStack.translate(-0.5F, 0.0F, -0.5F);
		poseStack.translate(HINGE_X, 0.0F, HINGE_Z);
		poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(90.0F * eased)));
		poseStack.translate(-HINGE_X, 0.0F, -HINGE_Z);
		state.getGateModel().submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();
	}

	@Override
	public AABB getRenderBoundingBox(LockerBlockEntity locker) {
		return new AABB(locker.getBlockPos()).inflate(1.0D, 0.25D, 1.0D);
	}

	private static OctahedralGroup facingGroup(Direction facing) {
		return switch (facing) {
			case EAST -> OctahedralGroup.BLOCK_ROT_Y_90;
			case SOUTH -> OctahedralGroup.BLOCK_ROT_Y_180;
			case WEST -> OctahedralGroup.BLOCK_ROT_Y_270;
			default -> OctahedralGroup.IDENTITY;
		};
	}

	public static class LockerRenderState extends BlockEntityRenderState {
		private final BlockModelRenderState gateModel = new BlockModelRenderState();
		private Direction facing = Direction.NORTH;
		private float openness;
		private boolean delivery;

		public BlockModelRenderState getGateModel() {
			return this.gateModel;
		}

		public Direction getFacing() {
			return this.facing;
		}

		public void setFacing(Direction facing) {
			this.facing = facing;
		}

		public float getOpenness() {
			return openness;
		}

		public void setOpenness(float openness) {
			this.openness = openness;
		}

		public boolean isDelivery() {
			return this.delivery;
		}

		public void setDelivery(boolean delivery) {
			this.delivery = delivery;
		}
	}
}
