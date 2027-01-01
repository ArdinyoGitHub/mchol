package net.mcreator.mchol.cartel;

import org.jspecify.annotations.Nullable;

import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.Difficulty;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.mcreator.mchol.sandworm.SandwormEntity;
import net.mcreator.mchol.guns.fx.GunFx;
import net.mcreator.mchol.McholMod;

import java.util.WeakHashMap;
import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

/**
 * Now and then a G3 Cartel squad teleports in ahead of a player: a blue dome rises from the ground and the
 * members appear inside it. Only on the living planets (not Gatlus, not the overworld).
 */
@EventBusSubscriber
public class G3Ambush {
	private static final List<ResourceKey<Level>> PLANETS = List.of(planet("zephyr_paradise"), planet("port_terenne"));
	/** Ticks: first ambush after arriving, then every 3 to 6 minutes. */
	private static final int FIRST_DELAY = 1200, MIN_DELAY = 3600, DELAY_SPREAD = 3600;
	private static final int DOME_TICKS = 60, ARRIVE_AT = 30;
	private static final double DOME_RADIUS = 6;

	private static final int WILD_RADIUS = 8;
	/** What the planets are made of. Anything not listed here or below counts as built by somebody. */
	private static final Set<String> TERRAIN = Set.of("mchol:zephyr_main", "mchol:zephyr_stone", "minecraft:red_sandstone", "minecraft:red_sand", "minecraft:sand", "minecraft:dirt",
			"minecraft:grass_block", "minecraft:coarse_dirt", "minecraft:stone", "minecraft:gravel", "minecraft:water", "minecraft:lava");
	/** Terenne's trees are oaks. */
	private static final Set<String> TREES = Set.of("mchol:zephyra_log", "mchol:zephyra_leaves", "mchol:zephyra_blue_log", "mchol:zephyra_blue_leaves", "mchol:zephyr_leaves",
			"minecraft:oak_log", "minecraft:oak_leaves");
	private static final Set<String> PLANTS = Set.of("mchol:bluegrass", "mchol:skyflower", "mchol:flameflower", "minecraft:short_grass", "minecraft:tall_grass", "minecraft:fern",
			"minecraft:dead_bush", "minecraft:snow");

	/** Not saved, starts over after a restart. */
	private static final Map<ServerPlayer, Integer> TIMERS = new WeakHashMap<>();
	private static final List<Arrival> ARRIVALS = new ArrayList<>();

	private static class Arrival {
		final ServerLevel level;
		final ServerPlayer target;
		final Vec3 centre;
		int left = ARRIVE_AT;

		Arrival(ServerLevel level, ServerPlayer target, Vec3 centre) {
			this.level = level;
			this.target = target;
			this.centre = centre;
		}
	}

	private static ResourceKey<Level> planet(String name) {
		return ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath(McholMod.MODID, name));
	}

	@SubscribeEvent
	public static void onPlayerTick(PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0)
			return;
		ServerLevel level = player.level();
		if (!PLANETS.contains(level.dimension()) || player.isSpectator() || player.isCreative() || !player.isAlive() || level.getDifficulty() == Difficulty.PEACEFUL)
			return;
		int left = TIMERS.computeIfAbsent(player, p -> FIRST_DELAY) - 20;
		TIMERS.put(player, Math.max(left, 0));
		if (left > 0)
			return;
		BlockPos pos = player.blockPosition();
		AABB near = new AABB(pos).inflate(48);
		// only in the open, and not on top of another fight
		if (pos.getY() < groundY(level, pos.getX(), pos.getZ()) - 2 || !level.getEntitiesOfClass(SandwormEntity.class, near).isEmpty()
				|| !level.getEntitiesOfClass(Mob.class, near, G3Ambush::isCartel).isEmpty())
			return;
		Vec3 spot = findSpot(level, player);
		if (spot == null)
			return;
		TIMERS.put(player, MIN_DELAY + level.getRandom().nextInt(DELAY_SPREAD));
		teleportIn(player, spot);
	}

	private static void teleportIn(ServerPlayer player, Vec3 spot) {
		ServerLevel level = player.level();
		ARRIVALS.add(new Arrival(level, player, spot));
		GunFx.dome(level, spot, DOME_RADIUS, DOME_TICKS);
		level.playSound(null, spot.x, spot.y, spot.z, SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 2, 1.4F);
	}

	/** /g3test (cheats on): an ambush right now, also in creative, with the same rules for the ground. */
	@SubscribeEvent
	public static void onRegisterCommands(RegisterCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("g3test").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).executes(context -> {
			ServerPlayer player = context.getSource().getPlayerOrException();
			Vec3 spot = findSpot(player.level(), player);
			if (spot == null) {
				context.getSource().sendFailure(Component.literal("No flat, untouched ground ahead. Look somewhere else."));
				return 0;
			}
			teleportIn(player, spot);
			return 1;
		}));
	}

	private static boolean isCartel(Mob mob) {
		String path = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath();
		return path.equals("g_3_goon") || path.equals("g_3_heavy");
	}

	/** Open ground 12 to 17 blocks ahead of where the player is looking. */
	@Nullable
	private static Vec3 findSpot(ServerLevel level, ServerPlayer player) {
		for (int attempt = 0; attempt < 80; attempt++) {
			float angle = (player.getYRot() + (level.getRandom().nextFloat() * 2 - 1) * 35) * Mth.DEG_TO_RAD;
			double distance = 12 + level.getRandom().nextDouble() * 5;
			int x = Mth.floor(player.getX() - Mth.sin(angle) * distance);
			int z = Mth.floor(player.getZ() + Mth.cos(angle) * distance);
			if (!level.hasChunk(x >> 4, z >> 4))
				continue;
			int y = groundY(level, x, z);
			Vec3 spot = new Vec3(x + 0.5, y, z + 0.5);
			if (Math.abs(y - player.getY()) <= 4 && fits(level, x, y, z) && isFlat(level, x, y, z) && isWild(level, x, y, z) && !hiddenByTerrain(level, player.getEyePosition(), spot.add(0, 1.5, 0)))
				return spot;
		}
		return null;
	}

	/** Hills hide the dome, trees don't: in a forest there is hardly ever a free line of sight. */
	private static boolean hiddenByTerrain(ServerLevel level, Vec3 from, Vec3 to) {
		Vec3 way = to.subtract(from);
		int steps = Mth.ceil(way.length() * 2);
		for (int i = 1; i < steps; i++)
			if (TERRAIN.contains(idOf(level.getBlockState(BlockPos.containing(from.add(way.scale(i / (double) steps)))))))
				return true;
		return false;
	}

	/** The ground itself: looks through tree trunks, leaves and plants. */
	private static int groundY(ServerLevel level, int x, int z) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
		while (pos.getY() > level.getMinY()) {
			BlockState below = level.getBlockState(pos.below());
			if (!TREES.contains(idOf(below)) && !below.getCollisionShape(level, pos.below()).isEmpty())
				break;
			pos.move(Direction.DOWN);
		}
		return pos.getY();
	}

	/** No step higher than one block anywhere under the dome. */
	private static boolean isFlat(ServerLevel level, int x, int y, int z) {
		for (int dx = -4; dx <= 4; dx++)
			for (int dz = -4; dz <= 4; dz++)
				if (Math.abs(groundY(level, x + dx, z + dz) - y) > 1)
					return false;
		return true;
	}

	/**
	 * Untouched landscape only: no structure close by, and nothing but terrain, trees and plants around the spot,
	 * so the cartel never shows up in or next to somebody's house.
	 */
	private static boolean isWild(ServerLevel level, int x, int y, int z) {
		for (int dx = -16; dx <= 16; dx += 8)
			for (int dz = -16; dz <= 16; dz += 8)
				if (!level.structureManager().getAllStructuresAt(new BlockPos(x + dx, y, z + dz)).isEmpty())
					return false;
		for (BlockPos pos : BlockPos.betweenClosed(x - WILD_RADIUS, y - 1, z - WILD_RADIUS, x + WILD_RADIUS, y + 4, z + WILD_RADIUS)) {
			BlockState state = level.getBlockState(pos);
			String id = idOf(state);
			if (!state.isAir() && !TERRAIN.contains(id) && !TREES.contains(id) && !PLANTS.contains(id))
				return false;
		}
		return true;
	}

	private static String idOf(BlockState state) {
		return BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
	}

	/** Dry, sturdy ground with room for a Heavy. */
	private static boolean fits(ServerLevel level, int x, int y, int z) {
		BlockPos base = new BlockPos(x, y, z);
		if (!level.getBlockState(base.below()).isFaceSturdy(level, base.below(), Direction.UP))
			return false;
		for (BlockPos check : BlockPos.betweenClosed(base, base.above(2)))
			if (!level.getBlockState(check).getCollisionShape(level, check).isEmpty() || !level.getFluidState(check).isEmpty())
				return false;
		return true;
	}

	@SubscribeEvent
	public static void onServerTick(ServerTickEvent.Post event) {
		ARRIVALS.removeIf(arrival -> {
			if (--arrival.left > 0)
				return false;
			arrive(arrival);
			return true;
		});
	}

	/** 2 or 3 Goons, every other time with a Heavy. */
	private static void arrive(Arrival arrival) {
		ServerLevel level = arrival.level;
		int goons = 2 + level.getRandom().nextInt(2);
		for (int i = 0; i < goons; i++)
			spawn(arrival, "g_3_goon", i);
		if (level.getRandom().nextBoolean())
			spawn(arrival, "g_3_heavy", goons);
		level.playSound(null, arrival.centre.x, arrival.centre.y, arrival.centre.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 2, 0.7F);
	}

	private static void spawn(Arrival arrival, String name, int index) {
		ServerLevel level = arrival.level;
		EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath(McholMod.MODID, name)).orElse(null);
		if (type == null || !(type.create(level, EntitySpawnReason.EVENT) instanceof Mob mob))
			return;
		Vec3 spot = arrival.centre;
		double angle = index * Math.PI / 2;
		int x = Mth.floor(spot.x + Math.cos(angle) * 2.8), z = Mth.floor(spot.z + Math.sin(angle) * 2.8), y = groundY(level, x, z);
		// falls back to the middle of the dome when this side is blocked
		if (Math.abs(y - spot.y) <= 1 && fits(level, x, y, z))
			spot = new Vec3(x + 0.5, y, z + 0.5);
		float yaw = (float) (Mth.atan2(arrival.target.getZ() - spot.z, arrival.target.getX() - spot.x) * Mth.RAD_TO_DEG) - 90;
		mob.snapTo(spot.x, spot.y, spot.z, yaw, 0);
		mob.setYHeadRot(yaw);
		mob.setYBodyRot(yaw);
		mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.EVENT, null);
		level.addFreshEntity(mob);
		if (arrival.target.isAlive() && arrival.target.level() == level)
			mob.setTarget(arrival.target);
	}

	@SubscribeEvent
	public static void onServerStopped(ServerStoppedEvent event) {
		ARRIVALS.clear();
		TIMERS.clear();
	}
}
