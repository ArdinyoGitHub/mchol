package net.mcreator.mchol.guns.fx;

import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;

import net.mcreator.mchol.guns.GunHandler;
import net.mcreator.mchol.guns.AltFire;

import javax.annotation.Nullable;

import java.util.List;

/** Server side: tells nearby clients which gun effect to draw. */
@EventBusSubscriber
public class GunFx {
	private static final double RANGE = 96;

	private static void send(Entity source, int kind, int style, int entity, Vec3 pos, Vec3 dir, float size, int duration, List<Vec3> points) {
		if (source.level() instanceof ServerLevel level)
			send(level, kind, style, entity, pos, dir, size, duration, points);
	}

	private static void send(ServerLevel level, int kind, int style, int entity, Vec3 pos, Vec3 dir, float size, int duration, List<Vec3> points) {
		PacketDistributor.sendToPlayersNear(level, null, pos.x, pos.y, pos.z, RANGE, new GunFxMessage(kind, style, entity, pos, dir, size, duration, points));
	}

	/** Muzzle flash of the gun in the shooter's main hand. */
	public static void shot(LivingEntity shooter, Vec3 direction, boolean alt) {
		FxStyle style = FxStyle.of(shooter.getMainHandItem());
		if (style != null)
			send(shooter, GunFxMessage.SHOT, style.ordinal(), shooter.getId(), shooter.getEyePosition(), direction.normalize(), alt ? 1.7f : 1, 0, List.of());
	}

	public static void altShot(Entity projectile, AltFire alt) {
		send(projectile, GunFxMessage.ALT_SHOT, alt.ordinal(), projectile.getId(), projectile.position(), Vec3.ZERO, 0, 0, List.of());
	}

	/** One-time ability effect: the glob explosion, or the possession hit. */
	public static void burst(ServerLevel level, AltFire alt, Vec3 pos, double radius) {
		send(level, GunFxMessage.BURST, alt.ordinal(), -1, pos, Vec3.ZERO, (float) radius, 0, List.of());
	}

	public static void field(ServerLevel level, AltFire alt, Vec3 center, Vec3 aim, double radius, int duration) {
		send(level, GunFxMessage.FIELD, alt.ordinal(), -1, center, aim, (float) radius, duration, List.of());
	}

	/** Gus: air streams into the barrel of the shooter for the whole duration. */
	public static void vacuum(LivingEntity shooter, double range, int duration) {
		send(shooter, GunFxMessage.FIELD, AltFire.GOOP_SUCK.ordinal(), shooter.getId(), shooter.getEyePosition(), Vec3.ZERO, (float) range, duration, List.of());
	}

	/** Goop Suck Gus: goop flies from the enemy to the shooter. */
	public static void tendril(LivingEntity target, LivingEntity owner) {
		send(target, GunFxMessage.TENDRIL, FxStyle.GOOP_SUCK.ordinal(), owner.getId(), target.getBoundingBox().getCenter(), Vec3.ZERO, 1, 0, List.of());
	}

	public static void portalShot(ServerLevel level, Vec3 center, Vec3 direction) {
		send(level, GunFxMessage.PORTAL_SHOT, FxStyle.PORTAL_SWEEZY.ordinal(), -1, center, direction.normalize(), 1, 0, List.of());
	}

	public static void hypno(LivingEntity target, int duration) {
		send(target, GunFxMessage.HYPNO, FxStyle.CREATURE.ordinal(), target.getId(), target.position(), Vec3.ZERO, 1, duration, List.of());
	}

	/** Lezduit: lightning arcs from the gun to every point. Bit i of hits = point i is a hit and not just the end of the range. */
	public static void arcs(LivingEntity shooter, List<Vec3> targets, int hits) {
		send(shooter, GunFxMessage.ARCS, FxStyle.LEZDUIT.ordinal(), shooter.getId(), shooter.getEyePosition(), shooter.getLookAngle(), 1, hits, targets);
	}

	/** A small goop pop (Creature's children biting and dying). */
	public static void pop(Entity entity, float size) {
		send(entity, GunFxMessage.POP, FxStyle.CREATURE.ordinal(), -1, entity.position().add(0, 0.3, 0), new Vec3(0, 1, 0), size, 0, List.of());
	}

	/** Warning before a boss uses its ability. */
	public static void charge(LivingEntity shooter, AltFire alt) {
		send(shooter, GunFxMessage.CHARGE, alt.ordinal(), shooter.getId(), shooter.getEyePosition(), Vec3.ZERO, 1, 0, List.of());
	}

	/** G3 Cartel arrival: a blue dome rises from the ground at pos. */
	public static void dome(ServerLevel level, Vec3 pos, double radius, int duration) {
		send(level, GunFxMessage.DOME, 0, -1, pos, Vec3.ZERO, (float) radius, duration, List.of());
	}

	/** Runs before the handlers that cancel the impact (Creature's children), abilities have their own effects. */
	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onImpact(ProjectileImpactEvent event) {
		Projectile projectile = event.getProjectile();
		HitResult hit = event.getRayTraceResult();
		if (!(projectile.level() instanceof ServerLevel level) || hit.getType() == HitResult.Type.MISS || !projectile.entityTags().contains(GunHandler.PROJECTILE_TAG) || AltFire.isAlt(projectile))
			return;
		Entity owner = projectile.getOwner();
		Entity target = hit instanceof EntityHitResult entityHit ? entityHit.getEntity() : null;
		if (target != null && target == owner)
			return;
		FxStyle style = styleOf(projectile, owner);
		if (style == null)
			return;
		Vec3 back = projectile.getDeltaMovement().normalize().scale(-1);
		Vec3 normal = hit instanceof BlockHitResult blockHit ? blockHit.getDirection().getUnitVec3() : back;
		// shots that hit something right away are gone before the client ever draws them
		boolean tracer = projectile.tickCount <= 2;
		send(level, GunFxMessage.IMPACT, style.ordinal(), owner == null ? -1 : owner.getId(), hit.getLocation(), normal, tracer ? 1 : 0, target == null ? 0 : target.getId() + 1, List.of(back));
	}

	/** Goop Suck Gus and Portal Sweezy share their projectile with the normal gun, so the shooter's hand decides. */
	@Nullable
	public static FxStyle styleOf(Entity projectile, @Nullable Entity owner) {
		FxStyle base = switch (net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(projectile.getType()).getPath()) {
			case "glob" -> FxStyle.KENNY;
			case "glob_2", "glob_3" -> FxStyle.MULTI_GLOB;
			case "gus_glob" -> FxStyle.GUS;
			case "crystal" -> FxStyle.SWEEZY;
			case "creature_children" -> FxStyle.CREATURE;
			default -> null;
		};
		FxStyle held = owner instanceof LivingEntity living ? FxStyle.of(living.getMainHandItem()) : null;
		return base != null && held != null && held.kind == base.kind ? held : base;
	}
}
