package net.mcreator.mchol.guns.fx;

import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;

import net.mcreator.mchol.McholMod;

import javax.annotation.Nullable;

/**
 * Look of each gun's shots. Colors follow High on Life: Kenny green goop, Gus orange sparks, Sweezy purple crystals,
 * Creature blue children, Lezduit white lightning.
 *
 * muzzleX/Y/Z: tip of the barrel in first person hand space (after the hand translation), calculated from the item models.
 */
public enum FxStyle {
	KENNY("kenny", Kind.GOOP, 0x57E02F, 0xE4FF9A, 0.096f, 0.429f, -0.643f),
	MULTI_GLOB("multi_glob_kenny", Kind.GOOP, 0xFFC91F, 0xFFF7B0, 0.096f, 0.429f, -0.643f),
	GUS("gus", Kind.SPARK, 0xFF7A1C, 0xFFE9A0, 0.029f, 0.291f, -0.964f),
	GOOP_SUCK("goop_suck_gus", Kind.SPARK, 0x2FE59A, 0xD8FFE8, 0.029f, 0.291f, -0.964f),
	SWEEZY("sweezy", Kind.CRYSTAL, 0xE04BFF, 0xFFD6FF, 0.115f, 0.448f, -0.766f),
	PORTAL_SWEEZY("portal_sweezy", Kind.CRYSTAL, 0x8A4DFF, 0xDCC8FF, 0.115f, 0.448f, -0.766f),
	CREATURE("creaturee", Kind.CHILD, 0x35B8FF, 0xC8F6FF, 0.05f, 0.483f, -1.075f),
	LEZDUIT("lezduit", Kind.ZAP, 0xE6EEFF, 0xFFFFFF, -0.087f, 0.294f, -0.481f);

	public enum Kind {
		GOOP, SPARK, CRYSTAL, CHILD, ZAP
	}

	public final Identifier item;
	public final Kind kind;
	/** Main color and the hot, almost white one for cores. */
	public final int color, hot;
	public final float muzzleX, muzzleY, muzzleZ;

	FxStyle(String item, Kind kind, int color, int hot, float muzzleX, float muzzleY, float muzzleZ) {
		this.item = Identifier.fromNamespaceAndPath(McholMod.MODID, item);
		this.kind = kind;
		this.color = color;
		this.hot = hot;
		this.muzzleX = muzzleX;
		this.muzzleY = muzzleY;
		this.muzzleZ = muzzleZ;
	}

	@Nullable
	public static FxStyle of(ItemStack stack) {
		if (stack.isEmpty())
			return null;
		Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
		for (FxStyle style : values()) {
			if (style.item.equals(id))
				return style;
		}
		return null;
	}

	public static FxStyle byId(int id) {
		return values()[Math.floorMod(id, values().length)];
	}
}
