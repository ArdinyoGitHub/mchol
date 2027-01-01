package net.mcreator.mchol.portal;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.levelgen.feature.EndPlatformFeature;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.Level;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import java.util.Map;

/** Where a BH9K portal leads, and the portal on the other side (same x/z, on solid ground) that brings you back. */
public class BH9KTravel {
	public static final String ZEPHYR = "mchol:zephyr_paradise";
	public static final String OVERWORLD = "minecraft:overworld";
	private static final Map<String, String> NAMES = Map.of(ZEPHYR, "Zephyr Paradise", "mchol:gatlus", "Gatlus", "mchol:port_terenne", "Port Terenne", OVERWORLD, "Overworld", "minecraft:the_nether", "the Nether", "minecraft:the_end", "the End");
	/** Search rings around the portal's x/z, in blocks. */
	private static final int STEP = 3;
	private static final int RINGS = 8;
	/** Master cell of the End's return portal, one step behind the vanilla arrival platform. */
	private static final BlockPos END_PORTAL = ServerLevel.END_SPAWN_POINT.below().south(4);

	public static String name(String destination) {
		return NAMES.getOrDefault(destination, destination);
	}

	/** Walk out of the BH9K on the other side. The first trip builds it; it leads back here. */
	@Nullable
	public static TeleportTransition travel(ServerLevel from, ServerPlayer player, BH9KPortalBlockEntity entry) {
		ServerLevel to = from.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, Identifier.parse(entry.getDestination())));
		if (to == null || to == from)
			return null;
		String home = from.dimension().identifier().toString();
		BlockPos around = to.dimension() == Level.END ? END_PORTAL : to.getWorldBorder().clampToBounds(player.getX(), player.getY(), player.getZ());
		BH9KPortalBlockEntity exit = linked(to, entry);
		if (exit == null)
			exit = findPortal(to, around, home);
		if (exit == null)
			exit = buildPortal(to, around);
		if (exit == null)
			return null;
		if (!exit.getDestination().equals(home) && exit.getBlockState().getValue(BH9KPortalBlock.RETURN) && exit.getLink() == null)
			exit.setDestination(home);
		entry.setLink(GlobalPos.of(to.dimension(), exit.getBlockPos()));
		if (exit.getDestination().equals(home) && linked(from, exit) == null)
			exit.setLink(GlobalPos.of(from.dimension(), entry.getBlockPos()));

		Direction facing = exit.getBlockState().getValue(BH9KPortalBlock.FACING);
		Direction out = exitSide(to, exit.getBlockPos(), facing);
		Vec3 position = Vec3.atBottomCenterOf(exit.getBlockPos().relative(out)).add(Vec3.atLowerCornerOf(facing.getClockWise().getUnitVec3i()).scale(0.5));
		return new TeleportTransition(to, position, Vec3.ZERO, out.toYRot(), 0, TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET));
	}

	@Nullable
	private static BH9KPortalBlockEntity linked(ServerLevel level, BH9KPortalBlockEntity portal) {
		GlobalPos link = portal.getLink();
		return link != null && link.dimension() == level.dimension() && level.getBlockEntity(link.pos()) instanceof BH9KPortalBlockEntity other ? other : null;
	}

	/** The nearest portal around the arrival point that already leads back. */
	@Nullable
	private static BH9KPortalBlockEntity findPortal(ServerLevel level, BlockPos around, String home) {
		BH9KPortalBlockEntity best = null;
		int cx = around.getX() >> 4, cz = around.getZ() >> 4;
		for (int x = cx - 2; x <= cx + 2; x++)
			for (int z = cz - 2; z <= cz + 2; z++)
				for (BlockEntity candidate : level.getChunk(x, z).getBlockEntities().values())
					if (candidate instanceof BH9KPortalBlockEntity portal && portal.getDestination().equals(home) && (best == null || flatDistance(portal, around) < flatDistance(best, around)))
						best = portal;
		return best;
	}

	private static double flatDistance(BlockEntity portal, BlockPos pos) {
		double dx = portal.getBlockPos().getX() - pos.getX(), dz = portal.getBlockPos().getZ() - pos.getZ();
		return dx * dx + dz * dz;
	}

	/** The side of the portal with room to stand, its front if both are fine. */
	private static Direction exitSide(ServerLevel level, BlockPos master, Direction facing) {
		return !hasExit(level, master, facing, facing) && hasExit(level, master, facing, facing.getOpposite()) ? facing.getOpposite() : facing;
	}

	/** Solid ground and two blocks of air before both columns of the opening. */
	private static boolean hasExit(ServerLevel level, BlockPos master, Direction facing, Direction side) {
		return isSafe(level, master.relative(side)) && isSafe(level, master.relative(side).relative(facing.getClockWise()));
	}

	@Nullable
	private static BH9KPortalBlockEntity buildPortal(ServerLevel level, BlockPos around) {
		if (level.dimension() == Level.END) {
			// next to the platform of the vanilla End portal: that one is rebuilt (and cleared) at every arrival
			EndPlatformFeature.createEndPlatform(level, ServerLevel.END_SPAWN_POINT.below(), true);
			return buildOnPad(level, END_PORTAL, Direction.NORTH);
		}
		for (int ring = 0; ring <= RINGS; ring++)
			for (int dx = -ring; dx <= ring; dx++)
				for (int dz = -ring; dz <= ring; dz++) {
					if (Math.max(Math.abs(dx), Math.abs(dz)) != ring)
						continue;
					BlockPos spot = findInColumn(level, around.getX() + dx * STEP, around.getZ() + dz * STEP);
					if (spot == null)
						continue;
					for (Direction facing : Direction.Plane.HORIZONTAL) {
						BlockPos origin = spot.relative(facing.getClockWise(), -BH9KPortalBlock.MASTER_X);
						if (standsOnGround(level, origin, facing) && BH9KPortal.fits(level, origin, facing) && hasExit(level, spot, facing, facing)) {
							BH9KPortal.build(level, origin, facing, true);
							return BH9KPortal.masterAt(level, origin, facing);
						}
					}
				}
		int y = level.dimensionType().hasCeiling() ? 70 : Math.max(level.getHeight(Heightmap.Types.WORLD_SURFACE, around.getX(), around.getZ()), 70);
		return buildOnPad(level, new BlockPos(around.getX(), y, around.getZ()), Direction.SOUTH);
	}

	private static boolean standsOnGround(ServerLevel level, BlockPos origin, Direction facing) {
		for (int x = 0; x < BH9KPortalBlock.SIZE; x++) {
			BlockPos below = BH9KPortalBlock.cell(origin, facing, x, 0).below();
			if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP))
				return false;
			for (int y = 0; y < BH9KPortalBlock.SIZE; y++)
				if (!level.getBlockState(BH9KPortalBlock.cell(origin, facing, x, y)).getFluidState().isEmpty())
					return false;
		}
		return true;
	}

	/** Ocean, void or solid rock everywhere: an obsidian pad with the portal in the middle of it. */
	@Nullable
	private static BH9KPortalBlockEntity buildOnPad(ServerLevel level, BlockPos master, Direction facing) {
		BlockPos origin = master.relative(facing.getClockWise(), -BH9KPortalBlock.MASTER_X);
		int last = BH9KPortalBlock.SIZE;
		for (int x = -1; x <= last; x++)
			for (int depth = -2; depth <= 2; depth++)
				for (int y = -1; y <= last; y++) {
					BlockPos pos = BH9KPortalBlock.cell(origin, facing, x, y).relative(facing, depth);
					boolean edge = x < 0 || x == last || Math.abs(depth) == 2 || y == last;
					if (y < 0) {
						if (!edge)
							level.setBlockAndUpdate(pos, Blocks.OBSIDIAN.defaultBlockState());
					} else if (!edge) {
						level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
					} else if (!level.getFluidState(pos).isEmpty()) {
						level.setBlockAndUpdate(pos, Blocks.OBSIDIAN.defaultBlockState()); // keep lava and water out
					}
				}
		BH9KPortal.build(level, origin, facing, true);
		return BH9KPortal.masterAt(level, origin, facing);
	}

	@Nullable
	private static BlockPos findInColumn(ServerLevel level, int x, int z) {
		level.getChunk(x >> 4, z >> 4); // generate it, heightmaps of missing chunks are empty
		if (!level.dimensionType().hasCeiling()) {
			// not the MOTION_BLOCKING heightmaps: they skip some of this mod's own ground blocks (Gatlus' corrupted dirt)
			BlockPos feet = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z), z);
			while (feet.getY() > level.getMinY() && isAbove(level, feet.below()))
				feet = feet.below();
			return feet.getY() > level.getMinY() + 5 && isSafe(level, feet) ? feet : null;
		}
		for (int y = level.getMinY() + level.getLogicalHeight() - 10; y > level.getMinY() + 5; y--) {
			BlockPos feet = new BlockPos(x, y, z);
			if (isSafe(level, feet))
				return feet;
		}
		return null;
	}

	/** Plants, leaves and air: the ground is further down. */
	private static boolean isAbove(ServerLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return state.is(BlockTags.LEAVES) || state.getFluidState().isEmpty() && state.getCollisionShape(level, pos).isEmpty();
	}

	private static boolean isSafe(ServerLevel level, BlockPos feet) {
		BlockPos below = feet.below();
		BlockState ground = level.getBlockState(below);
		return ground.isFaceSturdy(level, below, Direction.UP) && ground.getFluidState().isEmpty() && !ground.is(Blocks.MAGMA_BLOCK) && !ground.is(BlockTags.CAMPFIRES) && isFree(level, feet) && isFree(level, feet.above());
	}

	private static boolean isFree(ServerLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return state.getCollisionShape(level, pos).isEmpty() && state.getFluidState().isEmpty() && !state.is(BlockTags.FIRE) && !state.is(BH9KPortal.BLOCK.get());
	}
}
