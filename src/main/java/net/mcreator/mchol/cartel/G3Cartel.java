package net.mcreator.mchol.cartel;

import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.Difficulty;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;

import net.mcreator.mchol.merk.MerkGuns;
import net.mcreator.mchol.init.McholModItems;
import net.mcreator.mchol.guns.GunSpec;
import net.mcreator.mchol.guns.GunHandler;
import net.mcreator.mchol.entity.GlobEntity;
import net.mcreator.mchol.McholMod;

import javax.annotation.Nullable;

import java.util.function.Supplier;

/**
 * G3 Cartel enemies (MCreator elements G3Goon and G3Heavy), referred to by registry id so this keeps compiling
 * whatever MCreator regenerates. The Goon shoots like Kenny, the Heavy fires a shotgun blast from its cannon and
 * punches at close range. Natural spawns come from the biome modifiers in the built-in pack (packs/zephyr_trades).
 */
@EventBusSubscriber
public class G3Cartel {
	private static final double PUNCH_RANGE = 1.5;
	private static final float EXTRA_INACCURACY = 2.0f;

	private enum Member {
		GOON("g_3_goon", () -> McholModItems.KENNY.get(), 0.75), HEAVY("g_3_heavy", () -> McholModItems.GUS.get(), 0.6);

		final Identifier id;
		/** Held only to drive the shot and impact effects: the model has its own gun, nothing is drawn or dropped. */
		final Supplier<Item> gun;
		final double damageScale;

		Member(String path, Supplier<Item> gun, double damageScale) {
			this.id = Identifier.fromNamespaceAndPath(McholMod.MODID, path);
			this.gun = gun;
			this.damageScale = damageScale;
		}

		@Nullable
		static Member of(@Nullable Entity entity) {
			if (entity != null)
				for (Member member : values())
					if (BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).equals(member.id))
						return member;
			return null;
		}
	}

	@SubscribeEvent
	public static void onEntityJoin(EntityJoinLevelEvent event) {
		if (!(event.getLevel() instanceof ServerLevel level))
			return;
		if (event.getEntity() instanceof Mob mob && Member.of(mob) instanceof Member member) {
			mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(member.gun.get()));
			mob.setDropChance(EquipmentSlot.MAINHAND, 0);
		} else if (event.getEntity() instanceof GlobEntity glob && !glob.entityTags().contains(GunHandler.PROJECTILE_TAG) && glob.getOwner() instanceof Mob owner
				&& Member.of(owner) instanceof Member member) {
			// the generated performRangedAttack fires a plain glob: replace it
			event.setCanceled(true);
			LivingEntity target = owner.getTarget();
			if (member == Member.HEAVY && target != null && owner.distanceTo(target) - owner.getBbWidth() / 2 - target.getBbWidth() / 2 < PUNCH_RANGE) {
				owner.doHurtTarget(level, target);
				return;
			}
			GunSpec spec = GunSpec.get(owner.getMainHandItem());
			if (spec != null)
				MerkGuns.fireHeldGun(owner, spec, glob.getDeltaMovement(), member.damageScale, EXTRA_INACCURACY, 1);
		}
	}

	/** Cartel members neither hurt each other with stray shots nor turn on one another. */
	@SubscribeEvent
	public static void onIncomingDamage(LivingIncomingDamageEvent event) {
		if (Member.of(event.getEntity()) != null && Member.of(event.getSource().getEntity()) != null)
			event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onChangeTarget(LivingChangeTargetEvent event) {
		if (Member.of(event.getEntity()) != null && Member.of(event.getNewAboutToBeSetTarget()) != null)
			event.setCanceled(true);
	}

	/** Like Merks: outside the overworld they also spawn in daylight. */
	@SubscribeEvent
	public static void onSpawnPositionCheck(MobSpawnEvent.PositionCheck event) {
		Mob mob = event.getEntity();
		if (Member.of(mob) != null && event.getLevel().getLevel().dimension() != Level.OVERWORLD && mob.checkSpawnObstruction(event.getLevel()))
			event.setResult(MobSpawnEvent.PositionCheck.Result.SUCCEED);
	}

	@EventBusSubscriber
	public static class ModEvents {
		@SuppressWarnings("unchecked")
		@SubscribeEvent
		public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
			for (Member member : Member.values())
				BuiltInRegistries.ENTITY_TYPE.getOptional(member.id).ifPresent(type -> event.register((EntityType<Mob>) type, SpawnPlacementTypes.ON_GROUND,
						Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (t, level, reason, pos, random) -> level.getDifficulty() != Difficulty.PEACEFUL
								&& Mob.checkMobSpawnRules(t, level, reason, pos, random), RegisterSpawnPlacementsEvent.Operation.REPLACE));
		}
	}
}
