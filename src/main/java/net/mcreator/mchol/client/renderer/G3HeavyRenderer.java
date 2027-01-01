package net.mcreator.mchol.client.renderer;

import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import net.mcreator.mchol.entity.G3HeavyEntity;
import net.mcreator.mchol.client.model.ModelG3Heavy;

import com.mojang.blaze3d.vertex.PoseStack;

public class G3HeavyRenderer extends MobRenderer<G3HeavyEntity, LivingEntityRenderState, ModelG3Heavy> {
	private final Identifier entityTexture = Identifier.parse("mchol:textures/entities/g3_heavy.png");

	public G3HeavyRenderer(EntityRendererProvider.Context context) {
		super(context, new ModelG3Heavy(context.bakeLayer(ModelG3Heavy.LAYER_LOCATION)), 1.2f);
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	public void extractRenderState(G3HeavyEntity entity, LivingEntityRenderState state, float partialTicks) {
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