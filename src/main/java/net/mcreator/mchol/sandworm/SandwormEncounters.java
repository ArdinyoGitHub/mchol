package net.mcreator.mchol.sandworm;

import org.jspecify.annotations.Nullable;

import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.Difficulty;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;

import net.mcreator.mchol.McholMod;

import java.util.WeakHashMap;
import java.util.Map;

/**
 * Sandworms in Port Terenne. Until a player has beaten one, the first worm to meet them is the boss (it comes back
 * if the player dies or runs away). Afterwards worms only peek out of the sand now and then.
 */
@EventBusSubscriber
public class SandwormEncounters {
	private static final ResourceKey<Level> PORT_TERENNE = ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath(McholMod.MODID, "port_terenne"));
	private static final String BEATEN_KEY = "mchol_sandworm_beaten";
	/** Time on the surface before the boss shows up, and before it tries again after a lost fight. */
	private static final int BOSS_DELAY = 400, BOSS_RETRY = 1200;
	private static final int PEEK_MIN = 2400, PEEK_SPREAD = 3600;

	/** Ticks left until the next worm for each player; not saved, so it starts over after a restart. */
	private static final Map<ServerPlayer, Integer> TIMERS = new WeakHashMap<>();

	@SubscribeEvent
	public static void onPlayerTick(PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0)
			return;
		ServerLevel level = player.level();
		if (level.dimension() != PORT_TERENNE || player.isSpectator() || !player.isAlive() || level.getDifficulty() == Difficulty.PEACEFUL)
			return;
		BlockPos pos = player.blockPosition();
		// only out in the open, not in caves or buildings
		if (pos.getY() < level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()) - 2)
			return;
		boolean beaten = player.getPersistentData().getBooleanOr(BEATEN_KEY, false);
		int left = TIMERS.computeIfAbsent(player, p -> beaten ? nextPeek(p) : BOSS_DELAY) - 20;
		if (left > 0 || !level.getEntitiesOfClass(SandwormEntity.class, new AABB(pos).inflate(96)).isEmpty()) {
			TIMERS.put(player, Math.max(left, 0));
			return;
		}
		Vec3 spot = findSpot(level, player.position(), player.getYRot(), 60, 14, 20);
		if (spot == null)
			return;
		SandwormEntity worm = SandwormRegistry.SANDWORM.get().create(level, EntitySpawnReason.EVENT);
		if (worm == null)
			return;
		float yaw = (float) (Mth.atan2(player.getZ() - spot.z, player.getX() - spot.x) * Mth.RAD_TO_DEG) - 90;
		worm.snapTo(spot.x, spot.y, spot.z, yaw, 0);
		worm.setYHeadRot(yaw);
		worm.setYBodyRot(yaw);
		if (beaten)
			worm.makePeek();
		level.addFreshEntity(worm);
		TIMERS.put(player, beaten ? nextPeek(player) : BOSS_RETRY);
	}

	private static int nextPeek(Player player) {
		return PEEK_MIN + player.getRandom().nextInt(PEEK_SPREAD);
	}

	/** A patch of open, dry ground around {@code centre}, within {@code spread} degrees of {@code yaw}. */
	@Nullable
	static Vec3 findSpot(ServerLevel level, Vec3 centre, float yaw, float spread, double min, double max) {
		for (int attempt = 0; attempt < 30; attempt++) {
			float angle = (yaw + (level.getRandom().nextFloat() * 2 - 1) * spread) * Mth.DEG_TO_RAD;
			double distance = min + level.getRandom().nextDouble() * (max - min);
			int x = Mth.floor(centre.x - Mth.sin(angle) * distance);
			int z = Mth.floor(centre.z + Mth.cos(angle) * distance);
			if (!level.hasChunk(x >> 4, z >> 4))
				continue;
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
			BlockPos base = new BlockPos(x, y, z);
			if (Math.abs(y - centre.y) > 4 || !level.getBlockState(base.below()).isFaceSturdy(level, base.below(), net.minecraft.core.Direction.UP))
				continue;
			boolean clear = true;
			for (BlockPos check : BlockPos.betweenClosed(base.offset(-2, 2, -2), base.offset(2, 11, 2)))
				if (!level.getBlockState(check).getCollisionShape(level, check).isEmpty() || !level.getFluidState(check).isEmpty()) {
					clear = false;
					break;
				}
			// its head must be visible from where the player stands, not behind a ridge
			if (clear && level.clip(new ClipContext(centre.add(0, 1.6, 0), new Vec3(x + 0.5, y + 9, z + 0.5), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE,
					CollisionContext.empty())).getType() == HitResult.Type.MISS)
				return new Vec3(x + 0.5, y, z + 0.5);
		}
		return null;
	}

	static void markBeaten(ServerPlayer player) {
		player.getPersistentData().putBoolean(BEATEN_KEY, true);
		TIMERS.put(player, nextPeek(player));
	}

	@SubscribeEvent
	public static void onClone(PlayerEvent.Clone event) {
		if (event.getOriginal().getPersistentData().getBooleanOr(BEATEN_KEY, false))
			event.getEntity().getPersistentData().putBoolean(BEATEN_KEY, true);
	}
}
