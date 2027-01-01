package net.mcreator.mchol.portal;

import org.jspecify.annotations.Nullable;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.IEventBus;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionResult;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import net.mcreator.mchol.world.inventory.BountyHunter9000GUIMenu;
import net.mcreator.mchol.init.McholModBlocks;
import net.mcreator.mchol.McholMod;

/**
 * The BH9K item (still the MCreator element BH9K) builds a whole portal instead of placing its cube.
 * The buttons of BountyHunter9000GUI (procedures Zepyhrtp, Gatlustp, ...) call {@link #select} to change where it leads.
 */
@EventBusSubscriber
public class BH9KPortal {
	private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(McholMod.MODID);
	private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, McholMod.MODID);
	public static final DeferredBlock<BH9KPortalBlock> BLOCK = BLOCKS.registerBlock("bh9k_portal", BH9KPortalBlock::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BH9KPortalBlockEntity>> BLOCK_ENTITY = BLOCK_ENTITIES.register("bh9k_portal", () -> new BlockEntityType<>(BH9KPortalBlockEntity::new, BLOCK.get()));

	/** Which portal column lands on the clicked block, best first. */
	private static final int[] COLUMN_ORDER = {1, 2, 0, 3};

	/** Called from the user code block in McholMod. */
	public static void register(IEventBus modBus) {
		BLOCKS.register(modBus);
		BLOCK_ENTITIES.register(modBus);
	}

	@SubscribeEvent
	public static void onUseItem(UseItemOnBlockEvent event) {
		ItemStack stack = event.getItemStack();
		Player player = event.getPlayer();
		if (event.getUsePhase() != UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK || player == null || !stack.is(McholModBlocks.BH_9_K.get().asItem()))
			return;
		BlockPlaceContext context = new BlockPlaceContext(event.getUseOnContext());
		BlockPos clicked = context.getClickedPos();
		if (!context.canPlace() || !player.mayUseItemAt(clicked, context.getClickedFace(), stack)) {
			event.cancelWithResult(InteractionResult.FAIL);
			return;
		}
		Level level = event.getLevel();
		Direction facing = player.getDirection().getOpposite();
		BlockPos origin = findRoom(level, clicked, facing);
		if (origin == null) {
			if (player instanceof ServerPlayer)
				player.sendOverlayMessage(Component.literal("Not enough room for the portal (4 wide, 4 high).").withStyle(ChatFormatting.RED));
			event.cancelWithResult(InteractionResult.FAIL);
			return;
		}
		if (!level.isClientSide()) {
			build(level, origin, facing, false);
			stack.consume(1, player);
			announce(player, level, origin, facing);
		}
		event.cancelWithResult(InteractionResult.SUCCESS);
	}

	@Nullable
	private static BlockPos findRoom(Level level, BlockPos clicked, Direction facing) {
		for (int column : COLUMN_ORDER) {
			BlockPos origin = clicked.relative(facing.getClockWise(), -column);
			if (fits(level, origin, facing))
				return origin;
		}
		return null;
	}

	static boolean fits(Level level, BlockPos origin, Direction facing) {
		for (int x = 0; x < BH9KPortalBlock.SIZE; x++)
			for (int y = 0; y < BH9KPortalBlock.SIZE; y++) {
				BlockPos pos = BH9KPortalBlock.cell(origin, facing, x, y);
				BlockState state = level.getBlockState(pos);
				// a BH9K cube from an older version of the mod may be upgraded in place
				if (level.isOutsideBuildHeight(pos) || !level.getWorldBorder().isWithinBounds(pos) || !(state.canBeReplaced() || state.is(McholModBlocks.BH_9_K.get())))
					return false;
				if (!BH9KPortalBlock.isOpening(x, y) && !level.getEntitiesOfClass(LivingEntity.class, new AABB(pos)).isEmpty())
					return false;
			}
		return true;
	}

	/** @param returnPortal built by the wormhole on the far side, not by a player */
	static void build(Level level, BlockPos origin, Direction facing, boolean returnPortal) {
		BlockState state = BLOCK.get().defaultBlockState().setValue(BH9KPortalBlock.FACING, facing).setValue(BH9KPortalBlock.RETURN, returnPortal);
		for (int x = 0; x < BH9KPortalBlock.SIZE; x++)
			for (int y = 0; y < BH9KPortalBlock.SIZE; y++)
				level.setBlock(BH9KPortalBlock.cell(origin, facing, x, y), state.setValue(BH9KPortalBlock.PART_X, x).setValue(BH9KPortalBlock.PART_Y, y), Block.UPDATE_ALL);
		BH9KPortalBlockEntity master = masterAt(level, origin, facing);
		if (master != null && level.dimension().identifier().toString().equals(master.getDestination()))
			master.setDestination(BH9KTravel.OVERWORLD);
		BlockPos center = BH9KPortalBlock.cell(origin, facing, BH9KPortalBlock.MASTER_X, 1);
		level.playSound(null, center, SoundEvents.IRON_GOLEM_REPAIR, SoundSource.BLOCKS, 1F, 0.7F);
		level.playSound(null, center, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1F, 0.6F);
	}

	@Nullable
	static BH9KPortalBlockEntity masterAt(Level level, BlockPos origin, Direction facing) {
		return level.getBlockEntity(BH9KPortalBlock.cell(origin, facing, BH9KPortalBlock.MASTER_X, BH9KPortalBlock.MASTER_Y)) instanceof BH9KPortalBlockEntity portal ? portal : null;
	}

	private static void announce(Player player, Level level, BlockPos origin, Direction facing) {
		BH9KPortalBlockEntity master = masterAt(level, origin, facing);
		if (master != null)
			player.sendOverlayMessage(Component.literal("Portal open: " + BH9KTravel.name(master.getDestination()) + ". Right click to change.").withStyle(ChatFormatting.LIGHT_PURPLE));
	}

	/** A destination button was pressed. The position comes from the server's own menu, not from the client's packet. */
	public static void select(Entity entity, String destination) {
		if (!(entity instanceof ServerPlayer player) || !(player.containerMenu instanceof BountyHunter9000GUIMenu menu))
			return;
		BlockPos pos = new BlockPos(menu.x, menu.y, menu.z);
		player.closeContainer();
		Level level = player.level();
		if (player.distanceToSqr(Vec3.atCenterOf(pos)) > 100)
			return;
		if (level.dimension().identifier().toString().equals(destination)) {
			player.sendOverlayMessage(Component.literal("You are already in " + BH9KTravel.name(destination) + ".").withStyle(ChatFormatting.RED));
			return;
		}
		BlockState state = level.getBlockState(pos);
		if (state.is(McholModBlocks.BH_9_K.get())) {
			Direction facing = player.getDirection().getOpposite();
			BlockPos origin = findRoom(level, pos, facing);
			if (origin == null) {
				player.sendOverlayMessage(Component.literal("Not enough room for the portal (4 wide, 4 high).").withStyle(ChatFormatting.RED));
				return;
			}
			build(level, origin, facing, false);
			state = level.getBlockState(pos);
		}
		if (!state.is(BLOCK.get()))
			return;
		BH9KPortalBlockEntity master = BH9KPortalBlock.master(level, state, pos);
		if (master == null)
			return;
		master.setDestination(destination);
		level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1F, 0.8F);
		player.sendOverlayMessage(Component.literal("Portal set to " + BH9KTravel.name(destination) + ". Walk through!").withStyle(ChatFormatting.LIGHT_PURPLE));
	}
}
