package net.mcreator.mchol.guns.fx;

import org.joml.Vector3f;
import org.joml.Quaternionf;

import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Camera;

import net.mcreator.mchol.guns.GunSpec;
import net.mcreator.mchol.guns.GunClientEvents;
import net.mcreator.mchol.guns.AltFire;

import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.PoseStack;

import javax.annotation.Nullable;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;

import static net.mcreator.mchol.guns.fx.FxCanvas.*;

/**
 * Draws all gun effects. An effect is only a start time, a seed and a draw method: every frame is calculated from the age,
 * nothing is simulated. Times are in ticks.
 */
@EventBusSubscriber(Dist.CLIENT)
public class GunFxClient {
	/** Oldest effects are dropped first when a fight gets out of hand. */
	private static final int MAX_EFFECTS = 260;
	private static final Vec3 UP = new Vec3(0, 1, 0);

	private static final List<Fx> EFFECTS = new ArrayList<>();
	/** Ability projectile id -> its ability. */
	private static final Map<Integer, AltFire> ALT_SHOTS = new HashMap<>();
	@Nullable
	private static ClientLevel level;
	private static long ticks;
	private static int nextSeed;
	private static float hudFov = 70;

	/** Last shot of the local player, drawn on the gun in first person. */
	private static float shotTime = -100;
	private static float shotSize = 1;
	private static int shotSeed;
	private static FxStyle shotStyle = FxStyle.KENNY;

	private interface Drawer {
		void draw(FxCanvas c, float age, int seed);
	}

	private static class Fx {
		final float start, life;
		final int seed = nextSeed++ * 7919;
		final Drawer drawer;
		/** Block the effect sticks to, it disappears with the block. */
		@Nullable
		final BlockPos support;

		Fx(float life, @Nullable BlockPos support, Drawer drawer) {
			this.start = now();
			this.life = life;
			this.support = support;
			this.drawer = drawer;
		}
	}

	private static float partial() {
		return Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
	}

	/** Effect clock; wraps after days of play, long after every effect is over. */
	static float now() {
		return ticks % 1_000_000 + partial();
	}

	@Nullable
	static AltFire altOf(Entity projectile) {
		return ALT_SHOTS.get(projectile.getId());
	}

	private static void add(float life, Drawer drawer) {
		add(life, null, drawer);
	}

	private static void add(float life, @Nullable BlockPos support, Drawer drawer) {
		if (EFFECTS.size() >= MAX_EFFECTS)
			EFFECTS.remove(0);
		EFFECTS.add(new Fx(life, support, drawer));
	}

	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level != level) {
			level = mc.level;
			EFFECTS.clear();
			ALT_SHOTS.clear();
		}
		if (mc.level == null || mc.isPaused())
			return;
		ticks++;
		float now = ticks % 1_000_000;
		EFFECTS.removeIf(fx -> now - fx.start > fx.life || now < fx.start - 5 || fx.support != null && mc.level.getBlockState(fx.support).isAir());
		if (ticks % 200 == 0)
			ALT_SHOTS.keySet().removeIf(id -> mc.level.getEntity(id) == null);
	}

	@SubscribeEvent
	public static void onSubmit(SubmitCustomGeometryEvent event) {
		CameraRenderState camera = event.getLevelRenderState().cameraRenderState;
		hudFov = camera.hudFov;
		if (EFFECTS.isEmpty())
			return;
		List<Fx> effects = List.copyOf(EFFECTS);
		float now = now();
		Vec3 pos = camera.pos;
		Quaternionf orientation = new Quaternionf(camera.orientation);
		event.getSubmitNodeCollector().order(1).submitCustomGeometry(event.getPoseStack(), FxCanvas.renderType(), (pose, buffer) -> {
			FxCanvas canvas = new FxCanvas(pose, buffer, pos, pos, orientation);
			for (Fx fx : effects) {
				float age = now - fx.start;
				if (age >= 0 && age < fx.life)
					fx.drawer.draw(canvas, age, fx.seed);
			}
		});
	}

	// ---- where things are ----

	/** Tip of the barrel in the world. In first person it lines up with the gun on the screen. */
	static Vec3 muzzle(LivingEntity shooter, FxStyle style, float partial) {
		Minecraft mc = Minecraft.getInstance();
		int side = shooter.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
		if (shooter == mc.player && mc.options.getCameraType().isFirstPerson()) {
			Camera camera = mc.gameRenderer.mainCamera();
			// the hand is drawn with its own field of view
			float k = (float) (Math.tan(camera.getFov() * Mth.DEG_TO_RAD / 2) / Math.tan(hudFov * Mth.DEG_TO_RAD / 2));
			Vector3f v = new Vector3f(side * (0.56F + style.muzzleX) * k, (-0.52F + style.muzzleY) * k, -0.72F + style.muzzleZ);
			camera.rotation().transform(v);
			return camera.position().add(v.x, v.y, v.z);
		}
		Vec3 look = shooter.getViewVector(partial);
		Vec3 right = side(look).scale(side * 0.28);
		return shooter.getEyePosition(partial).add(look.scale(1.15 + shooter.getBbWidth() * 0.3)).add(right).add(0, -0.28, 0);
	}

	/** t = 0..1 -> quick fade in, slow fade out. */
	private static float fade(float t) {
		return Mth.clamp(1 - t, 0, 1);
	}

	private static float easeOut(float t) {
		t = 1 - Mth.clamp(t, 0, 1);
		return 1 - t * t * t;
	}

	// ---- building blocks ----

	/** Flying bits: thrown around dir, pulled down by gravity, shrinking. Fast bits are drawn as streaks. */
	private static void bits(FxCanvas c, int cell, Vec3 pos, Vec3 dir, float spread, int count, float speed, float gravity, float size, float life, float age, int seed, int color, int hot) {
		for (int i = 0; i < count; i++) {
			float own = life * (0.55F + 0.45F * rnd(seed, i * 7 + 1));
			if (age >= own)
				continue;
			Vec3 v = dir.add(rndDir(seed, i + 50).scale(spread)).normalize().scale(speed * (0.35F + 0.65F * rnd(seed, i * 7 + 2)));
			float drag = (1 - (float) Math.pow(0.88, age)) / 0.128F; // distance travelled with air drag
			Vec3 p = pos.add(v.scale(drag)).add(0, -0.5 * gravity * age * age, 0);
			float t = age / own, s = size * (0.5F + 0.7F * rnd(seed, i * 7 + 3)) * (1 - t * t);
			int col = mix(hot, color, t * 2.2F);
			if (cell == STREAK || cell == SHARD) {
				Vec3 vel = v.scale(Math.pow(0.88, age)).add(0, -gravity * age, 0);
				double len = vel.length();
				if (len < 1.0E-4)
					continue;
				float reach = cell == SHARD ? s * 2.4F : Math.max(s * 1.5F, (float) len * 1.3F);
				c.ribbon(cell, p.subtract(vel.scale(reach / len)), p, s, s, alpha(col, 1 - t * 0.6F), alpha(col, 1 - t * 0.6F));
			} else {
				c.sprite(cell, p, s, rnd(seed, i) * 6 + age * 0.2F, 0, alpha(col, 1 - t * t));
			}
		}
	}

	private static void flash(FxCanvas c, Vec3 pos, float size, float life, float age, int seed, int color, int hot) {
		float t = age / life;
		if (t >= 1)
			return;
		c.sprite(GLOW, pos, size * (1.3F + t), 0, 0.05F, alpha(color, 0.75F * (1 - t)));
		c.sprite(STAR, pos, size * (0.6F + 0.6F * easeOut(t)), rnd(seed, 1) * 6, 0.1F, alpha(mix(hot, color, t), 1 - t * t));
		c.sprite(GLOW, pos, size * 0.45F * (1 - t), 0, 0.15F, alpha(0xFFFFFF, 1 - t));
	}

	private static void shockRing(FxCanvas c, Vec3 pos, Vec3 normal, float size, float life, float age, int color) {
		float t = age / life;
		if (t < 1)
			c.flat(RING, pos.add(normal.scale(0.03)), normal, size * easeOut(t), 0, alpha(color, 0.9F * (1 - t)));
	}

	/** Glowing arc of lightning that jumps to a new shape every tick. */
	private static void lightning(FxCanvas c, Vec3 from, Vec3 to, float width, float jitter, int shape, int color, float alpha) {
		lightning(c, from, to, Vec3.ZERO, width, jitter, 0, shape, color, alpha);
	}

	/**
	 * @param bow  how far the middle of the arc swings out, keeps several arcs to one target apart
	 * @param fade 1 = the arc dies out towards its end (it hit nothing)
	 */
	private static void lightning(FxCanvas c, Vec3 from, Vec3 to, Vec3 bow, float width, float jitter, float fade, int shape, int color, float alpha) {
		Vec3 dir = to.subtract(from);
		double length = dir.length();
		if (length < 0.05 || alpha <= 0.01F)
			return;
		Vec3 side = side(dir.scale(1 / length)), up = dir.scale(1 / length).cross(side);
		int n = Mth.clamp((int) (length * 1.1) + 3, 4, 26);
		float amount = (float) Math.min(jitter, length * 0.13);
		Vec3[] points = new Vec3[n + 1];
		points[0] = from;
		for (int i = 1; i <= n; i++) {
			float t = i / (float) n, envelope = Mth.sin(t * Mth.PI) * 0.75F + 0.25F;
			points[i] = from.add(dir.scale(t)).add(bow.scale(Mth.sin(t * Mth.PI)));
			if (i < n) {
				// slow bend + sharp zigzag
				double a = (Mth.sin(t * 7 + rnd(shape, 91) * 6) * 0.6 + (rnd(shape, i) - 0.5) * 1.5) * amount * envelope;
				double b = (Mth.cos(t * 6 + rnd(shape, 92) * 6) * 0.6 + (rnd(shape, i + 40) - 0.5) * 1.5) * amount * envelope;
				points[i] = points[i].add(side.scale(a)).add(up.scale(b));
			}
			if (i < n - 1 && rnd(shape, i + 120) < 0.22F) {
				// side branch
				float al = alpha * (1 - fade * t);
				Vec3 branch = points[i].add(dir.scale(1.0 / n)).add(rndDir(shape, i + 200).scale(0.35 + amount * 1.3));
				Vec3 half = points[i].lerp(branch, 0.5).add(rndDir(shape, i + 300).scale(0.12));
				c.strip(BOLT, new Vec3[]{points[i], half, branch}, width * 1.4F, color, al * 0.9F, 1);
			}
		}
		c.strip(BOLT, points, width * 4.2F, color, alpha * 0.55F, fade);
		c.strip(BOLT, points, width * 1.5F, mix(color, 0xFFFFFF, 0.35F), alpha, fade);
		c.strip(BOLT, points, width * 0.6F, 0xFFFFFF, alpha, fade);
	}

	// ---- messages ----

	static void handle(GunFxMessage m) {
		ClientLevel world = Minecraft.getInstance().level;
		if (world == null)
			return;
		switch (m.kind()) {
			case GunFxMessage.SHOT -> shot(world, m);
			case GunFxMessage.IMPACT -> impact(world, m);
			case GunFxMessage.ALT_SHOT -> ALT_SHOTS.put(m.entity(), alt(m));
			case GunFxMessage.BURST -> burst(m);
			case GunFxMessage.FIELD -> field(world, m);
			case GunFxMessage.TENDRIL -> tendril(world, m);
			case GunFxMessage.PORTAL_SHOT -> portalShot(m);
			case GunFxMessage.HYPNO -> hypno(world, m);
			case GunFxMessage.ARCS -> arcs(world, m);
			case GunFxMessage.POP -> pop(m.pos(), m.dir(), m.size(), FxStyle.byId(m.style()));
			case GunFxMessage.CHARGE -> charge(world, m);
			case GunFxMessage.DOME -> dome(m.pos(), m.size(), m.duration());
			default -> {
			}
		}
	}

	private static AltFire alt(GunFxMessage m) {
		return AltFire.values()[Math.floorMod(m.style(), AltFire.values().length)];
	}

	static FxStyle styleOf(AltFire alt) {
		return switch (alt) {
			case GLOB, GOOP_SUCK -> FxStyle.KENNY; // Gus' vacuum is green too
			case MULTI_GLOB -> FxStyle.MULTI_GLOB;
			case GOOP_STRIP -> FxStyle.GOOP_SUCK;
			case TIME_BUBBLE -> FxStyle.SWEEZY;
			case PORTAL -> FxStyle.PORTAL_SWEEZY;
			case POSSESSION -> FxStyle.CREATURE;
		};
	}

	private static void shot(ClientLevel world, GunFxMessage m) {
		if (!(world.getEntity(m.entity()) instanceof LivingEntity shooter))
			return;
		Minecraft mc = Minecraft.getInstance();
		FxStyle style = FxStyle.byId(m.style());
		float size = m.size();
		boolean onHand = shooter == mc.player && mc.options.getCameraType().isFirstPerson();
		if (onHand) {
			shotTime = now();
			shotSize = size;
			shotStyle = style;
			shotSeed = nextSeed * 31;
		}
		Vec3 pos = muzzle(shooter, style, partial());
		Vec3 dir = m.dir();
		add(12, (c, age, seed) -> {
			if (!onHand)
				muzzleFlash(c, pos, style, size, age, seed);
			switch (style.kind) {
				case GOOP -> bits(c, DROP, pos, dir, 0.5F, (int) (5 * size), 0.30F, 0.035F, 0.045F * size, 9, age, seed, style.color, style.hot);
				case SPARK -> {
					bits(c, STREAK, pos, dir, 0.55F, 9, 0.55F, 0.02F, 0.022F, 6, age, seed, style.color, style.hot);
					// smoke
					for (int i = 0; i < 3; i++) {
						float t = age / 12;
						c.sprite(PUFF, pos.add(dir.scale(0.15 + age * 0.05 * (i + 1))).add(0, age * 0.012, 0), 0.10F + 0.22F * easeOut(t), i + age * 0.05F, 0, alpha(mix(style.color, 0x6A5A60, 0.75F), 0.28F * (1 - t)));
					}
				}
				case CRYSTAL -> bits(c, SHARD, pos, dir, 0.7F, 2, 0.35F, 0.03F, 0.03F, 6, age, seed, style.color, style.hot);
				case CHILD -> bits(c, DROP, pos, dir, 0.7F, 6, 0.26F, 0.04F, 0.05F, 10, age, seed, style.color, style.hot);
				default -> {
				}
			}
		});
	}

	/** Drawn in the world for others and in hand space for yourself. */
	private static void muzzleFlash(FxCanvas c, Vec3 pos, FxStyle style, float size, float age, int seed) {
		switch (style.kind) {
			case GOOP -> {
				float t = age / 3.5F;
				if (t < 1) {
					c.sprite(GLOW, pos, 0.34F * size, 0, 0, alpha(style.color, 0.7F * (1 - t)));
					c.sprite(SPLAT + Mth.clamp((int) (t * 7), 0, 7), pos, 0.24F * size, rnd(seed, 1) * 6, 0.02F, alpha(style.color, 1));
					c.sprite(GLOW, pos, 0.13F * size * (1 - t), 0, 0.04F, alpha(style.hot, 1 - t));
				}
			}
			case SPARK -> {
				flash(c, pos, 0.36F * size, 3.2F, age, seed, style.color, style.hot);
				if (age < 2)
					c.sprite(STAR, pos, 0.55F * size, rnd(seed, 2) * 6 + 1, 0.12F, alpha(style.hot, 1 - age / 2));
			}
			case CRYSTAL -> {
				flash(c, pos, 0.17F * size, 2.2F, age, seed, style.color, style.hot);
				if (age < 2)
					c.sprite(RING, pos, 0.05F + 0.09F * age * size, 0, 0, alpha(style.color, 0.7F * (1 - age / 2)));
			}
			case CHILD -> {
				float t = age / 4;
				if (t < 1) {
					c.sprite(GLOW, pos, 0.36F * size, 0, 0, alpha(style.color, 0.6F * (1 - t)));
					c.sprite(SPLAT + Mth.clamp((int) (t * 7), 0, 7), pos, 0.28F * size, rnd(seed, 1) * 6, 0.02F, alpha(mix(style.color, style.hot, 0.25F), 1));
				}
			}
			case ZAP -> {
				flash(c, pos, 0.24F * size, 4, age, seed, style.color, 0xFFFFFF);
				if (age < 4)
					for (int i = 0; i < 4; i++)
						lightning(c, pos, pos.add(rndDir(seed + (int) (age * 1.5F), i).scale(0.22F * size)), 0.006F, 0.08F, seed + i * 17 + (int) (age * 1.5F), style.color, 1 - age / 4);
			}
		}
	}

	/** Muzzle flash on the player's own gun; drawn with the hand so it stays on the barrel. */
	@SubscribeEvent
	public static void onRenderHand(RenderHandEvent event) {
		Minecraft mc = Minecraft.getInstance();
		float age = now() - shotTime;
		if (event.getHand() != InteractionHand.MAIN_HAND || age < 0 || age > 5 || mc.player == null || FxStyle.of(event.getItemStack()) != shotStyle)
			return;
		GunSpec spec = GunSpec.get(event.getItemStack());
		int side = mc.player.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
		PoseStack poses = event.getPoseStack();
		poses.pushPose();
		// same motion as GunItemExtensions
		poses.translate(side * 0.56F, -0.52F, -0.72F);
		if (spec != null) {
			float kick = GunClientEvents.recoilAmount() * spec.recoil();
			poses.translate(0, 0, kick * 0.03F);
			poses.rotate(Axis.XP.rotationDegrees(kick * 2.5F));
		}
		Vec3 pos = new Vec3(side * shotStyle.muzzleX, shotStyle.muzzleY, shotStyle.muzzleZ);
		Vec3 eye = new Vec3(side * -0.56, 0.52, 0.72);
		FxStyle style = shotStyle;
		float size = shotSize;
		int seed = shotSeed;
		event.getSubmitNodeCollector().order(1).submitCustomGeometry(poses, FxCanvas.renderType(),
				(pose, buffer) -> muzzleFlash(new FxCanvas(pose, buffer, Vec3.ZERO, eye, new Quaternionf()), pos, style, size, age, seed));
		poses.popPose();
	}

	private static void impact(ClientLevel world, GunFxMessage m) {
		FxStyle style = FxStyle.byId(m.style());
		Vec3 pos = m.pos(), normal = m.dir().normalize();
		Vec3 back = m.points().isEmpty() ? normal : m.points().get(0);
		Entity target = m.duration() > 0 ? world.getEntity(m.duration() - 1) : null;
		Minecraft mc = Minecraft.getInstance();
		if (target != null && target == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson()) {
			// you were hit: the full effect would cover the screen, a few sparks in front of the eyes are enough
			Vec3 front = target.getEyePosition(partial()).add(target.getViewVector(partial()).scale(0.9)).add(0, -0.35, 0);
			add(8, (c, age, seed) -> bits(c, style.kind == FxStyle.Kind.CRYSTAL ? SHARD : style.kind == FxStyle.Kind.SPARK ? STREAK : DROP, front, UP, 1.3F, 5, 0.12F, 0.03F, 0.02F, 8, age, seed, style.color, style.hot));
			return;
		}
		BlockPos support = target == null ? BlockPos.containing(pos.subtract(normal.scale(0.05))) : null;
		if (m.size() > 0 && world.getEntity(m.entity()) instanceof LivingEntity shooter && style.kind != FxStyle.Kind.CHILD) {
			Vec3 from = muzzle(shooter, style, partial());
			add(2.5F, (c, age, seed) -> {
				float head = Math.min(1, (age + 0.6F) / 1.4F), tail = Math.max(0, (age - 0.5F) / 2);
				c.ribbon(STREAK, from.lerp(pos, tail), from.lerp(pos, head), 0.05F, 0.07F, alpha(style.color, 0), alpha(style.color, 1 - age / 2.5F));
			});
		}
		switch (style.kind) {
			case GOOP -> {
				add(14, (c, age, seed) -> {
					if (age < 8)
						c.sprite(SPLAT + (int) age, pos, 0.62F, rnd(seed, 1) * 6, 0.15F, alpha(style.color, 1));
					c.sprite(GLOW, pos, 0.9F, 0, 0.1F, alpha(style.color, 0.6F * fade(age / 6)));
					c.sprite(GLOW, pos, 0.3F, 0, 0.2F, alpha(style.hot, fade(age / 3)));
					shockRing(c, pos, normal, 0.6F, 5, age, style.color);
					bits(c, DROP, pos, normal, 0.95F, 12, 0.26F, 0.045F, 0.065F, 14, age, seed, style.color, style.hot);
				});
				if (support != null)
					decal(pos, normal, support, 0.42F, 90, style);
			}
			case SPARK -> {
				add(12, (c, age, seed) -> {
					flash(c, pos, 0.42F, 3.5F, age, seed, style.color, style.hot);
					bits(c, STREAK, pos, normal, 0.9F, 9, 0.5F, 0.05F, 0.02F, 12, age, seed, style.color, style.hot);
					float t = age / 12;
					c.sprite(PUFF, pos.add(normal.scale(0.1 + age * 0.03)), 0.12F + 0.2F * easeOut(t), rnd(seed, 3) * 6, 0, alpha(mix(style.color, 0x5A5058, 0.8F), 0.35F * (1 - t)));
				});
				if (support != null) // glowing hole that cools down
					add(34, support, (c, age, seed) -> c.flat(SCORCH, pos.add(normal.scale(0.012 + rnd(seed, 5) * 0.01)), normal, 0.17F, rnd(seed, 1) * 6, alpha(mix(style.hot, mix(style.color, 0x401010, 0.4F), age / 14), fade((age - 10) / 24))));
			}
			case CRYSTAL -> {
				add(9, (c, age, seed) -> {
					flash(c, pos, 0.24F, 3, age, seed, style.color, style.hot);
					bits(c, SHARD, pos, normal, 0.9F, 5, 0.24F, 0.05F, 0.035F, 9, age, seed, style.color, style.hot);
				});
				needle(pos, back, target, support, style);
			}
			case CHILD -> pop(pos, normal, 0.9F, style);
			default -> {
			}
		}
	}

	private static void decal(Vec3 pos, Vec3 normal, BlockPos support, float size, float life, FxStyle style) {
		add(life, support, (c, age, seed) -> {
			float grow = easeOut(age / 4), alpha = fade((age - life * 0.6F) / (life * 0.4F));
			Vec3 at = pos.add(normal.scale(0.012 + rnd(seed, 5) * 0.012));
			if (Math.abs(normal.y) < 0.5) // runs down walls
				at = at.add(0, -0.12 * easeOut(age / life), 0);
			c.flat(DECAL + (seed & 1), at, normal, size * grow * (0.8F + 0.4F * rnd(seed, 2)), rnd(seed, 1) * 6, alpha(mix(style.hot, style.color, 0.5F + age / 12), 0.92F * alpha));
		});
	}

	/** Crystals stay stuck in whatever they hit, glow for a moment and burst. */
	private static void needle(Vec3 pos, Vec3 back, @Nullable Entity target, @Nullable BlockPos support, FxStyle style) {
		float life = 46;
		Vec3 offset = target == null ? Vec3.ZERO : pos.subtract(target.position());
		float yaw = target instanceof LivingEntity living ? living.yBodyRot : 0;
		add(life, support, (c, age, seed) -> {
			Vec3 at = pos, dir = back;
			if (target != null) {
				if (target.isRemoved())
					return;
				float turn = target instanceof LivingEntity living ? (yaw - living.yBodyRot) * Mth.DEG_TO_RAD : 0;
				// the hit box is wider than the body, so push the crystal in a little
				at = target.getPosition(partial()).add(offset.multiply(0.7, 1, 0.7).yRot(turn));
				dir = back.yRot(turn);
			}
			float end = life - 5;
			if (age > end) {
				bits(c, SHARD, at, dir, 1, 4, 0.16F, 0.03F, 0.028F, 5, age - end, seed, style.color, style.hot);
				flash(c, at, 0.16F, 4, age - end, seed, style.color, style.hot);
				return;
			}
			dir = dir.add(rndDir(seed, 3).scale(0.25)).normalize();
			crystal(c, at.subtract(dir.scale(0.1)), at.add(dir.scale(0.34)), 0.085F, style, 0.95F);
			float pulse = 0.35F + 0.25F * Mth.sin(age * 0.5F + seed);
			c.sprite(GLOW, at.add(dir.scale(0.15)), 0.28F, 0, 0, alpha(style.color, pulse + 0.4F * fade(age / 4)));
		});
	}

	/** Two crossed shards, looks solid from every side. */
	static void crystal(FxCanvas c, Vec3 from, Vec3 tip, float width, FxStyle style, float alpha) {
		Vec3 axis = tip.subtract(from), mid = from.lerp(tip, 0.5), half = axis.scale(0.5);
		Vec3 s = side(axis.normalize()).scale(width * 2.6), t = axis.normalize().cross(s);
		int a = alpha(mix(style.color, style.hot, 0.25F), alpha), b = alpha(mix(style.color, 0xFFFFFF, 0.45F), alpha);
		c.plane(SHARD, mid, half, s, a);
		c.plane(SHARD, mid, half, t, b);
	}

	private static void pop(Vec3 pos, Vec3 normal, float size, FxStyle style) {
		add(12, (c, age, seed) -> {
			if (age < 8)
				c.sprite(SPLAT + (int) age, pos, 0.55F * size, rnd(seed, 1) * 6, 0.1F, alpha(mix(style.color, style.hot, 0.2F), 1));
			c.sprite(GLOW, pos, 0.7F * size, 0, 0.05F, alpha(style.color, 0.5F * fade(age / 6)));
			bits(c, DROP, pos, normal, 1.1F, (int) (4 + 6 * size), 0.2F * size, 0.045F, 0.06F * size, 12, age, seed, style.color, style.hot);
		});
	}

	// ---- abilities ----

	private static void burst(GunFxMessage m) {
		AltFire alt = alt(m);
		FxStyle style = styleOf(alt);
		Vec3 pos = m.pos();
		float r = m.size();
		if (alt == AltFire.POSSESSION) {
			pop(pos, UP, 1.3F, style);
			return;
		}
		add(26, (c, age, seed) -> {
			float grow = easeOut(age / 7);
			// goop shell blown outwards
			if (age < 11) {
				float a = fade(age / 11);
				c.sphere(CLOUD, pos, r * grow, 18, 10, seed + age * 0.02F, (n, rim) -> alpha(mix(style.color, style.hot, rim * 0.6F), a * (0.15F + 0.75F * rim * rim)));
			}
			flash(c, pos, r * 0.6F, 5, age, seed, style.color, style.hot);
			for (int i = 0; i < 3; i++) {
				float own = age - i * 1.3F;
				if (own >= 0 && own < 9)
					c.sprite(SPLAT + Mth.clamp((int) (own * 0.9F), 0, 7), pos.add(rndDir(seed, i).scale(0.5 * i)), r * (0.55F + 0.2F * i), rnd(seed, i) * 6, 0.4F, alpha(mix(style.color, style.hot, i * 0.15F), 0.95F));
			}
			shockRing(c, pos.add(0, 0.1, 0), UP, r * 1.35F, 10, age, style.hot);
			bits(c, DROP, pos, new Vec3(0, 0.7, 0), 1.2F, 34, 0.62F, 0.05F, 0.17F, 26, age, seed, style.color, style.hot);
			bits(c, BLOB, pos, new Vec3(0, 0.9, 0), 1.2F, 9, 0.5F, 0.05F, 0.30F, 24, age, seed + 5, style.color, style.hot);
		});
	}

	private static void field(ClientLevel world, GunFxMessage m) {
		AltFire alt = alt(m);
		Vec3 pos = m.pos();
		float r = m.size(), life = m.duration();
		switch (alt) {
			case GOOP_SUCK -> vacuum(world, m);
			case GOOP_STRIP -> goopCloud(pos, r, life);
			case TIME_BUBBLE -> timeBubble(pos, r, life);
			case PORTAL -> summoningPortal(pos, m.dir().normalize(), r, life);
			default -> {
			}
		}
	}

	/** Gus as a vacuum cleaner: a tornado lying on its side, wide end away from the gun, everything streams into the barrel. */
	private static void vacuum(ClientLevel world, GunFxMessage m) {
		if (!(world.getEntity(m.entity()) instanceof LivingEntity shooter))
			return;
		int green = 0x8BEA4A, pale = 0xE9FFD0, deep = 0x3C9A3A;
		float range = m.size() * 0.8F, life = m.duration();
		float[] stopped = {-1}; // age at which the shooter died or switched guns
		add(life + 6, (c, age, seed) -> {
			if (stopped[0] < 0 && (age >= life || shooter.isRemoved() || !shooter.isAlive() || AltFire.get(shooter.getMainHandItem()) != AltFire.GOOP_SUCK))
				stopped[0] = age;
			float s = easeOut(age / 5) * (stopped[0] < 0 ? 1 : fade((age - stopped[0]) / 6));
			if (s <= 0)
				return;
			float partial = partial();
			Vec3 mouth = muzzle(shooter, FxStyle.GUS, partial);
			Vec3 far = shooter.getEyePosition(partial).add(shooter.getViewVector(partial).scale(range));
			Vec3 axis = far.subtract(mouth).normalize(), side = side(axis), up = axis.cross(side);
			boolean own = shooter == Minecraft.getInstance().getCameraEntity() && Minecraft.getInstance().options.getCameraType().isFirstPerson();
			// air streaks: spiral inwards and get faster on the way
			for (int i = 0; i < 130; i++) {
				float t = (age * (0.045F + 0.03F * rnd(seed, i)) + rnd(seed, i + 100)) % 1;
				float f = t * t * 0.55F + t * 0.45F, g = Math.min(1, f + 0.05F + 0.05F * t);
				Vec3 a = stream(mouth, axis, side, up, range, f, seed, i), b = stream(mouth, axis, side, up, range, g, seed, i);
				float near = Mth.clamp((float) c.camera.distanceTo(b) / 2 - 0.35F, 0, 1);
				float al = Math.min(1, t * 4) * s * near * 0.8F;
				int col = i % 3 == 0 ? pale : i % 3 == 1 ? green : mix(green, pale, 0.5F);
				if (i % 11 == 0) // drops of goop that get dragged along
					c.sprite(BLOB, a, 0.10F * (1.2F - t), age * 0.3F + i, 0, alpha(green, al));
				else
					c.ribbon(STREAK, a, b, 0.015F, 0.05F * (1.3F - 0.7F * f), alpha(col, 0), alpha(col, al));
			}
			// whirling rings that run into the barrel and shrink
			for (int i = 0; i < 7; i++) {
				float t = (age / 13 + i / 7F) % 1, back = (1 - t) * (1 - t);
				float distance = 0.12F + range * 0.75F * back, radius = 0.07F + distance * 0.36F;
				float al = Mth.sin(t * Mth.PI) * s * (own ? 0.42F : 0.6F);
				if (!own) // somebody who is being sucked in looks through the rings, they must not fill the screen
					al *= Mth.clamp((float) c.camera.distanceTo(mouth.add(axis.scale(distance))) / (radius * 2.2F) - 0.6F, 0, 1);
				float turn = -age * 0.45F + i, cos = Mth.cos(turn) * radius, sin = Mth.sin(turn) * radius;
				c.plane(SPIRAL, mouth.add(axis.scale(distance)), side.scale(cos).add(up.scale(sin)), up.scale(cos).subtract(side.scale(sin)), alpha(mix(green, deep, back), al));
			}
			c.sprite(SPIRAL, mouth, 0.17F * s, -age * 0.8F, 0.03F, alpha(pale, 0.9F * s));
			c.sprite(GLOW, mouth, (0.26F + 0.05F * Mth.sin(age * 1.4F)) * s, 0, 0, alpha(green, 0.6F * s));
		});
	}

	/** Path of one air streak, t = 0 at the wide end, 1 in the barrel. */
	private static Vec3 stream(Vec3 mouth, Vec3 axis, Vec3 side, Vec3 up, float range, float t, int seed, int i) {
		float distance = range * (0.55F + 0.45F * rnd(seed, i + 200)) * (1 - t);
		float radius = distance * 0.5F * (0.25F + 0.75F * rnd(seed, i + 300)), turn = rnd(seed, i + 400) * Mth.TWO_PI - 5 * t;
		return mouth.add(axis.scale(distance)).add(side.scale(Mth.cos(turn) * radius)).add(up.scale(Mth.sin(turn) * radius));
	}

	private static void goopCloud(Vec3 pos, float radius, float life) {
		FxStyle style = FxStyle.GOOP_SUCK;
		int dark = 0x138A63;
		add(life, (c, age, seed) -> {
			float s = Math.min(easeOut(age / 7), Mth.clamp((life - age) / 12, 0, 1));
			for (int i = 0; i < 30; i++) {
				float a = rnd(seed, i) * Mth.TWO_PI + age * 0.03F * (i % 2 == 0 ? 1 : -0.6F), d = radius * 0.8F * Mth.sqrt(rnd(seed, i + 50)) * s;
				Vec3 p = pos.add(Mth.cos(a) * d, (rnd(seed, i + 100) - 0.35) * 2.0 + 0.15 * Mth.sin(age * 0.1F + i), Mth.sin(a) * d);
				c.sprite(CLOUD, p, (0.8F + 0.8F * rnd(seed, i + 150)) * s, i + age * 0.015F, 0, alpha(mix(dark, style.color, rnd(seed, i + 200)), 0.42F * s));
			}
			for (int i = 0; i < 16; i++) { // rising bubbles
				float t = (age * 0.03F + rnd(seed, i + 300)) % 1, a = rnd(seed, i + 320) * Mth.TWO_PI, d = radius * 0.75F * rnd(seed, i + 340);
				c.sprite(BUBBLE, pos.add(Mth.cos(a) * d, -0.8 + 2.4 * t, Mth.sin(a) * d), 0.10F + 0.10F * rnd(seed, i + 360), 0, 0, alpha(style.hot, s * Math.min(1, (1 - t) * 4)));
			}
			c.flat(RING, pos.add(0, -0.3, 0), UP, radius * easeOut(age / 9), 0, alpha(style.color, 0.8F * fade(age / 14)));
		});
	}

	/** Goop rope whips from the stripped enemy to the shooter. */
	private static void tendril(ClientLevel world, GunFxMessage m) {
		Entity owner = world.getEntity(m.entity());
		if (owner == null)
			return;
		FxStyle style = FxStyle.byId(m.style());
		Vec3 from = m.pos();
		pop(from, UP, 1.2F, style);
		add(16, (c, age, seed) -> {
			Vec3 to = owner instanceof LivingEntity living ? muzzle(living, style, partial()) : owner.getEyePosition(partial());
			Vec3 dir = to.subtract(from), side = side(dir.normalize());
			float head = easeOut(age / 6), tail = Mth.clamp((age - 5) / 10, 0, 1);
			Vec3 prev = null;
			int n = 18;
			for (int i = 0; i <= n; i++) {
				float t = Mth.lerp(i / (float) n, tail, head);
				Vec3 p = from.add(dir.scale(t)).add(side.scale(Mth.sin(t * 9 - age * 0.9F) * 0.28 * Mth.sin(t * Mth.PI))).add(0, 0.5 * Mth.sin(t * Mth.PI), 0);
				if (prev != null) {
					c.ribbon(BOLT, prev, p, 0.16F, 0.16F, alpha(style.color, 0.9F), alpha(style.color, 0.9F));
					c.ribbon(BOLT, prev, p, 0.05F, 0.05F, alpha(style.hot, 0.9F), alpha(style.hot, 0.9F));
				}
				if (i % 4 == 2)
					c.sprite(BLOB, p, 0.17F + 0.05F * Mth.sin(age + i), i, 0.1F, alpha(style.color, 1));
				prev = p;
			}
		});
	}

	private static void timeBubble(Vec3 pos, float radius, float life) {
		int violet = 0x8B3DFF, pink = 0xFF5CF0, blue = 0x5AA8FF;
		float end = life - 1;
		add(life + 12, (c, age, seed) -> {
			if (age >= end) { // pops
				float t = age - end;
				shockRing(c, pos, UP, radius * 1.5F, 10, t, pink);
				flash(c, pos, radius * 0.5F, 6, t, seed, pink, 0xFFFFFF);
				c.sphere(FILM, pos, radius * (1 + 0.25F * easeOut(t / 6)), 24, 14, 0, (n, rim) -> alpha(pink, 0.8F * rim * fade(t / 6)));
				for (int i = 0; i < 46; i++) {
					Vec3 d = rndDir(seed, i);
					float own = 7 + 5 * rnd(seed, i), f = t / own;
					if (f < 1) {
						Vec3 p = pos.add(d.scale(radius * (1 + 0.45 * easeOut(f)))).add(0, -0.02 * t * t, 0);
						c.ribbon(SHARD, p, p.add(d.scale(0.45 * (1 - f))), 0.10F, 0.10F, alpha(pink, 1 - f), alpha(0xFFE0FF, 1 - f));
					}
				}
				return;
			}
			// inflates with a little overshoot
			float r = radius * (age < 10 ? easeOut(age / 6) * (1 + 0.10F * Mth.sin(age / 10 * Mth.PI)) : 1 + 0.008F * Mth.sin(age * 0.25F));
			float strong = 1 + 0.5F * fade(age / 8);
			Vec3 toCamera = c.camera.subtract(pos).normalize();
			// two soft reflections, up left and down right as seen by the viewer
			Vec3 shine = toCamera.scale(0.75).add(c.up.scale(0.62)).subtract(c.right.scale(0.45)).normalize(), shine2 = toCamera.scale(0.8).subtract(c.up.scale(0.35)).add(c.right.scale(0.5)).normalize();
			boolean outside = c.camera.distanceTo(pos) > r * 1.05;
			c.sphere(FILM, pos, r, 44, 26, age * 0.006F, (n, rim) -> {
				float swirl = 0.5F + 0.5F * Mth.sin((float) (n.y * 4 + n.x * 3 + Mth.sin((float) n.z * 5 + age * 0.04F) * 1.4 + age * 0.05));
				int col = swirl < 0.5F ? mix(violet, pink, swirl * 2) : mix(pink, blue, swirl * 2 - 1);
				float gloss = outside ? (float) (Math.pow(Math.max(0, n.dot(shine)), 60) + 0.6 * Math.pow(Math.max(0, n.dot(shine2)), 160)) : 0;
				float edge = (float) Math.pow(rim, 2.4);
				return alpha(mix(col, 0xFFFFFF, edge * edge * 0.6F + gloss), strong * (0.07F + 0.90F * edge) + gloss * 0.8F);
			});
			// time ripples and slow dust inside
			for (int i = 0; i < 3; i++) {
				float t = (age / 34 + i / 3F) % 1;
				c.sprite(RING, pos, r * 0.85F * t, 0, 0, alpha(pink, 0.35F * (1 - t)));
			}
			for (int i = 0; i < 26; i++) {
				Vec3 p = pos.add(rndDir(seed, i).scale(r * 0.85 * Math.cbrt(rnd(seed, i + 90)))).add(0, 0.12 * Mth.sin(age * 0.05F + i), 0);
				c.sprite(SPARK, p, 0.07F + 0.09F * rnd(seed, i + 60), 0, 0, alpha(i % 2 == 0 ? 0xFFD9FF : 0xBFD8FF, 0.35F + 0.5F * Mth.abs(Mth.sin(age * 0.07F + i * 2))));
			}
		});
	}

	private static void summoningPortal(Vec3 pos, Vec3 aim, float radius, float life) {
		FxStyle style = FxStyle.PORTAL_SWEEZY;
		int pink = 0xFF62E8;
		Vec3 side = side(aim), up = side.cross(aim);
		add(life + 6, (c, age, seed) -> {
			float s = Math.min(easeOut(age / 9), Mth.clamp((life + 6 - age) / 6, 0, 1));
			float r = radius * s;
			c.sprite(GLOW, pos, r * 2.0F, 0, 0, alpha(style.color, 0.45F * s));
			// layers behind each other give the hole some depth
			for (int i = 0; i < 4; i++) {
				float k = 1 - i * 0.2F;
				c.flat(PORTAL, pos.add(aim.scale(-0.16 * i)), aim, r * k, age * (0.09F + 0.05F * i), alpha(mix(style.color, i == 3 ? 0xFFFFFF : pink, i * 0.25F), 0.9F * s));
			}
			// wobbling liquid edge
			int n = 30;
			Vec3 prev = null;
			for (int i = 0; i <= n; i++) {
				float a = Mth.TWO_PI * i / n, w = r * (1.02F + 0.035F * Mth.sin(a * 5 + age * 0.5F) + 0.025F * Mth.sin(a * 8 - age * 0.7F));
				Vec3 p = pos.add(side.scale(Mth.cos(a) * w)).add(up.scale(Mth.sin(a) * w));
				if (prev != null) {
					c.ribbon(BOLT, prev, p, 0.17F, 0.17F, alpha(style.color, 0.8F * s), alpha(style.color, 0.8F * s));
					c.ribbon(BOLT, prev, p, 0.055F, 0.055F, alpha(0xFFC8FF, s), alpha(0xFFC8FF, s));
				}
				prev = p;
			}
			for (int i = 0; i < 16; i++) { // sparks spiralling in
				float t = (age * 0.05F + rnd(seed, i)) % 1, a = rnd(seed, i + 30) * Mth.TWO_PI + t * 3, d = radius * (1.9F - 1.6F * t) * s;
				Vec3 p = pos.add(side.scale(Mth.cos(a) * d)).add(up.scale(Mth.sin(a) * d)).add(aim.scale(0.5 * (1 - t)));
				c.sprite(SPARK, p, 0.10F * (1 - t * 0.5F), 0, 0, alpha(i % 2 == 0 ? pink : style.hot, Math.min(1, t * 4) * s));
			}
		});
	}

	private static void portalShot(GunFxMessage m) {
		FxStyle style = FxStyle.byId(m.style());
		Vec3 pos = m.pos(), dir = m.dir();
		add(12, (c, age, seed) -> {
			flash(c, pos.add(dir.scale(0.2)), 0.9F, 5, age, seed, style.color, 0xFFE0FF);
			for (int i = 0; i < 3; i++) {
				float own = age - i * 1.5F;
				if (own > 0)
					shockRing(c, pos.add(dir.scale(0.3 + own * 0.22)), dir, 0.9F - 0.2F * i, 7, own, 0xFF8CF0);
			}
			bits(c, SHARD, pos, dir, 0.6F, 10, 0.5F, 0.02F, 0.05F, 11, age, seed, style.color, style.hot);
		});
	}

	/** Mind controlled enemy: hypnotic rings around the body, a spinning spiral over the head. */
	private static void hypno(ClientLevel world, GunFxMessage m) {
		Entity target = world.getEntity(m.entity());
		if (target == null)
			return;
		int blue = 0x35B8FF, orange = 0xFFA02E;
		float life = m.duration();
		add(life, (c, age, seed) -> {
			if (target.isRemoved() || !target.isAlive())
				return;
			float s = Math.min(easeOut(age / 6), Mth.clamp((life - age) / 8, 0, 1)), w = target.getBbWidth() * 0.5F + 0.35F, h = target.getBbHeight();
			Vec3 feet = target.getPosition(partial());
			Vec3 head = feet.add(0, h + 0.55 + 0.06 * Mth.sin(age * 0.2F), 0);
			c.sprite(GLOW, head, 0.75F * s, 0, 0, alpha(orange, 0.55F * s));
			c.sprite(HYPNO, head, 0.40F * s, age * 0.28F, 0.05F, alpha(orange, 0.95F * s));
			c.sprite(RING, head, 0.46F * s, 0, 0.06F, alpha(0xFFE2B0, s));
			for (int i = 0; i < 3; i++) {
				float t = (age / 26 + i / 3F) % 1;
				c.flat(RING, feet.add(0, h * t, 0), UP, w * (1.25F - 0.25F * t) * s, 0, alpha(mix(blue, orange, t), 0.9F * Mth.sin(t * Mth.PI) * s));
			}
		});
	}

	/** Lezduit: always 3 to 4 separate white arcs; few targets get several each. */
	private static void arcs(ClientLevel world, GunFxMessage m) {
		if (!(world.getEntity(m.entity()) instanceof LivingEntity shooter) || m.points().isEmpty())
			return;
		FxStyle style = FxStyle.byId(m.style());
		List<Vec3> points = m.points();
		int hits = m.duration(), count = points.size(), arcs = Math.max(count, count == 3 ? 3 : 4);
		// many targets: thinner arcs and smaller flashes, or shader packs with bloom turn the screen white
		float calm = Mth.clamp(4F / count, 0.3F, 1);
		int crawl = count > 5 ? 1 : 3;
		add(6, (c, age, seed) -> {
			float a = age < 3.5F ? 1 : fade((age - 3.5F) / 2.5F);
			int shape = seed + (int) age * 101; // new zigzag every tick
			Vec3 from = muzzle(shooter, style, partial());
			for (int i = 0; i < arcs; i++) {
				Vec3 to = points.get(i % count), dir = to.subtract(from);
				double length = dir.length();
				if (length < 0.05)
					continue;
				Vec3 side = side(dir.scale(1 / length)), up = dir.scale(1 / length).cross(side);
				// every arc swings out to its own side
				float angle = Mth.TWO_PI * i / arcs + 0.6F + (rnd(seed, i + 700) - 0.5F) * 0.9F;
				double swing = Math.min(1.5, length * 0.11) * (0.65 + 0.5 * rnd(seed, i + 720)) * (arcs > count ? 1 : 0.45);
				Vec3 bow = side.scale(Mth.cos(angle) * swing).add(up.scale(Mth.sin(angle) * swing));
				Vec3 end = i < count ? to : to.add(rndDir(seed, i + 740).multiply(0.3, 0.6, 0.3));
				boolean missed = i < 32 && (hits >> i % count & 1) == 0;
				lightning(c, from, end, bow, 0.026F * (0.5F + 0.5F * calm), 0.24F, missed ? 1 : 0, shape + i * 977, style.color, a * (0.5F + 0.5F * calm));
			}
			for (int i = 0; i < count; i++) {
				if (i < 32 && (hits >> i & 1) == 0)
					continue;
				Vec3 to = points.get(i);
				int own = shape + i * 977;
				flash(c, to, 0.42F * (0.4F + 0.6F * calm), 4, age, seed + i, style.color, 0xFFFFFF);
				for (int k = 0; k < crawl; k++) { // crawls over the target
					Vec3 p = to.add(rndDir(own, k).scale(0.65)), q = to.add(rndDir(own, k + 9).multiply(0.7, 1.0, 0.7));
					lightning(c, p, q, 0.012F, 0.3F, own + k * 7, style.color, a);
				}
				bits(c, STREAK, to, UP, 1.4F, 6, 0.34F, 0.04F, 0.015F, 6, age, seed + i * 3, style.color, 0xFFFFFF);
			}
		});
	}

	/** Blue shimmering dome: swells out of the ground, holds while the cartel arrives inside, then bursts. */
	private static void dome(Vec3 pos, float radius, float life) {
		int blue = 0x2E8CFF, cyan = 0x7FE8FF;
		float end = life - 10;
		add(life, (c, age, seed) -> {
			float grow = easeOut(age / 20), out = Mth.clamp((age - end) / 10, 0, 1), a = 1 - out;
			float r = radius * grow * (1 + 0.3F * out);
			if (r <= 0.05F)
				return;
			c.sphere(FILM, pos, r, 40, 24, age * 0.012F, (n, rim) -> {
				if (n.y < -0.05)
					return alpha(blue, 0);
				float swirl = 0.5F + 0.5F * Mth.sin((float) (n.y * 7 - age * 0.25F + Mth.sin((float) (n.x * 4 + n.z * 4) + age * 0.08F)));
				return alpha(mix(blue, cyan, Math.max(swirl * 0.6F, rim * rim)), a * (0.16F + 0.24F * swirl + 0.6F * rim * rim));
			});
			c.flat(RING, pos.add(0, 0.06, 0), UP, r * 1.08F, age * 0.03F, alpha(cyan, 0.9F * a));
			c.sprite(GLOW, pos.add(0, 0.5, 0), r * 1.5F, 0, 0, alpha(blue, 0.35F * a));
			for (int i = 0; i < 40; i++) { // glitter running up the shell
				float t = (age * 0.025F + rnd(seed, i)) % 1, turn = rnd(seed, i + 50) * Mth.TWO_PI, up = t * Mth.HALF_PI;
				Vec3 p = pos.add(Mth.cos(turn) * Mth.cos(up) * r, Mth.sin(up) * r, Mth.sin(turn) * Mth.cos(up) * r);
				c.sprite(i % 4 == 0 ? STAR : SPARK, p, 0.08F + 0.08F * rnd(seed, i + 90), 0, 0.05F, alpha(i % 2 == 0 ? 0xFFFFFF : cyan, a * Mth.sin(t * Mth.PI)));
			}
			if (age >= end) {
				flash(c, pos.add(0, 1, 0), radius * 0.5F, 6, age - end, seed, blue, 0xFFFFFF);
				shockRing(c, pos.add(0, 0.1, 0), UP, radius * 1.7F, 10, age - end, cyan);
			}
		});
	}

	private static void charge(ClientLevel world, GunFxMessage m) {
		if (!(world.getEntity(m.entity()) instanceof LivingEntity shooter))
			return;
		FxStyle style = styleOf(alt(m));
		add(16, (c, age, seed) -> {
			Vec3 pos = muzzle(shooter, style, partial());
			float t = age / 16;
			c.sprite(GLOW, pos, 1.3F * (1 - t * 0.5F), 0, 0.1F, alpha(style.color, 0.9F * (1 - t)));
			for (int i = 0; i < 2; i++)
				c.sprite(RING, pos, 1.6F * fade((age - i * 4) / 10), 0, 0, alpha(style.hot, 0.8F * Mth.clamp((age - i * 4) / 6, 0, 1) * (1 - t)));
			flash(c, pos, 0.7F, 8, age, seed, style.color, style.hot);
		});
	}
}
