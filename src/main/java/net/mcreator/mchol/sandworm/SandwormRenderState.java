package net.mcreator.mchol.sandworm;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class SandwormRenderState extends LivingEntityRenderState {
	int phase;
	float phaseTicks;
	/** Ticks since death, 0 while alive. */
	float dying;
	/** Degrees: how far the body curves while leaping, and the angle of the whole body above the horizon. */
	float leapBend, leapElevation;
	@Nullable
	Vec3 leapOffset;
}
