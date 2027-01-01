package net.mcreator.mchol.client.renderer;

import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import net.mcreator.mchol.entity.G3GoonEntity;
import net.mcreator.mchol.client.model.ModelG3Goon;

import com.mojang.blaze3d.vertex.PoseStack;

public class G3GoonRenderer extends MobRenderer<G3GoonEntity, LivingEntityRenderState, ModelG3Goon> {
	private final Identifier entityTexture = Identifier.parse("mchol:textures/entities/g3_goon.png");

	public G3GoonRenderer(EntityRendererProvider.Context context) {
		super(context, new ModelG3Goon(context.bakeLayer(ModelG3Goon.LAYER_LOCATION)), 0.6f);
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	public void extractRenderState(G3GoonEntity entity, LivingEntityRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState state) {
		return entityTexture;
	}

	@Override
	protected void scale(LivingEntityRenderState state, PoseStack poseStack) {
		poseStack.scale(0.75f, 0.75f, 0.75f);
	}
}