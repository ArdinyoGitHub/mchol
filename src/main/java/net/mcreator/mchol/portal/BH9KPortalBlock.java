package net.mcreator.mchol.portal;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionResult;
import net.minecraft.util.RandomSource;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.mcreator.mchol.procedures.Bh9kopenProcedure;
import net.mcreator.mchol.init.McholModBlocks;

import java.util.Map;
import java.util.List;

/**
 * One cell of the 4 wide x 4 high BH9K portal. PART_X runs from the lower corner along FACING.getClockWise(), PART_Y runs up.
 * Cells 1-2 / 0-2 are the 2x3 opening (the wormhole), everything else is the red metal frame. Breaking any cell removes them all.
 */
public class BH9KPortalBlock extends Block implements EntityBlock, Portal {
	public static final int SIZE = 4;
	/** The opening cell that owns the block entity (destination + wormhole renderer). */
	public static final int MASTER_X = 1;
	public static final int MASTER_Y = 0;
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final IntegerProperty PART_X = IntegerProperty.create("part_x", 0, SIZE - 1);
	public static final IntegerProperty PART_Y = IntegerProperty.create("part_y", 0, SIZE - 1);

	/** Built by the wormhole itself on the far side: breaking it gives no BH9K, or every trip would be a free one. */
	public static final BooleanProperty RETURN = BooleanProperty.create("return");

	private static final Map<Direction, VoxelShape> LEFT_LEG = Shapes.rotateHorizontal(Block.box(0, 0, 2, 16, 16, 14));
	private static final Map<Direction, VoxelShape> LINTEL = Shapes.rotateHorizontal(Block.box(0, 0, 2, 16, 15, 14));
	private static final Map<Direction, VoxelShape> WORMHOLE = Shapes.rotateHorizontal(Block.box(0, 0, 6, 16, 16, 10));

	public BH9KPortalBlock(BlockBehaviour.Properties properties) {
		super(properties.mapColor(MapColor.COLOR_RED).sound(SoundType.METAL).strength(1f, 10f).noOcclusion().pushReaction(PushReaction.IMMOVEABLE).lightLevel(state -> isOpening(state) ? 12 : 0)
				.isRedstoneConductor((state, level, pos) -> false).isSuffocating((state, level, pos) -> false));
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART_X, 0).setValue(PART_Y, 0).setValue(RETURN, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, PART_X, PART_Y, RETURN);
	}

	public static boolean isOpening(int partX, int partY) {
		return partX > 0 && partX < SIZE - 1 && partY < SIZE - 1;
	}

	public static boolean isOpening(BlockState state) {
		return isOpening(state.getValue(PART_X), state.getValue(PART_Y));
	}

	public static BlockPos cell(BlockPos origin, Direction facing, int partX, int partY) {
		return origin.relative(facing.getClockWise(), partX).above(partY);
	}

	public static BlockPos origin(BlockState state, BlockPos pos) {
		return pos.relative(state.getValue(FACING).getClockWise(), -state.getValue(PART_X)).below(state.getValue(PART_Y));
	}

	@Nullable
	public static BH9KPortalBlockEntity master(BlockGetter level, BlockState state, BlockPos pos) {
		return level.getBlockEntity(cell(origin(state, pos), state.getValue(FACING), MASTER_X, MASTER_Y)) instanceof BH9KPortalBlockEntity portal ? portal : null;
	}

	@Override
	@Nullable
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return state.getValue(PART_X) == MASTER_X && state.getValue(PART_Y) == MASTER_Y ? new BH9KPortalBlockEntity(pos, state) : null;
	}

	// ---- shape ----

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		if (isOpening(state))
			return WORMHOLE.get(state.getValue(FACING));
		return (state.getValue(PART_Y) == SIZE - 1 ? LINTEL : LEFT_LEG).get(state.getValue(FACING));
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return isOpening(state) ? Shapes.empty() : getShape(state, level, pos, context);
	}

	@Override
	protected VoxelShape getEntityInsideCollisionShape(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
		return isOpening(state) ? WORMHOLE.get(state.getValue(FACING)) : Shapes.empty();
	}

	@Override
	protected boolean canBeReplaced(BlockState state, Fluid fluid) {
		return false; // water must not wash the wormhole away
	}

	@Override
	protected boolean isPathfindable(BlockState state, PathComputationType type) {
		return false;
	}

	@Override
	protected boolean propagatesSkylightDown(BlockState state) {
		return true;
	}

	// ---- use / break ----

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!level.isClientSide()) {
			BlockPos master = cell(origin(state, pos), state.getValue(FACING), MASTER_X, MASTER_Y);
			Bh9kopenProcedure.execute(level, master.getX(), master.getY(), master.getZ(), player);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
		super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
		Direction facing = state.getValue(FACING);
		BlockPos origin = origin(state, pos);
		for (int x = 0; x < SIZE; x++)
			for (int y = 0; y < SIZE; y++) {
				BlockPos other = cell(origin, facing, x, y);
				if (level.getBlockState(other) == state.setValue(PART_X, x).setValue(PART_Y, y))
					level.setBlock(other, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			}
	}

	@Override
	protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
		return state.getValue(RETURN) ? List.of() : super.getDrops(state, params);
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		return new ItemStack(McholModBlocks.BH_9_K.get());
	}

	// ---- portal ----

	@Override
	protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
		if (isOpening(state) && entity instanceof Player && entity.canUsePortal(false))
			entity.setAsInsidePortal(this, pos);
	}

	@Override
	@Nullable
	public TeleportTransition getPortalDestination(ServerLevel level, Entity entity, BlockPos entryPos) {
		BlockState state = level.getBlockState(entryPos);
		if (!state.is(this) || !(entity instanceof ServerPlayer player))
			return null;
		BH9KPortalBlockEntity master = master(level, state, entryPos);
		return master == null ? null : BH9KTravel.travel(level, player, master);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!isOpening(state))
			return;
		if (random.nextInt(160) == 0)
			level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.PORTAL_AMBIENT, SoundSource.BLOCKS, 0.35F, random.nextFloat() * 0.3F + 0.6F, false);
		// portal particles fly towards the point they are spawned at, so they look sucked into the wormhole
		Direction side = random.nextBoolean() ? state.getValue(FACING) : state.getValue(FACING).getOpposite();
		Direction right = state.getValue(FACING).getClockWise();
		double out = 0.6 + random.nextDouble() * 0.9;
		double spread = (random.nextDouble() - 0.5) * 0.8;
		level.addParticle(ParticleTypes.PORTAL, pos.getX() + 0.5 + side.getStepX() * 0.1, pos.getY() + random.nextDouble(), pos.getZ() + 0.5 + side.getStepZ() * 0.1, side.getStepX() * out + right.getStepX() * spread,
				random.nextDouble() * 0.4 - 0.2, side.getStepZ() * out + right.getStepZ() * spread);
	}
}
