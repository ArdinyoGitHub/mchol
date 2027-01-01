package net.mcreator.mchol.guns.fx;

import org.joml.Quaternionf;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;

import net.mcreator.mchol.init.McholModEntities;
import net.mcreator.mchol.guns.AltFire;
import net.mcreator.mchol.client.model.ModelCreatureMinion;

import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.PoseStack;

import javax.annotation.Nullable;

import java.util.WeakHashMap;
import java.util.Map;

import static net.mcreator.mchol.guns.fx.FxCanvas.*;

/** Every gun has its own projectile: goop globs, hot pellets, crystals, tumbling children, and a bigger one for the ability. */
public class GunProjectileRenderer extends EntityRenderer<AbstractArrow, GunProjectileRenderer.State> {
	private static final Identifier CHILD_TEXTURE = Identifier.parse("mchol:textures/entities/creature_minion.png");
	/** Blocks after which the shot has moved from the barrel to its real path (the eye line). */
	private static final float MERGE_DISTANCE = 14;

	/** What is fixed at the first sight of a projectile. */
	private record Origin(FxStyle style, Vec3 start, Vec3 offset) {
	}

	private static final Map<Entity, Origin> ORIGINS = new WeakHashMap<>();

	public static class State extends EntityRenderState {
		FxStyle style = FxStyle.KENNY;
		@Nullable
		AltFire alt;
		Vec3 pos = Vec3.ZERO, dir = new Vec3(0, 0, 1), start = Vec3.ZERO, offset = Vec3.ZERO;
		float speed, age;
		int seed;
		final LivingEntityRenderState child = new LivingEntityRenderState();
	}

	private final ModelCreatureMinion child;

	public GunProjectileRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.child = new ModelCreatureMinion(context.bakeLayer(ModelCreatureMinion.LAYER_LOCATION));
	}

	/** McholModEntityRenderers (generated) registers the plain item renderer first, this replaces it. */
	@EventBusSubscriber(Dist.CLIENT)
	public static class Registration {
		@SubscribeEvent(priority = EventPriority.LOWEST)
		public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
			event.registerEntityRenderer(McholModEntities.GLOB.get(), GunProjectileRenderer::new);
			event.registerEntityRenderer(McholModEntities.GLOB_2.get(), GunProjectileRenderer::new);
			event.registerEntityRenderer(McholModEntities.GLOB_3.get(), GunProjectileRenderer::new);
			event.registerEntityRenderer(McholModEntities.GUS_GLOB.get(), GunProjectileRenderer::new);
			event.registerEntityRenderer(McholModEntities.CRYSTAL.get(), GunProjectileRenderer::new);
			event.registerEntityRenderer(McholModEntities.CREATURE_CHILDREN.get(), GunProjectileRenderer::new);
		}
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	protected AABB getBoundingBoxForCulling(AbstractArrow entity, float partialTicks) {
		return super.getBoundingBoxForCulling(entity, partialTicks).inflate(4); // trail
	}

	@Override
	public void extractRenderState(AbstractArrow entity, State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		Vec3 pos = entity.getPosition(partialTicks);
		Vec3 motion = entity.getDeltaMovement();
		Origin origin = ORIGINS.computeIfAbsent(entity, e -> origin(entity, pos, motion, partialTicks));
		state.style = origin.style;
		state.alt = GunFxClient.altOf(entity);
		state.pos = pos;
		state.start = origin.start;
		state.offset = origin.offset;
		state.speed = (float) motion.length();
		if (state.speed > 1.0E-3F)
			state.dir = motion.scale(1 / state.speed);
		state.age = entity.tickCount + partialTicks;
		state.seed = entity.getId() * 31;
	}

	private static Origin origin(AbstractArrow entity, Vec3 pos, Vec3 motion, float partialTicks) {
		Entity owner = entity.getOwner();
		FxStyle style = GunFx.styleOf(entity, owner);
		if (style == null)
			style = FxStyle.KENNY;
		// crystals shot by a Summoning Portal start at the portal, not at the gun
		if (!(owner instanceof LivingEntity shooter) || motion.lengthSqr() < 1.0E-6 || shooter.getEyePosition(partialTicks).distanceTo(entity.getPosition(0)) > 6)
			return new Origin(style, entity.getPosition(0), Vec3.ZERO);
		Vec3 eye = shooter.getEyePosition(partialTicks).add(0, -0.1, 0), dir = motion.normalize();
		Vec3 muzzle = GunFxClient.muzzle(shooter, style, partialTicks);
		double forward = muzzle.subtract(eye).dot(dir);
		Vec3 onPath = eye.add(dir.scale(forward));
		return new Origin(style, onPath, muzzle.subtract(onPath));
	}

	/** Where a point of the flight path is drawn: starts at the barrel and blends into the real path. */
	private static Vec3 shown(State s, double behind) {
		Vec3 p = s.pos.subtract(s.dir.scale(behind));
		double t = 1 - p.distanceTo(s.start) / MERGE_DISTANCE;
		return t <= 0 ? p : p.add(s.offset.scale(t * t));
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		double flown = state.pos.subtract(state.start).dot(state.dir);
		if (flown < 0.05)
			return; // still inside the gun
		Vec3 origin = new Vec3(state.x, state.y, state.z), eye = camera.pos;
		Quaternionf orientation = new Quaternionf(camera.orientation);
		if (state.style.kind == FxStyle.Kind.CHILD) {
			Vec3 at = shown(state, 0).subtract(origin);
			float size = state.alt == null ? 0.42F : 0.55F;
			poseStack.pushPose();
			poseStack.translate(at.x, at.y, at.z);
			// tumbles through the air
			poseStack.rotate(Axis.YP.rotationDegrees((float) (Mth.atan2(state.dir.x, state.dir.z) * Mth.RAD_TO_DEG)));
			poseStack.rotate(Axis.XP.rotationDegrees(state.age * 38 + state.seed));
			poseStack.scale(-size, -size, size);
			poseStack.translate(0, -0.85F, 0);
			state.child.ageInTicks = state.age;
			state.child.walkAnimationPos = state.age * 2.2F; // kicks
			state.child.walkAnimationSpeed = 1;
			collector.submitModel(child, state.child, poseStack, RenderTypes.entityCutout(CHILD_TEXTURE), state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
			poseStack.popPose();
		}
		// the state object is reused for other projectiles, so everything is captured before the deferred draw
		State s = copy(state);
		collector.order(1).submitCustomGeometry(poseStack, FxCanvas.renderType(), (pose, buffer) -> draw(new FxCanvas(pose, buffer, origin, eye, orientation), s, flown));
		super.submit(state, poseStack, collector, camera);
	}

	private static State copy(State o) {
		State s = new State();
		s.style = o.style;
		s.alt = o.alt;
		s.pos = o.pos;
		s.dir = o.dir;
		s.start = o.start;
		s.offset = o.offset;
		s.speed = o.speed;
		s.age = o.age;
		s.seed = o.seed;
		return s;
	}

	private static void draw(FxCanvas c, State s, double flown) {
		FxStyle style = s.alt == null ? s.style : GunFxClient.styleOf(s.alt);
		Vec3 p = shown(s, 0);
		if (s.alt != null) {
			drawAbility(c, s, style, p, flown);
			return;
		}
		switch (style.kind) {
			case GOOP -> {
				double tail = Math.min(flown, 2.6);
				trail(c, s, tail, 0.17F, style.color, 0.8F);
				trail(c, s, tail * 0.6, 0.07F, style.hot, 0.9F);
				for (int i = 0; i < 4; i++) { // drips that fall behind
					double back = 0.45 + i * 0.5;
					if (back < flown)
						c.sprite(DROP, shown(s, back).add(FxCanvas.rndDir(s.seed, i).scale(0.09)).add(0, -0.03 * i * i, 0), 0.075F - 0.012F * i, 0, 0, alpha(style.color, 1));
				}
				glob(c, p, 0.19F, s, style);
			}
			case SPARK -> {
				double tail = Math.min(flown, 1.5);
				trail(c, s, tail, 0.075F, style.color, 0.95F);
				trail(c, s, tail * 0.55, 0.035F, style.hot, 1);
				c.sprite(GLOW, p, 0.2F, 0, 0, alpha(style.color, 0.7F));
				c.sprite(GLOW, p, 0.075F, 0, 0.05F, alpha(0xFFFFFF, 1));
			}
			case CRYSTAL -> {
				trail(c, s, Math.min(flown, 3.2), 0.075F, style.color, 0.75F);
				c.sprite(GLOW, p, 0.27F, 0, 0, alpha(style.color, 0.6F));
				GunFxClient.crystal(c, shown(s, Math.min(flown, 0.62)), p, 0.075F, style, 1);
				c.sprite(SPARK, p, 0.13F, s.age, 0.05F, alpha(style.hot, 0.6F + 0.4F * Mth.sin(s.age * 2)));
			}
			case CHILD -> {
				trail(c, s, Math.min(flown, 1.9), 0.16F, style.color, 0.6F);
				for (int i = 0; i < 4; i++)
					if (0.4 + i * 0.4 < flown)
						c.sprite(DROP, shown(s, 0.4 + i * 0.4).add(FxCanvas.rndDir(s.seed, i).scale(0.13)), 0.06F - 0.008F * i, 0, 0, alpha(style.color, 0.9F));
			}
			default -> {
			}
		}
	}

	private static void drawAbility(FxCanvas c, State s, FxStyle style, Vec3 p, double flown) {
		switch (s.alt) {
			case GLOB, MULTI_GLOB -> {
				float size = s.alt == AltFire.GLOB ? 0.46F : 0.32F;
				trail(c, s, Math.min(flown, 2.8), size * 0.8F, style.color, 0.75F);
				for (int i = 0; i < 9; i++) {
					double back = 0.3 + i * 0.32;
					if (back < flown)
						c.sprite(i % 3 == 0 ? BLOB : DROP, shown(s, back).add(FxCanvas.rndDir(s.seed, i).scale(size * 0.7)).add(0, -0.015 * i * i, 0), size * (0.36F - 0.028F * i), i, 0, alpha(style.color, 1));
				}
				glob(c, p, size, s, style);
			}
			case GOOP_SUCK, GOOP_STRIP -> {
				int color = s.alt == AltFire.GOOP_SUCK ? 0x6BE02A : style.color;
				trail(c, s, Math.min(flown, 3), 0.28F, color, 0.7F);
				c.sprite(GLOW, p, 0.85F, 0, 0, alpha(color, 0.6F));
				c.sprite(SPIRAL, p, 0.48F, -s.age * 0.9F, 0.05F, alpha(color, 1));
				c.sprite(SPIRAL, p, 0.30F, -s.age * 1.4F, 0.1F, alpha(style.hot, 0.9F));
			}
			case TIME_BUBBLE -> {
				trail(c, s, Math.min(flown, 3), 0.2F, 0x8B3DFF, 0.7F);
				c.sprite(GLOW, p, 0.7F, 0, 0, alpha(style.color, 0.55F));
				c.sprite(BUBBLE, p, 0.36F + 0.03F * Mth.sin(s.age * 1.3F), 0, 0.05F, alpha(0xFFC4FF, 1));
				c.sprite(SPARK, p, 0.24F, s.age * 0.3F, 0.1F, alpha(0xFFFFFF, 0.9F));
			}
			case PORTAL -> { // the seed of the portal, and the charged crystals it fires
				trail(c, s, Math.min(flown, 4), 0.2F, style.color, 0.9F);
				trail(c, s, Math.min(flown, 2.2), 0.09F, 0xFF8CF0, 1);
				c.sprite(GLOW, p, 0.7F, 0, 0, alpha(style.color, 0.7F));
				GunFxClient.crystal(c, shown(s, Math.min(flown, 1.1)), p, 0.13F, style, 1);
				c.sprite(STAR, p, 0.3F, s.age, 0.1F, alpha(style.hot, 0.8F));
			}
			case POSSESSION -> {
				trail(c, s, Math.min(flown, 2.5), 0.26F, 0xFFA02E, 0.7F);
				c.sprite(GLOW, p, 0.8F, 0, 0, alpha(0xFFA02E, 0.55F));
				c.sprite(HYPNO, p, 0.55F, s.age * 0.5F, -0.3F, alpha(0xFFA02E, 0.55F));
				c.sprite(RING, p, 0.62F, 0, 0, alpha(0xFFE2B0, 0.9F));
			}
		}
	}

	/** Wobbling ball of goop, stretched along the flight. */
	private static void glob(FxCanvas c, Vec3 p, float size, State s, FxStyle style) {
		float wobble = 0.09F * Mth.sin(s.age * 1.7F + s.seed);
		float roll = s.age * 0.35F + s.seed;
		c.sprite(GLOW, p, size * 2.3F, 0, 0, alpha(style.color, 0.6F));
		c.sprite(BLOB, p, size * (1.1F + wobble), size * (1.1F - wobble), roll, 0.05F, alpha(style.color, 1));
		c.sprite(SHINE, p, size * 1.05F, 0, 0.08F, alpha(style.hot, 1));
	}

	/** Bent streak along the drawn path. */
	private static void trail(FxCanvas c, State s, double length, float width, int color, float alpha) {
		int n = s.offset == Vec3.ZERO ? 1 : 4;
		if (n == 1) {
			c.ribbon(STREAK, shown(s, length), shown(s, 0), width, width, alpha(color, alpha * 0.4F), alpha(color, alpha));
			return;
		}
		for (int i = 0; i < n; i++) {
			float a = i / (float) n, b = (i + 1) / (float) n;
			c.ribbon(BOLT, shown(s, length * (1 - a)), shown(s, length * (1 - b)), width * a, width * b, alpha(color, alpha * a), alpha(color, alpha * b));
		}
	}
}
