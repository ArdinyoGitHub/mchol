package net.mcreator.mchol.sandworm;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import org.joml.Matrix4f;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import net.mcreator.mchol.McholMod;

import com.mojang.blaze3d.vertex.PoseStack;

public class SandwormRenderer extends MobRenderer<SandwormEntity, SandwormRenderState, SandwormModel> {
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(McholMod.MODID, "textures/entities/sandworm.png");

	public SandwormRenderer(EntityRendererProvider.Context context) {
		super(context, new SandwormModel(context.bakeLayer(SandwormModel.LAYER_LOCATION)), 1.5f);
	}

	@Override
	public SandwormRenderState createRenderState() {
		return new SandwormRenderState();
	}

	@Override
	public void extractRenderState(SandwormEntity entity, SandwormRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.phase = entity.phase();
		state.phaseTicks = entity.phaseTicks(partialTicks);
		state.dying = entity.deathTime > 0 ? entity.deathTime + partialTicks : 0;
		state.leapOffset = null;
		if (state.phase == SandwormEntity.LEAP) {
			// the path is computed here as well: smoother than the interpolated position
			float ticks = state.phaseTicks;
			float head = Math.min(1, ticks / SandwormEntity.LEAP_ARC);
			float tail = Math.min(1, head - 0.35f + Math.max(0, ticks - SandwormEntity.LEAP_ARC) / SandwormEntity.LEAP_PLUNGE * 0.35f);
			state.leapBend = Mth.clamp(entity.leapElevation(tail) - entity.leapElevation(head), 0, 130);
			state.leapElevation = entity.leapElevation(head) + state.leapBend / 2;
			state.leapOffset = entity.leapPoint(ticks).subtract(state.x, state.y + SandwormEntity.LEAP_HALF_HEIGHT, state.z);
			state.bodyRot = entity.leapYaw();
			state.yRot = 0;
		}
	}

	/** Parts of a leap are under the sand, where there is no light: take it from above. */
	private static BlockPos lightPos(SandwormEntity entity, BlockPos pos) {
		return entity.phase() == SandwormEntity.LEAP ? pos.atY(Math.max(pos.getY(), entity.leapGround() + 4)) : pos;
	}

	@Override
	protected int getSkyLightLevel(SandwormEntity entity, BlockPos pos) {
		return super.getSkyLightLevel(entity, lightPos(entity, pos));
	}

	@Override
	protected int getBlockLightLevel(SandwormEntity entity, BlockPos pos) {
		return super.getBlockLightLevel(entity, lightPos(entity, pos));
	}

	@Override
	public Vec3 getRenderOffset(SandwormRenderState state) {
		Vec3 offset = super.getRenderOffset(state);
		return state.leapOffset == null ? offset : offset.add(state.leapOffset);
	}

	@Override
	protected void setupRotations(SandwormRenderState state, PoseStack poseStack, float bodyRot, float entityScale) {
		super.setupRotations(state, poseStack, bodyRot, entityScale);
		if (state.phase == SandwormEntity.LEAP) {
			// turn the upright model around its head so that it points along the path
			poseStack.translate(0, SandwormEntity.LEAP_HALF_HEIGHT / entityScale, 0);
			poseStack.mulPose(new Matrix4f().rotationX((state.leapElevation - 90) * Mth.DEG_TO_RAD));
			poseStack.translate(0, -4.4f, 0);
		}
	}

	@Override
	public Identifier getTextureLocation(SandwormRenderState state) {
		return TEXTURE;
	}

	/** It sinks into the sand instead of tipping over. */
	@Override
	protected float getFlipDegrees() {
		return 0;
	}

	/** The hood is much wider than the hitbox. */
	@Override
	protected AABB getBoundingBoxForCulling(SandwormEntity entity, float partialTicks) {
		return super.getBoundingBoxForCulling(entity, partialTicks).inflate(24, 16, 24);
	}

	@EventBusSubscriber(value = Dist.CLIENT)
	public static class ClientModEvents {
		@SubscribeEvent
		public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
			event.registerLayerDefinition(SandwormModel.LAYER_LOCATION, SandwormModel::createBodyLayer);
		}

		@SubscribeEvent
		public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
			event.registerEntityRenderer(SandwormRegistry.SANDWORM.get(), SandwormRenderer::new);
		}
	}
}
