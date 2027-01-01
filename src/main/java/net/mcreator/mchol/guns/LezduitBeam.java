package net.mcreator.mchol.guns;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;

import net.mcreator.mchol.guns.fx.GunFx;
import net.mcreator.mchol.bounty.BountyEntities;

import java.util.Comparator;
import java.util.List;
import java.util.ArrayList;

/**
 * Lezduit, the broken talking gun. While the trigger is held he fires a lightning storm for up to 5 seconds (the "magazine",
 * see GunSpec): every shot throws white lightning (never fewer than ARCS arcs) at EVERY mob on the player's screen at once, drawn by the client (guns/fx/GunFxClient), sometimes
 * with a harmless bolt from the sky on top. When the charge is used up the long recharge (GunSpec reload) starts.
 */
public class LezduitBeam {
	/** How far the storm reaches, in blocks. */
	private static final double RANGE = 40;
	/**
	 * Cosine of the largest angle between the look direction and a mob that still counts as "on screen".
	 * 0.55 ≈ 57°, which covers the corners of a 16:9 screen at the default 70° FOV.
	 */
	private static final double VIEW_COS = 0.55;
	/** Most mobs hit by one shot (keeps the particle count sane). */
	private static final int MAX_TARGETS = 20;
	/** Arcs that leave the gun when there is nothing to hit. With 1-3 targets the client spreads as many over them (GunFxClient). */
	private static final int ARCS = 4;
	/** How far these arcs stray from the crosshair. */
	private static final double STRAY = 0.3;
	/** Ticks between two thunder sounds while firing. */
	private static final int THUNDER_INTERVAL = 16;

	/** True while the storm is dealing damage (server thread only), so GunHandler shortens the hurt cooldown. */
	static boolean HURTING;

	public static void fire(ServerPlayer player, GunSpec spec, Vec3 look, long now) {
		if (!(player.level() instanceof ServerLevel level))
			return;
		Vec3 eye = player.getEyePosition();
		List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(RANGE), e -> isTarget(e, player) && onScreen(e, eye, look));
		targets.sort(Comparator.comparingDouble(e -> e.distanceToSqr(player)));

		if (targets.isEmpty()) {
			// nothing to hit: the arc goes where the player is looking
			Vec3 side = Math.abs(look.y) > 0.95 ? new Vec3(1, 0, 0) : look.cross(new Vec3(0, 1, 0)).normalize(), up = side.cross(look);
			List<Vec3> points = new ArrayList<>();
			int hits = 0;
			double turn = level.getRandom().nextDouble() * Math.PI;
			for (int i = 0; i < ARCS; i++) {
				double angle = turn + (i + 0.6 * level.getRandom().nextDouble()) * 2 * Math.PI / ARCS, stray = STRAY * (0.4 + 0.6 * level.getRandom().nextDouble());
				Vec3 direction = look.add(side.scale(Math.cos(angle) * stray)).add(up.scale(Math.sin(angle) * stray * 0.7)).normalize();
				HitResult hit = level.clip(new ClipContext(eye, eye.add(direction.scale(RANGE * 0.4)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
				points.add(hit.getLocation());
				if (hit.getType() != HitResult.Type.MISS)
					hits |= 1 << i;
			}
			GunFx.arcs(player, points, hits);
		} else {
			List<Vec3> points = new ArrayList<>();
			for (int i = 0; i < targets.size() && i < MAX_TARGETS; i++) {
				LivingEntity target = targets.get(i);
				Vec3 to = target.getBoundingBox().getCenter();
				points.add(to);
				hurt(level, player, target, spec.damage());
			}
			GunFx.arcs(player, points, -1);
		}

		var sound = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(spec.sound()));
		if (sound != null)
			level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 0.5f, 1.6f + level.getRandom().nextFloat() * 0.3f);
		if (now % THUNDER_INTERVAL < spec.fireInterval())
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.5f, 1.4f + level.getRandom().nextFloat() * 0.2f);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.5f, 1.6f);
	}

	private static void hurt(ServerLevel level, ServerPlayer player, LivingEntity target, double damage) {
		HURTING = true;
		try {
			target.hurtServer(level, level.damageSources().indirectMagic(player, player), (float) damage);
		} finally {
			HURTING = false;
		}
		if (!target.isAlive())
			LezduitVoice.onKill(player);
	}

	/** Every mob, except villagers, the shopkeepers and the player's own pets. Never players. */
	private static boolean isTarget(LivingEntity e, Player player) {
		if (!(e instanceof Mob) || !e.isAlive() || e.isSpectator() || e.isInvulnerable())
			return false;
		if (e instanceof AbstractVillager || BountyEntities.of(e) instanceof BountyEntities kind && kind.isShopkeeper())
			return false;
		return !(e instanceof OwnableEntity pet && pet.getOwner() == player);
	}

	/** In front of the player, inside the view cone and not behind a wall. */
	private static boolean onScreen(LivingEntity e, Vec3 eye, Vec3 look) {
		Vec3 to = e.getBoundingBox().getCenter().subtract(eye);
		double dist = to.length();
		if (dist > RANGE || dist < 1.0E-3)
			return dist < 1.0E-3;
		if (to.scale(1 / dist).dot(look) < VIEW_COS)
			return false;
		// line of sight from the eyes to the mob's centre or head
		return e.level().clip(new ClipContext(eye, e.getBoundingBox().getCenter(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e)).getType() == HitResult.Type.MISS
				|| e.level().clip(new ClipContext(eye, e.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e)).getType() == HitResult.Type.MISS;
	}

	/** Lezduit in someone's hand, no matter if he was registered yet (MCreator adds the item on "Regenerate code"). */
	public static boolean isLezduit(Entity holder) {
		return holder instanceof LivingEntity living && BuiltInRegistries.ITEM.getKey(living.getMainHandItem().getItem()).equals(Identifier.fromNamespaceAndPath("mchol", "lezduit"));
	}
}
