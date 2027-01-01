package net.mcreator.mchol.portal;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.BlockPos;

/** Remembers where the portal leads. Only the server needs it, the wormhole looks the same for every destination. */
public class BH9KPortalBlockEntity extends BlockEntity {
	private String destination = BH9KTravel.ZEPHYR;
	/** Master cell of the portal on the other side, once somebody has travelled. */
	@Nullable
	private GlobalPos link;

	public BH9KPortalBlockEntity(BlockPos pos, BlockState state) {
		super(BH9KPortal.BLOCK_ENTITY.get(), pos, state);
	}

	public String getDestination() {
		return destination;
	}

	public void setDestination(String destination) {
		if (!destination.equals(this.destination))
			link = null;
		this.destination = destination;
		setChanged();
	}

	@Nullable
	public GlobalPos getLink() {
		return link;
	}

	public void setLink(@Nullable GlobalPos link) {
		this.link = link;
		setChanged();
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putString("Destination", destination);
		output.storeNullable("Link", GlobalPos.CODEC, link);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		destination = input.getStringOr("Destination", BH9KTravel.ZEPHYR);
		link = input.read("Link", GlobalPos.CODEC).orElse(null);
	}
}
