package net.mcreator.mchol.bounty;

import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

import java.util.EnumSet;

/**
 * Gene and Mr. Keeps: right click opens their shop. They can't be hurt (only /kill removes them) and one of each
 * is placed in every newly generated Zephyr village (mchol:zephyr_village, see ZephyrVillagers), not in overworld villages.
 */
@EventBusSubscriber
public class NpcShops {
	private static final double WALK_SPEED = 0.22, CUSTOMER_RANGE = 3.5;
	private static final int HOME_RADIUS = 16;

	@SubscribeEvent
	public static void onEntityJoin(EntityJoinLevelEvent event) {
		if (!event.getLevel().isClientSide() && event.getEntity() instanceof Mob mob && BountyEntities.of(mob) instanceof BountyEntities kind && kind.isShopkeeper()) {
			mob.setPermanentlyInvulnerable(true);
			mob.setPersistenceRequired();
			if (mob instanceof PathfinderMob walker)
				letWalk(walker);
		}
	}

	/** The generated entities stand still; they stroll around the place where they first appeared. */
	private static void letWalk(PathfinderMob mob) {
		mob.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(WALK_SPEED);
		if (!mob.hasHome())
			mob.setHomeTo(mob.blockPosition(), HOME_RADIUS);
		// stands still for a customer
		mob.goalSelector.addGoal(0, new Goal() {
			{
				setFlags(EnumSet.of(Goal.Flag.MOVE));
			}

			@Override
			public boolean canUse() {
				return mob.level().getNearestPlayer(mob, CUSTOMER_RANGE) != null;
			}

			@Override
			public void start() {
				mob.getNavigation().stop();
			}
		});
		mob.goalSelector.addGoal(1, new MoveTowardsRestrictionGoal(mob, 1));
		mob.goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(mob, 1, 0));
	}

	@SubscribeEvent
	public static void onInteract(PlayerInteractEvent.EntityInteract event) {
		if (!(event.getTarget() instanceof Mob keeper) || !(BountyEntities.of(keeper) instanceof BountyEntities kind) || !kind.isShopkeeper())
			return;
		Player player = event.getEntity();
		// sneaking keeps vanilla behaviour (name tags, leads, ...)
		if (player.isSecondaryUseActive())
			return;
		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.SUCCESS);
		if (event.getHand() != InteractionHand.MAIN_HAND || player.level().isClientSide())
			return;
		NpcShop shop = new NpcShop(keeper, player, kind);
		if (shop.getOffers().isEmpty())
			return;
		keeper.getLookControl().setLookAt(player);
		shop.openTradingScreen(player, keeper.getDisplayName(), 0);
	}

	/** Called by ZephyrVillagers when a new Zephyr village has generated. */
	public static void spawnInVillage(ServerLevel level, BlockPos center) {
		spawn(level, center.offset(4, 0, 1), BountyEntities.GENE);
		spawn(level, center.offset(-4, 0, -1), BountyEntities.MR_KEEPS);
	}

	private static void spawn(ServerLevel level, BlockPos near, BountyEntities kind) {
		EntityType<?> type = kind.type();
		if (type == null)
			return;
		Entity entity = type.create(level, EntitySpawnReason.STRUCTURE);
		if (entity == null)
			return;
		BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, near);
		entity.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.getRandom().nextFloat() * 360, 0);
		if (entity instanceof Mob mob)
			mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
		level.addFreshEntity(entity);
	}
}
